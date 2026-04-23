package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.MProduct;
import org.compiere.util.Env;

public class MProductExt extends MProduct{

	private static final long serialVersionUID = 1L;

	public MProductExt(Properties ctx, int M_Product_ID, String trxName) {
		super(ctx, M_Product_ID, trxName);
		// TODO Auto-generated constructor stub
	}
	
	public MProductExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}
	
	/** Column name CustomsTariffNumber_ID */
    public static final String COLUMNNAME_CustomsTariffNumber_ID = "CustomsTariffNumber_ID";
    
    public void setCustomsTariffNumber_ID (int CustomsTariffNumber_ID)
	{
		if (CustomsTariffNumber_ID < 1)
			set_Value (COLUMNNAME_CustomsTariffNumber_ID, null);
		else
			set_Value (COLUMNNAME_CustomsTariffNumber_ID, Integer.valueOf(CustomsTariffNumber_ID));
	}
    
    public int getCustomsTariffNumber_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_CustomsTariffNumber_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

	
}
