package org.sysnova.model;

import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.MRMA;
import org.compiere.model.MRMALine;

public class MRMALineExt extends MRMALine {

	public MRMALineExt(Properties ctx, int M_RMALine_ID, String trxName) {
		super(ctx, M_RMALine_ID, trxName);
	}

	public MRMALineExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
	}

	//
	// --Ayesha for return
	// ==================Bring from Kanika code on 04-03-2018 by shusmita===========
	// shamol
	public MRMALineExt(MRMA rma) {
		this(rma.getCtx(), 0, rma.get_TrxName());
		if (rma.get_ID() == 0)
			throw new IllegalArgumentException("Header not saved");
		setM_RMA_ID(rma.getM_RMA_ID()); // parent
		setRma(rma);
	}

	public void setRma(MRMA rma) {
		setClientOrg(rma);
		//
		setHeaderInfo(rma); // sets m_order
	} // setOrder

	public void setHeaderInfo(MRMA rma) {
		m_parent = rma;
	} // setHeaderInfo

}
