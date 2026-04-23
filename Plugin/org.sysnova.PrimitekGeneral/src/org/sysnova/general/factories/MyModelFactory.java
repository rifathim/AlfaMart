package org.sysnova.general.factories;

import java.sql.ResultSet;

import org.adempiere.base.IModelFactory;
import org.compiere.model.PO;
import org.compiere.util.Env;
import org.sysnova.general.model.MAttachmentExt;
import org.sysnova.general.model.MBPartnerExt;
import org.sysnova.general.model.MInvoiceExt;
import org.sysnova.general.model.MInvoiceLineExt;
import org.sysnova.general.model.MOrderExt;
import org.sysnova.general.model.MOrderLineExt;
   

public class MyModelFactory implements IModelFactory {

	@Override
	public Class<?> getClass(String tableName) {
		if (tableName.equalsIgnoreCase(MAttachmentExt.Table_Name))
			return MAttachmentExt.class;
		if (tableName.equalsIgnoreCase(MBPartnerExt.Table_Name))
			return MBPartnerExt.class;
		if (MOrderLineExt.Table_Name.equals(tableName))
			return MOrderLineExt.class;
		if (MInvoiceLineExt.Table_Name.equals(tableName))
			return MInvoiceLineExt.class;
		if (MOrderExt.Table_Name.equals(tableName))
			return MOrderExt.class;
		if (MInvoiceExt.Table_Name.equals(tableName))
			return MInvoiceExt.class;
		return null;

	}

	@Override
	public PO getPO(String tableName, int Record_ID, String trxName) {
		if (tableName.equalsIgnoreCase(MAttachmentExt.Table_Name))
			return new MAttachmentExt(Env.getCtx(), Record_ID, trxName);
		if (tableName.equalsIgnoreCase(MBPartnerExt.Table_Name))
			return new MBPartnerExt(Env.getCtx(), Record_ID, trxName);
		if(tableName.equalsIgnoreCase(MOrderLineExt.Table_Name))
			return new MOrderLineExt(Env.getCtx(), Record_ID, trxName);
		if(tableName.equalsIgnoreCase(MInvoiceLineExt.Table_Name))
			return new MInvoiceLineExt(Env.getCtx(), Record_ID, trxName);
		if(tableName.equalsIgnoreCase(MOrderExt.Table_Name))
			return new MOrderExt(Env.getCtx(), Record_ID, trxName);
		if(tableName.equalsIgnoreCase(MInvoiceExt.Table_Name))
			return new MInvoiceExt(Env.getCtx(), Record_ID, trxName);
		
	
		return null;
	}

	@Override
	public PO getPO(String tableName, ResultSet rs, String trxName) {
		if (tableName.equalsIgnoreCase(MAttachmentExt.Table_Name))
			return new MAttachmentExt(Env.getCtx(), rs, trxName);
		if (tableName.equalsIgnoreCase(MBPartnerExt.Table_Name))
			return new MBPartnerExt(Env.getCtx(), rs, trxName);
		if(tableName.equalsIgnoreCase(MOrderLineExt.Table_Name))
			return new MOrderLineExt(Env.getCtx(), rs, trxName);
		if(tableName.equalsIgnoreCase(MInvoiceLineExt.Table_Name))
			return new MInvoiceLineExt(Env.getCtx(), rs, trxName);
		if(tableName.equalsIgnoreCase(MOrderExt.Table_Name))
			return new MOrderExt(Env.getCtx(), rs, trxName);
		if(tableName.equalsIgnoreCase(MInvoiceExt.Table_Name))
			return new MInvoiceExt(Env.getCtx(), rs, trxName);
		return null;
	}
}
