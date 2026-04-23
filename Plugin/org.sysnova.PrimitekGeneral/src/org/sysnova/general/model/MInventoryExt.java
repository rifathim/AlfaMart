package org.sysnova.general.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.MAcctSchema;
import org.compiere.model.MCostDetail;
import org.compiere.model.MDocType;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.PO;
import org.compiere.model.ProductCost;
import org.compiere.process.DocAction;
import org.compiere.util.Env;
import org.compiere.util.Util;
import org.sysnova.general.model.MOrderExt;

public class MInventoryExt extends MInventory{

	private static final long serialVersionUID = 1L;

	public MInventoryExt(Properties ctx, int M_Movement_ID, String trxName) {
		super(ctx, M_Movement_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MInventoryExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}
	public static final String COLUMNNAME_C_BPartner_ID = "C_BPartner_ID";
	public void setC_BPartner_ID(int C_BPartner_ID) {
		if (C_BPartner_ID < 1) 
			set_Value (COLUMNNAME_C_BPartner_ID, null);
		else 
			set_Value (COLUMNNAME_C_BPartner_ID, Integer.valueOf(C_BPartner_ID));
			
	}
	public int getC_BPartner_ID() {
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BPartner_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	//
	public static final String COLUMNNAME_ReferenceNo = "ReferenceNo";
	public void setReferenceNo (String ReferenceNo)
	{
		set_Value (COLUMNNAME_ReferenceNo, ReferenceNo);
	}
	public String getReferenceNo () 
	{
		return (String)get_Value(COLUMNNAME_ReferenceNo);
	}
	//
	public static final String COLUMNNAME_T_AdjustmentReason_ID = "T_AdjustmentReason_ID";
	public void setT_AdjustmentReason_ID (int T_AdjustmentReason_ID)
	{
		if (T_AdjustmentReason_ID < 1)
			set_Value (COLUMNNAME_T_AdjustmentReason_ID, null);
		else
			set_Value (COLUMNNAME_T_AdjustmentReason_ID, Integer.valueOf(T_AdjustmentReason_ID));
	}
	public int getT_AdjustmentReason_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_AdjustmentReason_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	//
	public static final String COLUMNNAME_M_Requisition_ID = "M_Requisition_ID";
	public void setM_Requisition_ID (int M_Requisition_ID)
	{
		if (M_Requisition_ID < 1)
			set_ValueNoCheck (COLUMNNAME_M_Requisition_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_M_Requisition_ID, Integer.valueOf(M_Requisition_ID));
	}
	public int getM_Requisition_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Requisition_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	//
	
	
	public String DOC_After_COMPLETE(MInventoryExt movement, PO po) {
		MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), Env.getAD_Client_ID(Env.getCtx()));
		MAcctSchema as = acctschemas[0];
		MInventoryLine[] lines = getLines(true);
		BigDecimal costDetailAmt = null;
		String docSubTypeInv;
		for (MInventoryLine line : lines)
		{
			//MMovementLine line = lines[i];
			String costingLevel = line.getProduct().getCostingLevel(as);
			if (!MAcctSchema.COSTINGLEVEL_Organization.equals(costingLevel))
				continue;
			
			if (line.getQtyInternalUse().signum() != 0) {
				docSubTypeInv = MDocType.DOCSUBTYPEINV_InternalUseInventory;
			} else {
				docSubTypeInv = MDocType.DOCSUBTYPEINV_PhysicalInventory;
			}
			
			BigDecimal qtyDiff = Env.ZERO;
			BigDecimal amtDiff = Env.ZERO;
			if (MDocType.DOCSUBTYPEINV_InternalUseInventory.equals(docSubTypeInv))
				qtyDiff = line.getQtyInternalUse().negate();
			else if (MDocType.DOCSUBTYPEINV_PhysicalInventory.equals(docSubTypeInv))
				qtyDiff = line.getQtyCount().subtract(line.getQtyBook());
			
			if (qtyDiff.signum() == 0)
				continue;

			//	Cost Detail
			ProductCost pc = new ProductCost (getCtx(),
					line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(), line.get_TrxName());
			pc.setQty(qtyDiff);
			costDetailAmt = pc.getProductCosts(as, line.getAD_Org_ID(), as.getCostingMethod(), 0,true); 
			
			BigDecimal amt = costDetailAmt;
			int Ref_CostDetail_ID = 0;
			if (line.getReversalLine_ID() > 0 && line.get_ID() > line.getReversalLine_ID())
			{
				MCostDetail cd = MCostDetail.getInventory(as, line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
						line.getReversalLine_ID(), 0, line.get_TrxName());
				if (cd != null)
					Ref_CostDetail_ID = cd.getM_CostDetail_ID();
			}
			if (!MCostDetail.createInventory(as, line.getAD_Org_ID(),
				line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
				line.get_ID(), 0,
				amt, qtyDiff,
				line.getDescription(), line.getM_Inventory().getMovementDate(), Ref_CostDetail_ID, line.get_TrxName()))
			{
				String retValue = "Failed to create cost detail record - " + as.getName();
				m_processMsg = retValue;
				return DocAction.STATUS_Invalid;
			}
		}
		return null;
		
	}
	
	//

}
