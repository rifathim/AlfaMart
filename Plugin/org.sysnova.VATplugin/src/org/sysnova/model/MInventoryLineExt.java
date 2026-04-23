package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.MInventoryLine;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class MInventoryLineExt extends MInventoryLine{

	public MInventoryLineExt(Properties ctx, int M_InventoryLine_ID, String trxName) {
		super(ctx, M_InventoryLine_ID, trxName);
		// TODO Auto-generated constructor stub
	}
	
	public MInventoryLineExt(Properties ctx, ResultSet rs, String trxName) {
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
		
		//
		MInventoryExt inventory = new MInventoryExt(Env.getCtx(), getM_Inventory_ID(), get_TrxName());
		if(inventory.getRef_Invoice_ID() > 0) {
			String sql = "select M_Product_ID from C_InvoiceLine where isActive ='Y' and C_Invoice_ID = "+inventory.getRef_Invoice_ID()
					+" and M_Product_ID = "+getM_Product_ID();
			int M_Product_ID = DB.getSQLValue(get_TrxName(), sql);
			
			if(M_Product_ID <= 0 ) {
				log.saveError("SaveError", "Product Mismatched with Selected Invoice.");
				return false;
			}
		}
		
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