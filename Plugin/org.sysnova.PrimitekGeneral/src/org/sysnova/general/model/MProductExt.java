package org.sysnova.general.model;

import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.MProduct;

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
	//
	 public static final String COLUMNNAME_LT_Labtest_ID = "LT_Labtest_ID";
	public void setLT_Labtest_ID(int LT_Labtest_ID) {
		if (LT_Labtest_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_LT_Labtest_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_LT_Labtest_ID, Integer.valueOf(LT_Labtest_ID));
		
	}

 	public int getLT_Labtest_ID() {
		Integer ii = (Integer)get_Value(COLUMNNAME_LT_Labtest_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	//
 	public static final String COLUMNNAME_IsRebate = "IsRebate";
 	public void setIsRebate (boolean IsRebate)
	{
		set_Value (COLUMNNAME_IsRebate, Boolean.valueOf(IsRebate));
	}

	/** Get Is Tariff Rate.
		@return Is Tariff Rate	  */

	public boolean IsRebate ()
	{
		Object oo = get_Value(COLUMNNAME_IsRebate);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	
	
	

}
