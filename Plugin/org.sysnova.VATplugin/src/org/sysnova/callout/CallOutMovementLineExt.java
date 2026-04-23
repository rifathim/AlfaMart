package org.sysnova.callout;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

import org.adempiere.base.IColumnCallout;
import org.adempiere.exceptions.DBException;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MProductCategory;
import org.compiere.model.X_C_Invoice;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.sysnova.model.GeneralQuery;
import org.sysnova.model.MInvoiceExt;
import org.sysnova.model.MInvoiceLineExt;
import org.sysnova.model.MMovementLineExt;
import org.sysnova.model.MPaymentInoviceLine;
import org.sysnova.model.MProductExt;
import org.sysnova.model.X_T_HSCode;

public class CallOutMovementLineExt implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CallOutMovementLineExt.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		if (mField.getColumnName().equals(MMovementLine.COLUMNNAME_M_Product_ID)) {
			if (value != null) {
				updateVATAndPrice(ctx, WindowNo, mTab, mField, value);
			}
		}
		if (mField.getColumnName().equals(MMovementLine.COLUMNNAME_M_Locator_ID)) {
			if (value != null) {
				updateLocatorTo(ctx, WindowNo, mTab, mField, value);
			}
		}

		return null;
	}

	private void updateLocatorTo(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {
		if (value != null) {
			int M_Movement_ID = (Integer) mTab.getValue(MMovementLineExt.COLUMNNAME_M_Movement_ID);
			MMovement move = new MMovement(Env.getCtx(), M_Movement_ID, null);
			int C_DocType_ID = move.getC_DocType_ID();
			int M_WarehouseTo_ID = move.getM_WarehouseTo_ID();
			
			if(C_DocType_ID > 0) {
				MDocType docType = new MDocType(Env.getCtx(),C_DocType_ID, null);
				if(docType.getDocBaseType().equals("CMM")) {
					String sql = "Select M_Locator_ID from M_Locator where M_Warehouse_ID = "+M_WarehouseTo_ID+" limit 1 ";
					int M_LocatorTo_ID = DB.getSQLValue(null, sql);
							
					mTab.setValue(MMovementLineExt.COLUMNNAME_M_LocatorTo_ID, M_LocatorTo_ID );
				}			
			}	
		}	
	}

	private void updateVATAndPrice(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		if (value != null) {
			int M_Product_ID = (Integer) value;
			MProductExt product = new MProductExt(Env.getCtx(), M_Product_ID, null);
			int M_Movement_ID = (Integer) mTab.getValue(MMovementLineExt.COLUMNNAME_M_Movement_ID);
			MMovement move = new MMovement(Env.getCtx(), M_Movement_ID, null);

			GeneralQuery gq = new GeneralQuery();

			BigDecimal vatRate = Env.ZERO;
			BigDecimal iocPrice = Env.ZERO;

			vatRate = gq.getProductVAT(product);
			
			if (product.isSold()) { // && product.isStocked()
				// get IOC price				
				iocPrice = gq.getIOCPrice(M_Product_ID, move.getMovementDate());
			}

			mTab.setValue(MMovementLineExt.COLUMNNAME_ValueAddedTax, vatRate);
			mTab.setValue(MMovementLineExt.COLUMNNAME_IOC_Price, iocPrice);

		}
	}

}
