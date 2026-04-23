package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Properties;

import org.adempiere.base.event.IEventTopics;
import org.adempiere.exceptions.AdempiereException;
import org.adempiere.exceptions.DBException;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MTax;
import org.compiere.model.PO;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.sysnova.callout.CallOutInvoiceLineExt;

public class MInvoiceLineExt extends MInvoiceLine{

	private static final long serialVersionUID = 1L;

	public MInvoiceLineExt(Properties ctx, int C_InvoiceLine_ID, String trxName) {
		super(ctx, C_InvoiceLine_ID, trxName);
		// TODO Auto-generated constructor stub
	}
	
	public MInvoiceLineExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}
    
    /** Column name M_Locator_ID */
    public static final String COLUMNNAME_M_Locator_ID = "M_Locator_ID";

	/** Set Locator.
		@param M_Locator_ID Warehouse Locator
	*/
	public void setM_Locator_ID (int M_Locator_ID)
	{
		if (M_Locator_ID < 1)
			set_Value (COLUMNNAME_M_Locator_ID, null);
		else
			set_Value (COLUMNNAME_M_Locator_ID, Integer.valueOf(M_Locator_ID));
	}

	/** Get Locator.
		@return Warehouse Locator
	  */
	public int getM_Locator_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Locator_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	public static final String COLUMNNAME_ValueAddedTax = "ValueAddedTax";
	
	public void setValueAddedTax (BigDecimal ValueAddedTax)
	{
		set_Value (COLUMNNAME_ValueAddedTax, ValueAddedTax);
	}
	
	public BigDecimal getValueAddedTax()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ValueAddedTax);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	public static final String COLUMNNAME_IsExemption = "IsExemption";
	public void setIsExemption (boolean IsExemption)
	{
		set_Value (COLUMNNAME_IsExemption, Boolean.valueOf(IsExemption));
	}

	/** Get IsExemption.
	@return The document has been IsExemption
   */
	public boolean isIsExemption()
	{
		Object oo = get_Value(COLUMNNAME_IsExemption);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}
	
	public static final String COLUMNNAME_IsTariff = "IsTariff";
	public void setIsTariff (boolean IsTariff)
	{
		set_Value (COLUMNNAME_IsTariff, Boolean.valueOf(IsTariff));
	}

	/** Get IsTariff.
	@return The document has been IsTariff
   */
	public boolean isIsTariff()
	{
		Object oo = get_Value(COLUMNNAME_IsTariff);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}
	
	public static final String COLUMNNAME_ITCDate = "ITCDate";
	
	public void setITCDate (Timestamp ITCDate)
	{
		set_Value (COLUMNNAME_ITCDate, ITCDate);
	}

	public Timestamp getITCDate()
	{
		return (Timestamp)get_Value(COLUMNNAME_ITCDate);
	}
	
	public static final String COLUMNNAME_NoteNo = "NoteNo";
	public void setNoteNo (int NoteNo)
	{
		if (NoteNo < 1)
			set_Value (COLUMNNAME_NoteNo, null);
		else
			set_Value (COLUMNNAME_NoteNo, Integer.valueOf(NoteNo));
	}

	public int getNoteNo()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_NoteNo);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	public static final String COLUMNNAME_RebateAmt = "RebateAmt";
	
	public void setRebateAmt (BigDecimal RebateAmt)
	{
		set_Value (COLUMNNAME_RebateAmt, RebateAmt);
	}
	
	public BigDecimal getRebateAmt()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_RebateAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	public static final String COLUMNNAME_Rebate = "Rebate";
	
	public void setRebate (BigDecimal Rebate)
	{
		set_Value (COLUMNNAME_Rebate, Rebate);
	}
	
	public BigDecimal getRebate()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Rebate);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	public static final String COLUMNNAME_VDSAmt = "VDSAmt";
	
	public void setVDSAmt (BigDecimal VDSAmt)
	{
		set_Value (COLUMNNAME_VDSAmt, VDSAmt);
	}
	
	public BigDecimal getVDSAmt()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_VDSAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	public static final String COLUMNNAME_AssessableValue = "AssessableValue";
	
	public void setAssessableValue (BigDecimal AssessableValue)
	{
		set_Value (COLUMNNAME_AssessableValue, AssessableValue);
	}
	
	public BigDecimal getAssessableValue()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_AssessableValue);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	public static final String COLUMNNAME_CustomsDuty = "CustomsDuty";
	
	public void setCustomsDuty (BigDecimal CustomsDuty)
	{
		set_Value (COLUMNNAME_CustomsDuty, CustomsDuty);
	}
	
	public BigDecimal getCustomsDuty()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_CustomsDuty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	public static final String COLUMNNAME_CustomsDutyAmt = "CustomsDutyAmt";
	
	public void setCustomsDutyAmt (BigDecimal CustomsDutyAmt)
	{
		set_Value (COLUMNNAME_CustomsDutyAmt, CustomsDutyAmt);
	}
	
	public BigDecimal getCustomsDutyAmt()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_CustomsDutyAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	public static final String COLUMNNAME_RegulatoryDuty = "RegulatoryDuty";
	
	public void setRegulatoryDuty (BigDecimal RegulatoryDuty)
	{
		set_Value (COLUMNNAME_RegulatoryDuty, RegulatoryDuty);
	}
	
	public BigDecimal getRegulatoryDuty()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_RegulatoryDuty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	public static final String COLUMNNAME_RegulatoryDutyAmt = "RegulatoryDutyAmt";
	
	public void setRegulatoryDutyAmt (BigDecimal RegulatoryDutyAmt)
	{
		set_Value (COLUMNNAME_RegulatoryDutyAmt, RegulatoryDutyAmt);
	}
	
	public BigDecimal getRegulatoryDutyAmt()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_RegulatoryDutyAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	public static final String COLUMNNAME_SupplementaryDuty = "SupplementaryDuty";
	
	public void setSupplementaryDuty (BigDecimal SupplementaryDuty)
	{
		set_Value (COLUMNNAME_SupplementaryDuty, SupplementaryDuty);
	}
	
	public BigDecimal getSupplementaryDuty()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_SupplementaryDuty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	public static final String COLUMNNAME_SupplementaryDutyAmt = "SupplementaryDutyAmt";
	
	public void setSupplementaryDutyAmt (BigDecimal SupplementaryDutyAmt)
	{
		set_Value (COLUMNNAME_SupplementaryDutyAmt, SupplementaryDutyAmt);
	}
	
	public BigDecimal getSupplementaryDutyAmt()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_SupplementaryDutyAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	public static final String COLUMNNAME_AdvanceIncomeTax = "AdvanceIncomeTax";
	
	public void setAdvanceIncomeTax (BigDecimal AdvanceIncomeTax)
	{
		set_Value (COLUMNNAME_AdvanceIncomeTax, AdvanceIncomeTax);
	}
	
	public BigDecimal getAdvanceIncomeTax()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_AdvanceIncomeTax);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	public static final String COLUMNNAME_AdvanceIncomeTaxAmt = "AdvanceIncomeTaxAmt";
	
	public void setAdvanceIncomeTaxAmt (BigDecimal AdvanceIncomeTaxAmt)
	{
		set_Value (COLUMNNAME_AdvanceIncomeTaxAmt, AdvanceIncomeTaxAmt);
	}
	
	public BigDecimal getAdvanceIncomeTaxAmt()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_AdvanceIncomeTaxAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	public static final String COLUMNNAME_AdvanceTax = "AdvanceTax";
	
	public void setAdvanceTax (BigDecimal AdvanceTax)
	{
		set_Value (COLUMNNAME_AdvanceTax, AdvanceTax);
	}
	
	public BigDecimal getAdvanceTax()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_AdvanceTax);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	public static final String COLUMNNAME_AdvanceTaxAmt = "AdvanceTaxAmt";
	
	public void setAdvanceTaxAmt (BigDecimal AdvanceTaxAmt)
	{
		set_Value (COLUMNNAME_AdvanceTaxAmt, AdvanceTaxAmt);
	}
	
	public BigDecimal getAdvanceTaxAmt()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_AdvanceTaxAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	public static final String COLUMNNAME_VATAmt = "VATAmt";
	
	public void setVATAmt (BigDecimal VATAmt)
	{
		set_Value (COLUMNNAME_VATAmt, VATAmt);
	}
	
	public BigDecimal getVATAmt()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_VATAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	//2024-12-19 added by shanzida
	public static final String COLUMNNAME_NoteRef_InvoiceLine_ID = "NoteRef_InvoiceLine_ID";
	
	public void setNoteRef_InvoiceLine_ID (int NoteRef_InvoiceLine_ID)
	{
		if (NoteRef_InvoiceLine_ID < 1)
			set_Value (COLUMNNAME_NoteRef_InvoiceLine_ID, null);
		else
			set_Value (COLUMNNAME_NoteRef_InvoiceLine_ID, Integer.valueOf(NoteRef_InvoiceLine_ID));
	}

	/**
	 * Get Note_Ref_Invoice_ID.
	 * 
	 * @return How you pay the invoice
	 */
	public int getNoteRef_InvoiceLine_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_NoteRef_InvoiceLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	//2024-12-19 end
	
	public String before_Save(MInvoiceLineExt invoiceLine, PO po, String type) {
		MInvoiceExt invoice = new MInvoiceExt(Env.getCtx(), invoiceLine.getC_Invoice_ID(), po.get_TrxName());
		String docbasetype=invoice.getDocBaseType();
		if(getQtyEntered().signum()==-1)
			throw new AdempiereException(
					"Negative quantities are not permitted.", null);
		if(getPriceEntered().signum()==-1)
			throw new AdempiereException(
					"Negative Price are not permitted.", null);
		if ((docbasetype.compareTo(MDocTypeExt.DOCBASETYPE_APCreditMemo) == 0 || 
				docbasetype.compareTo(MDocTypeExt.DOCBASETYPE_ARCreditMemo) == 0)) {
			MInvoiceLineExt orginal_invLine = new MInvoiceLineExt (Env.getCtx(), invoiceLine.getNoteRef_InvoiceLine_ID(), po.get_TrxName());
			MInvoiceExt Debit_credit_inv =new MInvoiceExt (Env.getCtx(), invoiceLine.getC_Invoice_ID(), po.get_TrxName());
			if (!Debit_credit_inv.isSOTrx() && Debit_credit_inv.IsDebitNote()) {
				if (invoiceLine.getQtyEntered().compareTo(orginal_invLine.getQtyEntered()) > 0) {
					{
						throw new AdempiereException(
								"The new adjustment quantity should be Less than Original.", null);
					}
				}
			}
			if (Debit_credit_inv.isSOTrx() && !Debit_credit_inv.IsDebitNote()) {
				if (invoiceLine.getQtyEntered().compareTo(orginal_invLine.getQtyEntered()) > 0) {
					{
						throw new AdempiereException(
								"The new adjustment quantity should be Less than Original.", null);
					}
				}
			}
		}

		return null;
	}
	
	
	@Override
	public void setTaxAmt ()
	{
		BigDecimal TaxAmt = getTaxAmt();
		super.setTaxAmt (TaxAmt);
	}	//	setTaxAmt

}
