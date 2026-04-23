package org.sysnova.model;

import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.MBankStatement;

public class MBankStatementExt extends MBankStatement{

	private static final long serialVersionUID = 1L;
	public MBankStatementExt(Properties ctx, int C_BankStatement_ID, String trxName) {
		super(ctx, C_BankStatement_ID, trxName);
		// TODO Auto-generated constructor stub
	}
	public MBankStatementExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	//
	@Override
	public String getDocumentNo()
	{
		return get_ValueAsString(COLUMNNAME_DocumentNo);
	}
	
	
	//
	
	

}
