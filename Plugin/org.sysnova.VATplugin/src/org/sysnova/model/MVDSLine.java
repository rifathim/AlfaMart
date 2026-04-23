package org.sysnova.model;

import java.io.File;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.List;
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
import org.compiere.model.Query;
import org.compiere.process.DocAction;
import org.compiere.process.DocumentEngine;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class MVDSLine extends X_T_VDSLine {

	public MVDSLine(Properties ctx, int T_VDSLine_ID, String trxName) {
		super(ctx, T_VDSLine_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MVDSLine(Properties ctx, ResultSet rs, String trxName) {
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
		X_T_VDS payHead = new X_T_VDS(Env.getCtx(), getT_VDS_ID(), get_TrxName());
		MVDSLine[] lines = getLines(false);
		for (MVDSLine line : lines) {
			totalPayAmt = totalPayAmt.add(line.getPayAmt());
		}
		payHead.setTotalAmt(totalPayAmt);
		payHead.saveEx();

	}

	/** Lines */
	protected MVDSLine[] m_lines = null;

	/**
	 * Get Lines
	 * 
	 * @param requery true to requery from DB
	 * @return array of lines
	 */
	public MVDSLine[] getLines(boolean requery) {
		if (m_lines != null && !requery) {
			set_TrxName(m_lines, get_TrxName());
			return m_lines;
		}
		//
		List<MVDSLine> list = new Query(getCtx(), I_T_VDSLine.Table_Name, "T_VDS_ID = ?", get_TrxName())
				.setParameters(getT_VDS_ID()).setOrderBy(MVDSLine.COLUMNNAME_T_VDS_ID).list();
		m_lines = list.toArray(new MVDSLine[list.size()]);
		return m_lines;
	} // getLines

}
