package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.model.MPayment;
import org.compiere.util.Env;

//import org.sysnova.callout.CreateMCostDetail;
//=================Shanzida 2025-11-05=============

public class MPaymentBillExt extends MPayment {

	private static final long serialVersionUID = 1L;

	public MPaymentBillExt(Properties ctx, int C_Invoice_ID, String trxName) {
		super(ctx, C_Invoice_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MPaymentBillExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

    /** Column name advCharge_ID */
    public static final String COLUMNNAME_advCharge_ID = "advCharge_ID";
		
	public static final String COLUMNNAME_T_Challan_ID = "T_Challan_ID";
	
	/** Get Reversal ID.
	  * ID of document reversal
	  */
	/** isAdvancePayment AD_Reference_ID=319 */
	public static final int ISADVANCEPAYMENT_AD_Reference_ID=319;
	/** Yes = Y */
	public static final String ISADVANCEPAYMENT_Yes = "Y";
	/** No = N */
	public static final String ISADVANCEPAYMENT_No = "N";
	
	public void setadvCharge_ID(int advCharge_ID) {
		if (advCharge_ID < 1)
			set_Value(COLUMNNAME_advCharge_ID, null);
		else
			set_Value(COLUMNNAME_advCharge_ID, Integer.valueOf(advCharge_ID));
	}

	/**
	 * Get Advance Payment Charge.
	 * 
	 * @return Additional document charges
	 */
	public int getadvCharge_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_advCharge_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	} 
	
	public void setT_Challan_ID(int T_Challan_ID) {
		if (T_Challan_ID < 1)
			set_Value(COLUMNNAME_T_Challan_ID, null);
		else
			set_Value(COLUMNNAME_T_Challan_ID, Integer.valueOf(T_Challan_ID));
	}

	/**
	 * Get Charge.
	 * 
	 * @return Additional document charges
	 */
	public int getT_Challan_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_T_Challan_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}
	
	/** Column name isAdvancePayment */
    public static final String COLUMNNAME_isAdvancePayment = "isAdvancePayment";
    
	public void setisAdvancePayment (boolean isAdvancePayment)
	{
		set_Value (COLUMNNAME_isAdvancePayment, Boolean.valueOf(isAdvancePayment));
	}

	/** Get isAdvancePayment.
	@return The document has been isAdvancePayment
   */
	public boolean isAdvancePayment()
	{
		Object oo = get_Value(COLUMNNAME_isAdvancePayment);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}
	
	/** Column name isAdvancePayment */
    public static final String COLUMNNAME_IsReceipt = "IsReceipt";
	public void setIsReceipt (boolean IsReceipt)
	{
		set_Value (COLUMNNAME_IsReceipt, Boolean.valueOf(IsReceipt));
	}

	/** Get isAdvancePayment.
	@return The document has been isAdvancePayment
   */
	public boolean IsReceipt()
	{
		Object oo = get_Value(COLUMNNAME_IsReceipt);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}
    public static final String COLUMNNAME_C_BankAccount_ID = "C_BankAccount_ID";
	
	public void setC_BankAccount_ID(int C_BankAccount_ID) {
		if (C_BankAccount_ID < 1)
			set_Value(COLUMNNAME_C_BankAccount_ID, null);
		else
			set_Value(COLUMNNAME_C_BankAccount_ID, Integer.valueOf(C_BankAccount_ID));
	}

	public int getC_BankAccount_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_C_BankAccount_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}
    public static final String COLUMNNAME_DateTrx = "DateTrx";
	
	public void setDateTrx (Timestamp DateTrx)
	{
		set_Value (COLUMNNAME_DateTrx, DateTrx);
	}

	public Timestamp getDateTrx()
	{
		return (Timestamp)get_Value(COLUMNNAME_DateTrx);
	}
	
	public static final String COLUMNNAME_datedeposit = "datedeposit";
	public void setdatedeposit (Timestamp datedeposit)
	{
		set_Value (COLUMNNAME_datedeposit, datedeposit);
	}

	public Timestamp getdatedeposit()
	{
		return (Timestamp)get_Value(COLUMNNAME_datedeposit);
	}
	
	public static final String COLUMNNAME_PayAmt = "PayAmt";
	public void setPayAmt (BigDecimal PayAmt)
	{
		set_Value (COLUMNNAME_PayAmt, PayAmt);
	}
	
	public BigDecimal getPayAmt()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_PayAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
    public static final String COLUMNNAME_R_PnRef_DC = "R_PnRef_DC";
    public void setR_PnRef_DC (String R_PnRef_DC)
	{
		set_ValueNoCheck (COLUMNNAME_R_PnRef_DC, R_PnRef_DC);
	}

	/** Get Reference (DC).
		@return Payment Reference Delayed Capture
	  */
	public String getR_PnRef_DC () 
	{
		//return (String)get_Value(COLUMNNAME_R_PnRef_DC);
		String bd = (String)get_Value(COLUMNNAME_R_PnRef_DC);
		if (bd == null)
			 return "";
		return bd;
	}
	
	public static final String COLUMNNAME_CheckNo = "CheckNo";
    public void setCheckNo(String CheckNo)
	{
		set_ValueNoCheck (COLUMNNAME_CheckNo, CheckNo);
	}

	/** Get Reference (DC).
		@return Payment Reference Delayed Capture
	  */
	public String getCheckNo() 
	{
		//return (String)get_Value(COLUMNNAME_R_PnRef_DC);
		String bd = (String)get_Value(COLUMNNAME_CheckNo);
		if (bd == null)
			 return "";
		return bd;
	}
	
	public static final String COLUMNNAME_mrnumber = "mrnumber";
	public void setmrnumber (String mrnumber)
	{
		if (mrnumber == null)
			throw new IllegalArgumentException ("mrnumber is mandatory.");
	
		if (mrnumber.length() > 30)
		{
			log.warning("Length > 30 - truncated");
			mrnumber = mrnumber.substring(0, 30);
		}
		set_Value (COLUMNNAME_mrnumber, mrnumber);
	}
	
	/** Get Document No.
		@return Document sequence number of the document
	  */
	public String getmrnumber () 
	{
		return (String)get_Value(COLUMNNAME_mrnumber);
	}
	
	public static final String COLUMNNAME_A_Name = "A_Name";
	public void setA_Name (String A_Name)
	{
		set_Value (COLUMNNAME_A_Name, A_Name);
	}

	/** Get Account Name.
		@return Name on Credit Card or Account holder
	  */
	public String getA_Name () 
	{
		return (String)get_Value(COLUMNNAME_A_Name);
	}
}