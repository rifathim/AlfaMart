package org.sysnova.callout;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.Timestamp;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

import org.adempiere.base.IColumnCallout;
import org.adempiere.exceptions.AdempiereException;
import org.adempiere.exceptions.DBException;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MBankTransfer;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MOrder;
import org.compiere.model.MProduct;
import org.compiere.model.MProductCategory;
import org.compiere.model.X_C_Invoice;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.sysnova.model.MDocTypeExt;
import org.sysnova.model.MInvoiceExt;
import org.sysnova.model.MInvoiceLineExt;
//import org.sysnova.model.GridFieldExt;


public class CallOutInvoiceLineExt implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CallOutInvoiceLineExt.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		if (mField.getColumnName().equals(MInvoiceLine.COLUMNNAME_M_Product_ID)) {
			if (value != null) {
				return updateWithProductCallOut(ctx, WindowNo, mTab, mField, value);
			}
		}
		if (mField.getColumnName().equals(MInvoiceLine.COLUMNNAME_PriceEntered)) {
			if (mField.getValue() != null && mTab.getValue(MInvoiceLine.COLUMNNAME_M_Product_ID) == null) {
				return "";
			}
			if (value != null) {
				return updateWithPriceEnteredCallOut(ctx, WindowNo, mTab, mField, value);
			}
		}
		if (mField.getColumnName().equals(MInvoiceLine.COLUMNNAME_QtyEntered)) {
			if (mField.getValue() != null ) {
				if (mField.getValue() != null && mTab.getValue(MInvoiceLine.COLUMNNAME_M_Product_ID) == null)
					return "";
			}
			if (value != null) {
				return updateWithQtyEnteredCallOut(ctx, WindowNo, mTab, mField, value);
			}
		}
		if (mField.getColumnName().equals(MInvoiceLineExt.COLUMNNAME_ValueAddedTax)) {
			if (mField.getValue() != null && mTab.getValue(MInvoiceLine.COLUMNNAME_M_Product_ID) != null) {
				if (value != null) {
					return updateWithValueAddedTaxCallOut(ctx, WindowNo, mTab, mField, value);
				}
			}
		}
		if (mField.getColumnName().equals(MInvoiceLineExt.COLUMNNAME_IsExemption)
				|| mField.getColumnName().equals(MInvoiceLineExt.COLUMNNAME_IsTariff)
				|| mField.getColumnName().equals(MInvoiceLineExt.COLUMNNAME_CustomsDuty)
				|| mField.getColumnName().equals(MInvoiceLineExt.COLUMNNAME_RegulatoryDuty)
				|| mField.getColumnName().equals(MInvoiceLineExt.COLUMNNAME_SupplementaryDuty)
				|| mField.getColumnName().equals(MInvoiceLineExt.COLUMNNAME_AdvanceIncomeTax)
				|| mField.getColumnName().equals(MInvoiceLineExt.COLUMNNAME_AdvanceTax)
				|| mField.getColumnName().equals(MInvoiceLineExt.COLUMNNAME_Rebate))
		{
			if (mField.getValue() != null && mTab.getValue(MInvoiceLine.COLUMNNAME_M_Product_ID) != null) {
				if (value != null) {
					return calculateVATData(mTab, null);
				}
			}
		}
		if (mField.getColumnName().equals(MInvoiceLineExt.COLUMNNAME_AssessableValue)) {
			if (mField.getValue() != null && mTab.getValue(MInvoiceLine.COLUMNNAME_M_Product_ID) != null) {
				if (value != null) {
					return updateWithAssessableValueCallOut(ctx, WindowNo, mTab, mField, value);
				}
			}
		}
		return null;
	}

	private String updateWithAssessableValueCallOut(Properties ctx, int windowNo, GridTab mTab, GridField mField,
			Object value) {
		BigDecimal assessableValue = (BigDecimal) value;
		BigDecimal qtyEntered = setZero((BigDecimal) mTab.getValue(MInvoiceLine.COLUMNNAME_QtyEntered));
		BigDecimal priceEntered = assessableValue.divide(qtyEntered, 8, RoundingMode.HALF_UP);
		mTab.setValue(MInvoiceLine.COLUMNNAME_PriceEntered, priceEntered);
		mTab.setValue(MInvoiceLine.COLUMNNAME_PriceActual, priceEntered);
		return calculateVATData(mTab, null);
	}

	private String updateWithValueAddedTaxCallOut(Properties ctx, int windowNo, GridTab mTab, GridField mField,
			Object value) {
		BigDecimal valueAddedTax = (BigDecimal) value;
		return calculateVATData(mTab, null);
	}

	private String updateWithQtyEnteredCallOut(Properties ctx, int windowNo, GridTab mTab, GridField mField,
			Object value) {
		BigDecimal qtyEntered = (BigDecimal) value;
		BigDecimal priceEntered = setZero((BigDecimal) mTab.getValue(MInvoiceLine.COLUMNNAME_PriceEntered));
		mTab.setValue(MInvoiceLineExt.COLUMNNAME_AssessableValue, priceEntered.multiply(qtyEntered));
		return calculateVATData(mTab, null);
	}

	private String updateWithPriceEnteredCallOut(Properties ctx, int windowNo, GridTab mTab, GridField mField,
			Object value) {
		BigDecimal priceEntered = (BigDecimal) value;
		BigDecimal qtyEntered = setZero((BigDecimal) mTab.getValue(MInvoiceLine.COLUMNNAME_QtyEntered));
		mTab.setValue(MInvoiceLineExt.COLUMNNAME_AssessableValue, priceEntered.multiply(qtyEntered));
		return calculateVATData(mTab, null);
	}

	private String updateWithProductCallOut(Properties ctx, int windowNo, GridTab mTab, GridField mField,
			Object value) {
		int M_Product_ID = (Integer) value;
		Integer C_Invoice_ID = (Integer) mTab.getValue(MInvoiceLine.COLUMNNAME_C_Invoice_ID);
		MInvoiceExt invoice = new MInvoiceExt(Env.getCtx(), C_Invoice_ID, null);
		java.sql.Timestamp challanDate = invoice.getChallanDate();// (Timestamp)
		// mTab.getValue(MInvoiceExt.COLUMNNAME_ChallanDate);//(Timestamp)
		// mTab.getValue(MInvoice.COLUMNNAME_DateInvoiced);
		String vendorType = (String) invoice.getVendorType();
		String sql = "select l.m_locator_ID from c_invoice i"
				+ " join m_locator l on (i.m_warehouse_id=l.m_warehouse_id)"
				+ " where l.isactive ='Y' and c_invoice_id =?";
		int M_Locator_ID = DB.getSQLValue(null, sql, C_Invoice_ID);
		if (M_Locator_ID > 0) {
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_M_Locator_ID, M_Locator_ID);
		}
		BigDecimal CustomsDuty = Env.ZERO;
		BigDecimal SupplementaryDuty = Env.ZERO;
		BigDecimal ValueAddedTax = Env.ZERO;
		BigDecimal AdvanceIncomeTax = Env.ZERO;
		BigDecimal RegulatoryDuty = Env.ZERO;
		BigDecimal AdvanceTax = Env.ZERO;
		BigDecimal TotalTaxIncidence = Env.ZERO;
		BigDecimal vendorValueAddedTax = Env.ZERO;
		boolean IsExemption = false;
		boolean IsTariff = false;
		BigDecimal Rebate = Env.ZERO;
		java.sql.Timestamp validfrom = null;
		String extSql = "";
		if (challanDate == null) {
			extSql = " and vt.validfrom<='" + invoice.getDateAcct() + "'";
		} else {
			extSql = " and vt.validfrom<='" + challanDate + "'";
		}
		String docbasetype=invoice.getDocBaseType();
		if(docbasetype.compareTo(MDocTypeExt.DOCBASETYPE_APLCInvoice) == 0 ||
				docbasetype.compareTo(MDocTypeExt.DOCBASETYPE_ARInvoice) == 0 ||
				docbasetype.compareTo(MDocTypeExt.DOCBASETYPE_APInvoice) == 0) {
			sql = " select CustomsDuty,SupplementaryDuty, mp.ValueAddedTax,AdvanceIncomeTax, RegulatoryDuty, AdvanceTax , TotalTaxIncidence,IsExemption,"
					+ " IsTariff,Rebate ,coalesce(vt.ValueAddedTax,-1) " + " from M_Product mp"
					+ " left join T_VendorTypeVAT vt on (vt.isactive ='Y' and vt.T_HSCode_ID=mp.customstariffnumber_id and vt.vendortype='"
					+ vendorType + "' " + extSql + ")"
					+ " where mp.isactive ='Y' and mp.M_Product_ID =" + M_Product_ID
					+ " order by vt.validfrom desc";

			PreparedStatement pstmt = null;
			ResultSet rs = null;
			try {
				pstmt = DB.prepareStatement(sql, null);
				rs = pstmt.executeQuery();
				if (rs.next()) {
					CustomsDuty = rs.getBigDecimal(1);
					SupplementaryDuty = rs.getBigDecimal(2);
					ValueAddedTax = rs.getBigDecimal(3);
					AdvanceIncomeTax = rs.getBigDecimal(4);
					RegulatoryDuty = rs.getBigDecimal(5);
					AdvanceTax = rs.getBigDecimal(6);
					TotalTaxIncidence = rs.getBigDecimal(7);
					IsExemption = rs.getBoolean(8);
					IsTariff = rs.getBoolean(9);
					Rebate = rs.getBigDecimal(10);
					vendorValueAddedTax = rs.getBigDecimal(11);
				}
			} // try
			catch (SQLException ex) {
				throw new DBException(ex);
			} finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}
			if (vendorValueAddedTax.signum() == -1) {
				mTab.setValue(MInvoiceLineExt.COLUMNNAME_ValueAddedTax, ValueAddedTax);
			} else {
				mTab.setValue(MInvoiceLineExt.COLUMNNAME_ValueAddedTax, vendorValueAddedTax);
			}
		}
		if (vendorValueAddedTax.signum() == -1) {
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_ValueAddedTax, ValueAddedTax);
		} else {
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_ValueAddedTax, vendorValueAddedTax);
		}
		
		if(docbasetype.compareTo(MDocTypeExt.DOCBASETYPE_ARInvoice) == 0 ) {
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_SupplementaryDuty, SupplementaryDuty);
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_IsExemption, IsExemption);
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_IsTariff, IsTariff);
		}
		else {
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_CustomsDuty, CustomsDuty);
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_SupplementaryDuty, SupplementaryDuty);
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_AdvanceIncomeTax, AdvanceIncomeTax);
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_RegulatoryDuty, RegulatoryDuty);
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_AdvanceTax, AdvanceTax);
			// mTab.setValue("TotalTaxIncidence", TotalTaxIncidence);
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_IsExemption, IsExemption);
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_IsTariff, IsTariff);
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_Rebate, Rebate);
		}
		
		return calculateVATData(mTab, null);
	}

	private BigDecimal  setZero(BigDecimal value) {
		if(value!=null)
			return value;
		return Env.ZERO;
	}
	
	public String calculateVATData(GridTab mTab,String trx) {
		BigDecimal stdvatrate = Env.ZERO;
		boolean outputvatstdrate = false;
		boolean BINSetupData = false;
		boolean ismrpsales = false;
		boolean iswholesaletrade = false;
		boolean IsRetailSales = false;
		BigDecimal RetailVAT = Env.ZERO;
		Integer C_Invoice_ID = (Integer) mTab.getValue(MInvoiceLine.COLUMNNAME_C_Invoice_ID);
		MInvoice invoice = new MInvoice(Env.getCtx(), C_Invoice_ID, trx);
		MInvoiceExt invoiceex = new MInvoiceExt(Env.getCtx(), C_Invoice_ID, trx);
		java.sql.Timestamp challanDate = invoiceex.getChallanDate();
		if (challanDate == null) {
			java.sql.Timestamp dateAcct = invoiceex.getDateAcct();// (Timestamp)
																	// mTab.getValue(MInvoiceExt.COLUMNNAME_DateAcct);
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_ITCDate, dateAcct);
		} else {
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_ITCDate, challanDate);
		}
		int m_Product_ID = (Integer) mTab.getValue(MInvoiceLine.COLUMNNAME_M_Product_ID);
		String sql = "select docbasetype from c_invoice i"
				+ " join c_doctype l on (i.c_doctypetarget_id=l.c_doctype_id)"
				+ " where l.isactive ='Y' and c_invoice_id =?";
		String docbasetype = DB.getSQLValueString(trx, sql, C_Invoice_ID);
		sql = " Select Stdvatrate, Outputvatstdrate ,ismrpsales , iswholesaletrade ,IsRetailSales,"
				+ " RetailVAT from T_BINSetup where isactive ='Y' and AD_Org_ID="
				+ invoice.getAD_Org_ID();

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				stdvatrate = rs.getBigDecimal(1);
				outputvatstdrate = rs.getBoolean(2);
				BINSetupData = true;
				ismrpsales = rs.getBoolean(3);
				iswholesaletrade = rs.getBoolean(4);
				IsRetailSales = rs.getBoolean(5);
				RetailVAT =rs.getBigDecimal(6);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		if (!BINSetupData) {
			return Msg.getMsg(Env.getCtx(), "BIN configuration setup is missing. Please complete the setup first.");
		}
		if (docbasetype.compareTo(MDocTypeExt.DOCBASETYPE_ARExportInvoice) == 0) {// Sales Export
			if(invoiceex.getTypesofExport().compareTo(invoiceex.Direct_Export)==0) {
				mTab.setValue(MInvoiceLineExt.COLUMNNAME_NoteNo, 1); // Direct_Export
			}
			else if(invoiceex.getTypesofExport().compareTo(invoiceex.Deemed_Export)==0) {
				mTab.setValue(MInvoiceLineExt.COLUMNNAME_NoteNo, 2); // Deemed_Export
			}
			
		}
		else if (docbasetype.compareTo(MDocType.DOCBASETYPE_ARInvoice) == 0) {// local Sales
			boolean IsExemption = (boolean) mTab.getValue(MInvoiceLineExt.COLUMNNAME_IsExemption);
			boolean IsTariff = (boolean) mTab.getValue(MInvoiceLineExt.COLUMNNAME_IsTariff);
			BigDecimal qtyEntered = setZero((BigDecimal) mTab.getValue(MInvoiceLine.COLUMNNAME_QtyEntered));
			BigDecimal priceEntered = setZero((BigDecimal) mTab.getValue(MInvoiceLine.COLUMNNAME_PriceEntered));
			BigDecimal valueAddedTax = setZero((BigDecimal) mTab.getValue(MInvoiceLineExt.COLUMNNAME_ValueAddedTax));
			BigDecimal supplementaryDuty = setZero((BigDecimal) mTab.getValue(MInvoiceLineExt.COLUMNNAME_SupplementaryDuty));
			BigDecimal totalvalueAddedTax = Env.ZERO;
			BigDecimal totalSupplementaryDuty = Env.ZERO;
			if (IsTariff) {
				if (IsExemption) {
					return Msg.getMsg(Env.getCtx(),
							"For Goods/Service, VAT law does not allow both a Tariff and an Exemption to be applied simultaneously.");
				}
			}
			if (IsTariff) {
				//totalSupplementaryDuty = (qtyEntered.multiply(priceEntered)).multiply(supplementaryDuty).divide(Env.ONEHUNDRED,
				//		2, RoundingMode.HALF_UP);
				totalvalueAddedTax = (qtyEntered.multiply(valueAddedTax));
				mTab.setValue(MInvoiceLineExt.COLUMNNAME_SupplementaryDuty, Env.ZERO);
			} 
			else {
				if (IsRetailSales) {
					mTab.setValue(MInvoiceLineExt.COLUMNNAME_ValueAddedTax, RetailVAT);
					if(priceEntered.compareTo(Env.ZERO)==1 && qtyEntered.compareTo(Env.ZERO)==1) {
						if(supplementaryDuty!=null && supplementaryDuty.compareTo(Env.ZERO)==1) {
							totalSupplementaryDuty = (qtyEntered.multiply(priceEntered)).multiply(supplementaryDuty).divide(Env.ONEHUNDRED,
								2, RoundingMode.HALF_UP);
						}else {
							totalSupplementaryDuty=Env.ZERO;
						}
						totalvalueAddedTax = ((qtyEntered.multiply(priceEntered)).add(totalSupplementaryDuty)).multiply(RetailVAT).divide(Env.ONEHUNDRED,
								2, RoundingMode.HALF_UP);
					}
					else {
						totalSupplementaryDuty=Env.ZERO;
						totalvalueAddedTax=Env.ZERO;
					}
					
				}
				else {
					if(priceEntered.compareTo(Env.ZERO)==1 && qtyEntered.compareTo(Env.ZERO)==1) {
						totalSupplementaryDuty = (qtyEntered.multiply(priceEntered)).multiply(supplementaryDuty).divide(Env.ONEHUNDRED,
								2, RoundingMode.HALF_UP);
						totalvalueAddedTax = ((qtyEntered.multiply(priceEntered)).add(totalSupplementaryDuty)).multiply(valueAddedTax).divide(Env.ONEHUNDRED,
								2, RoundingMode.HALF_UP);
					}else {
						totalSupplementaryDuty=Env.ZERO;
						totalvalueAddedTax=Env.ZERO;
					}
				}
				
			}
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_VATAmt, totalvalueAddedTax);
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_SupplementaryDutyAmt, totalSupplementaryDuty);
			
			if (ismrpsales) {
				mTab.setValue(MInvoiceLineExt.COLUMNNAME_NoteNo, 5);
			}
			else if (iswholesaletrade || IsRetailSales) {
					mTab.setValue(MInvoiceLineExt.COLUMNNAME_NoteNo, 8); 
			}
			else if (IsExemption) {
				mTab.setValue(MInvoiceLineExt.COLUMNNAME_NoteNo, 3); // Local sales 3 Exempted Goods/ Service
			}else if (stdvatrate.compareTo(valueAddedTax) == 0) {
				mTab.setValue(MInvoiceLineExt.COLUMNNAME_NoteNo, 4); 
			}
			else if (IsTariff) {
				mTab.setValue(MInvoiceLineExt.COLUMNNAME_NoteNo, 6); // Local sales 6 Goods/Service Based on Specific VAT
			}
			else if (valueAddedTax.compareTo(Env.ZERO) == 1 && (valueAddedTax.compareTo(Env.ONEHUNDRED) == -1)) {
				mTab.setValue(MInvoiceLineExt.COLUMNNAME_NoteNo, 7); 
			}
			else
				return Msg.getMsg(Env.getCtx(), "Goods/Service Note calcution Error");
			
			mTab.setValue(MInvoiceLine.COLUMNNAME_TaxAmt, totalvalueAddedTax.add(totalSupplementaryDuty));
			mTab.setValue(MInvoiceLine.COLUMNNAME_LineNetAmt, qtyEntered.multiply(priceEntered));
			mTab.setValue(MInvoiceLine.COLUMNNAME_LineTotalAmt,
					qtyEntered.multiply(priceEntered).add(totalvalueAddedTax).add(totalSupplementaryDuty));
			
			
		}
		else if (docbasetype.compareTo(MDocType.DOCBASETYPE_APInvoice) == 0) {// local purchase
			boolean IsExemption = (boolean) mTab.getValue(MInvoiceLineExt.COLUMNNAME_IsExemption);
			System.out.println(IsExemption);
			if (IsExemption) {
				mTab.setValue(MInvoiceLineExt.COLUMNNAME_ValueAddedTax, Env.ZERO);
			}
			BigDecimal supplementaryDuty = setZero((BigDecimal) mTab.getValue(MInvoiceLineExt.COLUMNNAME_SupplementaryDuty));
			BigDecimal qtyEntered = setZero((BigDecimal) mTab.getValue(MInvoiceLine.COLUMNNAME_QtyEntered));
			BigDecimal priceEntered = setZero((BigDecimal) mTab.getValue(MInvoiceLine.COLUMNNAME_PriceEntered));
			BigDecimal valueAddedTax = setZero((BigDecimal) mTab.getValue(MInvoiceLineExt.COLUMNNAME_ValueAddedTax));
			boolean IsTariff = (boolean) mTab.getValue(MInvoiceLineExt.COLUMNNAME_IsTariff);
			BigDecimal rebate = (BigDecimal) mTab.getValue(MInvoiceLineExt.COLUMNNAME_Rebate);
			MInvoiceExt invoiceExt = new MInvoiceExt(Env.getCtx(), C_Invoice_ID, trx);
			String bP_GroupName = invoice.getC_BPartner().getC_BP_Group().getName();
			String bP_type = (String) mTab.getValue(MInvoiceExt.COLUMNNAME_VendorType);
			if (valueAddedTax.compareTo(Env.ZERO) == 1) { // Std Rate
				if (IsExemption) {
					return Msg.getMsg(Env.getCtx(),
							"For Goods/Service, VAT law does not allow both a standard rate and an exemption to be applied simultaneously.");
				}
			}
			if (IsTariff) {
				if (IsExemption) {
					return Msg.getMsg(Env.getCtx(),
							"For Goods/Service, VAT law does not allow both a Tariff and an Exemption to be applied simultaneously.");
				}
			}

			// NoteNo setup
			if (bP_GroupName.compareTo("Turnover") == 0) {
				mTab.setValue(MInvoiceLineExt.COLUMNNAME_NoteNo, 19); // From Turnover Tax Units 19
			} else if (bP_GroupName.compareTo("Unregistered") == 0) {
				mTab.setValue(MInvoiceLineExt.COLUMNNAME_NoteNo, 20); // From Unregistered Entities 20
			} else if (bP_GroupName.compareTo("Registered") == 0) {
				
				if (IsExemption) {
					mTab.setValue(MInvoiceLineExt.COLUMNNAME_NoteNo, 12); // Local Purchase 12 Exempted Goods/ Service
				}else if (valueAddedTax.compareTo(Env.ZERO) == 0) {
					mTab.setValue(MInvoiceLineExt.COLUMNNAME_NoteNo, 10); // Local Purchase 10 Zero Rated Goods/Service
				}else if (!outputvatstdrate) {
					mTab.setValue(MInvoiceLineExt.COLUMNNAME_NoteNo, 21); // Local Purchase 21 Goods/Service Not Admissible for Credit (Taxpayers
																		// who sell only Exempted / Specific VAT and Goods/Service Other
																		// than Standard Rate/Credit not taken within stipulated time)
				}
				else if (valueAddedTax.compareTo(Env.ZERO) == 1 && rebate.compareTo(Env.ZERO)==0) { // vat exits but not rebat
					mTab.setValue(MInvoiceLineExt.COLUMNNAME_NoteNo, 21); // Local Purchase 14 Standard Rated Goods/Service
				}
				else if (IsTariff) {
					mTab.setValue(MInvoiceLineExt.COLUMNNAME_NoteNo, 18); // Local Purchase 18 Goods/Service Based on Specific VAT
				}  else if (stdvatrate.compareTo(valueAddedTax) == 0) { // Std Rate
					mTab.setValue(MInvoiceLineExt.COLUMNNAME_NoteNo, 14); // Local Purchase 14 Standard Rated Goods/Service
				}  else if (valueAddedTax.compareTo(Env.ZERO) == 1 && (valueAddedTax.compareTo(Env.ONEHUNDRED) == -1)) {
					mTab.setValue(MInvoiceLineExt.COLUMNNAME_NoteNo, 16); // Local Purchase 16 Goods/Service Other than Standard Rate
				} else
					return Msg.getMsg(Env.getCtx(), "Goods/Service Note calcution Error");
			} else {
				return Msg.getMsg(Env.getCtx(),
						"Business Partner Group setup is missing. Please complete the setup first.");
			}
			BigDecimal totalvalueAddedTax = Env.ZERO;
			BigDecimal totalSupplementaryDuty =Env.ZERO;
			if (IsTariff) {
				//totalvalueAddedTax = (qtyEntered.multiply(valueAddedTax));
				totalSupplementaryDuty = (qtyEntered.multiply(priceEntered)).multiply(supplementaryDuty).divide(Env.ONEHUNDRED,
						2, RoundingMode.HALF_UP);
				totalvalueAddedTax = ((qtyEntered.multiply(valueAddedTax)).add(totalSupplementaryDuty));
			} else {
				//totalvalueAddedTax = (qtyEntered.multiply(priceEntered)).multiply(valueAddedTax).divide(Env.ONEHUNDRED,
				//		2, RoundingMode.HALF_UP);
				totalSupplementaryDuty = (qtyEntered.multiply(priceEntered)).multiply(supplementaryDuty).divide(Env.ONEHUNDRED,
						2, RoundingMode.HALF_UP);
				totalvalueAddedTax = ((qtyEntered.multiply(priceEntered)).add(totalSupplementaryDuty)).multiply(valueAddedTax).divide(Env.ONEHUNDRED,
						2, RoundingMode.HALF_UP);
			}
			
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_SupplementaryDutyAmt, totalSupplementaryDuty);
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_VATAmt, totalvalueAddedTax);
			mTab.setValue(MInvoiceLine.COLUMNNAME_TaxAmt, totalvalueAddedTax.add(totalSupplementaryDuty));
			mTab.setValue(MInvoiceLine.COLUMNNAME_LineNetAmt, qtyEntered.multiply(priceEntered));
			mTab.setValue(MInvoiceLine.COLUMNNAME_LineTotalAmt,
					qtyEntered.multiply(priceEntered).add(totalvalueAddedTax).add(totalSupplementaryDuty));
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_RebateAmt,
					totalvalueAddedTax.multiply(rebate).divide(Env.ONEHUNDRED, 2, RoundingMode.HALF_UP));
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_VDSAmt, Env.ZERO);
			if (!outputvatstdrate) {
				return "";
			}
			sql = "select isvds from M_Product where isactive ='Y' AND m_product_id =?";
			String isvds = DB.getSQLValueString(null, sql, m_Product_ID);

			String challanNo = invoiceExt.getChallanNo();
			String vendorType = invoiceExt.getVendorType();
			MProduct product = new MProduct(Env.getCtx(), m_Product_ID, trx);
			if (challanNo == null) {// if no challan provide by supplier
				if (product.isService()) {
					mTab.setValue(MInvoiceLineExt.COLUMNNAME_VDSAmt, totalvalueAddedTax);
				} else {
					if (IsExemption) {
						mTab.setValue(MInvoiceLineExt.COLUMNNAME_VDSAmt, Env.ZERO);
					} else {
						mTab.setValue(MInvoiceLineExt.COLUMNNAME_VDSAmt, totalvalueAddedTax);
					}
				}
			} else {
				// if challan provide by supplier
				if (product.isService()) {
					if (isvds.compareTo("Y") == 0) {
						mTab.setValue(MInvoiceLineExt.COLUMNNAME_VDSAmt, totalvalueAddedTax);
					}
				} else {
					if (vendorType.compareTo(MInvoiceExt.VendorType_Manufacturer) == 0) {
						mTab.setValue(MInvoiceLineExt.COLUMNNAME_VDSAmt, Env.ZERO);
					} else if (stdvatrate.compareTo(valueAddedTax) == 0 && !IsTariff) {
						mTab.setValue(MInvoiceLineExt.COLUMNNAME_VDSAmt, Env.ZERO);
					} else {
						mTab.setValue(MInvoiceLineExt.COLUMNNAME_VDSAmt, totalvalueAddedTax);
					}
				}
			}
		} else if (docbasetype.compareTo(MDocTypeExt.DOCBASETYPE_APLCInvoice) == 0) {// Foreign purchase
			boolean IsExemption = (boolean) mTab.getValue(MInvoiceLineExt.COLUMNNAME_IsExemption);
			if (IsExemption) {
				mTab.setValue(MInvoiceLineExt.COLUMNNAME_ValueAddedTax, Env.ZERO);
				// mTab.setValue(MInvoiceLineExt.COLUMNNAME_CustomsDuty, Env.ZERO);
				// mTab.setValue(MInvoiceLineExt.COLUMNNAME_SupplementaryDuty, Env.ZERO);
				// mTab.setValue(MInvoiceLineExt.COLUMNNAME_AdvanceIncomeTax, Env.ZERO);
				// mTab.setValue(MInvoiceLineExt.COLUMNNAME_RegulatoryDuty, Env.ZERO);
				// mTab.setValue(MInvoiceLineExt.COLUMNNAME_AdvanceTax, Env.ZERO);
			}
			BigDecimal qtyEntered = setZero((BigDecimal) mTab.getValue(MInvoiceLine.COLUMNNAME_QtyEntered));
			BigDecimal priceEntered = setZero((BigDecimal) mTab.getValue(MInvoiceLine.COLUMNNAME_PriceEntered));
			BigDecimal assessableValue = setZero((BigDecimal) mTab.getValue(MInvoiceLineExt.COLUMNNAME_AssessableValue));
			BigDecimal valueAddedTax = setZero((BigDecimal) mTab.getValue(MInvoiceLineExt.COLUMNNAME_ValueAddedTax));
			boolean IsTariff = (boolean) mTab.getValue(MInvoiceLineExt.COLUMNNAME_IsTariff);
			BigDecimal rebate = setZero((BigDecimal) mTab.getValue(MInvoiceLineExt.COLUMNNAME_Rebate));
			BigDecimal customsDuty = setZero((BigDecimal) mTab.getValue(MInvoiceLineExt.COLUMNNAME_CustomsDuty));
			BigDecimal supplementaryDuty = setZero((BigDecimal) mTab.getValue(MInvoiceLineExt.COLUMNNAME_SupplementaryDuty));
			BigDecimal advanceIncomeTax = setZero((BigDecimal) mTab.getValue(MInvoiceLineExt.COLUMNNAME_AdvanceIncomeTax));
			BigDecimal regulatoryDuty = setZero((BigDecimal) mTab.getValue(MInvoiceLineExt.COLUMNNAME_RegulatoryDuty));
			BigDecimal advanceTax = setZero((BigDecimal) mTab.getValue(MInvoiceLineExt.COLUMNNAME_AdvanceTax));
			MInvoiceExt invoiceExt = new MInvoiceExt(Env.getCtx(), C_Invoice_ID, trx);
			String bP_GroupName = invoice.getC_BPartner().getC_BP_Group().getName();
			String bP_type = (String) mTab.getValue(MInvoiceExt.COLUMNNAME_VendorType);
			setZero(qtyEntered);
			setZero(priceEntered);
			setZero(assessableValue);
			setZero(valueAddedTax);
			setZero(rebate);
			setZero(advanceIncomeTax);
			setZero(regulatoryDuty);
			setZero(supplementaryDuty);
			setZero(advanceTax);
			if (valueAddedTax.compareTo(Env.ZERO) == 1) { // Std Rate
				if (IsExemption) {
					return Msg.getMsg(Env.getCtx(),
							"For Goods/Service, VAT law does not allow both a standard rate and an exemption to be applied simultaneously.");
				}
			}
			// NoteNo setup
			 if (IsExemption) {
				mTab.setValue(MInvoiceLineExt.COLUMNNAME_NoteNo, 13); // Import 13 Exempted Goods/ Service
			} else if (valueAddedTax.compareTo(Env.ZERO) == 0) {
				mTab.setValue(MInvoiceLineExt.COLUMNNAME_NoteNo, 11); // Import 11 Zero Rated Goods/Service
			} else if (!outputvatstdrate) {
				mTab.setValue(MInvoiceLineExt.COLUMNNAME_NoteNo, 22); // Import 22 Goods/Service Not Admissible for Credit (Taxpayers who sell
				// only Exempted / Specific VAT and Goods/Service Other than Standard
				// Rate/Credit not taken within stipulated time)
			}
			else if (valueAddedTax.compareTo(Env.ZERO) == 1 && rebate.compareTo(Env.ZERO)==0) { // vat exits but not rebat
				mTab.setValue(MInvoiceLineExt.COLUMNNAME_NoteNo, 22); // Local Purchase 14 Standard Rated Goods/Service
			}
			else if (stdvatrate.compareTo(valueAddedTax) == 0) { // Std Rate
				mTab.setValue(MInvoiceLineExt.COLUMNNAME_NoteNo, 15); // Import 15 Standard Rated Goods/Service
			}  else if (valueAddedTax.compareTo(Env.ZERO) == 1 && (valueAddedTax.compareTo(Env.ONEHUNDRED) == -1)) {
				mTab.setValue(MInvoiceLineExt.COLUMNNAME_NoteNo, 17); // Import 17 Goods/Service Other than Standard Rate
			} else
				return Msg.getMsg(Env.getCtx(), "Calculation error in the import goods/service note.");
			
			BigDecimal customsDutyAmt = assessableValue.multiply(customsDuty).divide(Env.ONEHUNDRED, 2,
					RoundingMode.HALF_UP);
			BigDecimal regulatoryDutyAmt = assessableValue.multiply(regulatoryDuty).divide(Env.ONEHUNDRED, 2,
					RoundingMode.HALF_UP);
			BigDecimal supplementaryDutyAmt = (assessableValue.add(customsDutyAmt).add(regulatoryDutyAmt))
					.multiply(supplementaryDuty).divide(Env.ONEHUNDRED, 2, RoundingMode.HALF_UP);
			BigDecimal totalvalueAddedTax = (assessableValue.add(customsDutyAmt).add(regulatoryDutyAmt)
					.add(supplementaryDutyAmt)).multiply(valueAddedTax).divide(Env.ONEHUNDRED, 2, RoundingMode.HALF_UP);
			BigDecimal advanceTaxAmt = (assessableValue.add(customsDutyAmt).add(regulatoryDutyAmt)
					.add(supplementaryDutyAmt)).multiply(advanceTax).divide(Env.ONEHUNDRED, 2, RoundingMode.HALF_UP);
			BigDecimal advanceIncomeTaxAmt = assessableValue.multiply(advanceIncomeTax).divide(Env.ONEHUNDRED, 2,
					RoundingMode.HALF_UP);

			mTab.setValue(MInvoiceLineExt.COLUMNNAME_CustomsDutyAmt, customsDutyAmt);
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_RegulatoryDutyAmt, regulatoryDutyAmt);
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_SupplementaryDutyAmt, supplementaryDutyAmt);
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_VATAmt, totalvalueAddedTax);
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_AdvanceTaxAmt, advanceTaxAmt);
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_AdvanceIncomeTaxAmt, advanceIncomeTaxAmt);
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_TaxAmt, customsDutyAmt.add(regulatoryDutyAmt)
					.add(supplementaryDutyAmt).add(totalvalueAddedTax).add(advanceTaxAmt).add(advanceIncomeTaxAmt));
			mTab.setValue(MInvoiceLine.COLUMNNAME_LineNetAmt, qtyEntered.multiply(priceEntered));
			mTab.setValue(MInvoiceLine.COLUMNNAME_LineTotalAmt,
					qtyEntered.multiply(priceEntered)
							.add(customsDutyAmt.add(regulatoryDutyAmt).add(supplementaryDutyAmt).add(totalvalueAddedTax)
									.add(advanceTaxAmt).add(advanceIncomeTaxAmt)));
			if (!outputvatstdrate) {
				mTab.setValue(MInvoiceLineExt.COLUMNNAME_RebateAmt, (advanceTaxAmt)
						.multiply(rebate).divide(Env.ONEHUNDRED, 2, RoundingMode.HALF_UP));
			}else if (outputvatstdrate) { // add(supplementaryDutyAmt)
				mTab.setValue(MInvoiceLineExt.COLUMNNAME_RebateAmt, (totalvalueAddedTax.add(advanceTaxAmt))
						.multiply(rebate).divide(Env.ONEHUNDRED, 2, RoundingMode.HALF_UP));
			} else {
				mTab.setValue(MInvoiceLineExt.COLUMNNAME_RebateAmt, Env.ZERO);
			}
		}
		//2024-12-23 added by shanzida
		else if (docbasetype.compareTo(MDocTypeExt.DOCBASETYPE_APCreditMemo) == 0) {
			boolean IsExemption = (boolean) mTab.getValue(MInvoiceLineExt.COLUMNNAME_IsExemption);
			if (IsExemption) {
				mTab.setValue(MInvoiceLineExt.COLUMNNAME_ValueAddedTax, Env.ZERO);
			}
			BigDecimal qtyEntered = setZero((BigDecimal) mTab.getValue(MInvoiceLine.COLUMNNAME_QtyEntered));
			BigDecimal priceEntered = setZero((BigDecimal) mTab.getValue(MInvoiceLine.COLUMNNAME_PriceEntered));
			BigDecimal assessableValue = setZero((BigDecimal) mTab.getValue(MInvoiceLineExt.COLUMNNAME_AssessableValue));
			BigDecimal valueAddedTax = setZero((BigDecimal) mTab.getValue(MInvoiceLineExt.COLUMNNAME_ValueAddedTax));
			boolean IsTariff = (boolean) mTab.getValue(MInvoiceLineExt.COLUMNNAME_IsTariff);
			
			BigDecimal rebate = setZero((BigDecimal) mTab.getValue(MInvoiceLineExt.COLUMNNAME_Rebate));
			
			BigDecimal customsDuty = setZero((BigDecimal) mTab.getValue(MInvoiceLineExt.COLUMNNAME_CustomsDuty));
			BigDecimal supplementaryDuty = setZero((BigDecimal) mTab.getValue(MInvoiceLineExt.COLUMNNAME_SupplementaryDuty));
			BigDecimal advanceIncomeTax = setZero((BigDecimal) mTab.getValue(MInvoiceLineExt.COLUMNNAME_AdvanceIncomeTax));
			BigDecimal regulatoryDuty = setZero((BigDecimal) mTab.getValue(MInvoiceLineExt.COLUMNNAME_RegulatoryDuty));
			BigDecimal advanceTax = setZero((BigDecimal) mTab.getValue(MInvoiceLineExt.COLUMNNAME_AdvanceTax));
			MInvoiceExt dedit_credit_Invoice = new MInvoiceExt(Env.getCtx(), C_Invoice_ID, trx);
			Integer OriginalC_InvoiceLine_ID = (Integer) mTab.getValue(MInvoiceLineExt.COLUMNNAME_NoteRef_InvoiceLine_ID);
			MInvoiceLineExt OriginalinvLineExt = new MInvoiceLineExt(Env.getCtx(), OriginalC_InvoiceLine_ID, trx);
			MInvoiceExt OriginalinvExt = new MInvoiceExt(Env.getCtx(), dedit_credit_Invoice.getNote_Ref_Invoice_ID(), trx);
			if(!dedit_credit_Invoice.isSOTrx() && dedit_credit_Invoice.IsDebitNote()) {
				if(priceEntered.compareTo(OriginalinvLineExt.getPriceEntered()) > 0 && qtyEntered.compareTo(OriginalinvLineExt.getQtyEntered()) >0 ) 
				{
					throw new AdempiereException("The new adjustment quantity/price should be Less than Original.", null);
			    }
			}
			String bP_GroupName = invoice.getC_BPartner().getC_BP_Group().getName();
			String bP_type = (String) mTab.getValue(MInvoiceExt.COLUMNNAME_VendorType);
			if (valueAddedTax.compareTo(Env.ZERO) == 1) { // Std Rate
				if (IsExemption) {
					return Msg.getMsg(Env.getCtx(),
							"For Goods/Service, VAT law does not allow both a standard rate and an exemption to be applied simultaneously.");
				}
			}
			if (IsTariff) {
				if (IsExemption) {
					return Msg.getMsg(Env.getCtx(),
							"For Goods/Service, VAT law does not allow both a Tariff and an Exemption to be applied simultaneously.");
				}
			}
			BigDecimal totalvalueAddedTax = Env.ZERO;
			BigDecimal totalSupplementaryDuty = Env.ZERO;
			
			
			String DocBaseType  =dedit_credit_Invoice.getDocBaseType();
			if(!dedit_credit_Invoice.isSOTrx() && dedit_credit_Invoice.IsDebitNote()) {
				mTab.setValue(MInvoiceLineExt.COLUMNNAME_NoteNo, 26);
			}
			else if(!dedit_credit_Invoice.isSOTrx() && !dedit_credit_Invoice.IsDebitNote()) {
				mTab.setValue(MInvoiceLineExt.COLUMNNAME_NoteNo, 31);
			}
			 // purchase
			//mTab.setValue(MInvoiceLineExt.COLUMNNAME_NoteNo, 26);
			totalvalueAddedTax = Env.ZERO;
			if (IsTariff) {
				totalSupplementaryDuty = (qtyEntered.multiply(priceEntered)).multiply(supplementaryDuty).divide(Env.ONEHUNDRED,
						2, RoundingMode.HALF_UP);
				totalvalueAddedTax = ((qtyEntered.multiply(valueAddedTax)).add(totalSupplementaryDuty));
			} else {
				totalSupplementaryDuty = (qtyEntered.multiply(priceEntered)).multiply(supplementaryDuty).divide(Env.ONEHUNDRED,
						2, RoundingMode.HALF_UP);
				totalvalueAddedTax = ((qtyEntered.multiply(priceEntered)).add(totalSupplementaryDuty)).multiply(valueAddedTax).divide(Env.ONEHUNDRED,
						2, RoundingMode.HALF_UP);
			}				
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_SupplementaryDutyAmt, totalSupplementaryDuty);
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_VATAmt, totalvalueAddedTax);
			mTab.setValue(MInvoiceLine.COLUMNNAME_TaxAmt, totalvalueAddedTax.add(totalSupplementaryDuty));
			mTab.setValue(MInvoiceLine.COLUMNNAME_LineNetAmt, qtyEntered.multiply(priceEntered));
			mTab.setValue(MInvoiceLine.COLUMNNAME_LineTotalAmt,
					qtyEntered.multiply(priceEntered).add(totalvalueAddedTax).add(totalSupplementaryDuty));
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_RebateAmt,
					totalvalueAddedTax.multiply(rebate).divide(Env.ONEHUNDRED, 2, RoundingMode.HALF_UP));
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_VDSAmt, Env.ZERO);
			
			
			if (!outputvatstdrate) {
				return "";
			}
			sql = "select isvds from M_Product where isactive ='Y' AND m_product_id =?";
			String isvds = DB.getSQLValueString(null, sql, m_Product_ID);

			String challanNo = setData((String) mTab.getValue(MInvoiceExt.COLUMNNAME_ChallanNo));
			String vendorType = setData(dedit_credit_Invoice.getVendorType());
			MProduct product = new MProduct(Env.getCtx(), m_Product_ID, trx);
			if (challanNo == null) {// if no challan provide by supplier
				if (product.isService()) {
					mTab.setValue(MInvoiceLineExt.COLUMNNAME_VDSAmt, totalvalueAddedTax);
				} else {
					if (IsExemption) {
						mTab.setValue(MInvoiceLineExt.COLUMNNAME_VDSAmt, Env.ZERO);
					} else {
						mTab.setValue(MInvoiceLineExt.COLUMNNAME_VDSAmt, totalvalueAddedTax);
					}
				}
			} else {
				// if challan provide by supplier
				if (product.isService()) {
					if (isvds.compareTo("Y") == 0) {
						mTab.setValue(MInvoiceLineExt.COLUMNNAME_VDSAmt, totalvalueAddedTax);
					}
				} else {
					if (vendorType.compareTo(MInvoiceExt.VendorType_Manufacturer) == 0) {
						mTab.setValue(MInvoiceLineExt.COLUMNNAME_VDSAmt, Env.ZERO);
					} else if (stdvatrate.compareTo(valueAddedTax) == 0 && !IsTariff) {
						mTab.setValue(MInvoiceLineExt.COLUMNNAME_VDSAmt, Env.ZERO);
					} else {
						mTab.setValue(MInvoiceLineExt.COLUMNNAME_VDSAmt, totalvalueAddedTax);
					}
				}
			}
		}
		else if (docbasetype.compareTo(MDocType.DOCBASETYPE_ARCreditMemo) == 0) {// local Sales
			boolean IsExemption = (boolean) mTab.getValue(MInvoiceLineExt.COLUMNNAME_IsExemption);
			boolean IsTariff = (boolean) mTab.getValue(MInvoiceLineExt.COLUMNNAME_IsTariff);
			BigDecimal qtyEntered = setZero((BigDecimal) mTab.getValue(MInvoiceLine.COLUMNNAME_QtyEntered));
			BigDecimal priceEntered = setZero((BigDecimal) mTab.getValue(MInvoiceLine.COLUMNNAME_PriceEntered));
			BigDecimal valueAddedTax = setZero((BigDecimal) mTab.getValue(MInvoiceLineExt.COLUMNNAME_ValueAddedTax));
			BigDecimal supplementaryDuty = setZero((BigDecimal) mTab.getValue(MInvoiceLineExt.COLUMNNAME_SupplementaryDuty));
			BigDecimal totalvalueAddedTax = Env.ZERO;
			BigDecimal totalSupplementaryDuty = Env.ZERO;
			MInvoiceExt dedit_credit_Invoice = new MInvoiceExt(Env.getCtx(), C_Invoice_ID, trx);
			if (IsTariff) {
				if (IsExemption) {
					return Msg.getMsg(Env.getCtx(),
							"For Goods/Service, VAT law does not allow both a Tariff and an Exemption to be applied simultaneously.");
				}
			}
			if (IsTariff) {
				//totalSupplementaryDuty = (qtyEntered.multiply(priceEntered)).multiply(supplementaryDuty).divide(Env.ONEHUNDRED,
				//		2, RoundingMode.HALF_UP);
				totalvalueAddedTax = (qtyEntered.multiply(valueAddedTax));
				mTab.setValue(MInvoiceLineExt.COLUMNNAME_SupplementaryDuty, Env.ZERO);
			} 
			else {
				if (IsRetailSales) {
					mTab.setValue(MInvoiceLineExt.COLUMNNAME_ValueAddedTax, RetailVAT);
					if(priceEntered.compareTo(Env.ZERO)==1 && qtyEntered.compareTo(Env.ZERO)==1) {
						if(supplementaryDuty!=null && supplementaryDuty.compareTo(Env.ZERO)==1) {
							totalSupplementaryDuty = (qtyEntered.multiply(priceEntered)).multiply(supplementaryDuty).divide(Env.ONEHUNDRED,
								2, RoundingMode.HALF_UP);
						}else {
							totalSupplementaryDuty=Env.ZERO;
						}
						totalvalueAddedTax = ((qtyEntered.multiply(priceEntered)).add(totalSupplementaryDuty)).multiply(RetailVAT).divide(Env.ONEHUNDRED,
								2, RoundingMode.HALF_UP);
					}
					else {
						totalSupplementaryDuty=Env.ZERO;
						totalvalueAddedTax=Env.ZERO;
					}
					
				}
				else {
					if(priceEntered.compareTo(Env.ZERO)==1 && qtyEntered.compareTo(Env.ZERO)==1) {
						totalSupplementaryDuty = (qtyEntered.multiply(priceEntered)).multiply(supplementaryDuty).divide(Env.ONEHUNDRED,
								2, RoundingMode.HALF_UP);
						totalvalueAddedTax = ((qtyEntered.multiply(priceEntered)).add(totalSupplementaryDuty)).multiply(valueAddedTax).divide(Env.ONEHUNDRED,
								2, RoundingMode.HALF_UP);
					}else {
						totalSupplementaryDuty=Env.ZERO;
						totalvalueAddedTax=Env.ZERO;
					}
				}
				
			}
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_VATAmt, totalvalueAddedTax);
			mTab.setValue(MInvoiceLineExt.COLUMNNAME_SupplementaryDutyAmt, totalSupplementaryDuty);
			
			if(dedit_credit_Invoice.isSOTrx() && dedit_credit_Invoice.IsDebitNote()) {
				mTab.setValue(MInvoiceLineExt.COLUMNNAME_NoteNo, 26);
			}
			else if(dedit_credit_Invoice.isSOTrx() && !dedit_credit_Invoice.IsDebitNote()) {
				mTab.setValue(MInvoiceLineExt.COLUMNNAME_NoteNo, 31);
			}
			else
				return Msg.getMsg(Env.getCtx(), "Goods/Service Note calcution Error");
			
			mTab.setValue(MInvoiceLine.COLUMNNAME_TaxAmt, totalvalueAddedTax);
			mTab.setValue(MInvoiceLine.COLUMNNAME_LineNetAmt, qtyEntered.multiply(priceEntered));
			mTab.setValue(MInvoiceLine.COLUMNNAME_LineTotalAmt,
					qtyEntered.multiply(priceEntered).add(totalvalueAddedTax));
			
			
		}
		//2024-12-23
		return "";
	}
	
	private String  setData(String value) {
		if(value==null)
			return "";
		return value;
	}

	private void clearVATdata(GridTab mTab) {
		mTab.setValue(MInvoiceLineExt.COLUMNNAME_CustomsDuty, Env.ZERO);
		mTab.setValue(MInvoiceLineExt.COLUMNNAME_SupplementaryDuty, Env.ZERO);
		mTab.setValue(MInvoiceLineExt.COLUMNNAME_ValueAddedTax, Env.ZERO);
		mTab.setValue(MInvoiceLineExt.COLUMNNAME_AdvanceIncomeTax, Env.ZERO);
		mTab.setValue(MInvoiceLineExt.COLUMNNAME_RegulatoryDuty, Env.ZERO);
		mTab.setValue(MInvoiceLineExt.COLUMNNAME_AdvanceTax, Env.ZERO);
		// mTab.setValue("TotalTaxIncidence", Env.ZERO);
	}
}