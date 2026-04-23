package org.sysnova.process;

import org.compiere.process.SvrProcess;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.sysnova.model.X_T_VDS;

public class Process_VDS extends SvrProcess {

	private int p_T_VDS_ID = 0;

	@Override
	protected void prepare() {
		p_T_VDS_ID = getRecord_ID();
	}

	@Override
	protected String doIt() throws Exception {
		if (p_T_VDS_ID > 0) {
			X_T_VDS vds = new X_T_VDS(Env.getCtx(), p_T_VDS_ID, get_TrxName());
			vds.setProcessed(true);
			if(!vds.save()) {
				throw new IllegalArgumentException ("Process Column not updated.");
			}
		}
		return null;
	}

}
