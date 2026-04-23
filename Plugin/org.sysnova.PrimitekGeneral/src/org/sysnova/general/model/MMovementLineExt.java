package org.sysnova.general.model;

import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;

public class MMovementLineExt extends MMovementLine{

	private static final long serialVersionUID = 1L;
	public MMovementLineExt(Properties ctx, int M_MovementLine_ID, String trxName) {
		super(ctx, M_MovementLine_ID, trxName);
		// TODO Auto-generated constructor stub
	}
	public MMovementLineExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}
	public MMovementLineExt(MMovement parent) {
		super(parent);
		// TODO Auto-generated constructor stub
	}
	//
	public static final String COLUMNNAME_Ref_MovementLine_ID = "Ref_MovementLine_ID";
	public void setRef_MovementLine_ID (int Ref_MovementLine_ID)
	{
		if (Ref_MovementLine_ID < 1)
			set_Value (COLUMNNAME_Ref_MovementLine_ID, null);
		else
			set_Value (COLUMNNAME_Ref_MovementLine_ID, Integer.valueOf(Ref_MovementLine_ID));
	}
	public int getRef_MovementLine_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Ref_MovementLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	//	
}
