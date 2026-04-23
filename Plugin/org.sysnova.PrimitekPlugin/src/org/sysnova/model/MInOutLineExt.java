package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.MInOutLine;
import org.compiere.util.Env;

public class MInOutLineExt extends MInOutLine{

	private static final long serialVersionUID = 1L;

	public MInOutLineExt(Properties ctx, int M_InOutLine_ID, String trxName) {
		super(ctx, M_InOutLine_ID, trxName);
		// TODO Auto-generated constructor stub
	}
	
	public MInOutLineExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	//	
	/** Column name SKU */
    public static final String COLUMNNAME_SKU = "SKU";
	 /** Column name no_of_pack */
	public static final String COLUMNNAME_no_of_pack = "no_of_pack";
	 /** Column name ChallanQty */
	public static final String COLUMNNAME_ChallanQty = "ChallanQty";

	/** Set SKU.
	@param SKU Stock Keeping Unit
	*/
	public void setSKU (String SKU)
	{
		set_Value (COLUMNNAME_SKU, SKU);
	}
	
	/** Get SKU.
		@return Stock Keeping Unit
	  */
	public String getSKU()
	{
		return (String)get_Value(COLUMNNAME_SKU);
	}
	
	/** Set VAT Rate.
	@param no_of_pack VAT Rate	  */
	public void setno_of_pack (BigDecimal no_of_pack)
	{
		set_Value (COLUMNNAME_no_of_pack, no_of_pack);
	}
	
	/** Get VAT Rate.
		@return VAT Rate	  */
	public BigDecimal getno_of_pack () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_no_of_pack);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set VAT Rate.
	@param ChallanQty VAT Rate	  */
	public void setChallanQty (BigDecimal ChallanQty)
	{
		set_Value (COLUMNNAME_ChallanQty, ChallanQty);
	}
	
	/** Get VAT Rate.
		@return VAT Rate	  */
	public BigDecimal getChallanQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ChallanQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	//
	public static final String COLUMNNAME_VATAmount = "VATAmount";
	/** Column name VATRate */
	public static final String COLUMNNAME_VATRate = "VATRate";

	/** Set VAT Value.
		@param VATAmount VAT Value	  */
	public void setVATAmount (BigDecimal VATAmount)
	{
		set_Value (COLUMNNAME_VATAmount, VATAmount);
	}

	/** Get VAT Value.
		@return VAT Value	  */
	public BigDecimal getVATAmount () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_VATAmount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set VAT Rate.
		@param VATRate VAT Rate	  */
	public void setVATRate (BigDecimal VATRate)
	{
		set_Value (COLUMNNAME_VATRate, VATRate);
	}

	/** Get VAT Rate.
		@return VAT Rate	  */
	public BigDecimal getVATRate () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_VATRate);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	

}
