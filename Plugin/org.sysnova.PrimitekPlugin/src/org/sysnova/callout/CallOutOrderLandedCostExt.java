package org.sysnova.callout;

import java.math.BigDecimal;
import java.util.Properties;

import org.adempiere.base.IColumnCallout;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MClient;
import org.compiere.model.MConversionRate;
import org.compiere.model.MOrder;
import org.compiere.util.Env;
import org.sysnova.model.MOrderLandedCostExt;

public class CallOutOrderLandedCostExt implements IColumnCallout {

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {
		if (mField.getColumnName().equals(MOrderLandedCostExt.COLUMNNAME_Cost)) {
			if (mField.getValue() != null) {
				if (value != null) {
					return ConvertAmountFromBDT(ctx, WindowNo, mTab, mField, value);
				}
			}
		}
		return null;
	}

	private String ConvertAmountFromBDT(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {
		System.out.println("callout running yeeeeeeeeeeeeeeee!!!!!!!!!!!!!!!");

		BigDecimal convertedAmt = Env.ZERO;
		BigDecimal enteredAmt = Env.ZERO;
		MClient c = MClient.get(Env.getCtx(), Env.getAD_Client_ID(Env.getCtx()));
		MAcctSchema as = c.getAcctSchema();
		int company_currency_ID = as.getC_Currency_ID();
		int po_currency_ID = 0;

		if (value != null) {
			Integer order_ID = (Integer) mTab.getValue(MOrderLandedCostExt.COLUMNNAME_C_Order_ID);
			if (order_ID > 0) {
				MOrder ordr = new MOrder(Env.getCtx(), order_ID, null);
				po_currency_ID = ordr.getC_Currency_ID();
				enteredAmt = (BigDecimal) value;
				if (po_currency_ID != company_currency_ID) { // BDT -> PO currency
					convertedAmt = MConversionRate.convert(Env.getCtx(), enteredAmt, company_currency_ID,
							po_currency_ID, ordr.getDateOrdered(), ordr.getC_ConversionType_ID(),
							ordr.getAD_Client_ID(), ordr.getAD_Org_ID());

					mTab.setValue(MOrderLandedCostExt.COLUMNNAME_Amt, convertedAmt);
				}else {
					mTab.setValue(MOrderLandedCostExt.COLUMNNAME_Amt, enteredAmt);
				}
			}
		}
		return null;
	}

}
