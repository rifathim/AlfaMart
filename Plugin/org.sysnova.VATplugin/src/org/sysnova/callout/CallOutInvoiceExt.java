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
public class CallOutInvoiceExt implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CallOutInvoiceExt.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		if (mField.getColumnName().equals(MInvoiceExt.COLUMNNAME_Note_Ref_Invoice_ID)) {
			if (mField.getValue() != null) {
				if (value != null) {
					return UpdateWith_NoteRef_InvoiceID_CallOut_New(ctx, WindowNo, mTab, mField, value);
				}
			}
		}
		return null;
	}
	
	
	private String UpdateWith_NoteRef_InvoiceID_CallOut_New(Properties ctx, int windowNo, GridTab mTab, GridField mField,
			Object value) {
		Integer Note_Ref_Invoice_ID = (Integer) mTab.getValue(MInvoiceExt.COLUMNNAME_Note_Ref_Invoice_ID);
		MInvoiceExt invoice = new MInvoiceExt(Env.getCtx(), Note_Ref_Invoice_ID, null);
		java.sql.Timestamp DateAcct = invoice.getDateAcct();
		java.sql.Timestamp DateInvoiced = invoice.getDateInvoiced(); 
		
		String Description = (String) invoice.getDescription();
		//Integer C_DocTypeTarget_ID = (Integer)invoice.getC_DocTypeTarget_ID();
		Integer C_DocType_ID  = (Integer)invoice.getC_DocType_ID();

		mTab.setValue(MInvoiceExt.COLUMNNAME_ChallanDate, invoice.getChallanDate());
		//mTab.setValue(MInvoice.COLUMNNAME_TotalLines, invoice.getTotalLines());
		mTab.setValue(MInvoice.COLUMNNAME_IsSOTrx, invoice.isSOTrx());
		mTab.setValue(MInvoice.COLUMNNAME_DateInvoiced, DateInvoiced);
		mTab.setValue(MInvoice.COLUMNNAME_DateAcct, DateAcct);
		mTab.setValue(MInvoice.COLUMNNAME_SalesRep_ID, invoice.getSalesRep_ID());

		mTab.setValue(MInvoice.COLUMNNAME_C_BPartner_ID, invoice.getC_BPartner_ID());
		mTab.setValue(MInvoice.COLUMNNAME_C_BPartner_Location_ID, invoice.getC_BPartner_Location_ID());
		mTab.setValue(MInvoice.COLUMNNAME_C_Activity_ID, invoice.getC_Activity_ID());
		mTab.setValue(MInvoice.COLUMNNAME_C_Currency_ID, invoice.getC_Currency_ID());
		mTab.setValue(MInvoice.COLUMNNAME_C_PaymentTerm_ID, invoice.getC_PaymentTerm_ID());
		//mTab.setValue(MInvoice.COLUMNNAME_Ref_Invoice_ID, invoice.getRef_Invoice_ID());
		//mTab.setValue(MInvoice.COLUMNNAME_CurrencyRate, invoice.getCurrencyRate());
		//mTab.setValue(MInvoice.COLUMNNAME_M_PriceList_ID, invoice.getM_PriceList_ID());

		mTab.setValue(MInvoice.COLUMNNAME_M_PriceList_ID, invoice.getM_PriceList_ID());
		mTab.setValue(MInvoice.COLUMNNAME_Description, Description);
		mTab.setValue(MInvoice.COLUMNNAME_Ref_Invoice_ID, Note_Ref_Invoice_ID);
		
		mTab.setValue(MInvoiceExt.COLUMNNAME_LCNO, invoice.getLCNO());
		mTab.setValue(MInvoiceExt.COLUMNNAME_LCDate, invoice.getLCDate());
		mTab.setValue(MInvoiceExt.COLUMNNAME_T_CustomsHouses_ID, invoice.getT_CustomsHouses_ID());
		if(invoice.isSOTrx()) {
			String sql = "SELECT C_DocType_ID FROM C_DocType "
					+ " WHERE AD_Client_ID=? "
					+ " AND docbasetype='ARC' "
					+ " AND IsSOTrx='Y' "
					+ " AND IsActive='Y' "
					+ "ORDER BY AD_Org_ID DESC, IsDefault DESC";
			int C_DocT_ID = DB.getSQLValue(null, sql, invoice.getAD_Client_ID());
			mTab.setValue(MInvoiceExt.COLUMNNAME_C_DocType_ID, C_DocT_ID);
			mTab.setValue(MInvoiceExt.COLUMNNAME_C_DocTypeTarget_ID, C_DocT_ID);
		}
		else {
			String sql = "SELECT C_DocType_ID FROM C_DocType "
					+ " WHERE AD_Client_ID=? "
					+ " AND docbasetype='APC' "
					+ " AND IsSOTrx='N' "
					+ " AND IsActive='Y' "
					+ "ORDER BY AD_Org_ID DESC, IsDefault DESC";
			int C_DocT_ID = DB.getSQLValue(null, sql, invoice.getAD_Client_ID());
			mTab.setValue(MInvoiceExt.COLUMNNAME_C_DocType_ID, C_DocT_ID);
			mTab.setValue(MInvoiceExt.COLUMNNAME_C_DocTypeTarget_ID, C_DocT_ID);
		}
			
		
		return "";
	}

}
