package org.sysnova.general.model;

import java.sql.Timestamp;

import org.adempiere.base.event.AbstractEventHandler;
import org.adempiere.base.event.IEventTopics;
import org.compiere.model.MInventory;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MMovement;
import org.compiere.model.MOrder;
import org.compiere.model.MPriceListVersion;
import org.compiere.model.MProduct;
import org.compiere.model.MProductPrice;
import org.compiere.model.MProduction;
import org.compiere.model.PO;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.osgi.service.event.Event;
import org.sysnova.general.model.MOrderExt;

public class Sysnova_Validator extends AbstractEventHandler {

	/** Logger */
	private static CLogger log = CLogger.getCLogger(Sysnova_Validator.class);

	/**
	 * Initialize Validation
	 */
	@Override
	protected void initialize() {
		log.warning("");
		registerTableEvent(IEventTopics.DOC_BEFORE_COMPLETE, MOrderExt.Table_Name);
		registerTableEvent(IEventTopics.DOC_AFTER_COMPLETE, MMovementExt.Table_Name);
		registerTableEvent(IEventTopics.DOC_AFTER_COMPLETE, MInventoryExt.Table_Name);
		registerTableEvent(IEventTopics.DOC_BEFORE_COMPLETE, MInvoiceExt.Table_Name);

		registerEvent(IEventTopics.AFTER_LOGIN);
	}

	@Override
	protected void doHandleEvent(Event event) {
		String type = event.getTopic();

		PO po = getPO(event);
		log.info(po + " Type: " + type);
		String msg;

		
		if (po instanceof MOrderExt && type.equals(IEventTopics.DOC_BEFORE_COMPLETE)) {
			MOrderExt order = new MOrderExt(Env.getCtx(), po.get_ID(), po.get_TrxName());
			msg = order.DOC_BEFORE_COMPLETE(order,po);
			if (msg != null)
				throw new RuntimeException(msg);
		}
		
		if (po instanceof MMovementExt && type.equals(IEventTopics.DOC_AFTER_COMPLETE)) {
			MMovementExt Move = new MMovementExt(Env.getCtx(), po.get_ID(), po.get_TrxName());
			msg = Move.DOC_After_COMPLETE(Move,po);
			if (msg != null)
				throw new RuntimeException(msg);
		}
		
		if (po instanceof MInventoryExt && type.equals(IEventTopics.DOC_AFTER_COMPLETE)) {
			MInventoryExt Move = new MInventoryExt(Env.getCtx(), po.get_ID(), po.get_TrxName());
			msg = Move.DOC_After_COMPLETE(Move,po);
			if (msg != null)
				throw new RuntimeException(msg);
		}
		
		if (po instanceof MInvoiceExt && type.equals(IEventTopics.DOC_BEFORE_COMPLETE)) {
			MInvoiceExt Move = new MInvoiceExt(Env.getCtx(), po.get_ID(), po.get_TrxName());
			msg = Move.DOC_BEFORE_COMPLETE(Move,po);
			if (msg != null)
				throw new RuntimeException(msg);
		}
		
	}




}
