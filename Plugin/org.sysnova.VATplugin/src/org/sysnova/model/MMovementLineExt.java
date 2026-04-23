package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.MMovementLine;
import org.compiere.util.Env;
import org.compiere.util.Msg;

public class MMovementLineExt extends MMovementLine {

	public MMovementLineExt(Properties ctx, int M_MovementLine_ID, String trxName) {
		super(ctx, M_MovementLine_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MMovementLineExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	public static final String COLUMNNAME_ValueAddedTax = "ValueAddedTax";

	public void setValueAddedTax(BigDecimal ValueAddedTax) {
		set_Value(COLUMNNAME_ValueAddedTax, ValueAddedTax);
	}

	public BigDecimal getValueAddedTax() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_ValueAddedTax);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	public static final String COLUMNNAME_IOC_Price = "IOC_Price";

	public void setIOC_Price(BigDecimal IOC_Price) {
		set_Value(COLUMNNAME_IOC_Price, IOC_Price);
	}

	public BigDecimal getIOC_Price() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_IOC_Price);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	@Override
	protected boolean beforeSave(boolean newRecord) {
		
		if(getM_Product().isSold() ) { //&& getM_Product().isStocked() 
			// check BIN Setup for IOC rate
			GeneralQuery gq = new GeneralQuery();
			boolean isIOC = gq.getIOCConf(getAD_Org_ID());
	
			if (isIOC) {
				
				if (getIOC_Price() == null || getIOC_Price().compareTo(Env.ZERO) <= 0) {
					log.saveError("SaveError", "IOC_Price not found.");
					return false;
				}
			}
		}

		return super.beforeSave(newRecord);
	}

}
