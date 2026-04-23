package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.MRfQLine;
import org.compiere.util.Env;

public class MRfQLineExt extends MRfQLine {

	private static final long serialVersionUID = 1L;

	public MRfQLineExt(Properties ctx, int C_RfQLine_ID, String trxName) {
		super(ctx, C_RfQLine_ID, trxName);
	}

	public MRfQLineExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
	}

	//
	public static final String COLUMNNAME_M_RequisitionLine_ID = "M_RequisitionLine_ID";

	public void setM_RequisitionLine_ID(int M_RequisitionLine_ID) {
		if (M_RequisitionLine_ID < 1)
			set_Value(COLUMNNAME_M_RequisitionLine_ID, null);
		else
			set_Value(COLUMNNAME_M_RequisitionLine_ID, Integer.valueOf(M_RequisitionLine_ID));
	}

	/**
	 * Get M_RequisitionLine.
	 * 
	 * @return M_RequisitionLine_ID
	 */
	public int getM_RequisitionLine_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_M_RequisitionLine_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	//
	public static final String COLUMNNAME_OthersCost = "OthersCost";

	/**
	 * Set Unit Price.
	 * 
	 * @param OthersCost Actual Price
	 */
	public void setOthersCost(BigDecimal OthersCost) {
		set_ValueNoCheck(COLUMNNAME_OthersCost, OthersCost);
	}

	/**
	 * Get Unit Price.
	 * 
	 * @return Actual Price
	 */
	public BigDecimal getOthersCost() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_OthersCost);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}
	
	public static final String COLUMNNAME_TransportCost = "TransportCost";

	//
	/**
	 * Set Unit Price.
	 * 
	 * @param TransportCost Actual Price
	 */
	public void setTransportCost(BigDecimal TransportCost) {
		set_ValueNoCheck(COLUMNNAME_TransportCost, TransportCost);
	}

	/**
	 * Get Unit Price.
	 * 
	 * @return Actual Price
	 */
	public BigDecimal getTransportCost() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_TransportCost);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

}
