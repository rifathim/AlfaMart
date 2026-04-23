package org.sysnova.model;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;

import org.compiere.model.MPayment;

public class MPaymentExt extends MPayment {

	private static final long serialVersionUID = 1L;

	public MPaymentExt(Properties ctx, int C_Payment_ID, String trxName) {
		super(ctx, C_Payment_ID, trxName);
	}

	public MPaymentExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
	}

	//
	public static final String COLUMNNAME_isAdvancePayment = "isAdvancePayment";

	public void setisAdvancePayment(boolean isAdvancePayment) {
		set_Value(COLUMNNAME_isAdvancePayment, Boolean.valueOf(isAdvancePayment));
	}

	public boolean isAdvancePayment() {
		Object oo = get_Value(COLUMNNAME_isAdvancePayment);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public static final String COLUMNNAME_advCharge_ID = "advCharge_ID";

	public void setadvCharge_ID(int advCharge_ID) {
		if (advCharge_ID < 1)
			set_Value(COLUMNNAME_advCharge_ID, null);
		else
			set_Value(COLUMNNAME_advCharge_ID, Integer.valueOf(advCharge_ID));
	}

	/**
	 * Get advCharge_ID.
	 * 
	 * @return Additional document charges
	 */
	public int getadvCharge_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_advCharge_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	public static final String COLUMNNAME_T_LetterOfCredit_ID = "T_LetterOfCredit_ID";

	public void setT_LetterOfCredit_ID(int T_LetterOfCredit_ID) {
		if (T_LetterOfCredit_ID < 1)
			set_Value(COLUMNNAME_T_LetterOfCredit_ID, null);
		else
			set_Value(COLUMNNAME_T_LetterOfCredit_ID, Integer.valueOf(T_LetterOfCredit_ID));
	}

	/**
	 * Get Letter Of Credit.
	 * 
	 * @return Letter Of Credit
	 */
	public int getT_LetterOfCredit_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_T_LetterOfCredit_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	public static final String COLUMNNAME_T_ProformaInvoice_ID = "T_ProformaInvoice_ID";

	public void setT_ProformaInvoice_ID(int T_ProformaInvoice_ID) {
		if (T_ProformaInvoice_ID < 1)
			set_Value(COLUMNNAME_T_ProformaInvoice_ID, null);
		else
			set_Value(COLUMNNAME_T_ProformaInvoice_ID, Integer.valueOf(T_ProformaInvoice_ID));
	}

	/**
	 * Get Proforma Invoice.
	 * 
	 * @return Proforma Invoice
	 */
	public int getT_ProformaInvoice_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_T_ProformaInvoice_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	//
	public static final String COLUMNNAME_ReferenceNo = "ReferenceNo";
	public static final String COLUMNNAME_InstrumentDate = "InstrumentDate";
	public static final String COLUMNNAME_C_Bank_ID = "C_Bank_ID";
	public static final String COLUMNNAME_Branch = "Branch";
	public static final String COLUMNNAME_Ref_C_Payment_ID = "Ref_C_Payment_ID";

	public void setInstrumentDate(Timestamp InstrumentDate) {
		set_Value(COLUMNNAME_InstrumentDate, InstrumentDate);
	}

	public Timestamp getInstrumentDate() {
		return (Timestamp) get_Value(COLUMNNAME_InstrumentDate);
	}

	public void setReferenceNo(String ReferenceNo) {
		set_Value(COLUMNNAME_ReferenceNo, ReferenceNo);
	}

	public String getReferenceNo() {
		return (String) get_Value(COLUMNNAME_ReferenceNo);
	}

	public void setC_Bank_ID(int C_Bank_ID) {
		if (C_Bank_ID < 1)
			set_Value(COLUMNNAME_C_Bank_ID, null);
		else
			set_Value(COLUMNNAME_C_Bank_ID, Integer.valueOf(C_Bank_ID));
	}

	public int getC_Bank_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_C_Bank_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	public void setBranch(String Branch) {
		set_Value(COLUMNNAME_Branch, Branch);
	}

	public String getBranch() {
		return (String) get_Value(COLUMNNAME_Branch);
	}

	public void setRef_C_Payment_ID(int Ref_C_Payment_ID) {
		if (Ref_C_Payment_ID < 1)
			set_Value(COLUMNNAME_Ref_C_Payment_ID, null);
		else
			set_Value(COLUMNNAME_Ref_C_Payment_ID, Integer.valueOf(Ref_C_Payment_ID));
	}

	public int getRef_C_Payment_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_Ref_C_Payment_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	//
}
