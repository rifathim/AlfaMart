package org.sysnova.process;

import org.compiere.process.SvrProcess;
import org.compiere.util.Env;
import org.sysnova.model.X_T_SD_Adjustment;
import org.sysnova.model.X_T_VDS;

public class ProcessCompleteSDAdjustment extends SvrProcess{

	private int p_T_SD_Adjustment_ID = 0;
	
	@Override
	protected void prepare() {
		p_T_SD_Adjustment_ID = getRecord_ID();
	}

	@Override
	protected String doIt() throws Exception {
		if (p_T_SD_Adjustment_ID > 0) {
			X_T_SD_Adjustment sdAdjust = new X_T_SD_Adjustment(Env.getCtx(), p_T_SD_Adjustment_ID, get_TrxName());
			sdAdjust.setProcessed(true);
			if(!sdAdjust.save()) {
				throw new IllegalArgumentException ("Process Column not updated.");
			}
		}
		return null;
	}

}
