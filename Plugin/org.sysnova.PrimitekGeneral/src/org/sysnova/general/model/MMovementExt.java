package org.sysnova.general.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.MAcctSchema;
import org.compiere.model.MCostDetail;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.PO;
import org.compiere.model.ProductCost;
import org.compiere.process.DocAction;
import org.compiere.util.Env;
import org.sysnova.general.model.MOrderExt;

public class MMovementExt extends MMovement{

	private static final long serialVersionUID = 1L;

	public MMovementExt(Properties ctx, int M_Movement_ID, String trxName) {
		super(ctx, M_Movement_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MMovementExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}
	//
	public static final String COLUMNNAME_Ref_Movement_ID = "Ref_Movement_ID";
	public void setRef_Movement_ID (int Ref_Movement_ID)
	{
		if (Ref_Movement_ID < 1)
			set_Value (COLUMNNAME_Ref_Movement_ID, null);
		else
			set_Value (COLUMNNAME_Ref_Movement_ID, Integer.valueOf(Ref_Movement_ID));
	}
	public int getRef_Movement_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Ref_Movement_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	public String DOC_After_COMPLETE(MMovementExt movement, PO po) {
		MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(getCtx(), getAD_Client_ID());
		MAcctSchema as = acctschemas[0];
		MMovementLine[] lines = getLines(true);
		for (int i = 0; i < lines.length; i++)
		{
			MMovementLine line = lines[i];
			BigDecimal costs = null;
			//if (line.getM_Locator().getAD_Org_ID() != line.getM_LocatorTo().getAD_Org_ID())// block , we need cost details for same warehouse
			{
				String costingLevel = line.getProduct().getCostingLevel(as);
				if (!MAcctSchema.COSTINGLEVEL_Organization.equals(costingLevel))
					continue;
				//
				String description = line.getDescription();
				if (description == null)
					description = "";
				
				//	Cost Detail From
				int Ref_CostDetail_ID = 0;
				if (line.getReversalLine_ID() > 0 && line.get_ID() > line.getReversalLine_ID())
				{
					MCostDetail cd = MCostDetail.getMovement(as, line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
							line.getReversalLine_ID(), 0, true, get_TrxName());
					if (cd != null)
						Ref_CostDetail_ID = cd.getM_CostDetail_ID();
				}
				//////////////////////////////////////////////////////////////////////////////////////////
				
				MCostDetail cd=null;
				if(isReversal() && line.getReversalLine_ID()>0){
					cd = MCostDetail.get (Env.getCtx(), "M_MovementLine_ID=?",
							line.getReversalLine_ID(), line.getM_AttributeSetInstanceTo_ID(),
							as.getC_AcctSchema_ID(), line.get_TrxName());
				}
				if (cd != null)
					costs = (cd.getAmt().abs()).negate();//cd.getAmt().negate();  ////---Ayesha for reverse issue --- 19 oct 2020

				if(costs==null || costs.signum()==0){
					ProductCost pc = new ProductCost (getCtx(),
							line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(), line.get_TrxName());
					pc.setQty(line.getMovementQty());
					costs = pc.getProductCosts(as, line.getAD_Org_ID(), as.getCostingMethod(), 0,true);;
				}
				//////////////////////////////////////////////////////////////////////////////////////////////////////////

				if (!MCostDetail.createMovement(as, line.getM_Locator().getAD_Org_ID(), 	//	locator org
					line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
					line.get_ID(), 0,
					costs.negate(), line.getMovementQty().negate(), true,
					description + "(|->)", line.getM_Movement().getMovementDate(), Ref_CostDetail_ID, get_TrxName()))
				{
					String retValue = "Failed to create cost detail record - " + as.getName();
					m_processMsg = retValue;
					return DocAction.STATUS_Invalid;
				}
				
				//	Cost Detail To
				Ref_CostDetail_ID = 0;
				if (line.getReversalLine_ID() > 0 && line.get_ID() > line.getReversalLine_ID())
				{
					MCostDetail cd1 = MCostDetail.getMovement(as, line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
							line.getReversalLine_ID(), 0, false, get_TrxName());
					if (cd1 != null)
						Ref_CostDetail_ID = cd1.getM_CostDetail_ID();
				}
				if (!MCostDetail.createMovement(as, line.getM_LocatorTo().getAD_Org_ID(),	//	locator org
					line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
					line.get_ID(), 0,
					costs, line.getMovementQty(), false,
					description + "(|<-)", line.getM_Movement().getMovementDate(), Ref_CostDetail_ID, get_TrxName()))
				{
					String retValue = "Failed to create cost detail record - " + as.getName();
					m_processMsg = retValue;
					return DocAction.STATUS_Invalid;
				}
			}
		}
		return null;
		
	}
	
	//

}
