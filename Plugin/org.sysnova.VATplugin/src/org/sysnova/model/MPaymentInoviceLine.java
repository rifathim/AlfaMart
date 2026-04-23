package org.sysnova.model;

import java.io.File;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.Properties;
import java.util.logging.Level;

import org.adempiere.exceptions.PeriodClosedException;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MClient;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MPeriod;
import org.compiere.model.ModelValidationEngine;
import org.compiere.model.ModelValidator;
import org.compiere.process.DocAction;
import org.compiere.process.DocumentEngine;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class MPaymentInoviceLine extends X_T_PaymentInoviceLine {

	public MPaymentInoviceLine(Properties ctx, int T_PaymentInoviceLine_ID, String trxName) {
		super(ctx, T_PaymentInoviceLine_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MPaymentInoviceLine(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	/**
	 * Before Save
	 * 
	 * @param newRecord new
	 * @return true
	 */
	@Override
	protected boolean beforeSave(boolean newRecord) {
		MInvoiceExt invoice = new MInvoiceExt(Env.getCtx(), getC_Invoice_ID(), get_TrxName());
		BigDecimal finalvdsAmt = (((BigDecimal) invoice.get_Value("TotalVATAmt"))
				.divide(invoice.getTotalLines(), 10, BigDecimal.ROUND_HALF_EVEN).multiply(getAmount()))
				.setScale(2, BigDecimal.ROUND_HALF_EVEN);
		setVDSAmt(finalvdsAmt);
		return true;
	} // beforeSave

	/**
	 * After Save
	 * 
	 * @param newRecord new
	 * @param success   success
	 * @return success
	 */
	@Override
	protected boolean afterSave(boolean newRecord, boolean success) {
		if (!success)
			return success;

		if (success) {
			updateHeaderAmount();
		}

		return true;
	} // afterSave

	@Override
	protected boolean afterDelete(boolean success) {
		if (!success)
			return false;
		
		updateHeaderAmount();
		
		return true;
	}

	private void updateHeaderAmount() {

		BigDecimal totalPayAmt = Env.ZERO;
		MPaymentInovice payHead = new MPaymentInovice(Env.getCtx(), getT_PaymentInovice_ID(), get_TrxName());
		MPaymentInoviceLine[] lines = payHead.getLines(false);
		for (MPaymentInoviceLine line : lines) {
			totalPayAmt = totalPayAmt.add(line.getAmount());
		}
		payHead.setPayAmt(totalPayAmt);
		payHead.saveEx();

	}

}
