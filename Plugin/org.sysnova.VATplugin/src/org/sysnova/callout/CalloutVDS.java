package org.sysnova.callout;

import java.math.BigDecimal;
import java.util.Properties;

import org.adempiere.base.IColumnCallout;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MMovementLine;
import org.compiere.util.CLogger;
import org.compiere.util.Env;
import org.sysnova.model.MInventoryLineExt;
import org.sysnova.model.MInvoiceExt;
import org.sysnova.model.MPaymentInoviceLine;
import org.sysnova.model.X_T_VDSLine;

public class CalloutVDS implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CallOutMInventoryLineExt.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		if (mField.getColumnName().equals(X_T_VDSLine.COLUMNNAME_C_Invoice_ID)) {
			if (value != null) {
				updateVAT(ctx, WindowNo, mTab, mField, value);
			}
		}

		return null;
	}

	private void updateVAT(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		if (value != null) {
			Integer C_Invoice_ID = (Integer) value;
			MInvoiceExt invoice = new MInvoiceExt(Env.getCtx(), C_Invoice_ID, null);

			boolean IsSOTrx = invoice.isSOTrx();

			if (IsSOTrx) {
				BigDecimal finalvdsAmt = Env.ZERO;
				finalvdsAmt = invoice.getGrandTotal().subtract(invoice.getTotalLines()).setScale(2, BigDecimal.ROUND_HALF_EVEN);
				mTab.setValue(X_T_VDSLine.COLUMNNAME_PayAmt, finalvdsAmt);
			}
		}
	}

}
