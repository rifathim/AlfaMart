package org.sysnova.general.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;

import org.compiere.model.MInOutLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MOrderLine;
import org.compiere.model.MProduct;
import org.compiere.model.MRMALine;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;

public class MInvoiceLineExt extends MInvoiceLine {

	private static final long serialVersionUID = 1L;

	public MInvoiceLineExt(MInvoice invoice) {
		super(invoice);
		// TODO Auto-generated constructor stub
	}

	public MInvoiceLineExt(Properties ctx, int C_InvoiceLine_ID, String trxName) {
		super(ctx, C_InvoiceLine_ID, trxName);
	}

	public MInvoiceLineExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
	}
	
	public static final String COLUMNNAME_T_TDSSlab_ID = "T_TDSSlab_ID";

	/**
	 * Set Driver.
	 * 
	 * @param DD_Vehicle_ID Driver
	 */
	public void setT_TDSSlab_ID(int T_TDSSlab_ID) {
		if (T_TDSSlab_ID < 1)
			set_Value(COLUMNNAME_T_TDSSlab_ID, null);
		else
			set_Value(COLUMNNAME_T_TDSSlab_ID, Integer.valueOf(T_TDSSlab_ID));
	}

	/**
	 * Get Driver.
	 * 
	 * @return Driver
	 */
	public int getT_TDSSlab_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_T_TDSSlab_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}
	
	public static final String COLUMNNAME_T_TDS_ID = "T_TDS_ID";

	public void setT_TDS_ID(int T_TDS_ID) {
		if (T_TDS_ID < 1)
			set_Value(COLUMNNAME_T_TDS_ID, null);
		else
			set_Value(COLUMNNAME_T_TDS_ID, Integer.valueOf(T_TDS_ID));
	}

	public int getT_TDS_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_T_TDS_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}
	public static final String COLUMNNAME_VATAmount = "VATAmount";
	/** Column name VATRate */
	public static final String COLUMNNAME_VATRate = "VATRate";

	/**
	 * Set VAT Value.
	 * 
	 * @param VATAmount VAT Value
	 */
	public void setVATAmount(BigDecimal VATAmount) {
		set_Value(COLUMNNAME_VATAmount, VATAmount);
	}

	/**
	 * Get VAT Value.
	 * 
	 * @return VAT Value
	 */
	public BigDecimal getVATAmount() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_VATAmount);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	public void setVATRate(String VATRate) {

		set_Value(COLUMNNAME_VATRate, VATRate);
	}

	/**
	 * Get VAT Rate.
	 * 
	 * @return VAT Rate
	 */

	public String getVATRate() {
		return (String) get_Value(COLUMNNAME_VATRate);
	}

	//
	public static final String COLUMNNAME_M_CostElement_ID = "M_CostElement_ID";

	public void setM_CostElement_ID(int M_CostElement_ID) {
		if (M_CostElement_ID < 1)
			set_Value(COLUMNNAME_M_CostElement_ID, null);
		else
			set_Value(COLUMNNAME_M_CostElement_ID, Integer.valueOf(M_CostElement_ID));
	}

	public int getM_CostElement_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_M_CostElement_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}
	//
	
	
	

	@Override
	protected boolean beforeSave (boolean newRecord)
	{
		/**
		 * Rifat added 12 jun 2022 TDS/VDS for Service/ product code Mail: Product,
		 * Fixed asset and service TDS and VDS Automation Process for KFG and KFIL.
		 */
		setInvoice(getParent());
		if (getC_OrderLine_ID() > 1) {
			MOrderLineExt oLine = new MOrderLineExt(Env.getCtx(), getC_OrderLine_ID(), get_TrxName());
			setTDSexcluding(oLine.getTDSexcluding());
			setTDSIncluding(oLine.getTDSIncluding());
			setTDSexempted(oLine.getTDSexempted());
			setVDSexcluding(oLine.getVDSexcluding());
			setVDSIncluding(oLine.getVDSIncluding());
			setVDSexempted(oLine.getVDSexempted());
			setVATRate(oLine.getVATRate());
			setIsTariffRate(oLine.isTariffRate());
		}
		// rifat added 3 june for MM Vendor return
		if (getM_RMALine_ID() != 0) {
			MRMALine rl = new MRMALine(getCtx(), getM_RMALine_ID(), get_TrxName());
			int C_OrderLine_ID = rl.getM_InOutLine().getC_OrderLine_ID();
			if (C_OrderLine_ID > 1) {
				MOrderLineExt oLine = new MOrderLineExt(Env.getCtx(), C_OrderLine_ID, get_TrxName());
				setTDSexcluding(oLine.getTDSexcluding());
				setTDSIncluding(oLine.getTDSIncluding());
				setTDSexempted(oLine.getTDSexempted());
				setVDSexcluding(oLine.getVDSexcluding());
				setVDSIncluding(oLine.getVDSIncluding());
				setVDSexempted(oLine.getVDSexempted());
				setVATRate(oLine.getVATRate());
				setIsTariffRate(oLine.isTariffRate());
			}
		} // rifat end 3 june
		if (!m_IsSOTrx) {
			int TDSCount = 0;
			int VDSCount = 0;
			boolean TDSexempted = getTDSexempted();
			boolean TDSIncluding = getTDSIncluding();
			boolean TDSexcluding = getTDSexcluding();
			if (TDSIncluding) {

				TDSCount++;
			}
			if (TDSexcluding) {

				TDSCount++;
			}
			if (TDSCount == 1) {
				if (getM_Product_ID() != 0) {
					boolean isTDS = findProductTDS(getM_Product_ID());
					if (!isTDS) {
						MProduct m_prod = MProduct.get(getCtx(), getM_Product_ID());
						log.saveError("", Msg.translate(getCtx(), "TDS Not Setup In This Product: " + m_prod.getValue()
								+ "-" + m_prod.getName() + "." + " Line: " + getLine()));
						return false;
					}
				}
			}
			if (TDSexempted) {
				TDSCount++;
			}

			if (TDSCount == 0) {
				log.saveError("", Msg.translate(getCtx(), "TDS Not Selected"));
				return false;
			} else if (TDSCount > 1) {
				log.saveError("", Msg.translate(getCtx(), "Multiple TDS Selection Not Allowed"));
				return false;
			}

			boolean VDSexcluding = getVDSexcluding();
			boolean VDSexempted = getVDSexempted();
			boolean VDSIncluding = getVDSIncluding();
			if (VDSexcluding) {
				VDSCount++;
			}
			if (VDSIncluding) {
				VDSCount++;
			}
			if (VDSCount == 1) {
				if (getM_Product_ID() != 0) {
					String VatRate = getVATRate();
					BigDecimal vatrate = Env.ZERO;
					try {
						vatrate = new BigDecimal("" + VatRate);
					} catch (Exception e) {
						log.saveError("", Msg.translate(getCtx(), "VAT Rate Not Selected"));
						return false;
					}
				}
			}
			if (VDSexempted) {
				VDSCount++;
			}
			if (VDSCount == 0) {
				log.saveError("", Msg.translate(getCtx(), "VDS Not Selected"));
				return false;
			} else if (VDSCount > 1) {
				log.saveError("", Msg.translate(getCtx(), "Multiple VDS Selection Not Allowed"));
				return false;
			}
		}
		
		if(m_IsSOTrx){ setTDSexempted(true); setVDSexempted(true); }//Rifat end
		 
		return super.beforeSave(newRecord);
	}
	//

	/**
	 * Rifat added 12 jun 2022 TDS/VDS for Service/ product code Mail: Product,
	 * Fixed asset and service TDS and VDS Automation Process for KFG and KFIL.
	 */
	public static final String COLUMNNAME_IsTariffRate = "IsTariffRate";
	public static final String COLUMNNAME_TDSexempted = "TDSexempted";
	public static final String COLUMNNAME_TDSIncluding = "TDSIncluding";
	public static final String COLUMNNAME_TDSexcluding = "TDSexcluding";
	public static final String COLUMNNAME_VDSexempted = "VDSexempted";
	public static final String COLUMNNAME_VDSIncluding = "VDSIncluding";
	public static final String COLUMNNAME_VDSexcluding = "VDSexcluding";
	public static final String COLUMNNAME_calculatedVAT_Amt = "calculatedVAT_Amt";
	

	public void setIsTariffRate(boolean IsTariffRate) {
		set_Value(COLUMNNAME_IsTariffRate, Boolean.valueOf(IsTariffRate));
	}

	public boolean isTariffRate() {
		Object oo = get_Value(COLUMNNAME_IsTariffRate);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setTDSexempted(boolean TDSexempted) {
		set_ValueNoCheck(COLUMNNAME_TDSexempted, Boolean.valueOf(TDSexempted));
	}

	public boolean getTDSexempted() {
		Object oo = get_Value(COLUMNNAME_TDSexempted);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setTDSIncluding(boolean TDSIncluding) {
		set_ValueNoCheck(COLUMNNAME_TDSIncluding, Boolean.valueOf(TDSIncluding));
	}

	public boolean getTDSIncluding() {
		Object oo = get_Value(COLUMNNAME_TDSIncluding);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setTDSexcluding(boolean TDSexcluding) {
		set_ValueNoCheck(COLUMNNAME_TDSexcluding, Boolean.valueOf(TDSexcluding));
	}

	public boolean getTDSexcluding() {
		Object oo = get_Value(COLUMNNAME_TDSexcluding);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setVDSexempted(boolean VDSexempted) {
		set_ValueNoCheck(COLUMNNAME_VDSexempted, Boolean.valueOf(VDSexempted));
	}

	public boolean getVDSexempted() {
		Object oo = get_Value(COLUMNNAME_VDSexempted);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setVDSIncluding(boolean VDSIncluding) {
		set_ValueNoCheck(COLUMNNAME_VDSIncluding, Boolean.valueOf(VDSIncluding));
	}

	public boolean getVDSIncluding() {
		Object oo = get_Value(COLUMNNAME_VDSIncluding);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setVDSexcluding(boolean VDSexcluding) {
		set_ValueNoCheck(COLUMNNAME_VDSexcluding, Boolean.valueOf(VDSexcluding));
	}

	public boolean getVDSexcluding() {
		Object oo = get_Value(COLUMNNAME_VDSexcluding);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}
	
	
	public void setcalculatedVAT_Amt(BigDecimal calculatedVAT_Amt) {
		set_Value(COLUMNNAME_calculatedVAT_Amt, calculatedVAT_Amt);
	}

	public BigDecimal getcalculatedVAT_Amt() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_calculatedVAT_Amt);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	public static final String COLUMNNAME_VatAmt = "VatAmt";

	public void setVatAmt(BigDecimal VatAmt) {
		set_Value(COLUMNNAME_VatAmt, VatAmt);
	}

	public BigDecimal getVatAmt() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_VatAmt);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	

	protected boolean findProductTDS(int M_Product_ID) {

		boolean found = false;
		StringBuffer sql2 = new StringBuffer("");
		int T_ProductTDS_ID = 0;
		sql2.append("select T_TDS_ID from t_tds_Product mp" + " where T_TDS_ID>1 and M_Product_ID=" + M_Product_ID);
		try {
			PreparedStatement pstmt2 = DB.prepareStatement(sql2.toString(), get_TrxName());
			ResultSet rs2 = pstmt2.executeQuery();
			if (rs2.next()) {
				T_ProductTDS_ID = rs2.getInt(1);
			}
			rs2.close();
			pstmt2.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql2.toString(), e);
		}
		if (T_ProductTDS_ID > 1) {
			return true;
		}
		return found;
	}
	// Rifat End
	
	@Override
	public void setOrderLine (MOrderLine oLine)
	{
		super.setOrderLine(oLine);
		//
		///shyamal on 07-04-2018: if Fixed Asset Product, set the followings
		int assetGroupID=oLine.getM_Product().getM_Product_Category().getA_Asset_Group_ID();
		if(assetGroupID>0)
		{
			setA_CreateAsset(true);
			setA_CapvsExp("Cap");
			setA_Asset_Group_ID(assetGroupID);
		}
		///end shyamal
	}	//	setOrderLine

	/**
	 * 	Set values from Shipment Line.
	 * 	Does not set quantity!
	 *	@param sLine ship line
	 */
	@Override
	public void setShipLine (MInOutLine sLine)
	{
		super.setShipLine(sLine);
		
		///shyamal on 06-07-2020: if Fixed Asset Product, set the followings
		int assetGroupID=sLine.getM_Product().getM_Product_Category().getA_Asset_Group_ID();
		if(sLine.getM_Product_ID()>0 && MProduct.PRODUCTTYPE_Asset.equals(sLine.getM_Product().getProductType()))
		{
			setA_CreateAsset(true);
			setA_CapvsExp("Cap");
			setA_Asset_Group_ID(assetGroupID);
		}
		///end shyamal
				///
	}	//	setShipLine	
	
	
	public String getProcessMsg() {
		return m_processMsg;
	}
	private String m_processMsg = null;
	
	


}