package org.sysnova.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.compiere.model.I_M_ProductionPlan;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MClientInfo;
import org.compiere.model.MCostDetail;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MMovementLineMA;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MProduction;
import org.compiere.model.MProductionLine;
import org.compiere.model.MProductionPlan;
import org.compiere.model.ModelValidationEngine;
import org.compiere.model.ModelValidator;
import org.compiere.model.PO;
import org.compiere.model.ProductCost;
import org.compiere.model.Query;
import org.compiere.model.X_M_ProductionLine;
import org.compiere.process.DocAction;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.compiere.util.Util;
import org.sysnova.callout.CreateMCostDetail;

@org.adempiere.base.Model(table = MProduction.Table_Name)
public class MProductionExt extends MProduction {

	public MProductionExt(Properties ctx, int M_Production_ID, String trxName) {
		super(ctx, M_Production_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MProductionExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	@Override
	public String prepareIt() {
		// if no end product exists then allow it
		boolean isEndProductFound = false;

		String sql = "Select max(line) from m_productionline mpl where mpl.M_Production_ID=" + getM_Production_ID()
				+ " and mpl.isActive ='Y' ";
		int rec_ID = DB.getSQLValue(get_TrxName(), sql);

		if (rec_ID > 0) {
			setIsCreated("Y");

			// if no end product
			MProductionLine[] lines = getLines();
			for (MProductionLine line : lines) {
				if (line.isEndProduct()) {
					isEndProductFound = true;
					break;
				}
			}

			// create one
			if (!isEndProductFound) {
				
				GeneralQuery gq = new GeneralQuery();
				BigDecimal iocprice  = gq.getIOCPrice(getM_Product_ID(), getMovementDate());
				
				MProductionLine pline = new MProductionLine(this);
				pline.setM_Product_ID(getM_Product_ID());
				pline.setMovementQty(getProductionQty());
				pline.setIsEndProduct(true);
				pline.setLine(rec_ID + 10);
				pline.setM_Locator_ID(getM_Locator_ID());
				
				pline.set_ValueOfColumn("IOC_Price", iocprice);

				if (!pline.save()) {
					m_processMsg = "End Product Not saved";
					return DocAction.STATUS_Invalid;
				}
			}
		}

		return super.prepareIt();

	}

	@Override
	protected String isBom(int M_Product_ID) {
		/*
		 * String bom = DB.getSQLValueString(get_TrxName(),
		 * "SELECT isbom FROM M_Product WHERE M_Product_ID = ?", M_Product_ID); if
		 * ("N".compareTo(bom) == 0) { return
		 * "Attempt to create product line for Non Bill Of Materials"; } int materials =
		 * DB.getSQLValue(get_TrxName(),
		 * "SELECT count(bl.PP_Product_BOMLine_ID) FROM PP_Product_BOMLine bl JOIN PP_Product_BOM b ON b.PP_Product_BOM_ID = bl.PP_Product_BOM_ID WHERE b.M_Product_ID = ? "
		 * +
		 * " AND bl.IsActive='Y' AND b.IsActive='Y' AND b.BOMType='A' AND b.BOMUse='A' "
		 * , M_Product_ID ); if (materials == 0) { return
		 * "Attempt to create product line for Bill Of Materials with no BOM Components"
		 * ; }
		 */
		return null;
	}

	/**
	 * After Save
	 * 
	 * @param newRecord new
	 * @param success   success
	 * @return success
	 */
	@Override
	protected boolean afterSave(boolean newRecord, boolean success) {

		super.afterSave(newRecord, success);

		if (newRecord) {
			boolean isCreatedlines = false;
			String sql = null;
			int consumptionM_Locator_ID = 0;
			if (getC_DocType().getDocBaseType().compareTo(MDocTypeExt.DOCBASETYPE_MaterialProduction) == 0) {// for issue receive
				consumptionM_Locator_ID=getM_Locator_ID();
			}
			else {
				sql = "SELECT M_Locator_ID from M_Locator where AD_Client_ID=  " + getAD_Client_ID()
				+ " and M_Warehouse_ID = (select M_Warehouse_ID from T_BINSetup where AD_Org_ID =" + getAD_Org_ID()
				+ " and isactive ='Y' fetch first row only )";
				consumptionM_Locator_ID = DB.getSQLValue(get_TrxName(), sql);
			}
			

			// create data from IOC
			int T_IOC_ID = 0;
			sql = "Select T_IOC_ID from T_IOC where AD_Org_ID = " + getAD_Org_ID() + "" + " and m_product_ID = "
					+ getM_Product_ID() + " and ValidFrom::date <= '" + getMovementDate() + "'::date "
					+ " order by  ValidFrom::date desc " + " fetch first row only ";
			T_IOC_ID = DB.getSQLValue(get_TrxName(), sql);

			isCreatedlines = createLinesFromIOC(T_IOC_ID, consumptionM_Locator_ID);
			if (!isCreatedlines) {

				if (T_IOC_ID > 0) {
					m_processMsg = "Line not saved from IOC.";
					return false;
				} else {
					// create data from BOM
					isCreatedlines = createLinesFromBOM(consumptionM_Locator_ID);
				}
			}
		}

		return true;
	} // afterSave

	private boolean createLinesFromIOC(int T_IOC_ID, int consumptionM_Locator_ID) {

		boolean isCreated = false;

		MIOC ioc = new MIOC(Env.getCtx(), T_IOC_ID, get_TrxName());

		MIOCLine[] iocLines = ioc.getconsumptionLines();
		BigDecimal finalQty = Env.ZERO;
		int line = 10;
		for (MIOCLine iocline : iocLines) {

			if(iocline.getTotalQty() != null && iocline.getTotalQty().compareTo(Env.ZERO) == 1) {
				finalQty = iocline.getTotalQty().multiply(getProductionQty()); // with wastage Qty
			}else {
				finalQty = iocline.getTotalAmt().multiply(getProductionQty()); // for service related 
				System.out.println("iocline.getTotalAmt() "+iocline.getTotalAmt());
			}
			
			MProductionLine issueline = new MProductionLine(this);
			issueline.setM_Product_ID(iocline.getM_Product_ID());
			issueline.setPlannedQty(finalQty); // with wastage Qty
			issueline.setQtyUsed(finalQty); // with wastage Qty
			issueline.setIsEndProduct(false);
			issueline.setM_Locator_ID(consumptionM_Locator_ID);
			issueline.setLine(line);
			if (!issueline.save()) {
				isCreated = false;
			} else {
				isCreated = true;
				line+=10;
			}
		}

		return isCreated;
	}

	private boolean createLinesFromBOM(int consumptionM_Locator_ID) {
		boolean isCreated = false;
		ArrayList BOMproductList = new ArrayList();
		// pick from BOM
		String sql = "select" + "	ppb2.m_product_id consume_ID"
				+ "	,coalesce((select coalesce (mc.currentcostprice,0)+coalesce(mc.currentcostpricell ,0) from m_cost mc"
				+ "		where m_product_id = ppb2.m_product_id and m_costelement_id = 1000001 and mc.ad_client_id =  "
				+ getAD_Client_ID() + "		and mc.ad_org_id = " + getAD_Org_ID() + "),0) ucost, ppb2.qtybom " + " from"
				+ "	pp_product_bom ppb"
				+ "	join pp_product_bomline ppb2 on (ppb2.pp_product_bom_id = ppb.pp_product_bom_id )" + " where"
				+ "	ppb.m_product_id = " + getM_Product_ID();

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector bline = new Vector();
				bline.add(rs.getInt(1)); // product_ID
				bline.add(rs.getBigDecimal(2)); // cost
				bline.add(rs.getBigDecimal(3)); // qty
				BOMproductList.add(bline);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		int material_M_Product_ID = 0;
		BigDecimal pcost = Env.ZERO;
		BigDecimal pQty = Env.ZERO;
		BigDecimal finalQty = Env.ZERO;
		int line = 10;
		for (int i = 0; i < BOMproductList.size(); i++) {
			Vector bomline = (Vector) BOMproductList.get(i);
			material_M_Product_ID = (Integer) bomline.get(0);
			pcost = (BigDecimal) bomline.get(1);
			pQty = (BigDecimal) bomline.get(2);
			finalQty = pQty.multiply(getProductionQty());

			MProductionLine issueline = new MProductionLine(this);
			issueline.setM_Product_ID(material_M_Product_ID);
			issueline.setPlannedQty(finalQty); // with wastage Qty
			issueline.setQtyUsed(finalQty); // with wastage Qty
			issueline.setIsEndProduct(false);
			issueline.setM_Locator_ID(consumptionM_Locator_ID);
			issueline.setLine(line);
			if (!issueline.save()) {
				isCreated = false;
			} else {
				isCreated = true;
				line += 10;
			}
		}

		if (BOMproductList.size() > 0 && !isCreated) {
			m_processMsg = " Line not saved from BOM";
		}

		return isCreated;
	}
	public String dOC_AFTER_COMPLETE(MProduction production, PO po) {
		MClientInfo m_clientInfo = MClientInfo.get(getCtx(), getAD_Client_ID(), po.get_TrxName());
		MAcctSchema as = new MAcctSchema(getCtx(), m_clientInfo.getC_AcctSchema1_ID(), get_TrxName());
		MProductionLine[] lines  = production.getLines();
		BigDecimal costs = null;
		for (int i = 0; i < lines.length; i++) {
			MProductionLine line = new MProductionLine(Env.getCtx(), lines[i].get_ID(), po.get_TrxName());
			MProduct product = (MProduct) line.getM_Product();
			String CostingLevel = product.getCostingLevel(as);
			String costingMethod = product.getCostingMethod(as);
			costs = Env.ZERO;
			int parentEndProduct = production.isUseProductionPlan()?line.getM_ProductionPlan().getM_Product_ID():line.getM_Production().getM_Product_ID();
			if (line.getM_Product_ID() != parentEndProduct){
				if(product.isItem()) {
					costs = MCostDetailExt.getProductCosts(as, line.getAD_Org_ID(), true,
							"M_ProductionLine_ID=? ", line.getM_Product_ID(),
							line.getM_AttributeSetInstance_ID(), po.get_TrxName(), line.getMovementQty());
				}
				else {
					costs=line.getMovementQty();// for per service Price 1 taka
				}
				
			}
			else {
				String sql = " Select isiocrate from T_BINSetup where isactive ='Y' and AD_Org_ID="
						+ production.getAD_Org_ID();
				String  isiocrate= DB.getSQLValueString(po.get_TrxName(), sql);
				if(isiocrate.compareTo("Y")==0) {
					costs=(BigDecimal)line.get_Value("IOC_Price");
					if(costs.signum()!=1) {
						if(product.isSold()) {
							return "Input Output Coefficient Declaration Price Not Found. Product: "+product.getName();
						}
					}
					if(costs.signum()!=1) {// get price form Consume product. Specially semi finished goods
						for (int ii = 0; ii < lines.length; ii++)
						{
							X_M_ProductionLine bomProLine = new X_M_ProductionLine(Env.getCtx(), lines[ii].get_ID(), po.get_TrxName());
							int parentEndProd = production.isUseProductionPlan()?bomProLine.getM_ProductionPlan().getM_Product_ID():bomProLine.getM_Production().getM_Product_ID();
							if (bomProLine.getM_Product_ID() != parentEndProd) {
								MCostDetail cd0 = MCostDetail.get (as.getCtx(), "M_ProductionLine_ID=?",
										bomProLine.get_ID(), bomProLine.getM_AttributeSetInstance_ID(), as.getC_AcctSchema_ID(), po.get_TrxName());
								if (cd0 != null) 
								{
									costs = costs.add(cd0.getAmt().negate());
								} 
								else 
								{
									return "Failed to found cost detail record. Product: "+bomProLine.getM_Product().getName();
								}
							}
						}
					}
				}
				else {
					for (int ii = 0; ii < lines.length; ii++)
					{
						X_M_ProductionLine bomProLine = new X_M_ProductionLine(Env.getCtx(), lines[ii].get_ID(), po.get_TrxName());
						int parentEndProd = production.isUseProductionPlan()?bomProLine.getM_ProductionPlan().getM_Product_ID():bomProLine.getM_Production().getM_Product_ID();
						if (bomProLine.getM_Product_ID() != parentEndProd) {
							MCostDetail cd0 = MCostDetail.get (as.getCtx(), "M_ProductionLine_ID=?",
									bomProLine.get_ID(), bomProLine.getM_AttributeSetInstance_ID(), as.getC_AcctSchema_ID(), po.get_TrxName());
							if (cd0 != null) 
							{
								costs = costs.add(cd0.getAmt().negate());
							} 
							else {
								return "Failed to found cost detail record. Product: "+bomProLine.getM_Product().getName();
							}
						}
					}
				}
			}
			if(product.isSold()) {
				String sql = " Select coalesce(iocvalidation,0) from T_BINSetup where isactive ='Y' and AD_Org_ID="
						+ production.getAD_Org_ID();
				BigDecimal percentage = DB.getSQLValueBD(get_TrxName(), sql);
				sql = " Select IOC_Vali_Mandatory from T_BINSetup where isactive ='Y' and AD_Org_ID="
						+ production.getAD_Org_ID();
				String IOC_Vali_Mandatory = DB.getSQLValueString(get_TrxName(), sql);
				
				
				if(costs.signum()==1 && percentage.compareTo(Env.ZERO)==1) {
					sql = "Select coalesce(totalprice+totalconsprice,0) from T_IOC where AD_Org_ID = " + getAD_Org_ID() + "" + " and m_product_ID = "
							+ getM_Product_ID() + " and ValidFrom::date <= '" + getMovementDate() + "'::date "
							+ " order by  ValidFrom::date desc " + " fetch first row only ";
					BigDecimal iocAmt = DB.getSQLValueBD(get_TrxName(), sql);
					iocAmt=iocAmt.multiply(getProductionQty());
					
					BigDecimal percentageValue = costs.multiply(percentage).divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);
			        BigDecimal lowerBound = costs.subtract(percentageValue);
			        BigDecimal upperBound = costs.add(percentageValue);

			        if (iocAmt.compareTo(lowerBound) >= 0 && iocAmt.compareTo(upperBound) <= 0) {
			        	
			        }
			        else {
			        	 if (iocAmt.compareTo(lowerBound) < 0) {
			        		 if(IOC_Vali_Mandatory.compareTo("E")==0) {
			        			 return "The production cost differs from the IOCprice by Less than "+percentage+" %."
				        				 + "IOC Price: "+iocAmt.setScale(2, RoundingMode.HALF_UP)+" And production cost: "+costs.setScale(2, RoundingMode.HALF_UP);
			 				}else {
			 					log.saveWarning("Warning", "The production cost differs from the IOCprice by Less than "+percentage+" %."
				        				 + "IOC Price: "+iocAmt.setScale(2, RoundingMode.HALF_UP)+" And production cost: "+costs.setScale(2, RoundingMode.HALF_UP));
			 				}
			        	 }
			        	 else {
			        		 if(IOC_Vali_Mandatory.compareTo("E")==0) {
			        			 return "The production cost differs from the IOCprice by more than "+percentage+" %."
					        		 		+ "IOC Price: "+iocAmt.setScale(2, RoundingMode.HALF_UP)+" And production cost: "+costs.setScale(2, RoundingMode.HALF_UP);
			        		 }
			        		 else {
			        			 log.saveWarning("Warning",  "The production cost differs from the IOCprice by more than "+percentage+" %."
					        		 		+ "IOC Price: "+iocAmt.setScale(2, RoundingMode.HALF_UP)+" And production cost: "+costs.setScale(2, RoundingMode.HALF_UP));
			        			 
			        		 }
			        	 }
			        }
				}
			}
			String description = line.getDescription();
			if (description == null)
				description = "";
			CreateMCostDetail ccd = new CreateMCostDetail();
			String retValue = ccd.createProductionCostDetail(as, line, production.getMovementDate(), po.get_TrxName(),
					costs, description);
			if (retValue.compareTo("@OK@") != 0) {
				return retValue;
			}
		}

		return null;
	}
	
	
}
