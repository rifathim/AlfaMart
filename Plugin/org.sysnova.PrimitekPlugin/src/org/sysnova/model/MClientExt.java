package org.sysnova.model;

import java.io.File;
import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.MClient;

public class MClientExt extends MClient {

	private static final long serialVersionUID = 1L;

 
	public MClientExt(Properties ctx, int AD_Client_ID, String trxName) {
		super(ctx, AD_Client_ID, trxName);
 	}

	public MClientExt(MClient copy) {
		super(copy);
 	}
	
	
	public MClientExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
 	}

	/**
	 *  Added by Shusmita to use html parameter on 23-05-2019
	 * 	Send EMail from Request User - no trace
	 *	@param to recipient email address
	 *	@param subject subject
	 *	@param message message
	 *	@param attachment optional attachment
	 *	@return true if sent
	 */
	public boolean sendEMailWithHtml (String to, 
		String subject, String message, File attachment, boolean isHtml)
	{
		return sendEMail(to, subject, message, attachment, isHtml);
	}

}
