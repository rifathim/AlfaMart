package org.sysnova.model;

import java.sql.ResultSet;
import java.util.Properties;

public class MIOCLine extends X_T_IOCLine {

	private static final long serialVersionUID = 1L;

	public MIOCLine(Properties ctx, int T_IOCLine_ID, String trxName) {
		super(ctx, T_IOCLine_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MIOCLine(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

}
