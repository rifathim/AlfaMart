package org.sysnova.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.compiere.acct.Doc;
import org.compiere.acct.DocLine_InOut;
import org.compiere.model.MAccount;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MClient;
import org.compiere.model.MClientInfo;
import org.compiere.model.MConversionRate;
import org.compiere.model.MCostDetail;
import org.compiere.model.MCurrency;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MMatchPO;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLandedCostAllocation;
import org.compiere.model.MOrderLine;
import org.compiere.model.MProduct;
import org.compiere.model.MTax;
import org.compiere.model.ProductCost;
import org.compiere.model.X_M_InOut;
import org.compiere.process.DocAction;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.compiere.util.Util;
import org.sysnova.general.model.MOrderLineExt;

public class MInOutExt extends MInOut {

	private static final long serialVersionUID = 1L;

	public MInOutExt(Properties ctx, int M_InOut_ID, String trxName) {
		super(ctx, M_InOut_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MInOutExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	//
	@Override
	public String completeIt() {

		/**
		 * Rifat added 12 jun 2022 TDS/VDS for Service/ product code Mail: Product,
		 * Fixed asset and service TDS and VDS Automation Process for KFG and KFIL.
		 */
		MInOutLine[] lines = getLines(false);
		for (int lineIndex = 0; lineIndex < lines.length; lineIndex++) {
			MInOutLine sLine = lines[lineIndex];
			MProduct product = sLine.getProduct();
			MOrderLineExt oLine = null;
			MOrder mOrde = null;
			if (sLine.getC_OrderLine_ID() != 0) {
				oLine = new MOrderLineExt(getCtx(), sLine.getC_OrderLine_ID(), get_TrxName());
			} else {
				continue;
			}

			if (!isSOTrx()) {

				int TDSCount = 0;
				int VDSCount = 0;
				boolean TDSexempted = oLine.getTDSexempted();
				boolean TDSIncluding = oLine.getTDSIncluding();
				boolean TDSexcluding = oLine.getTDSexcluding();
				if (TDSIncluding) {

					TDSCount++;
				}
				if (TDSexcluding) {

					TDSCount++;
				}
				if (TDSCount == 1) {
					if (oLine.getM_Product_ID() != 0) {
						boolean isTDS = findProductTDS(oLine.getM_Product_ID());
						if (!isTDS) {
							MProduct m_prod = MProduct.get(getCtx(), oLine.getM_Product_ID());
							String retValue = "TDS Not Setup In This Product: " + m_prod.getValue() + "-"
									+ m_prod.getName() + "." + " Line: " + oLine.getLine();
							m_processMsg = retValue;
							return DocAction.STATUS_Invalid;
						}
					}
				}
				if (TDSexempted) {
					TDSCount++;
				}

				if (TDSCount == 0) {
					MProduct m_prod = MProduct.get(getCtx(), oLine.getM_Product_ID());
					String retValue = "TDS Not Selected In Purchase OrderLine For  This Product: " + m_prod.getValue()
							+ "-" + m_prod.getName() + "." + " Line: " + oLine.getLine();
					m_processMsg = retValue;
					return DocAction.STATUS_Invalid;
				} else if (TDSCount > 1) {
					MProduct m_prod = MProduct.get(getCtx(), oLine.getM_Product_ID());
					String retValue = "Multiple TDS Selection Not Allowed In Purchase OrderLine For  This Product: "
							+ m_prod.getValue() + "-" + m_prod.getName() + "." + " Line: " + oLine.getLine();
					m_processMsg = retValue;
					return DocAction.STATUS_Invalid;
				}

				boolean VDSexcluding = oLine.getVDSexcluding();
				boolean VDSexempted = oLine.getVDSexempted();
				boolean VDSIncluding = oLine.getVDSIncluding();
				if (VDSexcluding) {
					VDSCount++;
				}
				if (VDSIncluding) {
					VDSCount++;
				}
				if (VDSCount == 1) {
					if (oLine.getM_Product_ID() != 0) {
						String VatRate = oLine.getVATRate();
						BigDecimal vatrate = Env.ZERO;
						try {
							vatrate = new BigDecimal("" + VatRate);
						} catch (Exception e) {
							MProduct m_prod = MProduct.get(getCtx(), oLine.getM_Product_ID());
							String retValue = "VAT Rate Not Selected In Purchase OrderLine For  This Product: "
									+ m_prod.getValue() + "-" + m_prod.getName() + "." + " Line: " + oLine.getLine();
							m_processMsg = retValue;
							return DocAction.STATUS_Invalid;
						}
					}
				}
				if (VDSexempted) {
					VDSCount++;
				}
				if (VDSCount == 0) {
					MProduct m_prod = MProduct.get(getCtx(), oLine.getM_Product_ID());
					String retValue = "VDS Not Selected In Purchase OrderLine For  This Product: " + m_prod.getValue()
							+ "-" + m_prod.getName() + "." + " Line: " + oLine.getLine();
					m_processMsg = retValue;
					return DocAction.STATUS_Invalid;
				} else if (VDSCount > 1) {
					MProduct m_prod = MProduct.get(getCtx(), oLine.getM_Product_ID());
					String retValue = "Multiple VDS Selection Not Allowed In Purchase OrderLine For  This Product: "
							+ m_prod.getValue() + "-" + m_prod.getName() + "." + " Line: " + oLine.getLine();
					m_processMsg = retValue;
					return DocAction.STATUS_Invalid;
				}
			}
		}

		String status = super.completeIt();

		// create cost details
		// MInOutLine[] lines = getLines(false);
		
		

		for (int lineIndex = 0; lineIndex < lines.length; lineIndex++) {

			MInOutLine m_ioLine = lines[lineIndex];
			MClientInfo info = MClientInfo.get(getCtx(), getAD_Client_ID(), get_TrxName());
			MAcctSchema as = info.getMAcctSchema1();
			String MovementType = getMovementType();
			BigDecimal Qty = m_ioLine.getMovementQty();
			if (MovementType.charAt(1) == '-') // C- Customer Shipment - V- Vendor Return
				Qty = Qty.negate();
			//MMatchPO[] mMatchPOs = MMatchPO.get(getCtx(), m_ioLine.getM_InOutLine_ID(), get_TrxName());
			//MMatchPO mMatchPO = mMatchPOs[0]; 
			//
			/*
			 * String msg = createCostDetail(sLine, sLine.getM_AttributeSetInstance_ID(),
			 * Qty); if (msg != null && msg.trim().length() > 0) { m_processMsg = msg;
			 * return DocAction.STATUS_Invalid; }
			 */
			if (m_ioLine != null && m_ioLine.getM_InOutLine_ID() > 0 && m_ioLine != null
					&& m_ioLine.getC_OrderLine_ID() > 0) {
				
				//
				MMatchPO[] mMatchPOs = MMatchPO.get(getCtx(), m_ioLine.getM_InOutLine_ID(), get_TrxName());
				MMatchPO mMatchPO = mMatchPOs[0]; 
				//
				MInOut inOut = m_ioLine.getParent();
				MOrderLine m_oLine = new MOrderLine(getCtx(), m_ioLine.getC_OrderLine_ID(), get_TrxName());
				boolean isReturnTrx = inOut.getMovementType().equals(X_M_InOut.MOVEMENTTYPE_VendorReturns);
				BigDecimal poCost = m_oLine.getPriceActual();
				
				MMatchPO[] mPO = MMatchPO.getOrderLine(getCtx(), m_ioLine.getC_OrderLine_ID(), get_TrxName());
				BigDecimal tQty = Env.ZERO;
				BigDecimal tAmt = Env.ZERO;
				for (int i = 0; i < mPO.length; i++) 
				{

					if (mPO[i].getM_AttributeSetInstance_ID() == mMatchPO.getM_AttributeSetInstance_ID()
						&& mPO[i].getM_MatchPO_ID() != mMatchPO.getM_MatchPO_ID()
						&& mPO[i].getDateAcct().compareTo(mMatchPO.getDateAcct()) == 0)
					{
						BigDecimal qty = (isReturnTrx ? mPO[i].getQty().negate() : mPO[i].getQty());
						BigDecimal orderCost = BigDecimal.ZERO;
						if (mPO[i].getM_InOutLine_ID() > 0)
						{
							tQty = tQty.add(qty);
							//IDEMPIERE-3742  Wrong product cost for partial MR
							if (m_oLine.getC_Currency_ID() != as.getC_Currency_ID())
							{
								MOrder order = m_oLine.getParent();
								MProduct product = new MProduct(getCtx(), m_oLine.getM_Product_ID(), get_TrxName());
								if(MAcctSchema.COSTINGMETHOD_AveragePO.equals(product.getCostingMethod(as))) 
								{
									orderCost = mPO[i].getM_InOutLine().getC_OrderLine().getPriceActual();
									Timestamp dateAcct = mPO[i].getM_InOutLine().getM_InOut().getDateAcct();
									BigDecimal rate = MConversionRate.getRate(
										order.getC_Currency_ID(), as.getC_Currency_ID(),
										dateAcct, order.getC_ConversionType_ID(),
										m_oLine.getAD_Client_ID(), m_oLine.getAD_Org_ID());

									if (rate == null)
									{
										String retValue = "Purchase Order not convertible - " + as.getName();
										m_processMsg = retValue;
										return DocAction.STATUS_Invalid;
									}
										orderCost = orderCost.multiply(rate);
										tAmt = tAmt.add(orderCost.multiply(qty));

								} else {
									tAmt = tAmt.add(poCost.multiply(qty));
								}
							}  //IDEMPIERE-3742  Wrong product cost for partial MR
							else {
								tAmt = tAmt.add(poCost.multiply(qty));
							}
						}
					}
				}
				poCost = poCost.multiply(mMatchPO.getQty());			//	Delivered so far
				tAmt = tAmt.add(isReturnTrx ? poCost.negate() : poCost);
				tQty = tQty.add(isReturnTrx ? mMatchPO.getQty().negate() : mMatchPO.getQty());
				
//				if (mMatchPO.isReversal()) 
//				{
//					String error = createLandedCostAdjustments(as, landedCostMap, mMatchPO, tQty);
//					if (!Util.isEmpty(error))
//						return error;
//				}
				
				if (tAmt.scale() > as.getCostingPrecision())
					tAmt = tAmt.setScale(as.getCostingPrecision(), RoundingMode.HALF_UP);
				int Ref_CostDetail_ID = 0;
				if (mMatchPO.getReversal_ID() > 0 && mMatchPO.get_ID() > mMatchPO.getReversal_ID())
				{
					MCostDetail cd = MCostDetail.getOrder(as, mMatchPO.getM_Product_ID(), mMatchPO.getM_AttributeSetInstance_ID(),
							mMatchPO.getReversal().getC_OrderLine_ID(), 0, mMatchPO.getReversal().getDateAcct(), get_TrxName());
					if (cd != null)
						Ref_CostDetail_ID = cd.getM_CostDetail_ID();
				}
				// Set Total Amount and Total Quantity from Matched PO
				if (!MCostDetail.createOrder(as, m_oLine.getAD_Org_ID(), 
						mMatchPO.getM_Product_ID(), mMatchPO.getM_AttributeSetInstance_ID(),
						m_oLine.getC_OrderLine_ID(), 0,		//	no cost element
						tAmt, tQty,			//	Delivered
						m_oLine.getDescription(), getDateAcct(), Ref_CostDetail_ID, get_TrxName()))
				{
					return "SaveError";
				}
				
//				if (!mMatchPO.isReversal())
//				{
//					String error = createLandedCostAdjustments(as, landedCostMap, mMatchPO, tQty);
//					if (!Util.isEmpty(error))
//						return error;
//				}

			}
		}

		return status;
		//
	}

	private String createCostDetail(MInOutLine line, int M_AttributeSetInstance_ID, BigDecimal qty) {

		if (getC_DocType().getDocBaseType().equals(Doc.DOCTYPE_MatReceipt) && !isSOTrx()) {
			m_Reversal_ID = getReversal_ID();
			MClient client = MClient.get(getCtx(), Env.getAD_Client_ID(Env.getCtx()));
			MAcctSchema as = client.getAcctSchema();
			int C_Currency_ID = as.getC_Currency_ID();
			MProduct product = line.getProduct();
			MOrderLine orderLine = null;

			ArrayList provisionAmtLine = new ArrayList();

			//
			ProductCost pc = new ProductCost(Env.getCtx(), line.getM_Product_ID(), M_AttributeSetInstance_ID,
					line.get_TrxName());
			pc.setQty(qty);
			//
			BigDecimal costs = null;

			MCostDetail cd = null;
			if (isReversal() && line.getReversalLine_ID() > 0) {
				cd = MCostDetail.get(Env.getCtx(), "M_InOutLine_ID=?", line.getReversalLine_ID(),
						M_AttributeSetInstance_ID, as.getC_AcctSchema_ID(), line.get_TrxName());
			} else {
				// if Shipment CostDetail exist then get Cost from Cost Detail
				cd = MCostDetail.get(Env.getCtx(), "M_InOutLine_ID=?", line.getM_InOutLine_ID(),
						M_AttributeSetInstance_ID, as.getC_AcctSchema_ID(), line.get_TrxName());
			}

			if (cd != null)
				costs = cd.getAmt();
			//
			if (costs == null || costs.signum() == 0) {

				BigDecimal landedCost = BigDecimal.ZERO;
				String costingMethod = product.getCostingMethod(as);
				if (!isReversal(line)) {
					int C_OrderLine_ID = line.getC_OrderLine_ID();
					if (C_OrderLine_ID > 0) {
						orderLine = new MOrderLine(getCtx(), C_OrderLine_ID, get_TrxName());
						MOrderLandedCostAllocation[] allocations = MOrderLandedCostAllocation
								.getOfOrderLine(C_OrderLine_ID, get_TrxName());
						for (MOrderLandedCostAllocation allocation : allocations) {
							BigDecimal totalAmt = allocation.getAmt();
							BigDecimal totalQty = allocation.getQty();
							BigDecimal amt = totalAmt.multiply(line.getMovementQty()).divide(totalQty,
									RoundingMode.HALF_UP);
							landedCost = landedCost.add(amt);
						}
					}

					// get costing method for product
					if (MAcctSchema.COSTINGMETHOD_AveragePO.equals(costingMethod)
							|| MAcctSchema.COSTINGMETHOD_AverageInvoice.equals(costingMethod)
							|| MAcctSchema.COSTINGMETHOD_LastPOPrice.equals(costingMethod)
							|| (MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)
									&& MAcctSchema.COSTINGLEVEL_BatchLot.equals(product.getCostingLevel(as)))) {
						// Low - check if c_orderline_id is valid
						if (orderLine != null) {
							C_Currency_ID = orderLine.getC_Currency_ID();
							//
							costs = orderLine.getPriceCost();
							if (costs == null || costs.signum() == 0) {
								costs = orderLine.getPriceActual();
								// Goodwill: Correct included Tax
								int C_Tax_ID = orderLine.getC_Tax_ID();
								if (orderLine.isTaxIncluded() && C_Tax_ID != 0) {
									MTax tax = MTax.get(getCtx(), C_Tax_ID);
									if (!tax.isZeroTax()) {
										int stdPrecision = MCurrency.getStdPrecision(getCtx(), C_Currency_ID);
										BigDecimal costTax = tax.calculateTax(costs, true, stdPrecision);
										if (log.isLoggable(Level.FINE))
											log.fine("Costs=" + costs + " - Tax=" + costTax);
										if (tax.isSummary()) {
											MTax[] cTaxes = tax.getChildTaxes(false);
											List<MTax> toSubtract = new ArrayList<>();
											for (MTax cTax : cTaxes) {
												if (!cTax.isDistributeTaxWithLineItem())
													toSubtract.add(cTax);
											}
											if (toSubtract.size() > 0) {
												BigDecimal base = costs.subtract(costTax);
												for (MTax cTax : toSubtract) {
													BigDecimal ts = cTax.calculateTax(base, false, stdPrecision);
													costs = costs.subtract(ts);
												}
											}
										} else if (!tax.isDistributeTaxWithLineItem()) {
											costs = costs.subtract(costTax);
										}
									}
								} // correct included Tax
								else if (C_Tax_ID != 0) {
									MTax tax = MTax.get(getCtx(), C_Tax_ID);
									if (tax.isSummary()) {
										MTax[] cTaxes = tax.getChildTaxes(false);
										BigDecimal base = costs;
										for (MTax cTax : cTaxes) {
											if (cTax.isDistributeTaxWithLineItem()) {
												// do not round to stdprecision before multiply qty
												BigDecimal costTax = cTax.calculateTax(base, false, 12);
												if (log.isLoggable(Level.FINE))
													log.fine("Costs=" + base + " - Tax=" + costTax);
												costs = costs.add(costTax);
											}
										}
									} else if (tax.isDistributeTaxWithLineItem()) {
										// do not round to stdprecision before multiply qty
										BigDecimal costTax = tax.calculateTax(costs, false, 12);
										if (log.isLoggable(Level.FINE))
											log.fine("Costs=" + costs + " - Tax=" + costTax);
										costs = costs.add(costTax);
									}
								}
							}
							costs = costs.multiply(line.getMovementQty());
						} else {
							String p_Error = Msg.getMsg(getCtx(), "Resubmit - No Costs for") + " " + product.getName()
									+ Msg.getMsg(getCtx(), " (required order line)");
							return p_Error;
						}
						//
					} else {
						costs = pc.getProductCosts(as, line.getAD_Org_ID(), costingMethod, 0, false);
					}

					if (costs == null || costs.signum() == 0) {
						// ok if purchase price is actually zero
						if (orderLine != null && orderLine.getPriceActual().signum() == 0) {
							costs = BigDecimal.ZERO;
						} else {
							String p_Error = Msg.getMsg(getCtx(), "Resubmit - No Costs for") + " " + product.getName();
							return p_Error;
						}
					}
				} else {
					costs = BigDecimal.ZERO;
				}

				// landedCost
				if (landedCost.signum() != 0 && (MAcctSchema.COSTINGMETHOD_AverageInvoice.equals(costingMethod)
						|| MAcctSchema.COSTINGMETHOD_AveragePO.equals(costingMethod))) {
					costs = costs.add(landedCost);
				}
				// provision amount, charges tagged with PFI in invoice

				Vector costLine = new Vector();

				//
			}

			//
			if (costs == null || costs.signum() == 0) // zero costs OK
			{
				if (product.isStocked()) {
					String error = "CurrentCost qty or rate is already -ve or will become -ve after this transaction for product: "
							+ line.getProduct().getValue() + ", AD_Org_ID: " + line.getAD_Org_ID();
					log.log(Level.WARNING, error);
					return error;
				}
			}
			/// costs.abs()=> abs() added by shyamal
			if (!MCostDetail.createShipment(as, line.getAD_Org_ID(), line.getM_Product_ID(), M_AttributeSetInstance_ID,
					line.getM_InOutLine_ID(), 0, costs.abs(), qty, line.getDescription(), true, line.get_TrxName()))
				return "CurrentCost qty or rate is already -ve or will become -ve after this transaction for product: "
						+ line.getProduct().getValue() + ", AD_Org_ID: " + line.getAD_Org_ID();
		}
		return null;
	}

	private int m_Reversal_ID = 0;

	private boolean isReversal(MInOutLine sLine) {
		return m_Reversal_ID != 0 && sLine.getReversalLine_ID() != 0;
	}

	//
	/** Column name DeliveryChallanDate */
	public static final String COLUMNNAME_DeliveryChallanDate = "DeliveryChallanDate";
	/** Column name DeliveryChallanNo */
	public static final String COLUMNNAME_DeliveryChallanNo = "DeliveryChallanNo";
	/** Column name VatChallanDate */
	public static final String COLUMNNAME_VatChallanDate = "VatChallanDate";
	/** Column name VatChallanNo */
	public static final String COLUMNNAME_VatChallanNo = "VatChallanNo";

	/**
	 * Set DeliveryChallanDate.
	 * 
	 * @param DeliveryChallanDate DeliveryChallanDate
	 */
	public void setDeliveryChallanDate(Timestamp DeliveryChallanDate) {
		set_Value(COLUMNNAME_DeliveryChallanDate, DeliveryChallanDate);
	}

	/**
	 * Get DeliveryChallanDate.
	 * 
	 * @return DeliveryChallanDate
	 */
	public Timestamp getDeliveryChallanDate() {
		return (Timestamp) get_Value(COLUMNNAME_DeliveryChallanDate);
	}

	/**
	 * Set DeliveryChallanNo.
	 * 
	 * @param DeliveryChallanNo DeliveryChallanNo
	 */
	public void setDeliveryChallanNo(String DeliveryChallanNo) {
		set_Value(COLUMNNAME_DeliveryChallanNo, DeliveryChallanNo);
	}

	/**
	 * Get DeliveryChallanNo.
	 * 
	 * @return DeliveryChallanNo
	 */
	public String getDeliveryChallanNo() {
		return (String) get_Value(COLUMNNAME_DeliveryChallanNo);
	}

	/**
	 * Set VatChallanDate.
	 * 
	 * @param VatChallanDate VatChallanDate
	 */
	public void setVatChallanDate(Timestamp VatChallanDate) {
		set_Value(COLUMNNAME_VatChallanDate, VatChallanDate);
	}

	/**
	 * Get VatChallanDate.
	 * 
	 * @return VatChallanDate
	 */
	public Timestamp getVatChallanDate() {
		return (Timestamp) get_Value(COLUMNNAME_VatChallanDate);
	}

	/**
	 * Set VatChallanNo.
	 * 
	 * @param VatChallanNo VatChallanNo
	 */
	public void setVatChallanNo(String VatChallanNo) {
		set_Value(COLUMNNAME_VatChallanNo, VatChallanNo);
	}

	/**
	 * Get VatChallanNo.
	 * 
	 * @return VatChallanNo
	 */
	public String getVatChallanNo() {
		return (String) get_Value(COLUMNNAME_VatChallanNo);
	}

	protected boolean findProductTDS(int M_Product_ID) {

		boolean found = false;
		StringBuffer sql2 = new StringBuffer("");
		int T_ProductTDS_ID = 0;
		sql2.append("select T_TDS_ID from t_tds_Product mp" + " where T_TDS_ID>1 and M_Product_ID=" + M_Product_ID);
		try {
			PreparedStatement pstmt2 = DB.prepareStatement(sql2.toString(), get_TrxName());
			ResultSet rs2 = pstmt2.executeQuery();
			if (rs2.next()) {
				T_ProductTDS_ID = rs2.getInt(1);
			}
			rs2.close();
			pstmt2.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql2.toString(), e);
		}
		if (T_ProductTDS_ID > 1) {
			return true;
		}
		return found;
	}
	// Rifat End

	//

}
