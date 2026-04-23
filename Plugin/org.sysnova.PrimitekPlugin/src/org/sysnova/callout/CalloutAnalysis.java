package org.sysnova.callout;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Properties;
import java.util.logging.Level;

import org.adempiere.base.IColumnCallout;
import org.compiere.model.CalloutEngine;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MProduct;
import org.compiere.model.MTab;
//import org.compiere.model.X_T_PP_Order;
import org.compiere.util.AdempiereSystemError;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.sysnova.model.MInLine;
//import org.libero.model.MPPOrder;
import org.sysnova.model.MOrderLandedCostExt;
import org.sysnova.model.MReceiving;
import org.sysnova.model.MSampleRegistration;

public class CalloutAnalysis implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutAnalysis.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		if (tableName.equalsIgnoreCase(MSampleRegistration.Table_Name)
				&& ((columnName.equalsIgnoreCase(MSampleRegistration.COLUMNNAME_SampleType)))) {
			if (mField.getValue() != null) {
				if (value != null) {
					return sampleReg(ctx, WindowNo, mTab, mField, value);
				}
			}
		}
		//
		if (tableName.equalsIgnoreCase(MReceiving.Table_Name)
				&& ((columnName.equalsIgnoreCase(MReceiving.COLUMNNAME_M_InOutLine_ID)))) {
			if (mField.getValue() != null) {
				if (value != null) {
					return MInoutLineProduct(ctx, WindowNo, mTab, mField, value);
				}
			}
		}
		//
		if (tableName.equalsIgnoreCase(MInLine.Table_Name)
				&& ((columnName.equalsIgnoreCase(MInLine.COLUMNNAME_M_ProductionBatch_ID))
						|| (columnName.equalsIgnoreCase(MInLine.COLUMNNAME_OrderNo)))) {
			if (mField.getValue() != null) {
				if (value != null) {
					return inLine(ctx, WindowNo, mTab, mField, value);
				}
			}
		}
		//
		return null;
	}

	public String inLine(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		if (value == null) {
			return "";
		}
		int M_ProductionBatch_ID = 0;
		M_ProductionBatch_ID = Env.getContextAsInt(ctx, windowNo, "M_ProductionBatch_ID");

		String sql = "";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Timestamp serviceDate = null;
		Timestamp dob = null;
		Integer Test_ID = null;
		BigDecimal minvalue = null;
		BigDecimal maxvalue = null;
		String boolen = "";
		String standard = null;
		int m_product_ID = 0;
		int M_AttributeSetInstance_ID = 0; // by ayesha for attribute
		String BatchDocumentNo = "";

		if (M_ProductionBatch_ID < 1) {
			mTab.fireDataStatusEEvent("Enter Production Batch ", "", false);
			mTab.setValue("M_Product_ID", null);
			return "";
		}

		try {
			sql = " select o.m_product_ID, o.BatchDocumentNo" + " from M_ProductionBatch o"
					+ " Where o.M_ProductionBatch_ID='" + M_ProductionBatch_ID + "' " + " and docstatus ='CO' ";
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				m_product_ID = rs.getInt(1);
				BatchDocumentNo = rs.getString(2);

				mTab.setValue("M_Product_ID", m_product_ID);
				mTab.setValue("BatchDocumentNo", BatchDocumentNo);
				mTab.setValue("BarcodeSeqNo", null);
			}

		} catch (Exception e) {

		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		if (m_product_ID < 1) {
			mTab.fireDataStatusEEvent("Production Batch Product is not Found.", "", false);
			mTab.setValue("M_Product_ID", null);
			return "";
		}

		return "";
	}

	public String barCodeNo(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		if (value == null) {
			return "";
		}
		String BarcodeSeqNo = (String) mTab.getValue("BarcodeSeqNo");

		String sql = "";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int m_productionbatch_id = 0;
		int m_product_ID = 0;
		String BatchDocumentNo = "";

		if (BarcodeSeqNo.equals("")) {
			mTab.setValue("BarcodeSeqNo", null);
			mTab.setValue("M_Product_ID", null);
			mTab.setValue("BatchDocumentNo", null);
			mTab.setValue("M_ProductionBatch_ID", null);
			return "";
		}

		try {
			sql = "select mpb.m_productionbatch_id from m_productionbatch mpb where mpb.batchdocumentno =(select split_part(description,'_',1) from m_attributesetinstance ma where ma.barcodeseqno='"
					+ BarcodeSeqNo + "'" + "limit 1)"
					+ " and mpb.m_product_id =(select split_part(description,'_',2)::numeric from m_attributesetinstance ma where ma.barcodeseqno='"
					+ BarcodeSeqNo + "'" + "limit 1)";

			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				m_productionbatch_id = rs.getInt(1);
				mTab.setValue("M_ProductionBatch_ID", m_productionbatch_id);
			}

		} catch (Exception e) {

		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		if (m_productionbatch_id < 1) {
			mTab.setValue("BarcodeSeqNo", null);
			mTab.setValue("M_Product_ID", null);
			mTab.setValue("BatchDocumentNo", null);
			mTab.setValue("M_ProductionBatch_ID", null);
			return "";
		}

		if (m_productionbatch_id > 1) {
			try {
				sql = " select o.m_product_ID, o.BatchDocumentNo" + " from M_ProductionBatch o"
						+ " Where o.M_ProductionBatch_ID='" + m_productionbatch_id + "' " + " and docstatus ='CO' ";
				pstmt = DB.prepareStatement(sql, null);
				rs = pstmt.executeQuery();
				if (rs.next()) {
					m_product_ID = rs.getInt(1);
					BatchDocumentNo = rs.getString(2);

					mTab.setValue("M_Product_ID", m_product_ID);
					mTab.setValue("BatchDocumentNo", BatchDocumentNo);
				}

			} catch (Exception e) {

			} finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}
		}

		return "";
	}

	public String AanalysisLinePercentage(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		if (value == null) {
			return "";
		}

		BigDecimal percent = (BigDecimal) value;
		int LT_Test_Property_ID = Env.getContextAsInt(ctx, windowNo, "LT_Test_Property_ID");
		int LT_labTest_ID = Env.getContextAsInt(ctx, windowNo, "LT_labTest_ID");
		if (LT_labTest_ID < 1) {
			mTab.setValue("numberpercent", "0.00");
			mTab.fireDataStatusEEvent("Enter Labtest.", "", false);
			return "";
		}
		if (LT_Test_Property_ID < 1) {
			mTab.setValue("numberpercent", "0.00");
			mTab.fireDataStatusEEvent("Enter test Property.", "", false);
			return "";
		}

		String sql = "";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Timestamp serviceDate = null;
		Timestamp dob = null;
		Integer Test_ID = null;
		BigDecimal minvalue = null;
		BigDecimal maxvalue = null;
		String boolen = "";
		String standard = null;
		try {
			// BigDecimal percent=getnumberpercent();
			sql = " select minvalue,maxvalue,standard,boolean from LT_labTestLine" + " where LT_labTest_ID="
					+ LT_labTest_ID + " and LT_Test_Property_ID=" + LT_Test_Property_ID;
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				minvalue = rs.getBigDecimal(1);
				maxvalue = rs.getBigDecimal(2);
				standard = rs.getString(3);
				boolen = rs.getString(4);
			}

		} catch (Exception e) {
			// throw new AdempiereException("enter correct test result In Number/Percentage
			// field.");
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		if (percent.compareTo(maxvalue) == 1) {
			mTab.fireDataStatusEEvent("Test result value grater form standard value", "", false);
		}
		if (percent.compareTo(minvalue) == -1) {
			mTab.fireDataStatusEEvent("Test result value lower form standard value", "", false);
		}

		return "";
	}

	public String Receving_ProductID(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		mTab.setValue("M_Product_ID", null);
		if (value == null) {
			return "";
		}
		int InOut_ID = Integer.valueOf(value + "").intValue();
		String sql = "";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Timestamp serviceDate = null;
		Timestamp dob = null;
		Integer Test_ID = null;

		/*
		 * sql =" Select M_Product_ID from m_inoutline ml" +
		 * " join m_inout m on (m.m_inout_ID=ml.m_inout_ID)" +
		 * " where  m.docstatus IN ('DR') and m.m_InOut_ID="+MInOut_ID+"";
		 */
		// ----------Ayesha for temp table MR @17 oct 2020
		/*
		 * sql =" Select M_Product_ID from t_inoutline ml" +
		 * " join t_inout m on (m.t_inout_ID=ml.t_inout_ID)" +
		 * " where  m.docstatus IN ('DR') and m.t_InOut_ID="+InOut_ID+""; //----End try
		 * { pstmt = DB.prepareStatement(sql, null); rs = pstmt.executeQuery(); if
		 * (rs.next()) { Test_ID = rs.getInt (1);
		 * 
		 * } else{ mTab.fireDataStatusEEvent ("Enter Valid GRN No","", false); } } catch
		 * (Exception e){ log.severe("main - " + e); } finally { DB.close(rs, pstmt); rs
		 * = null; pstmt = null; } if(Test_ID!=null) { mTab.setValue("M_Product_ID",
		 * Test_ID);
		 * 
		 * 
		 * 
		 * }
		 * 
		 */

		// ==========Added by Ayesha
		// X_T_InOut inOut = new X_T_InOut(Env.getCtx(), InOut_ID, null);
		// if (inOut.getDeliveryChallanNo() != null) {
		// mTab.setValue("DeliveryChallanNo", inOut.getDeliveryChallanNo());

		// }
		// end

		return "";
	}

	public String AanalysisM_Product(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		if (value == null) {
			return "";
		}
		int LT_SampleRegistration_ID = Integer.valueOf(value + "").intValue();
		String sql = "";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String sql1 = "";
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		Timestamp serviceDate = null;
		Timestamp dob = null;
		Integer Product_ID = null;

		// Added by Shusmita to check whether the selected sampleRegistration ID is
		// processed or not.If it is not processed then the data can not be saved.

		sql1 = "SELECT LT_SampleRegistration_ID FROM LT_SampleRegistration WHERE Processed='Y' and LT_SampleRegistration_ID ="
				+ LT_SampleRegistration_ID;

		try {
			pstmt1 = DB.prepareStatement(sql1, null);
			rs1 = pstmt1.executeQuery();
			if (rs1.next()) {
				sql = "SELECT M_Product_ID FROM M_Product WHERE  M_Product.M_Product_ID =( SELECT M_Product_ID FROM LT_SampleRegistration WHERE LT_SampleRegistration.LT_SampleRegistration_ID="
						+ LT_SampleRegistration_ID + ")";
				pstmt = DB.prepareStatement(sql, null);
				rs = pstmt.executeQuery();
				if (rs.next()) {
					Product_ID = rs.getInt(1);

				}
			} else {
				mTab.setValue("LT_SampleRegistration_ID", null);
				mTab.fireDataStatusEEvent("This Q/A Registration is not processed", "", false);

			}
			rs1.close();
			pstmt1.close();
		}

		catch (Exception e) {
			log.severe("main - " + e);
		} finally {
			DB.close(rs, pstmt);
			rs1 = null;
			pstmt1 = null;
			rs = null;
			pstmt = null;

		}
		if (Product_ID != null) {
			Integer Lt_Labtest_ID = 0;
			mTab.setValue("M_Product_ID", Product_ID);

			sql = " select Lt_Labtest_ID from M_Product where M_Product_ID=" + Product_ID + " ";

			try {
				pstmt = DB.prepareStatement(sql, null);
				rs = pstmt.executeQuery();
				if (rs.next()) {
					Lt_Labtest_ID = rs.getInt(1);

				} else {
					mTab.setValue("LT_labTest_ID", null);
					mTab.fireDataStatusEEvent("No test defined for this product. Assign a test for this Product", "",
							false);

				}

				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
			if (Lt_Labtest_ID < 1) {
				mTab.setValue("LT_labTest_ID", null);
				mTab.fireDataStatusEEvent("No test defined for this product. Assign a test for this Product", "",
						false);
				return "";
			}
			if (Lt_Labtest_ID != null) {
				mTab.setValue("LT_labTest_ID", Lt_Labtest_ID);

			}

		}

		return "";
	}

	public String AanalysisLineTestID(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		Integer LT_Analysis_ID = (Integer) value;
		String sql = "";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Timestamp serviceDate = null;
		Timestamp dob = null;
		Integer Test_ID = null;

		sql = "SELECT LT_labTest_ID from LT_Analysis WHERE LT_Analysis.LT_Analysis_ID=" + LT_Analysis_ID;

		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				Test_ID = rs.getInt(1);

			}
		}

		catch (Exception e) {
			log.severe("main - " + e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		if (Test_ID != null) {
			mTab.setValue("LT_labTest_ID", Test_ID);

		}

		return "";
	}

	// ============ayesha for partial QC
	public String TInoutLineProduct(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		mTab.setValue("M_Product_ID", null);
		if (value == null) {
			return "";
		}
		int InOutLine_ID = Integer.valueOf(value + "").intValue();
		String sql = "";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Timestamp serviceDate = null;
		Timestamp dob = null;
		Integer Test_ID = null;
		Integer M_Product_ID = null;
		Integer M_AttributeSetInstance_ID = null;
		BigDecimal MovementQty = Env.ZERO;
		BigDecimal ActualRcvQty = Env.ZERO;
		BigDecimal ReturnQty = Env.ZERO;
		BigDecimal QtyReject = Env.ZERO;
		BigDecimal MRNQty = Env.ZERO;
		BigDecimal MRNQtyinReciving = Env.ZERO;
		sql = " Select M_Product_ID, M_AttributeSetInstance_ID, MovementQty,ActualRcvQty," + " ReturnQty, QtyReject  "
				+ " from t_inoutline ml" + " where  ml.t_InOutLine_ID=" + InOutLine_ID + "";

		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				M_Product_ID = rs.getInt(1);
				M_AttributeSetInstance_ID = rs.getInt(2);

				MovementQty = rs.getBigDecimal(3);
				ActualRcvQty = rs.getBigDecimal(4);
				ReturnQty = rs.getBigDecimal(5);
				QtyReject = rs.getBigDecimal(6);
			} else {
				mTab.fireDataStatusEEvent("Enter Valid MRN Line No", "", false);
			}
		} catch (Exception e) {
			log.severe("main - " + e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		if (M_Product_ID != null && M_AttributeSetInstance_ID != null) {
			mTab.setValue("M_Product_ID", M_Product_ID);
			mTab.setValue("M_AttributeSetInstance_ID", M_AttributeSetInstance_ID);
			mTab.setValue("MovementQty", MovementQty);
			mTab.setValue("ActualRcvQty", ActualRcvQty);
			mTab.setValue("ReturnQty", ReturnQty);
			mTab.setValue("QtyReject", QtyReject);
		}

		PreparedStatement pstmt2 = null;
		ResultSet rs2 = null;

		sql = " Select coalesce(sum(MRNQty),0)  " + " from LT_Receiving r" + " where  r.t_InOutLine_ID=" + InOutLine_ID
				+ "";

		try {
			pstmt2 = DB.prepareStatement(sql, null);
			rs2 = pstmt2.executeQuery();
			if (rs2.next()) {
				MRNQtyinReciving = rs2.getBigDecimal(1);
			} else {
				mTab.fireDataStatusEEvent("Enter Valid MRN Line No", "", false);
			}
		} catch (Exception e) {
			log.severe("main - " + e);
		} finally {
			DB.close(rs2, pstmt2);
			rs2 = null;
			pstmt2 = null;
		}

		/*
		 * if(QtyReject !=null && QtyReject.compareTo(Env.ZERO)==1) {
		 * mTab.setValue("MRNQty", QtyReject); }else { BigDecimal AlreadyrcvQty =
		 * ActualRcvQty.add(ReturnQty);//.add(MRNQtyinReciving); MRNQty =
		 * MovementQty.subtract(AlreadyrcvQty); }
		 */
		BigDecimal AlreadyrcvQty = ActualRcvQty.add(ReturnQty);// .add(MRNQtyinReciving);
		MRNQty = MovementQty.subtract(AlreadyrcvQty);
		if (MRNQty.compareTo(Env.ZERO) <= 0) {
			MRNQty = MovementQty.subtract(MRNQtyinReciving);
		}

		// ================for whole reject qty
		if (QtyReject.compareTo(MovementQty) == 0) {
			MRNQty = QtyReject;
		}
		// =================
		mTab.setValue("MRNQty", MRNQty);

		return "";
	}

	// =============by ayesha for partial MFG receive
	public String TempinLine(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		if (value == null) {
			return "";
		}
		int T_PP_Order_ID = 0;
		T_PP_Order_ID = Env.getContextAsInt(ctx, windowNo, "T_PP_Order_ID");

		String sql = "";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Timestamp serviceDate = null;
		Timestamp dob = null;
		Integer Test_ID = null;
		BigDecimal minvalue = null;
		BigDecimal maxvalue = null;
		String boolen = "";
		String standard = null;
		int m_product_ID = 0;
		int M_AttributeSetInstance_ID = 0; // by ayesha for attribute

		if (T_PP_Order_ID < 1) {
			mTab.fireDataStatusEEvent("Enter Batch No.", "", false);
			mTab.setValue("M_Product_ID", null);
			return "";
		}
		/*
		 * X_T_PP_Order order = new X_T_PP_Order(Env.getCtx(), T_PP_Order_ID, null); try
		 * { sql =
		 * "select lt_sampleregistration_ID from  LT_InLine where T_PP_Order_ID=" +
		 * T_PP_Order_ID; pstmt = DB.prepareStatement(sql, null); rs =
		 * pstmt.executeQuery(); if (rs.next()) {
		 * 
		 * int lt_sampleregistration_ID = rs.getInt(1);
		 * mTab.fireDataStatusEEvent("Temporary MFG Order No " + order.getDocumentNo() +
		 * " already registered for QC. " + " Please check QC No: " +
		 * lt_sampleregistration_ID, "", false); mTab.setValue("M_Product_ID", null);
		 * 
		 * }
		 * 
		 * } catch (Exception e) { // throw new AdempiereException("enter correct test
		 * result In Number/Percentage // field."); } finally { DB.close(rs, pstmt); rs
		 * = null; pstmt = null; }
		 */
		try {
			// BigDecimal percent=getnumberpercent();
			sql = " select o.m_product_ID from T_PP_Order o" +
			// sql =" select o.m_product_ID , o.M_AttributeSetInstance_ID from PP_Order o" +
			// //by ayesha for attribute
					" Where o.T_PP_Order_ID='" + T_PP_Order_ID + "' ";
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				m_product_ID = rs.getInt(1);
				// M_AttributeSetInstance_ID= rs.getInt(2); //by ayesha for attribute
				mTab.setValue("M_Product_ID", m_product_ID);
				// mTab.setValue("M_AttributeSetInstance_ID", M_AttributeSetInstance_ID); //by
				// ayesha for attribute

			}

		} catch (Exception e) {
			// throw new AdempiereException("enter correct test result In Number/Percentage
			// field.");
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		if (m_product_ID < 1) {
			mTab.fireDataStatusEEvent("Temporary MFG Order No is not Found.", "", false);
			mTab.setValue("M_Product_ID", null);
			return "";
		}

		return "";
	}

	public String MInoutLineProduct(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		mTab.setValue("M_Product_ID", null);
		if (value == null) {
			return "";
		}
		int InOutLine_ID = Integer.valueOf(value + "").intValue();
		String sql = "";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Timestamp serviceDate = null;
		Timestamp dob = null;
		Integer Test_ID = null;
		Integer M_Product_ID = null;
		Integer M_AttributeSetInstance_ID = null;
		BigDecimal MovementQty = Env.ZERO;
		BigDecimal ActualRcvQty = Env.ZERO;
		BigDecimal ReturnQty = Env.ZERO;
		BigDecimal QtyReject = Env.ZERO;
		BigDecimal MRNQty = Env.ZERO;
		BigDecimal MRNQtyinReciving = Env.ZERO;
		sql = " Select M_Product_ID, M_AttributeSetInstance_ID, MovementQty"
				+ " from m_inoutline ml  where  ml.m_InOutLine_ID=" + InOutLine_ID + "";

		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				M_Product_ID = rs.getInt(1);
				M_AttributeSetInstance_ID = rs.getInt(2);
				MovementQty = rs.getBigDecimal(3);
			} else {
				mTab.fireDataStatusEEvent("Enter Valid MRN Line No", "", false);
			}
		} catch (Exception e) {
			log.severe("main - " + e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		if (M_Product_ID != null && M_AttributeSetInstance_ID != null) {
			mTab.setValue("M_Product_ID", M_Product_ID);
			mTab.setValue("M_AttributeSetInstance_ID", M_AttributeSetInstance_ID);
			mTab.setValue("MovementQty", MovementQty);

			MProduct product = new MProduct(Env.getCtx(), M_Product_ID, null);
			mTab.setValue("C_UOM_ID", product.getC_UOM_ID());
		}

		// =pass qty
		sql = " select coalesce(sum(QtyPass),0)" + " from  LT_Analysis a " + " where  a.status='P' and a.isactive ='Y' "
				+ " and a.M_InOutLine_ID = " + InOutLine_ID;

		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				ActualRcvQty = rs.getBigDecimal(1);

			}
		} catch (Exception e) {
			log.severe("main - " + e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		mTab.setValue("ActualRcvQty", ActualRcvQty);

		// =================return qty
		sql = " SELECT coalesce(SUM(Qty),0) " + " FROM M_RMALine rl " + " JOIN M_RMA r ON (r.M_RMA_ID = rl.M_RMA_ID) "
				+ " WHERE M_InOutLine_ID = " + InOutLine_ID + " AND r.Processed = 'Y' AND r.DocStatus IN ('CO')";

		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				ReturnQty = rs.getBigDecimal(1);

			}
		} catch (Exception e) {
			log.severe("main - " + e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		mTab.setValue("ReturnQty", ReturnQty);
		// end

		BigDecimal AlreadyrcvQty = ActualRcvQty.add(ReturnQty);// .add(MRNQtyinReciving);
		MRNQty = MovementQty.subtract(AlreadyrcvQty);

		// =================
		mTab.setValue("MRNQty", MRNQty);

		return "";
	}

	public String sampleReg(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		if (value == null) {
			return "";
		}
		int type = 0;
		type = Env.getContextAsInt(ctx, windowNo, "SampleType");

		String docname = "";
		if (type == 1) {
			docname = "GRN"; // docname ="Receiving";
		} else if (type == 2) {
			docname = "IPC";
		} else if (type == 3) {
			docname = "Supplier";
		} else if (type == 4) {
			docname = "Retest";
		}
		int C_Doctype_ID = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " select C_Doctype_ID from C_Doctype where" + " name ='" + docname + "' and isactive='Y' and"
				+ " AD_Client_ID = " + AD_Client_ID;

		C_Doctype_ID = DB.getSQLValue(null, sql);

		mTab.setValue("C_DocType_ID", C_Doctype_ID);

		return "";
	}

	// end
}
