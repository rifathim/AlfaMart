package org.sysnova.callout;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.Timestamp;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

import org.adempiere.base.IColumnCallout;
import org.adempiere.exceptions.DBException;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MBankTransfer;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MMovement;
import org.compiere.model.MOrder;
import org.compiere.model.MProduct;
import org.compiere.model.MProductCategory;
import org.compiere.model.X_C_Invoice;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.sysnova.model.MDocTypeExt;
import org.sysnova.model.MInvoiceExt;
import org.sysnova.model.MInvoiceLineExt;

//create by Shanzida 
public class CallOutMovementExt implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CallOutMovementExt.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		if (mField.getColumnName().equals(MMovement.COLUMNNAME_M_Warehouse_ID)) {
			if (mField.getValue() != null) {
				if (value != null) {
					return UpdateToWH(ctx, WindowNo, mTab, mField, value);
				}
			}
		}
		return null;
	}
	
	
	private String UpdateToWH(Properties ctx, int windowNo, GridTab mTab, GridField mField,
			Object value) {
		Integer M_Warehouse_ID = (Integer) mTab.getValue(MMovement.COLUMNNAME_M_Warehouse_ID);
		Integer AD_Org_ID = (Integer) mTab.getValue(MMovement.COLUMNNAME_AD_Org_ID);
		Integer C_DocType_ID = (Integer) mTab.getValue(MMovement.COLUMNNAME_C_DocType_ID);
		
		if(C_DocType_ID > 0) {
			MDocType docType = new MDocType(Env.getCtx(),C_DocType_ID, null);
			if(docType.getDocBaseType().equals("CMM")) {
				String sql = "select M_Warehouse_ID from M_Warehouse wh where wh.AD_Org_ID = "+AD_Org_ID
						+" and lower(name) like '%contractual%' ";
				int M_WarehouseTo_ID = DB.getSQLValue(null, sql);
						
				mTab.setValue(MMovement.COLUMNNAME_M_WarehouseTo_ID, M_WarehouseTo_ID );
			}			
		}		
		
		return "";
	}

}
