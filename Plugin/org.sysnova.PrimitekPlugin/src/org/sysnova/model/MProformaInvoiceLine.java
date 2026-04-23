package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.MOrderLine;
import org.compiere.util.Env;
import org.compiere.util.Msg;

public class MProformaInvoiceLine extends X_T_ProformaInvoiceLine {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public MProformaInvoiceLine(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	public MProformaInvoiceLine(Properties ctx, int T_ProformaInvoiceLine_ID, String trxName) {
		super(ctx, T_ProformaInvoiceLine_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	//
	public static final String COLUMNNAME_M_RequisitionLine_ID = "M_RequisitionLine_ID";

	public void setM_RequisitionLine_ID(int M_RequisitionLine_ID) {
		if (M_RequisitionLine_ID < 1)
			set_Value(COLUMNNAME_M_RequisitionLine_ID, null);
		else
			set_Value(COLUMNNAME_M_RequisitionLine_ID, Integer.valueOf(M_RequisitionLine_ID));
	}

	public int getM_RequisitionLine_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_M_RequisitionLine_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}
	//

	@Override
	protected boolean afterSave(boolean newRecord, boolean success) {
		if (!success)
			return success;
		//
		updategrandTotal();
		//
		return true;
	}

	private void updategrandTotal() {
		MProformaInvoice pi = new MProformaInvoice(Env.getCtx(), getT_ProformaInvoice_ID(), get_TrxName());
		//
		BigDecimal totalAmt = Env.ZERO;
		String whereClause = " and isActive ='Y' ";
		String orderClause = "";

		MProformaInvoiceLine[] pils = pi.getLines(whereClause, orderClause);
		for (MProformaInvoiceLine pl : pils) {
			totalAmt = totalAmt.add(pl.getTotalAmt());
		}
		//
		pi.setGrandTotal(totalAmt);
		if (!pi.save()) {
			log.saveError("GrandTotal", "Grand Total not updated in PI.");
		}

	}
}
