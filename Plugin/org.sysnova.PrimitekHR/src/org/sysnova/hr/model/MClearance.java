package org.sysnova.hr.model;

import java.sql.ResultSet;
import java.util.Properties;

public class MClearance extends X_T_Clearance {

	private static final long serialVersionUID = 1L;

	public MClearance(Properties ctx, int T_Clearance_ID, String trxName) {
		super(ctx, T_Clearance_ID, trxName);
	}

	public MClearance(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
	}
	
}
