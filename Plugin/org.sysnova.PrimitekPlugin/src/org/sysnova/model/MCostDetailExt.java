package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;

import org.compiere.model.I_M_CostDetail;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MCostDetail;
import org.compiere.model.MInvoice;
import org.compiere.model.PO;
import org.compiere.model.ProductCost;
import org.compiere.model.Query;
import org.compiere.util.Env;

public class MCostDetailExt extends MCostDetail{
	public MCostDetailExt(Properties ctx, int M_MovementLine_ID, String trxName) {
		super(ctx, M_MovementLine_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MCostDetailExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}
	public MCostDetailExt(MAcctSchema as, int AD_Org_ID, int M_Product_ID, int M_AttributeSetInstance_ID,
			int M_CostElement_ID, BigDecimal amt, BigDecimal qty, String description, String trxName) {
		super(as, AD_Org_ID, M_Product_ID, M_AttributeSetInstance_ID, M_CostElement_ID, amt, qty, description, trxName);
		// TODO Auto-generated constructor stub
	}
	
	public static final String COLUMNNAME_MovementDate = "MovementDate";

	public void setMovementDate(Timestamp MovementDate) {
		set_Value(COLUMNNAME_MovementDate, MovementDate);
	}

	private static final long serialVersionUID = 1L;
	public static ProductCost getProductCost( int M_Product_ID, int M_AttributeSetInstance_ID, String TrxName)
	{
		ProductCost	m_productCost = new ProductCost (Env.getCtx(), 
				M_Product_ID, M_AttributeSetInstance_ID, TrxName);
		return m_productCost;
	}	//	getProductCost
	public static BigDecimal getProductCosts (MAcctSchema as, int AD_Org_ID, boolean zeroCostsOK, String whereClause,
			int M_Product_ID, int M_AttributeSetInstance_ID, String TrxName, BigDecimal qty)
	{
		if (whereClause != null && !as.getCostingMethod().equals(MAcctSchema.COSTINGMETHOD_StandardCosting))
		{
			MCostDetail cd = MCostDetail.get (Env.getCtx(), whereClause, 
					0, M_AttributeSetInstance_ID, as.getC_AcctSchema_ID(), TrxName);
			if (cd != null)
			{
				BigDecimal amt = cd.getAmt();
				BigDecimal pcost = getProductCosts(as, AD_Org_ID, zeroCostsOK,M_Product_ID, M_AttributeSetInstance_ID, TrxName,qty);
				if (amt.signum() != 0 && pcost.signum() != 0 && amt.signum() != pcost.signum())
					return amt.negate();
				else
					return amt;
			}
		}
		return getProductCosts(as, AD_Org_ID, zeroCostsOK,M_Product_ID, M_AttributeSetInstance_ID, TrxName,qty);
	}   //  getProductCosts
	public static BigDecimal getProductCosts (MAcctSchema as, int AD_Org_ID, boolean zeroCostsOK
			,int M_Product_ID, int M_AttributeSetInstance_ID, String TrxName, BigDecimal qty)
	{
		ProductCost pc = getProductCost(M_Product_ID, M_AttributeSetInstance_ID, TrxName);
		pc.setQty(qty);
		int C_OrderLine_ID = 0;
		String costingMethod = null;
		BigDecimal costs = pc.getProductCosts(as, AD_Org_ID, costingMethod, 
			C_OrderLine_ID, zeroCostsOK);
		if (costs != null)
			return costs;
		return Env.ZERO;
	}   //  getProductCosts
	
	
}
