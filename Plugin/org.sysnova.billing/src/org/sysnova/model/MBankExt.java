package org.sysnova.model;

import java.sql.ResultSet;
import java.util.Properties;
import org.compiere.model.MBank;

//import org.sysnova.callout.CreateMCostDetail;
//=================Shanzida 2025-11-05=============

public class MBankExt extends MBank {

	private static final long serialVersionUID = 1L;

	public MBankExt(Properties ctx, int C_Invoice_ID, String trxName) {
		super(ctx, C_Invoice_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MBankExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}
	public static final String COLUMNNAME_EMail = "EMail";
	//=================Added by Shusmita on 18-05-2019
	
	/** Set EMail Address.
	@param EMail 
	Electronic Mail Address
  */
	public void setEMail (String EMail)
	{
		set_Value (COLUMNNAME_EMail, EMail);
	}
	
	/** Get EMail Address.
		@return Electronic Mail Address
	  */
	public String getEMail () 
	{
		return (String)get_Value(COLUMNNAME_EMail);
	}
	
    
}