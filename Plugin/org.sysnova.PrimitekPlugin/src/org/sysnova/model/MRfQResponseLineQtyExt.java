package org.sysnova.model;

import java.math.BigDecimal;
 import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;

import org.compiere.model.MRfQLineQty;
import org.compiere.model.MRfQResponseLine;
import org.compiere.model.MRfQResponseLineQty;
import org.compiere.model.MTable;
import org.compiere.util.Env;

public class MRfQResponseLineQtyExt extends MRfQResponseLineQty {

	private static final long serialVersionUID = 1L;

	public MRfQResponseLineQtyExt(Properties ctx, int C_RfQResponseLineQty_ID, String trxName) {
		super(ctx, C_RfQResponseLineQty_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MRfQResponseLineQtyExt(MRfQResponseLine line, MRfQLineQty qty) {
		super(line, qty);
		// TODO Auto-generated constructor stub
	}

	public MRfQResponseLineQtyExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	//

	/** Column name Brand */
	public static final String COLUMNNAME_Brand = "Brand";
	public static final String COLUMNNAME_C_Tax_ID = "C_Tax_ID";

	/** Column name Manufacturer */
	public static final String COLUMNNAME_Manufacturer = "Manufacturer";

	/** Column name Origin */
	public static final String COLUMNNAME_Origin = "Origin";
	/** Column name QtyAvailable */
	public static final String COLUMNNAME_QtyAvailable = "QtyAvailable";
	/** Column name QuotationQty */
	public static final String COLUMNNAME_QuotationQty = "QuotationQty";

	/** Column name TotalAmt */
	public static final String COLUMNNAME_TotalAmt = "TotalAmt";

	/** Column name TotalPrice */
	public static final String COLUMNNAME_TotalPrice = "TotalPrice";

	/** Column name TaxAmt */
	public static final String COLUMNNAME_TaxAmt = "TaxAmt";

	/** Column name RFQQty */
	public static final String COLUMNNAME_RFQQty = "RFQQty";
	/** Column name LastC_Order_ID */
	public static final String COLUMNNAME_LastC_Order_ID = "LastC_Order_ID";

	/** Column name LastPODate */
	public static final String COLUMNNAME_LastPODate = "LastPODate";
	/** Column name LastPOQty */
	public static final String COLUMNNAME_LastPOQty = "LastPOQty";

	/** Column name LastPOTotalPrice */
	public static final String COLUMNNAME_LastPOTotalPrice = "LastPOTotalPrice";

	/** Column name LastPOUnitPrice */
	public static final String COLUMNNAME_LastPOUnitPrice = "LastPOUnitPrice";

	/** Column name LastPOVendor_ID */
	public static final String COLUMNNAME_LastPOVendor_ID = "LastPOVendor_ID";

	/** Column name LastC_OrderLine_ID */
	public static final String COLUMNNAME_LastC_OrderLine_ID = "LastC_OrderLine_ID";
	/** Column name NegotiatePrice */
	public static final String COLUMNNAME_NegotiatePrice = "NegotiatePrice";

	/** Column name PriceActual */
	public static final String COLUMNNAME_PriceActual = "PriceActual";

	/** Column name Description */
	public static final String COLUMNNAME_Description = "Description";

	//

	/**
	 * Set Brand.
	 * 
	 * @param Brand Brand
	 */
	public void setBrand(String Brand) {
		set_Value(COLUMNNAME_Brand, Brand);
	}

	/**
	 * Get Brand.
	 * 
	 * @return Brand
	 */
	public String getBrand() {
		return (String) get_Value(COLUMNNAME_Brand);
	}

	/**
	 * Set Manufacturer.
	 * 
	 * @param Manufacturer Manufacturer of the Product
	 */
	public void setManufacturer(String Manufacturer) {
		set_Value(COLUMNNAME_Manufacturer, Manufacturer);
	}

	/**
	 * Get Manufacturer.
	 * 
	 * @return Manufacturer of the Product
	 */
	public String getManufacturer() {
		return (String) get_Value(COLUMNNAME_Manufacturer);
	}

	/**
	 * Set Origin.
	 * 
	 * @param Origin Origin
	 */
	public void setOrigin(String Origin) {
		set_Value(COLUMNNAME_Origin, Origin);
	}

	/**
	 * Get Origin.
	 * 
	 * @return Origin
	 */
	public String getOrigin() {
		return (String) get_Value(COLUMNNAME_Origin);
	}

	public org.compiere.model.I_C_Tax getC_Tax() throws RuntimeException {
		return (org.compiere.model.I_C_Tax) MTable.get(getCtx(), org.compiere.model.I_C_Tax.Table_ID)
				.getPO(getC_Tax_ID(), get_TrxName());
	}

	/**
	 * Set Tax.
	 * 
	 * @param C_Tax_ID Tax identifier
	 */
	public void setC_Tax_ID(int C_Tax_ID) {
		if (C_Tax_ID < 1)
			set_Value(COLUMNNAME_C_Tax_ID, null);
		else
			set_Value(COLUMNNAME_C_Tax_ID, Integer.valueOf(C_Tax_ID));
	}

	/**
	 * Get Tax.
	 * 
	 * @return Tax identifier
	 */
	public int getC_Tax_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_C_Tax_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Set Available Quantity.
	 * 
	 * @param QtyAvailable Available Quantity (On Hand - Reserved)
	 */
	public void setQtyAvailable(BigDecimal QtyAvailable) {
		set_Value(COLUMNNAME_QtyAvailable, QtyAvailable);
	}

	/**
	 * Get Available Quantity.
	 * 
	 * @return Available Quantity (On Hand - Reserved)
	 */
	public BigDecimal getQtyAvailable() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_QtyAvailable);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	/**
	 * Set Quotation Qty.
	 * 
	 * @param QuotationQty Quotation Qty
	 */
	public void setQuotationQty(BigDecimal QuotationQty) {
		set_Value(COLUMNNAME_QuotationQty, QuotationQty);
	}

	/**
	 * Get Quotation Qty.
	 * 
	 * @return Quotation Qty
	 */
	public BigDecimal getQuotationQty() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_QuotationQty);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	/**
	 * Set Total Amount.
	 * 
	 * @param TotalAmt Total Amount
	 */
	public void setTotalAmt(BigDecimal TotalAmt) {
		set_Value(COLUMNNAME_TotalAmt, TotalAmt);
	}

	/**
	 * Get Total Amount.
	 * 
	 * @return Total Amount
	 */
	public BigDecimal getTotalAmt() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_TotalAmt);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	/**
	 * Set Total Price.
	 * 
	 * @param TotalPrice Total Price
	 */
	public void setTotalPrice(BigDecimal TotalPrice) {
		set_Value(COLUMNNAME_TotalPrice, TotalPrice);
	}

	/**
	 * Get Total Price.
	 * 
	 * @return Total Price
	 */
	public BigDecimal getTotalPrice() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_TotalPrice);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	/**
	 * Set Tax Amount.
	 * 
	 * @param TaxAmt Tax Amount for a document
	 */
	public void setTaxAmt(BigDecimal TaxAmt) {
		set_Value(COLUMNNAME_TaxAmt, TaxAmt);
	}

	/**
	 * Get Tax Amount.
	 * 
	 * @return Tax Amount for a document
	 */
	public BigDecimal getTaxAmt() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_TaxAmt);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	/**
	 * Set Quotation Qty.
	 * 
	 * @param RFQQty Quotation Qty
	 */
	public void setRFQQty(BigDecimal RFQQty) {
		set_Value(COLUMNNAME_RFQQty, RFQQty);
	}

	/**
	 * Get Quotation Qty.
	 * 
	 * @return Quotation Qty
	 */
	public BigDecimal getRFQQty() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_RFQQty);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	public org.compiere.model.I_C_Order getLastC_Order() throws RuntimeException {
		return (org.compiere.model.I_C_Order) MTable.get(getCtx(), org.compiere.model.I_C_Order.Table_ID)
				.getPO(getLastC_Order_ID(), get_TrxName());
	}

	/**
	 * Set Last PO No.
	 * 
	 * @param LastC_Order_ID Last PO No
	 */
	public void setLastC_Order_ID(int LastC_Order_ID) {
		if (LastC_Order_ID < 1)
			set_Value(COLUMNNAME_LastC_Order_ID, null);
		else
			set_Value(COLUMNNAME_LastC_Order_ID, Integer.valueOf(LastC_Order_ID));
	}

	/**
	 * Get Last PO No.
	 * 
	 * @return Last PO No
	 */
	public int getLastC_Order_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_LastC_Order_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Set Last PO Date.
	 * 
	 * @param LastPODate Last PO Date
	 */
	public void setLastPODate(Timestamp LastPODate) {
		set_Value(COLUMNNAME_LastPODate, LastPODate);
	}

	/**
	 * Get Last PO Date.
	 * 
	 * @return Last PO Date
	 */
	public Timestamp getLastPODate() {
		return (Timestamp) get_Value(COLUMNNAME_LastPODate);
	}

	/**
	 * Set Last PO Qty.
	 * 
	 * @param LastPOQty Last PO Qty
	 */
	public void setLastPOQty(BigDecimal LastPOQty) {
		set_Value(COLUMNNAME_LastPOQty, LastPOQty);
	}

	/**
	 * Get Last PO Qty.
	 * 
	 * @return Last PO Qty
	 */
	public BigDecimal getLastPOQty() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_LastPOQty);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	/**
	 * Set Last PO Total Price.
	 * 
	 * @param LastPOTotalPrice Last PO Total Price
	 */
	public void setLastPOTotalPrice(BigDecimal LastPOTotalPrice) {
		set_Value(COLUMNNAME_LastPOTotalPrice, LastPOTotalPrice);
	}

	/**
	 * Get Last PO Total Price.
	 * 
	 * @return Last PO Total Price
	 */
	public BigDecimal getLastPOTotalPrice() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_LastPOTotalPrice);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	/**
	 * Set Last PO Unit Price.
	 * 
	 * @param LastPOUnitPrice Last PO Unit Price
	 */
	public void setLastPOUnitPrice(BigDecimal LastPOUnitPrice) {
		set_Value(COLUMNNAME_LastPOUnitPrice, LastPOUnitPrice);
	}

	/**
	 * Get Last PO Unit Price.
	 * 
	 * @return Last PO Unit Price
	 */
	public BigDecimal getLastPOUnitPrice() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_LastPOUnitPrice);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	public org.compiere.model.I_C_BPartner getLastPOVendor() throws RuntimeException {
		return (org.compiere.model.I_C_BPartner) MTable.get(getCtx(), org.compiere.model.I_C_BPartner.Table_ID)
				.getPO(getLastPOVendor_ID(), get_TrxName());
	}

	/**
	 * Set Last PO Vendor.
	 * 
	 * @param LastPOVendor_ID Last PO Vendor
	 */
	public void setLastPOVendor_ID(int LastPOVendor_ID) {
		if (LastPOVendor_ID < 1)
			set_Value(COLUMNNAME_LastPOVendor_ID, null);
		else
			set_Value(COLUMNNAME_LastPOVendor_ID, Integer.valueOf(LastPOVendor_ID));
	}

	/**
	 * Get Last PO Vendor.
	 * 
	 * @return Last PO Vendor
	 */
	public int getLastPOVendor_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_LastPOVendor_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Set Last PO No.
	 * 
	 * @param LastC_OrderLine_ID Last PO No
	 */
	public void setLastC_OrderLine_ID(int LastC_OrderLine_ID) {
		if (LastC_OrderLine_ID < 1)
			set_Value(COLUMNNAME_LastC_OrderLine_ID, null);
		else
			set_Value(COLUMNNAME_LastC_OrderLine_ID, Integer.valueOf(LastC_OrderLine_ID));
	}

	/**
	 * Get Last PO No.
	 * 
	 * @return Last PO No
	 */
	public int getLastC_OrderLine_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_LastC_OrderLine_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Set Negotiate Price.
	 * 
	 * @param NegotiatePrice Negotiate Price
	 */
	public void setNegotiatePrice(BigDecimal NegotiatePrice) {
		set_Value(COLUMNNAME_NegotiatePrice, NegotiatePrice);
	}

	/**
	 * Get Negotiate Price.
	 * 
	 * @return Negotiate Price
	 */
	public BigDecimal getNegotiatePrice() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_NegotiatePrice);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	/**
	 * Set Unit Price.
	 * 
	 * @param PriceActual Actual Price
	 */
	public void setPriceActual(BigDecimal PriceActual) {
		set_Value(COLUMNNAME_PriceActual, PriceActual);
	}

	/**
	 * Get Unit Price.
	 * 
	 * @return Actual Price
	 */
	public BigDecimal getPriceActual() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_PriceActual);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	/**
	 * Set Description.
	 * 
	 * @param Description Optional short description of the record
	 */
	public void setDescription(String Description) {
		set_Value(COLUMNNAME_Description, Description);
	}

	/**
	 * Get Description.
	 * 
	 * @return Optional short description of the record
	 */
	public String getDescription() {
		return (String) get_Value(COLUMNNAME_Description);
	}
	
	/**
	 * Rifat added 12 jun 2022
	 * TDS/VDS for Service/ product code
	 * Mail: Product, Fixed asset and service TDS and VDS Automation Process for KFG and KFIL.
	 */
	/** Column name IsTariffRate */
    public static final String COLUMNNAME_IsTariffRate = "IsTariffRate";

	/** Column name VATRate */
    public static final String COLUMNNAME_VATRate = "VATRate";

	public static final String COLUMNNAME_TDSexempted = "TDSexempted";
	/** Column name TDSIncluding */
    public static final String COLUMNNAME_TDSIncluding = "TDSIncluding";
	
    public static final String COLUMNNAME_TDSexcluding = "TDSexcluding";
	
    public static final String COLUMNNAME_VDSexempted = "VDSexempted";
	
    public static final String COLUMNNAME_VDSIncluding = "VDSIncluding";
	
    public static final String COLUMNNAME_VDSexcluding = "VDSexcluding";
	
	public void setVATRate (String VATRate)
	{

		set_Value (COLUMNNAME_VATRate, VATRate);
	}

	/** Get VAT Rate.
		@return VAT Rate	  */

	public String getVATRate ()
	{
		return (String)get_Value(COLUMNNAME_VATRate);
	}
	/** Set Is Tariff Rate.
		@param IsTariffRate Is Tariff Rate	  */
	public void setIsTariffRate (boolean IsTariffRate)
	{
		set_Value (COLUMNNAME_IsTariffRate, Boolean.valueOf(IsTariffRate));
	}

	/** Get Is Tariff Rate.
		@return Is Tariff Rate	  */

	public boolean isTariffRate ()
	{
		Object oo = get_Value(COLUMNNAME_IsTariffRate);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setTDSexempted (boolean TDSexempted)
	{
		set_ValueNoCheck (COLUMNNAME_TDSexempted, Boolean.valueOf(TDSexempted));
	}

	public boolean getTDSexempted ()
	{
		Object oo = get_Value(COLUMNNAME_TDSexempted);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setTDSIncluding (boolean TDSIncluding)
	{
		set_ValueNoCheck (COLUMNNAME_TDSIncluding, Boolean.valueOf(TDSIncluding));
	}

	public boolean getTDSIncluding ()
	{
		Object oo = get_Value(COLUMNNAME_TDSIncluding);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setTDSexcluding (boolean TDSexcluding)
	{
		set_ValueNoCheck (COLUMNNAME_TDSexcluding, Boolean.valueOf(TDSexcluding));
	}

	public boolean getTDSexcluding ()
	{
		Object oo = get_Value(COLUMNNAME_TDSexcluding);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setVDSexempted (boolean VDSexempted)
	{
		set_ValueNoCheck (COLUMNNAME_VDSexempted, Boolean.valueOf(VDSexempted));
	}

	public boolean getVDSexempted ()
	{
		Object oo = get_Value(COLUMNNAME_VDSexempted);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setVDSIncluding (boolean VDSIncluding)
	{
		set_ValueNoCheck (COLUMNNAME_VDSIncluding, Boolean.valueOf(VDSIncluding));
	}

	public boolean getVDSIncluding ()
	{
		Object oo = get_Value(COLUMNNAME_VDSIncluding);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setVDSexcluding (boolean VDSexcluding)
	{
		set_ValueNoCheck (COLUMNNAME_VDSexcluding, Boolean.valueOf(VDSexcluding));
	}

	public boolean getVDSexcluding ()
	{
		Object oo = get_Value(COLUMNNAME_VDSexcluding);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public static final String COLUMNNAME_SupplementaryDuty = "SupplementaryDuty";

	public BigDecimal getSupplementaryDuty() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_SupplementaryDuty);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}
	public void setSupplementaryDuty (BigDecimal SupplementaryDuty)
	{
		set_Value (COLUMNNAME_SupplementaryDuty, SupplementaryDuty);
	}
}
