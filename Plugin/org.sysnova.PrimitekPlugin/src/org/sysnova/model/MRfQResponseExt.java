package org.sysnova.model;

import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.MRfQResponse;

public class MRfQResponseExt extends MRfQResponse {

	private static final long serialVersionUID = 1L;

	public MRfQResponseExt(Properties ctx, int C_RfQResponse_ID, String trxName) {
		super(ctx, C_RfQResponse_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MRfQResponseExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}
	//

    /** Column name C_PaymentTerm_ID */
    public static final String COLUMNNAME_C_PaymentTerm_ID = "C_PaymentTerm_ID";
    /** Column name Delivery_Place_ID */
    public static final String COLUMNNAME_Delivery_Place_ID = "Delivery_Place_ID";
    /** Column name PaymentRule */
    public static final String COLUMNNAME_PaymentRule = "PaymentRule";
    /** Column name QuotationRef */
    public static final String COLUMNNAME_QuotationRef = "QuotationRef";
    /** Column name Warranty */
    public static final String COLUMNNAME_Warranty = "Warranty";
    /** Column name TransportationMode */
    public static final String COLUMNNAME_TransportationMode = "TransportationMode";

    //

	/** Set Payment Term.
		@param C_PaymentTerm_ID The terms of Payment (timing, discount)
	*/
	public void setC_PaymentTerm_ID (int C_PaymentTerm_ID)
	{
		if (C_PaymentTerm_ID < 1)
			set_Value (COLUMNNAME_C_PaymentTerm_ID, null);
		else
			set_Value (COLUMNNAME_C_PaymentTerm_ID, Integer.valueOf(C_PaymentTerm_ID));
	}

	/** Get Payment Term.
		@return The terms of Payment (timing, discount)
	  */
	public int getC_PaymentTerm_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_PaymentTerm_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Delivery Place.
		@param Delivery_Place_ID Delivery Place
	*/
	public void setDelivery_Place_ID (int Delivery_Place_ID)
	{
		if (Delivery_Place_ID < 1)
			set_Value (COLUMNNAME_Delivery_Place_ID, null);
		else
			set_Value (COLUMNNAME_Delivery_Place_ID, Integer.valueOf(Delivery_Place_ID));
	}

	/** Get Delivery Place.
		@return Delivery Place	  */
	public int getDelivery_Place_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Delivery_Place_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}	

	/** PaymentRule AD_Reference_ID=195 */
	public static final int PAYMENTRULE_AD_Reference_ID=195;
	/** Cash = B */
	public static final String PAYMENTRULE_Cash = "B";
	/** Direct Debit = D */
	public static final String PAYMENTRULE_DirectDebit = "D";
	/** Credit Card = K */
	public static final String PAYMENTRULE_CreditCard = "K";
	/** Mixed POS Payment = M */
	public static final String PAYMENTRULE_MixedPOSPayment = "M";
	/** On Credit = P */
	public static final String PAYMENTRULE_OnCredit = "P";
	/** Check = S */
	public static final String PAYMENTRULE_Check = "S";
	/** Direct Deposit = T */
	public static final String PAYMENTRULE_DirectDeposit = "T";
	/** Set Payment Rule.
		@param PaymentRule How you pay the invoice
	*/
	public void setPaymentRule (String PaymentRule)
	{

		set_Value (COLUMNNAME_PaymentRule, PaymentRule);
	}

	/** Get Payment Rule.
		@return How you pay the invoice
	  */
	public String getPaymentRule()
	{
		return (String)get_Value(COLUMNNAME_PaymentRule);
	}

	/** Set Quotation Ref..
		@param QuotationRef Quotation Ref.
	*/
	public void setQuotationRef (String QuotationRef)
	{
		set_Value (COLUMNNAME_QuotationRef, QuotationRef);
	}

	/** Get Quotation Ref..
		@return Quotation Ref.	  */
	public String getQuotationRef()
	{
		return (String)get_Value(COLUMNNAME_QuotationRef);
	}
	
	/** Set Warranty.
		@param Warranty Warranty
	*/
	public void setWarranty (String Warranty)
	{
		set_Value (COLUMNNAME_Warranty, Warranty);
	}

	/** Get Warranty.
		@return Warranty	  */
	public String getWarranty()
	{
		return (String)get_Value(COLUMNNAME_Warranty);
	}
		
	/** Set Transportation Mode.
		@param TransportationMode Transportation Mode
	*/
	public void setTransportationMode (String TransportationMode)
	{
		set_Value (COLUMNNAME_TransportationMode, TransportationMode);
	}

	/** Get Transportation Mode.
		@return Transportation Mode	  */
	public String getTransportationMode()
	{
		return (String)get_Value(COLUMNNAME_TransportationMode);
	}
	
	public static final String SUPPLIER_STATUS_Manufacturer = "M";
	/** Procurement provider = P */
	public static final String SUPPLIER_STATUS_ProcurementProvider = "P";
	/** Service provider = S */
	public static final String SUPPLIER_STATUS_ServiceProvider = "S";
	public static final String COLUMNNAME_Supplier_Status = "Supplier_Status";
	public void setSupplier_Status (String Supplier_Status)
	{

		set_Value (COLUMNNAME_Supplier_Status, Supplier_Status);
	}
	public String getSupplier_Status ()
	{
		return (String)get_Value(COLUMNNAME_Supplier_Status);
	}
	
	
	//

	
}
