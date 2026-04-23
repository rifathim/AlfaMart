package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;

import org.compiere.model.MRequisition;
import org.compiere.model.MRequisitionLine;
import org.compiere.util.Env;

public class MRequisitionLineExt extends MRequisitionLine {

	private static final long serialVersionUID = 1L;

	public MRequisitionLineExt(MRequisition req) {
		super(req);
	}

	public MRequisitionLineExt(Properties ctx, int M_RequisitionLine_ID, String trxName) {
		super(ctx, M_RequisitionLine_ID, trxName);
	}

	public MRequisitionLineExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
	}

	//
	@Override
	protected boolean beforeSave(boolean newRecord) {
		//
		if (newRecord) {
			// Original qty saved
			setA_QTY_Original(getQty());
		}
		//
		return super.beforeSave(newRecord);
	}
	//

	// ===========================additional column
	public static final String COLUMNNAME_C_Activity_ID = "C_Activity_ID";

	public void setC_Activity_ID(int C_Activity_ID) {
		if (C_Activity_ID < 1)
			set_Value(COLUMNNAME_C_Activity_ID, null);
		else
			set_Value(COLUMNNAME_C_Activity_ID, Integer.valueOf(C_Activity_ID));
	}

	public int getC_Activity_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_C_Activity_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	//
	public static final String COLUMNNAME_User1_ID = "User1_ID";

	public void setUser1_ID(int User1_ID) {
		if (User1_ID < 1)
			set_Value(COLUMNNAME_User1_ID, null);
		else
			set_Value(COLUMNNAME_User1_ID, Integer.valueOf(User1_ID));
	}

	public int getUser1_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_User1_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	//
	public static final String COLUMNNAME_DateRequired = "DateRequired";

	public void setDateRequired(Timestamp DateRequired) {
		set_Value(COLUMNNAME_DateRequired, DateRequired);
	}

	public Timestamp getDateRequired() {
		return (Timestamp) get_Value(COLUMNNAME_DateRequired);
	}

	public static final String COLUMNNAME_DeliveryDate = "DeliveryDate";

	public void setDeliveryDate(Timestamp DeliveryDate) {
		set_Value(COLUMNNAME_DeliveryDate, DeliveryDate);
	}

	public Timestamp getDeliveryDate() {
		return (Timestamp) get_Value(COLUMNNAME_DeliveryDate);
	}

	public static final String COLUMNNAME_User2_ID = "User2_ID";

	public void setUser2_ID(int User2_ID) {
		if (User2_ID < 1)
			set_Value(COLUMNNAME_User2_ID, null);
		else
			set_Value(COLUMNNAME_User2_ID, Integer.valueOf(User2_ID));
	}

	public int getUser2_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_User2_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	//
	//
	public static final String COLUMNNAME_A_QTY_Original = "A_QTY_Original";

	public void setA_QTY_Original(BigDecimal A_QTY_Original) {
		set_Value(COLUMNNAME_A_QTY_Original, A_QTY_Original);
	}

	public BigDecimal getA_QTY_Original() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_A_QTY_Original);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}
	//

	public static final String COLUMNNAME_IsSendToProc = "IsSendToProc";

	public void setIsSendToProc(boolean IsSendToProc) {
		set_Value(COLUMNNAME_IsSendToProc, Boolean.valueOf(IsSendToProc));
	}

	public boolean IsSendToProc() {
		Object oo = get_Value(COLUMNNAME_IsSendToProc);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}
	
	 public static final String COLUMNNAME_QtyDelivered = "QtyDelivered";
	public void setQtyDelivered (BigDecimal QtyDelivered)
	{
		set_ValueNoCheck (COLUMNNAME_QtyDelivered, QtyDelivered);
	}

	/** Get Delivered Quantity.
		@return Delivered Quantity
	  */
	public BigDecimal getQtyDelivered()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_QtyDelivered);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
}
