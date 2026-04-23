package org.sysnova.model;

import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.MInventoryLine;

public class MInventoryLineExt extends MInventoryLine {

	private static final long serialVersionUID = 1L;

	public MInventoryLineExt(Properties ctx, int M_InventoryLine_ID, String trxName) {
		super(ctx, M_InventoryLine_ID, trxName);
	}

	public MInventoryLineExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
	}

	//
	public static final String COLUMNNAME_C_Activity_ID = "C_Activity_ID";
	public static final String COLUMNNAME_User1_ID = "User1_ID";

	/**
	 * Set Activity.
	 * 
	 * @param C_Activity_ID Business Activity
	 */
	public void setC_Activity_ID(int C_Activity_ID) {
		if (C_Activity_ID < 1)
			set_Value(COLUMNNAME_C_Activity_ID, null);
		else
			set_Value(COLUMNNAME_C_Activity_ID, Integer.valueOf(C_Activity_ID));
	}

	/**
	 * Get Activity.
	 * 
	 * @return Business Activity
	 */
	public int getC_Activity_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_C_Activity_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Set User Element List 1.
	 * 
	 * @param User1_ID User defined list element #1
	 */
	public void setUser1_ID(int User1_ID) {
		if (User1_ID < 1)
			set_Value(COLUMNNAME_User1_ID, null);
		else
			set_Value(COLUMNNAME_User1_ID, Integer.valueOf(User1_ID));
	}

	/**
	 * Get User Element List 1.
	 * 
	 * @return User defined list element #1
	 */
	public int getUser1_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_User1_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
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
}
