package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Properties;

import org.adempiere.base.Core;
import org.adempiere.base.event.IEventTopics;
import org.adempiere.exceptions.DBException;
import org.adempiere.util.IReservationTracer;
import org.adempiere.util.IReservationTracerFactory;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MClientInfo;
import org.compiere.model.MCostDetail;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MMovementLineMA;
import org.compiere.model.MProduct;
import org.compiere.model.MStorageOnHand;
import org.compiere.model.MStorageReservation;
import org.compiere.model.MTransaction;
import org.compiere.model.PO;
import org.compiere.model.ProductCost;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Util;
import org.sysnova.callout.CreateMCostDetail;

public class MMovementExt extends MMovement {

	private static final long serialVersionUID = 1L;

	public MMovementExt(Properties ctx, int C_Invoice_ID, String trxName) {
		super(ctx, C_Invoice_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MMovementExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	public String dOC_AFTER_COMPLETE(MMovementExt movement, PO po) {

		MClientInfo m_clientInfo = MClientInfo.get(getCtx(), getAD_Client_ID(), po.get_TrxName());
		MAcctSchema as = new MAcctSchema(getCtx(), m_clientInfo.getC_AcctSchema1_ID(), get_TrxName());
		MMovementLine[] lines = movement.getLines(false);
		BigDecimal costs = null;
		for (int i = 0; i < lines.length; i++) {
			MMovementLine line = new MMovementLine(Env.getCtx(), lines[i].get_ID(), po.get_TrxName());
			String costingLevel = line.getProduct().getCostingLevel(as);
			MProduct product = (MProduct) line.getProduct();
			costs = null;
			if (MAcctSchema.COSTINGLEVEL_BatchLot.equals(costingLevel)) {
				if (line.getM_AttributeSetInstance_ID() == 0) {
					MMovementLine mLine = line;
					MMovementLineMA mas[] = MMovementLineMA.get(getCtx(), mLine.get_ID(), po.get_TrxName());
					if (mas != null && mas.length > 0) {
						costs = BigDecimal.ZERO;
						for (int j = 0; j < mas.length; j++) {
							MMovementLineMA ma = mas[j];
							BigDecimal QtyMA = ma.getMovementQty();
							if (QtyMA.signum() != line.getMovementQty().signum())
								QtyMA = QtyMA.negate();
							ProductCost pc = MCostDetailExt.getProductCost(line.getM_Product_ID(),
									line.getM_AttributeSetInstance_ID(), po.get_TrxName());
							pc.setQty(QtyMA);
							pc.setM_M_AttributeSetInstance_ID(ma.getM_AttributeSetInstance_ID());
							BigDecimal maCosts = MCostDetailExt.getProductCosts(as, line.getAD_Org_ID(), true,
									"M_MovementLine_ID=? AND IsSOTrx='N'", line.getM_Product_ID(),
									line.getM_AttributeSetInstance_ID(), po.get_TrxName(), line.getMovementQty());

							costs = costs.add(maCosts);
						}
					}
				} else {
					costs = MCostDetailExt.getProductCosts(as, line.getAD_Org_ID(), true,
							"M_MovementLine_ID=? AND IsSOTrx='N'", line.getM_Product_ID(),
							line.getM_AttributeSetInstance_ID(), po.get_TrxName(), line.getMovementQty());
				}
			} else {
				// MZ Goodwill
				// if Inventory Move CostDetail exist then get Cost from Cost Detail
				costs = MCostDetailExt.getProductCosts(as, line.getAD_Org_ID(), true,
						"M_MovementLine_ID=? AND IsSOTrx='N'", line.getM_Product_ID(),
						line.getM_AttributeSetInstance_ID(), po.get_TrxName(), line.getMovementQty());
				// end MZ
			}
			if (!MAcctSchema.COSTINGLEVEL_Organization.equals(costingLevel))
				continue;
			//
			String description = line.getDescription();
			if (description == null)
				description = "";

			CreateMCostDetail ccd = new CreateMCostDetail();
			String retValue = ccd.createMovementCostDetail(as, line, movement.getMovementDate(), po.get_TrxName(),
					costs, description);
			if (retValue.compareTo("@OK@") != 0) {
				return retValue;
			}
		}
		return null;
	}

}