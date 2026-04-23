package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.MOrderLandedCost;
import org.compiere.util.Env;

public class MOrderLandedCostExt extends MOrderLandedCost {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public MOrderLandedCostExt(Properties ctx, int C_OrderLandedCost_ID, String trxName) {
		super(ctx, C_OrderLandedCost_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MOrderLandedCostExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	public static final String COLUMNNAME_Cost = "Cost";

	public void setCost(BigDecimal Cost) {
		set_Value(COLUMNNAME_Cost, Cost);
	}

	public BigDecimal getCost() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_Cost);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

}
