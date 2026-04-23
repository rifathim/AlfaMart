package org.sysnova.hr.model;

import java.sql.ResultSet;
import java.util.Properties;

public class MClearanceLine extends X_T_ClearanceLine {
 
	private static final long serialVersionUID = 1L;
 
	public MClearanceLine(Properties ctx, int T_ClearanceLine_ID, String trxName) {
		super(ctx, T_ClearanceLine_ID, trxName);
	}
 
	public MClearanceLine(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
	}
	
	//
	public static final String COLUMNNAME_ConfirmBy_ID = "ConfirmBy_ID";	
	public void setConfirmBy_ID (int ConfirmBy_ID)
	{
		if (ConfirmBy_ID < 1)
			set_Value (COLUMNNAME_ConfirmBy_ID, null);
		else
			set_Value (COLUMNNAME_ConfirmBy_ID, Integer.valueOf(ConfirmBy_ID));
	}
	public int getConfirmBy_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_ConfirmBy_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
}
