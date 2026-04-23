package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.MRfQLine;
import org.compiere.model.MRfQLineQty;
import org.compiere.util.Env;

public class MRfQLineQtyExt extends MRfQLineQty{

	public MRfQLineQtyExt(MRfQLine line) {
		super(line);
 	}
	
	public MRfQLineQtyExt(Properties ctx, int C_RfQLineQty_ID, String trxName) {
		super(ctx, C_RfQLineQty_ID, trxName);
 	}

	public MRfQLineQtyExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
 	}
	//
	@Override
	protected boolean beforeSave (boolean newRecord)
	{
		//
		if(newRecord) {
			//Original qty saved
			setA_QTY_Original(getQty());
		}
		//
		return super.beforeSave(newRecord);		
	}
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
	
	

}
