package org.sysnova.fixedasset.factory;

import java.sql.ResultSet;

import org.adempiere.base.IModelFactory;
import org.compiere.model.PO;
import org.compiere.util.Env;
import org.sysnova.fixedasset.model.MAssetTransferEXT;
import org.sysnova.fixedasset.model.MDepreciationEntryNew;
 
public class ModelFactory implements IModelFactory{

	@Override
	public Class<?> getClass(String tableName) {
		if(tableName.equals(MDepreciationEntryNew.Table_Name))
		{
			return MDepreciationEntryNew.class;
		}
		if(tableName.equals(MAssetTransferEXT.Table_Name))
		{
			return MAssetTransferEXT.class;
		}
		 
		return null;
	}

	@Override
	public PO getPO(String tableName, int Record_ID, String trxName) {
		if(tableName.equals(MDepreciationEntryNew.Table_Name))
		{
			return new MDepreciationEntryNew(Env.getCtx(),Record_ID,trxName);
		}
		if(tableName.equals(MAssetTransferEXT.Table_Name))
		{
			return new MAssetTransferEXT(Env.getCtx(),Record_ID,trxName);
		}
		 
		return null;
	}

	@Override
	public PO getPO(String tableName, ResultSet rs, String trxName) {
		if(tableName.equals(MDepreciationEntryNew.Table_Name))
		{
			return new MDepreciationEntryNew(Env.getCtx(), rs, trxName);
		}
		if(tableName.equals(MAssetTransferEXT.Table_Name))
		{
			return new MAssetTransferEXT(Env.getCtx(), rs, trxName);
		}
		 
		return null;
	}

}
