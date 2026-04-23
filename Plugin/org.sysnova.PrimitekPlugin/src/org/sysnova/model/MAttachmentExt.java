package org.sysnova.model;

import java.sql.ResultSet;
import java.util.Properties;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MAttachment;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.util.Msg;
import org.compiere.util.Util;

public class MAttachmentExt extends MAttachment{

	
	public MAttachmentExt(Properties ctx, int AD_Table_ID, int Record_ID, String trxName) {
		super(ctx, AD_Table_ID, Record_ID, trxName);
		// TODO Auto-generated constructor stub
	}
	
	public MAttachmentExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	public MAttachmentExt(Properties ctx, int AD_Table_ID, int Record_ID, String Record_UU, String trxName) {
		super(ctx, AD_Table_ID, Record_ID, Record_UU, trxName);
		// TODO Auto-generated constructor stub
	}
	public MAttachmentExt(Properties ctx, int AD_Attachment_ID, String trxName) {
		super(ctx, AD_Attachment_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	@Override
	protected boolean beforeSave (boolean newRecord)
	{		 
		if (Util.isEmpty(getTitle()))
			setTitle(NONE);
		// Set Record_UU from Record_ID
		if (getRecord_ID() > 0 && getAD_Table_ID() > 0 && Util.isEmpty(getRecord_UU())) {
			MTable table = MTable.get(getAD_Table_ID());
			PO po = table.getPO(getRecord_ID(), get_TrxName());
			if (po != null)
				setRecord_UU(po.get_UUID());
		}
		return super.saveLOBData(false);		//	save in BinaryData --2025-09-24 new
	}	//	beforeSave

}
