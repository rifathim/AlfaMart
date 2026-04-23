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
import org.sysnova.model.MInvoiceExt;
import org.sysnova.model.MInvoiceLineExt;
import org.sysnova.model.MPaymentInoviceLine;

public class CallOutPaymentInoviceLine implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CallOutPaymentInoviceLine.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		if (mField.getColumnName().equals(MPaymentInoviceLine.COLUMNNAME_C_Invoice_ID)) {
			if (value != null) {
				updateInvoiceAmt(ctx, WindowNo, mTab, mField, value);
			}
		}
		if (mField.getColumnName().equals(MPaymentInoviceLine.COLUMNNAME_Amount)) {
			if (value != null) {
				updateVDSAmt(ctx, WindowNo, mTab, mField, value);
			}
		}

		return null;
	}

	private void updateInvoiceAmt(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		if (value != null) {
			int C_Invoice_ID = (Integer) value;
			MInvoiceExt inv = new MInvoiceExt(Env.getCtx(), C_Invoice_ID, null);

			BigDecimal payAmt = inv.getTotalLines();
			BigDecimal paidAmt = inv.getPaidAmt();
			if (paidAmt == null)
				paidAmt = Env.ZERO;
			BigDecimal FinalpayAmt = payAmt.subtract(paidAmt);

			mTab.setValue(MPaymentInoviceLine.COLUMNNAME_Amount, FinalpayAmt);
			// pick vds amount and unpaid amount
			updateVDSAmount(FinalpayAmt, mTab);
		}
	}

	private void updateVDSAmt(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		if (value != null) {
			BigDecimal FinalpayAmt = (BigDecimal) value;
			updateVDSAmount(FinalpayAmt, mTab);
		}
	}

	private void updateVDSAmount(BigDecimal finalpayAmt, GridTab mTab) {
		Integer C_Invoice_ID = 0;
		BigDecimal finalvdsAmt = Env.ZERO;

		if (mTab.getValue(MInvoiceLine.COLUMNNAME_C_Invoice_ID) != null) {
			C_Invoice_ID = (Integer) mTab.getValue(MInvoiceLine.COLUMNNAME_C_Invoice_ID);
			MInvoiceExt invoice = new MInvoiceExt(Env.getCtx(), C_Invoice_ID, null);
			if(invoice.getTotalLines() != null && invoice.getTotalLines().compareTo(Env.ZERO) == 1) {
				finalvdsAmt = (((BigDecimal) invoice.get_Value("TotalVATAmt"))
						.divide(invoice.getTotalLines(), 10, BigDecimal.ROUND_HALF_EVEN).multiply(finalpayAmt))
						.setScale(2, BigDecimal.ROUND_HALF_EVEN);
			}
		}

		mTab.setValue(MPaymentInoviceLine.COLUMNNAME_VDSAmt, finalvdsAmt);
	}

}
