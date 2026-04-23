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
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MProductCategory;
import org.compiere.model.X_C_Invoice;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.sysnova.model.MDocTypeExt;
import org.sysnova.model.MInvoiceExt;
import org.sysnova.model.MInvoiceLineExt;
import org.sysnova.model.MPaymentInovice;
import org.sysnova.model.MPaymentInoviceLine;
import org.sysnova.model.X_T_VDS;

public class CallOutPaymentInovice implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CallOutPaymentInovice.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		if (mField.getColumnName().equals(MPaymentInovice.COLUMNNAME_T_VDS_ID)) {
			if (value != null) {
				updateInvoiceAmt(ctx, WindowNo, mTab, mField, value);
			}
		}
		if (mField.getColumnName().equals(MPaymentInovice.COLUMNNAME_DateTrx)) {
			if (value != null) {
				mTab.setValue("DateAcct", value);
			}
		}
		if (mField.getColumnName().equals(MPaymentInovice.COLUMNNAME_T_AccountCode_ID)) {
			if (value != null) {
				updateNoteNo(ctx, WindowNo, mTab, mField, value);
			}
		}
		

		return null;
	}
	private String updateNoteNo(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		if (value != null) {
			int T_AccountCode_ID = ((Integer) value).intValue();
			Integer C_DocType_ID = (Integer) mTab.getValue(MPaymentInovice.COLUMNNAME_C_DocType_ID); 
			MDocTypeExt docTypeExt = new MDocTypeExt(Env.getCtx(), C_DocType_ID, null);
			if (docTypeExt.getDocBaseType().compareTo(MDocTypeExt.DOCBASETYPE_TreasuryDeposit) == 0) {
				String sql = "select noteNo from T_AccountCode i"
						+ " where i.isactive ='Y' and T_AccountCode_ID =?";
				int noteNo = DB.getSQLValue(null, sql, T_AccountCode_ID);
				mTab.setValue("NoteNo", noteNo);
				if(noteNo==0) {
					return Msg.getMsg(Env.getCtx(),
							"NoteNo not found for this account code. Please change account code/Contact the VAT system administrator.");
				}
			}			
		}
		return "";
	}

	private void updateInvoiceAmt(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		if (value != null) {
			int T_VDS_ID = ((Integer) value).intValue();
			X_T_VDS vds = new X_T_VDS(Env.getCtx(), T_VDS_ID, null);
			mTab.setValue("PayAmt", vds.getTotalAmt());
			
			//circle office 
			int AD_Org_ID = (Integer) mTab.getValue(MPaymentInovice.COLUMNNAME_AD_Org_ID);		
			String sql = " select  tc.T_CircleOffice_ID from T_CircleOffice tc where tc.AD_Org_ID = "+AD_Org_ID+" and tc.isActive ='Y' fetch first row only ";
			int T_CircleOffice_ID = DB.getSQLValue(null, sql);
			mTab.setValue(MPaymentInovice.COLUMNNAME_T_CircleOffice_ID, T_CircleOffice_ID);
			
			//account code 'Goods & Service'
			sql = " select  tc.T_AccountCode_ID from T_AccountCode tc where name ='Goods & Service' ";
			int T_AccountCode_ID = DB.getSQLValue(null, sql);
			mTab.setValue(MPaymentInovice.COLUMNNAME_T_AccountCode_ID, T_AccountCode_ID);
			
		}
	}
}
