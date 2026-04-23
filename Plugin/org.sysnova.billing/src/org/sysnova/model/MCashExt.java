package org.sysnova.model;

import java.sql.ResultSet;
import java.util.Properties;
import org.compiere.model.MCash;

//=================Shanzida 2025-11-05=============

public class MCashExt extends MCash {

	private static final long serialVersionUID = 1L;

	public MCashExt(Properties ctx, int C_Invoice_ID, String trxName) {
		super(ctx, C_Invoice_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MCashExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	public static final String COLUMNNAME_C_BPartner_ID = "C_BPartner_ID";
	public void setC_BPartner_ID(int C_BPartner_ID) {
		if (C_BPartner_ID < 1)
			set_Value(COLUMNNAME_C_BPartner_ID, null);
		else
			set_Value(COLUMNNAME_C_BPartner_ID, Integer.valueOf(C_BPartner_ID));
	}

	public int getC_BPartner_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_C_BPartner_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}
    
}