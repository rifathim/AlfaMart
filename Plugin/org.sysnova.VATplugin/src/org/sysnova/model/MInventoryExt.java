package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Properties;

import org.compiere.model.MAcctSchema;
import org.compiere.model.MClientInfo;
import org.compiere.model.MCostDetail;
import org.compiere.model.MDocType;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MInventoryLineMA;
import org.compiere.model.MMovementLine;
import org.compiere.model.MMovementLineMA;
import org.compiere.model.MProduct;
import org.compiere.model.PO;
import org.compiere.model.ProductCost;
import org.compiere.util.Env;
import org.sysnova.callout.CreateMCostDetail;

public class MInventoryExt extends MInventory {

	private static final long serialVersionUID = 1L;

	public MInventoryExt(Properties ctx, int M_Inventory_ID, String trxName) {
		super(ctx, M_Inventory_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MInventoryExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	/** Column name Ref_Invoice_ID */
	public static final String COLUMNNAME_Ref_Invoice_ID = "Ref_Invoice_ID";

	/**
	 * Set Charge.
	 * 
	 * @param Ref_Invoice_ID Additional document charges
	 */
	public void setRef_Invoice_ID(int Ref_Invoice_ID) {
		if (Ref_Invoice_ID < 1)
			set_Value(COLUMNNAME_Ref_Invoice_ID, null);
		else
			set_Value(COLUMNNAME_Ref_Invoice_ID, Integer.valueOf(Ref_Invoice_ID));
	}

	/**
	 * Get Charge.
	 * 
	 * @return Additional document charges
	 */
	public int getRef_Invoice_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_Ref_Invoice_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	public String dOC_AFTER_COMPLETE(MInventoryExt m_inventory, PO po) {

		MClientInfo m_clientInfo = MClientInfo.get(getCtx(), getAD_Client_ID(), po.get_TrxName());
		MAcctSchema as = new MAcctSchema(getCtx(), m_clientInfo.getC_AcctSchema1_ID(), get_TrxName());
		MInventoryLine[] lines = m_inventory.getLines(false);
		BigDecimal costs = null;
		MDocType dt = MDocType.get(m_inventory.getC_DocType_ID());
		String docSubTypeInv = dt.getDocSubTypeInv();
		HashMap<String, BigDecimal> costMap = new HashMap<String, BigDecimal>();
		for (int i = 0; i < lines.length; i++) {
			MInventoryLine line = new MInventoryLine(Env.getCtx(), lines[i].get_ID(), po.get_TrxName());
			String costingLevel = line.getProduct().getCostingLevel(as);
			MProduct product = (MProduct) line.getProduct();
			BigDecimal qtyDiff = Env.ZERO;
			if (MDocType.DOCSUBTYPEINV_InternalUseInventory.equals(docSubTypeInv))
				qtyDiff = line.getQtyInternalUse().negate();
			else if (MDocType.DOCSUBTYPEINV_PhysicalInventory.equals(docSubTypeInv))
				qtyDiff = line.getQtyCount().subtract(line.getQtyBook());
			costs = null;
			if (MAcctSchema.COSTINGLEVEL_BatchLot.equals(costingLevel)) {
				if (line.getM_AttributeSetInstance_ID() == 0) {
					MInventoryLineMA mas[] = MInventoryLineMA.get(getCtx(), line.get_ID(), po.get_TrxName());
					if (mas != null && mas.length > 0) {
						costs = BigDecimal.ZERO;
						for (int j = 0; j < mas.length; j++) {
							MInventoryLineMA ma = mas[j];
							BigDecimal QtyMA = ma.getMovementQty();
							ProductCost pc = MCostDetailExt.getProductCost(line.getM_Product_ID(),
									line.getM_AttributeSetInstance_ID(), po.get_TrxName());
							pc.setQty(QtyMA.negate());
							pc.setM_M_AttributeSetInstance_ID(ma.getM_AttributeSetInstance_ID());
							BigDecimal maCosts = MCostDetailExt.getProductCosts(as, line.getAD_Org_ID(), true,
									"M_InventoryLine_ID=? AND IsSOTrx='N'", line.getM_Product_ID(),
									line.getM_AttributeSetInstance_ID(), po.get_TrxName(), qtyDiff);
							costMap.put(line.get_ID() + "_" + ma.getM_AttributeSetInstance_ID(), maCosts);

							costs = costs.add(maCosts);
						}
					}
				} else {
					costs = MCostDetailExt.getProductCosts(as, line.getAD_Org_ID(), true,
							"M_InventoryLine_ID=? AND IsSOTrx='N'", line.getM_Product_ID(),
							line.getM_AttributeSetInstance_ID(), po.get_TrxName(), qtyDiff);
				}
			} else {
				costs = MCostDetailExt.getProductCosts(as, line.getAD_Org_ID(), true,
						"M_InventoryLine_ID=? AND IsSOTrx='N'", line.getM_Product_ID(),
						line.getM_AttributeSetInstance_ID(), po.get_TrxName(), qtyDiff);
			}
			if (!MAcctSchema.COSTINGLEVEL_Organization.equals(costingLevel))
				continue;
			//
			String description = line.getDescription();
			if (description == null)
				description = "";

			CreateMCostDetail ccd = new CreateMCostDetail();
			String retValue = ccd.createInventoryCostDetail(as, line, m_inventory.getMovementDate(), po.get_TrxName(),
					costs, description);
			if (retValue.compareTo("@OK@") != 0) {
				return retValue;
			}
		}
		return null;
	}

}
