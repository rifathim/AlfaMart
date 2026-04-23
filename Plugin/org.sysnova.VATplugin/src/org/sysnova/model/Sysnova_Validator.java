package org.sysnova.model;

import java.sql.Timestamp;

import org.adempiere.base.event.AbstractEventHandler;
import org.adempiere.base.event.IEventTopics;
import org.compiere.model.MInventory;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MMovement;
import org.compiere.model.MPriceListVersion;
import org.compiere.model.MProduct;
import org.compiere.model.MProductPrice;
import org.compiere.model.MProduction;
import org.compiere.model.PO;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.osgi.service.event.Event;

public class Sysnova_Validator extends AbstractEventHandler {

	/** Logger */
	private static CLogger log = CLogger.getCLogger(Sysnova_Validator.class);
	private int m_AD_Client_ID = 0;

	/**
	 * Initialize Validation
	 */
	@Override
	protected void initialize() {
		log.warning("");
		registerTableEvent(IEventTopics.PO_AFTER_NEW, MProduct.Table_Name);
		registerTableEvent(IEventTopics.PO_AFTER_NEW, MInvoice.Table_Name);
		registerTableEvent(IEventTopics.PO_AFTER_CHANGE, MInvoiceExt.Table_Name);
		registerTableEvent(IEventTopics.PO_AFTER_NEW, MInvoice.Table_Name);
		registerTableEvent(IEventTopics.DOC_AFTER_COMPLETE, MInvoice.Table_Name);
		
		registerTableEvent(IEventTopics.DOC_AFTER_COMPLETE, MProduction.Table_Name);
		registerTableEvent(IEventTopics.DOC_AFTER_COMPLETE, MInventory.Table_Name);
		registerTableEvent(IEventTopics.DOC_AFTER_COMPLETE, MMovement.Table_Name);
		registerTableEvent(IEventTopics.PO_AFTER_CHANGE, MInvoiceLine.Table_Name);
		registerTableEvent(IEventTopics.DOC_AFTER_COMPLETE, MPaymentInovice.Table_Name);

		registerEvent(IEventTopics.AFTER_LOGIN);
	}

	@Override
	protected void doHandleEvent(Event event) {
		String type = event.getTopic();

		PO po = getPO(event);
		log.info(po + " Type: " + type);
		String msg;

		// add Product in PriceList
		if (po instanceof MProduct && type.equals(IEventTopics.PO_AFTER_NEW)) {
			MProduct product = (MProduct) po;
			msg = addProductPriceList(product);
			if (msg != null)
				throw new RuntimeException(msg);
		}
		if (po instanceof MInvoice && type.equals(IEventTopics.PO_AFTER_CHANGE)
				||po instanceof MInvoice && type.equals(IEventTopics.PO_AFTER_NEW)
				) {
			MInvoiceExt invoice = new MInvoiceExt(Env.getCtx(), po.get_ID(), po.get_TrxName());
			msg = invoice.afterNew(invoice,po,type);
			if (msg != null)
				throw new RuntimeException(msg);
		}
		
		if (po instanceof MInvoiceLine && type.equals(IEventTopics.PO_AFTER_CHANGE))
			{
			MInvoiceLineExt invoiceLine = new MInvoiceLineExt(Env.getCtx(), po.get_ID(), po.get_TrxName());
			msg = invoiceLine.before_Save(invoiceLine,po,type);
			if (msg != null)
				throw new RuntimeException(msg);
		}
		
		if (po instanceof MInvoice && type.equals(IEventTopics.DOC_AFTER_COMPLETE)) {
			MInvoiceExt invoice = new MInvoiceExt(Env.getCtx(), po.get_ID(), po.get_TrxName());
			msg = invoice.dOC_AFTER_COMPLETE(invoice,po);
			if (msg != null)
				throw new RuntimeException(msg);
		}
		if (po instanceof MMovement && type.equals(IEventTopics.DOC_AFTER_COMPLETE)) {
			MMovementExt movement = new MMovementExt(Env.getCtx(), po.get_ID(), po.get_TrxName());
			msg = movement.dOC_AFTER_COMPLETE(movement,po);
			if (msg != null)
				throw new RuntimeException(msg);
		}
		if (po instanceof MProduction && type.equals(IEventTopics.DOC_AFTER_COMPLETE)) {
			MProductionExt production = new MProductionExt(Env.getCtx(), po.get_ID(), po.get_TrxName());
			msg = production.dOC_AFTER_COMPLETE(production,po);
			if (msg != null)
				throw new RuntimeException(msg);
		}
		if (po instanceof MInventory && type.equals(IEventTopics.DOC_AFTER_COMPLETE)) {
			MInventoryExt production = new MInventoryExt(Env.getCtx(), po.get_ID(), po.get_TrxName());
			msg = production.dOC_AFTER_COMPLETE(production,po);
			if (msg != null)
				throw new RuntimeException(msg);
		}
		// add mushok no after doc complete
		if (type.equals(IEventTopics.DOC_AFTER_COMPLETE)) {
			VATMushakNoGenerate  vatDocNo = new VATMushakNoGenerate();
			
			if(po.get_Table_ID() == MPaymentInovice.Table_ID) {
				msg = vatDocNo.setMushakNoBINWise(po);
			}else {
				msg = vatDocNo.setMushakNo(po);
			}
			if (msg != null)
				throw new RuntimeException(msg);
			//setMushokNo(po, type);
		}
	}

	private String addProductPriceList(MProduct product) {

		Timestamp now = new Timestamp(System.currentTimeMillis());
		m_AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "select M_PriceList_ID from  M_PriceList where name='Base Price List' and isActive='Y' "
				+ " and ad_client_id=" + m_AD_Client_ID;
		int M_PriceList_ID = DB.getSQLValue(null, sql);

		sql = "SELECT   M_PriceList_Version_ID from M_PriceList_Version where ad_client_id=" + m_AD_Client_ID
				+ " and M_priceList_ID = " + M_PriceList_ID
				+ " and validfrom =  (Select max(validfrom) from M_PriceList_Version where isActive='Y'"
				+ " and M_priceList_ID = " + M_PriceList_ID + " and validfrom <= '" + now + "'::date)";
		int M_PriceList_Version_ID = DB.getSQLValue(null, sql);

		if (M_PriceList_Version_ID > 0) {
			MPriceListVersion pricelistversion = new MPriceListVersion(Env.getCtx(), M_PriceList_Version_ID,
					product.get_TrxName());

			MProductPrice pp = new MProductPrice(pricelistversion, product.getM_Product_ID(), Env.ZERO, Env.ZERO,
					Env.ZERO);
			pp.setAD_Org_ID(0);
			if (!pp.save()) {
				return "Price list not saved";
			}
		}
		return null;
	}
	
	private void setMushokNo(PO po, String type) {
		int M_Warehouse_ID = po.get_ValueAsInt("M_Warehouse_ID");
		int C_DocType_ID = po.get_ValueAsInt("C_DocType_ID");
		System.out.println("M_Warehouse_ID " + M_Warehouse_ID + " C_DocType_ID " + C_DocType_ID);

	}



}
