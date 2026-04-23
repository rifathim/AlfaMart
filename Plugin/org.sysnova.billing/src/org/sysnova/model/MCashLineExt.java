package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Properties;
import java.util.logging.Level;

import org.adempiere.base.Core;
import org.adempiere.base.event.IEventTopics;
import org.adempiere.exceptions.DBException;
import org.adempiere.util.IReservationTracer;
import org.adempiere.util.IReservationTracerFactory;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MCash;
import org.compiere.model.MCashLine;
import org.compiere.model.MClient;
import org.compiere.model.MClientInfo;
import org.compiere.model.MCostDetail;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInventoryLineMA;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MProduct;
import org.compiere.model.MStorageOnHand;
import org.compiere.model.MStorageReservation;
import org.compiere.model.MTransaction;
import org.compiere.model.PO;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Util;
//import org.sysnova.callout.CreateMCostDetail;
//=================Shanzida 2025-11-05=============

public class MCashLineExt extends MCashLine {

	private static final long serialVersionUID = 1L;

	public MCashLineExt(Properties ctx, int C_Invoice_ID, String trxName) {
		super(ctx, C_Invoice_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MCashLineExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}
	
	public MCashLineExt (MCash cash)
	{
		this (cash.getCtx(), 0, cash.get_TrxName());
		setClientOrg(cash);
		setC_Cash_ID(cash.getC_Cash_ID());
		m_parent = cash;
	}	//	MCashLine

		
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
    
}