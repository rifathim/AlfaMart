package org.sysnova.callout;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

import org.compiere.model.MAcctSchema;
import org.compiere.model.MCostDetail;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MMovementLine;
import org.compiere.model.MProductionLine;
import org.compiere.util.Env;
import org.sysnova.model.MCostDetailExt;
import org.sysnova.model.MInvoiceExt;
import org.sysnova.model.MInvoiceLineExt;

public class CreateMCostDetail {

	public String createInvoiceCostDetail(MAcctSchema as,MInvoiceLineExt line, Timestamp MovementDate,String trxName) {
		MInvoiceExt invoiceExt = new MInvoiceExt(Env.getCtx(), line.getC_Invoice_ID(), trxName);
		BigDecimal cost=line.getQtyEntered().multiply(line.getPriceEntered());
		if(invoiceExt.isSOTrx()) {
			cost=cost.negate();
		}
		if (!MCostDetail.createInvoice(as, line.getAD_Org_ID(), line.getM_Product_ID(),
				line.getM_AttributeSetInstance_ID(), line.get_ID(), 0,
				cost, line.getQtyEntered(), line.getDescription(),
				trxName)) {
			return "Failed to create cost detail record [" + line.getM_Product().getValue() + "]";
		}
		int M_CostElement_ID=0;
		MCostDetailExt cd = (MCostDetailExt) MCostDetail.get (as.getCtx(), "C_InvoiceLine_ID=? ", 
				line.get_ID(), line.getM_AttributeSetInstance_ID(), as.getC_AcctSchema_ID(), trxName);
		cd.setMovementDate(MovementDate);
		if(!cd.save(trxName)) {
			return "Failed to Update cost detail record movementDate[" + line.getM_Product().getValue() + "]";
		}
		return "@OK@";
	}
	public String createAdjustedInvoiceCostDetail(MAcctSchema as,MInvoiceLineExt line, BigDecimal qty, BigDecimal amt,
			Timestamp MovementDate,String trxName) {
		if (!MCostDetail.createInvoice(as, line.getAD_Org_ID(), line.getM_Product_ID(),
				line.getM_AttributeSetInstance_ID(), line.get_ID(), 0,
				amt, qty, line.getDescription(),
				trxName)) {
			return "Failed to create cost detail record [" + line.getM_Product().getValue() + "]";
		}
		int M_CostElement_ID=0;
		MCostDetailExt cd = (MCostDetailExt) MCostDetail.get (as.getCtx(), "C_InvoiceLine_ID=? ", 
				line.get_ID(), line.getM_AttributeSetInstance_ID(), as.getC_AcctSchema_ID(), trxName);
		cd.setMovementDate(MovementDate);
		if(!cd.save(trxName)) {
			return "Failed to Update cost detail record movementDate[" + line.getM_Product().getValue() + "]";
		}
		return "@OK@";
	}
	public String createMovementCostDetail(MAcctSchema as,MMovementLine line, Timestamp MovementDate,String trxName,BigDecimal costs, String description) {
		
//		Cost Detail From
		if (!MCostDetail.createMovement(as, line.getAD_Org_ID(), 	//	locator org
			line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
			line.get_ID(), 0,
			costs.negate(), line.getMovementQty().negate(), true,
			description + "(|->)", trxName))
		{
			return "Failed to create cost detail record";
		}
		//	Cost Detail To
		if (!MCostDetail.createMovement(as, line.getAD_Org_ID(),	//	locator org
			line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
			line.get_ID(), 0,
			costs, line.getMovementQty(), false,
			description + "(|<-)", trxName))
		{
			return "Failed to create cost detail record";
		}
		int M_CostElement_ID=0;
		List<MCostDetail> cds = (List<MCostDetail>) MCostDetail.list (as.getCtx(), "M_MovementLine_ID=? ", 
				line.get_ID(), line.getM_AttributeSetInstance_ID(), as.getC_AcctSchema_ID(), trxName);
		for(MCostDetail cdd : cds) {
			MCostDetailExt cd=new MCostDetailExt(Env.getCtx(), cdd.get_ID(), trxName);
			cd.setMovementDate(MovementDate);
			if(!cd.save(trxName)) {
				return "Failed to Update cost detail record movementDate[" + line.getM_Product().getValue() + "]";
			}
		}
		return "@OK@";
	}
	public String createProductionCostDetail(MAcctSchema as, MProductionLine line, Timestamp MovementDate,String trxName,
			BigDecimal costs, String description) {
		
//		Cost Detail From
		if (!MCostDetail.createProduction(as, line.getAD_Org_ID(),//receive
				line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
				line.get_ID(), 0,
				costs, line.getMovementQty(),
				description, trxName))
			{
				return "Failed to create cost detail record";
			}
		MCostDetailExt cd = (MCostDetailExt) MCostDetail.get (as.getCtx(), "M_ProductionLine_ID=? ", 
				line.get_ID(), line.getM_AttributeSetInstance_ID(), as.getC_AcctSchema_ID(), trxName);
		cd.setMovementDate(MovementDate);
		if(!cd.save(trxName)) {
			return "Failed to Update cost detail record movementDate[" + line.getM_Product().getValue() + "]";
		}
		return "@OK@";
	}
	
	public String createInventoryCostDetail(MAcctSchema as, MInventoryLine line, Timestamp MovementDate,String trxName,
			BigDecimal costs, String description) {
		
		if (!MCostDetail.createInventory(as, line.getAD_Org_ID(),//receive
				line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
				line.get_ID(), 0,
				costs, line.getMovementQty(),
				description, trxName))
			{
				return "Failed to create cost detail record";
			}
		MCostDetailExt cd = (MCostDetailExt) MCostDetail.get (as.getCtx(), "M_InventoryLine_ID=? ", 
				line.get_ID(), line.getM_AttributeSetInstance_ID(), as.getC_AcctSchema_ID(), trxName);
		cd.setMovementDate(MovementDate);
		if(!cd.save(trxName)) {
			return "Failed to Update cost detail record movementDate[" + line.getM_Product().getValue() + "]";
		}
		return "@OK@";
	}
}
