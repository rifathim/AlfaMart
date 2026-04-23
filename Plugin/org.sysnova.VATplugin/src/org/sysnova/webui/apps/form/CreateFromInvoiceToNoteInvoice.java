/******************************************************************************
 * Copyright (C) 2009 Low Heng Sin                                            *
 * Copyright (C) 2009 Idalica Corporation                                     *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 *****************************************************************************/
package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.exceptions.DBException;
import org.adempiere.webui.window.FDialog;
import org.compiere.apps.IStatusBar;
import org.compiere.grid.CreateFrom;
import org.compiere.minigrid.IMiniTable;
import org.compiere.model.GridTab;
import org.compiere.model.MDocType;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLocator;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MProduct;
import org.compiere.model.MRequisitionLine;
import org.compiere.model.MWarehouse;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.sysnova.model.MDocTypeExt;
import org.sysnova.model.MInventoryExt;
import org.sysnova.model.MInvoiceExt;
import org.sysnova.model.MInvoiceLineExt;

/**
 * 
 * @author Shanzida
 *
 */
public abstract class CreateFromInvoiceToNoteInvoice extends CreateFrom {
	/**
	 * Protected Constructor
	 * 
	 * @param mTab MTab
	 */
	public CreateFromInvoiceToNoteInvoice(GridTab mTab) {
		super(mTab);
		if (log.isLoggable(Level.INFO))
			log.info(mTab.toString());
	} // VCreateFromInvoice

	/**
	 * Dynamic Init
	 * 
	 * @return true if initialized
	 */
	public boolean dynInit() throws Exception {
		log.config("");
		setTitle(
				Msg.getElement(Env.getCtx(), "C_Order_ID", false) + " .. " + Msg.translate(Env.getCtx(), "CreateFrom"));

		return true;
	} // dynInit

	/**
	 * Load Data - Shipment not invoiced
	 * 
	 * @param M_Locator_ID
	 * @param M_InOut_ID   InOut
	 */
	private int defaultLocator_ID = 0;

	protected Vector<Vector<Object>> getInvoiceData(Object Invoice, Object Org, int M_Locator_ID) {
		defaultLocator_ID = M_Locator_ID;
		return getInvoiceDataAll(Invoice, Org);
	}

	/**
	 * Load Data - Shipment not invoiced
	 * 
	 * @param M_Locator_ID
	 * @param M_InOut_ID   InOut
	 */
	protected Vector<Vector<Object>> getInvoiceDataAll(Object Invoice, Object Org) {
		//
		Vector<Vector<Object>> data = new Vector<Vector<Object>>();
		StringBuilder sql = new StringBuilder("select ci.C_Invoice_ID,ci.DocumentNo,ci.DateAcct,cil.M_Product_ID  "
				+ "		,p.value||'-'||p.Name as ProductName,(select name from c_uom where c_uom.c_uom_id =cil.c_uom_id FETCH FIRST 1 ROWS ONLY) uom,coalesce(cil.qtyinvoiced,0) qty "
				+ "		,coalesce(cil.priceactual,0) unit_price ,cil.valueaddedtax,coalesce(cil.vdsamt,0) vatamt "
				+ "		,coalesce(cil.linenetamt,0) total,coalesce(cil.linetotalamt,0) net_total "
				+ "		,cil.C_InvoiceLine_ID");
		sql.append(" from C_Invoice ci ");
		sql.append(" join C_InvoiceLine cil on (cil.C_Invoice_ID=ci.C_Invoice_ID)");
		sql.append(" join M_Product p on (cil.M_Product_ID=p.M_Product_ID)");
		// sql.append(" left outer join C_Charge c on (rl.C_Charge_ID=c.C_Charge_ID)" );
		sql.append(" where ci.docstatus='CO' ");

		if (Invoice != null)
			sql.append(" AND cil.C_Invoice_ID=?");
		if (Org != null)
			sql.append(" AND cil.AD_Org_ID=?");

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			int i = 1;
			pstmt = DB.prepareStatement(sql.toString(), null);
			if (Invoice != null)
				pstmt.setInt(i++, (Integer) Invoice);
			if (Org != null)
				pstmt.setInt(i++, (Integer) Org);

			rs = pstmt.executeQuery();
			while (rs.next()) {

				Vector<Object> line = new Vector<Object>(11);
				line.add(new Boolean(false)); // 0-Selection
				// line.add(rs.getInt(4));
				line.add(rs.getString(5));
				line.add(rs.getString(6));
				line.add(rs.getBigDecimal(7));
				line.add(rs.getBigDecimal(8));
				line.add(rs.getBigDecimal(9));
				line.add(rs.getBigDecimal(10));
				line.add(rs.getBigDecimal(11));
				line.add(rs.getBigDecimal(12));
				line.add(Env.ZERO);
				line.add(Env.ZERO);
				line.add(rs.getInt(13)); // 10 line_ID
				data.add(line);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return data;
	} // loadShipment

	/**
	 * List number of rows selected
	 */
	public void info(IMiniTable miniTable, IStatusBar statusBar) {

	} // infoInvoice

	protected void configureMiniTable(IMiniTable miniTable) {
		miniTable.setColumnClass(0, Boolean.class, false);
		miniTable.setColumnClass(1, String.class, true);
		miniTable.setColumnClass(2, String.class, true);
		miniTable.setColumnClass(3, BigDecimal.class, true);
		miniTable.setColumnClass(4, BigDecimal.class, true);
		miniTable.setColumnClass(5, BigDecimal.class, true);
		miniTable.setColumnClass(6, BigDecimal.class, true);
		miniTable.setColumnClass(7, BigDecimal.class, true);
		miniTable.setColumnClass(8, BigDecimal.class, true);

		miniTable.setColumnClass(9, BigDecimal.class, false);
		miniTable.setColumnClass(10, BigDecimal.class, false);

		// miniTable.setColumnClass(15, String.class, false); // 8-Description
		miniTable.setColumnClass(11, String.class, true);

		// Table UI
		miniTable.autoSize();
	}

	/**
	 * Save - Create Invoice Lines
	 * 
	 * @return true if saved
	 */
	public boolean save(IMiniTable miniTable, String trxName) {
		// Order
		boolean outputvatstdrate = false;
		int C_Invoice_ID = ((Integer) getGridTab().getValue("Note_Ref_Invoice_ID")).intValue();
		MInvoiceExt inv = new MInvoiceExt(Env.getCtx(), C_Invoice_ID, trxName);
		MDocType odt = new MDocType(Env.getCtx(), inv.getC_DocTypeTarget_ID(), trxName);
		String DocBaseType = odt.getDocBaseType();
		if (log.isLoggable(Level.CONFIG))
			log.config(inv.toString());
		int new_Invoice_ID = ((Integer) getGridTab().getValue("C_Invoice_ID")).intValue();
		MInvoiceExt bedit_credit_Invoice = new MInvoiceExt(Env.getCtx(), new_Invoice_ID, trxName);
		BigDecimal stdvatrate = Env.ZERO;
		String sql3 = " Select Stdvatrate, Outputvatstdrate  from T_BINSetup where isactive ='Y' and AD_Org_ID="
				+ inv.getAD_Org_ID();

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql3, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				stdvatrate = rs.getBigDecimal(1);
				outputvatstdrate = rs.getBoolean(2);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		for (int i = 0; i < miniTable.getRowCount(); i++) {
			if (((Boolean) miniTable.getValueAt(i, 0)).booleanValue()) {
				int C_InvoiceLine_ID = (Integer) miniTable.getValueAt(i, 11);
				MInvoiceLineExt rLine = new MInvoiceLineExt(Env.getCtx(), C_InvoiceLine_ID, trxName);

				String sql1 = "select c.C_InvoiceLine_id from C_InvoiceLine c where c.c_invoice_id=" + new_Invoice_ID
						+ " " + " and c.noteref_invoiceline_id = " + C_InvoiceLine_ID;

				int NoteRef_InvoiceLine_ID = DB.getSQLValue(trxName, sql1);
				BigDecimal totalSupplementaryDuty = Env.ZERO;
				BigDecimal Qty = (BigDecimal) miniTable.getValueAt(i, 3);
				BigDecimal price = (BigDecimal) miniTable.getValueAt(i, 4);
				BigDecimal newQty = (BigDecimal) miniTable.getValueAt(i, 9);
				BigDecimal newPrice = (BigDecimal) miniTable.getValueAt(i, 10);
				BigDecimal newPriceline = Env.ZERO;
				BigDecimal totalvalueAddedTax = Env.ZERO;
				BigDecimal RebateAmt = Env.ZERO;
				BigDecimal LineTotalAmt_New = Env.ZERO;
				BigDecimal TaxAmt = Env.ZERO;
				BigDecimal customsDutyAmt = Env.ZERO;
				BigDecimal regulatoryDutyAmt = Env.ZERO;
				BigDecimal supplementaryDutyAmt = Env.ZERO;
				BigDecimal advanceTaxAmt = Env.ZERO;
				BigDecimal advanceIncomeTaxAmt = Env.ZERO;
				BigDecimal VDSAmt = Env.ZERO;

				if (newPrice.compareTo(Env.ZERO) < 1 && newQty.compareTo(Qty) < 1) {
					// if(newQty.compareTo(Qty) <= 0)
					{
						throw new AdempiereException("The new adjustment quantity/price should be greater than Zero.",
								null);
					}
				}
				if (newPrice.compareTo(Env.ZERO) == 0) {
					throw new AdempiereException("Adjustment of only the quantity is not allowed", null);
				} else if (newQty.compareTo(Env.ZERO) == 0) {
					newPriceline = newPrice;
				} else {
					newPriceline = newQty.multiply(newPrice);
				}
				/*
				 * if(DocBaseType.compareTo(MDocTypeExt.DOCBASETYPE_APLCInvoice) == 0) {
				 * //(DocBaseType=="APL")// Foreign purchase customsDutyAmt =
				 * newPriceline.multiply(rLine.getCustomsDuty()).divide(Env.ONEHUNDRED, 2,
				 * RoundingMode.HALF_UP); regulatoryDutyAmt =
				 * newPriceline.multiply(rLine.getRegulatoryDuty()).divide(Env.ONEHUNDRED, 2,
				 * RoundingMode.HALF_UP); supplementaryDutyAmt =
				 * (newPriceline.add(customsDutyAmt).add(regulatoryDutyAmt))
				 * .multiply(rLine.getSupplementaryDuty()).divide(Env.ONEHUNDRED, 2,
				 * RoundingMode.HALF_UP); totalvalueAddedTax =
				 * (newPriceline.add(customsDutyAmt).add(regulatoryDutyAmt)
				 * .add(supplementaryDutyAmt)).multiply(rLine.getValueAddedTax()).divide(Env.
				 * ONEHUNDRED, 2, RoundingMode.HALF_UP);
				 * 
				 * advanceTaxAmt = (newPriceline.add(customsDutyAmt).add(regulatoryDutyAmt)
				 * .add(supplementaryDutyAmt)).multiply(rLine.getAdvanceTax()).divide(Env.
				 * ONEHUNDRED, 2, RoundingMode.HALF_UP); advanceIncomeTaxAmt =
				 * newPriceline.multiply(rLine.getAdvanceIncomeTax()).divide(Env.ONEHUNDRED, 2,
				 * RoundingMode.HALF_UP);
				 * TaxAmt=customsDutyAmt.add(regulatoryDutyAmt).add(supplementaryDutyAmt).add(
				 * totalvalueAddedTax).add(advanceTaxAmt).add(advanceIncomeTaxAmt);
				 * 
				 * LineTotalAmt_New=newPriceline.add(customsDutyAmt.add(regulatoryDutyAmt).add(
				 * supplementaryDutyAmt).add(totalvalueAddedTax)
				 * .add(advanceTaxAmt).add(advanceIncomeTaxAmt)); if (!outputvatstdrate) {
				 * RebateAmt=(advanceTaxAmt) .multiply(rLine.getRebate()).divide(Env.ONEHUNDRED,
				 * 2, RoundingMode.HALF_UP); }else if (outputvatstdrate) { //
				 * add(supplementaryDutyAmt) RebateAmt=(totalvalueAddedTax.add(advanceTaxAmt))
				 * .multiply(rLine.getRebate()).divide(Env.ONEHUNDRED, 2, RoundingMode.HALF_UP);
				 * } else { RebateAmt=Env.ZERO; }
				 * 
				 * } else
				 */
				int NoteNo = 0;
				if (DocBaseType.compareTo(MDocType.DOCBASETYPE_APInvoice) == 0
						|| DocBaseType.compareTo(MDocTypeExt.DOCBASETYPE_APLCInvoice) == 0) {
					if (!bedit_credit_Invoice.isSOTrx() && bedit_credit_Invoice.IsDebitNote()) {
						if (newQty.compareTo(Qty) > 0) {
							{
								throw new AdempiereException(
										"The new adjustment quantity should be Less than Original.", null);
							}
						}
					}
					if (bedit_credit_Invoice.isSOTrx() && !bedit_credit_Invoice.IsDebitNote()) {
						if (newQty.compareTo(Qty) > 0) {
							{
								throw new AdempiereException(
										"The new adjustment quantity should be Less than Original.", null);
							}
						}
					}

					totalSupplementaryDuty = Env.ZERO;
					if (rLine.isIsTariff()) {
						totalvalueAddedTax = (newPriceline.multiply(rLine.getValueAddedTax()));
						totalSupplementaryDuty = newPriceline.multiply(rLine.getSupplementaryDuty())
								.divide(Env.ONEHUNDRED, 2, RoundingMode.HALF_UP);
						totalvalueAddedTax = ((newPriceline).add(totalSupplementaryDuty));
					} else {
						totalSupplementaryDuty = (newPriceline).multiply(rLine.getSupplementaryDuty())
								.divide(Env.ONEHUNDRED, 2, RoundingMode.HALF_UP);
						totalvalueAddedTax = ((newPriceline).add(totalSupplementaryDuty))
								.multiply(rLine.getValueAddedTax()).divide(Env.ONEHUNDRED, 2, RoundingMode.HALF_UP);
					}

					TaxAmt = totalvalueAddedTax.add(totalSupplementaryDuty);
					LineTotalAmt_New = newPriceline.add(TaxAmt);
					RebateAmt = totalvalueAddedTax.multiply(rLine.getRebate()).divide(Env.ONEHUNDRED, 2,
							RoundingMode.HALF_UP);
					String challanNo = setData(inv.getChallanNo());
					String vendorType = setData(inv.getVendorType());
					MProduct product = (MProduct) rLine.getM_Product();
					String sql = "select isvds from M_Product where isactive ='Y' AND m_product_id =?";
					String isvds = DB.getSQLValueString(null, sql, product.get_ID());
					if (challanNo == null) {// if no challan provide by supplier
						if (product.isService()) {
							VDSAmt = totalvalueAddedTax;
						} else {
							if (rLine.isIsExemption()) {
								VDSAmt = Env.ZERO;
								// mTab.setValue(MInvoiceLineExt.COLUMNNAME_VDSAmt, Env.ZERO);
							} else {
								VDSAmt = totalvalueAddedTax;
								// mTab.setValue(MInvoiceLineExt.COLUMNNAME_VDSAmt,
								// totalvalueAddedTax.negate());
							}
						}
					} else {
						// if challan provide by supplier
						if (product.isService()) {
							if (isvds.compareTo("Y") == 0) {
								VDSAmt = totalvalueAddedTax;
								// mTab.setValue(MInvoiceLineExt.COLUMNNAME_VDSAmt,
								// totalvalueAddedTax.negate());
							}
						} else {
							if (vendorType.compareTo(MInvoiceExt.VendorType_Manufacturer) == 0) {
								// mTab.setValue(MInvoiceLineExt.COLUMNNAME_VDSAmt, Env.ZERO);
								VDSAmt = Env.ZERO;
							} else if (stdvatrate.compareTo(rLine.getValueAddedTax()) == 0 && !rLine.isIsTariff()) {
								VDSAmt = Env.ZERO;
								// mTab.setValue(MInvoiceLineExt.COLUMNNAME_VDSAmt, Env.ZERO);
							} else {
								VDSAmt = totalvalueAddedTax;
								// mTab.setValue(MInvoiceLineExt.COLUMNNAME_VDSAmt,
								// totalvalueAddedTax.negate());
							}
						}
					}
					if (!bedit_credit_Invoice.isSOTrx() && bedit_credit_Invoice.IsDebitNote()) {
						NoteNo = 26;
					}
					if (!bedit_credit_Invoice.isSOTrx() && !bedit_credit_Invoice.IsDebitNote()) {
						NoteNo = 31;
					}

				}
				if (DocBaseType.compareTo(MDocType.DOCBASETYPE_ARInvoice) == 0
						|| DocBaseType.compareTo(MDocTypeExt.DOCBASETYPE_ARExportInvoice) == 0) {
					if (bedit_credit_Invoice.isSOTrx() && !bedit_credit_Invoice.IsDebitNote()) {
						if (newQty.compareTo(Qty) > 0) {
							// if(newQty.compareTo(Qty) <= 0)
							{
								throw new AdempiereException(
										"The new adjustment quantity should be Less than Original.", null);
							}
						}
					}
					if (!bedit_credit_Invoice.isSOTrx() && bedit_credit_Invoice.IsDebitNote()) {
						NoteNo = 26;
					}
					if (bedit_credit_Invoice.isSOTrx() && bedit_credit_Invoice.IsDebitNote()) {
						NoteNo = 26;
					}
					if (!bedit_credit_Invoice.isSOTrx() && !bedit_credit_Invoice.IsDebitNote()) {
						NoteNo = 31;
					}
					if (bedit_credit_Invoice.isSOTrx() && !bedit_credit_Invoice.IsDebitNote()) {
						NoteNo = 31;
					}

					
					if (rLine.isIsTariff()) {
						totalvalueAddedTax = (newPriceline.multiply(rLine.getValueAddedTax()));
						totalSupplementaryDuty = newPriceline.multiply(rLine.getSupplementaryDuty())
								.divide(Env.ONEHUNDRED, 2, RoundingMode.HALF_UP);
						totalvalueAddedTax = ((newPriceline).add(totalSupplementaryDuty));
					} else {
						totalSupplementaryDuty = (newPriceline).multiply(rLine.getSupplementaryDuty())
								.divide(Env.ONEHUNDRED, 2, RoundingMode.HALF_UP);
						totalvalueAddedTax = ((newPriceline).add(totalSupplementaryDuty))
								.multiply(rLine.getValueAddedTax()).divide(Env.ONEHUNDRED, 2, RoundingMode.HALF_UP);
					}

					TaxAmt = totalvalueAddedTax.add(totalSupplementaryDuty);
					LineTotalAmt_New = newPriceline.add(TaxAmt);
					/*
					RebateAmt = totalvalueAddedTax.multiply(rLine.getRebate()).divide(Env.ONEHUNDRED, 2,
							RoundingMode.HALF_UP);
					String challanNo = setData(inv.getChallanNo());
					String vendorType = setData(inv.getVendorType());
					MProduct product = (MProduct) rLine.getM_Product();
					String sql = "select isvds from M_Product where isactive ='Y' AND m_product_id =?";
					String isvds = DB.getSQLValueString(null, sql, product.get_ID());
					if (challanNo == null) {// if no challan provide by supplier
						if (product.isService()) {
							VDSAmt = totalvalueAddedTax;
						} else {
							if (rLine.isIsExemption()) {
								VDSAmt = Env.ZERO;
								// mTab.setValue(MInvoiceLineExt.COLUMNNAME_VDSAmt, Env.ZERO);
							} else {
								VDSAmt = totalvalueAddedTax;
								// mTab.setValue(MInvoiceLineExt.COLUMNNAME_VDSAmt,
								// totalvalueAddedTax.negate());
							}
						}
					} else {
						// if challan provide by supplier
						if (product.isService()) {
							if (isvds.compareTo("Y") == 0) {
								VDSAmt = totalvalueAddedTax;
								// mTab.setValue(MInvoiceLineExt.COLUMNNAME_VDSAmt,
								// totalvalueAddedTax.negate());
							}
						} else {
							if (vendorType.compareTo(MInvoiceExt.VendorType_Manufacturer) == 0) {
								// mTab.setValue(MInvoiceLineExt.COLUMNNAME_VDSAmt, Env.ZERO);
								VDSAmt = Env.ZERO;
							} else if (stdvatrate.compareTo(rLine.getValueAddedTax()) == 0 && !rLine.isIsTariff()) {
								VDSAmt = Env.ZERO;
								// mTab.setValue(MInvoiceLineExt.COLUMNNAME_VDSAmt, Env.ZERO);
							} else {
								VDSAmt = totalvalueAddedTax;
								// mTab.setValue(MInvoiceLineExt.COLUMNNAME_VDSAmt,
								// totalvalueAddedTax.negate());
							}
						}
					}
					*/

				}

				MInvoiceLineExt nLine = null;
				// Update Invoice Line
				if (NoteRef_InvoiceLine_ID > 0) {
					nLine = new MInvoiceLineExt(Env.getCtx(), NoteRef_InvoiceLine_ID, trxName);
				} else {
					// Create new InvoiceLine Line
					nLine = new MInvoiceLineExt(Env.getCtx(), 0, trxName);
				}
				nLine.setC_Invoice_ID(new_Invoice_ID);
				nLine.setM_Product_ID(rLine.getM_Product_ID());
				nLine.setAD_Org_ID(rLine.getAD_Org_ID());
				nLine.setC_UOM_ID(rLine.getC_UOM_ID());
				nLine.setQtyInvoiced(newQty);
				nLine.setQtyEntered(newQty);
				nLine.setPriceActual(newPrice);
				nLine.setPriceEntered(newPrice);
				nLine.setLineNetAmt(newPriceline);
				nLine.setM_Locator_ID(rLine.getM_Locator_ID());
				nLine.setNoteRef_InvoiceLine_ID(C_InvoiceLine_ID);
				nLine.setTaxAmt(TaxAmt);
				nLine.setLineTotalAmt(LineTotalAmt_New);
				nLine.setValueAddedTax(rLine.getValueAddedTax());
				nLine.setVATAmt(totalvalueAddedTax);
				nLine.setIsExemption(rLine.isIsExemption());
				nLine.setIsTariff(rLine.isIsTariff());
				nLine.setITCDate(inv.getDateInvoiced());
				nLine.setRebateAmt(RebateAmt);
				nLine.setNoteNo(NoteNo);
				nLine.setRebate(rLine.getRebate());
				nLine.setC_Tax_ID(rLine.getC_Tax_ID());
				nLine.setVDSAmt(rLine.getVDSAmt());
				nLine.setAssessableValue(newPriceline);
				nLine.setCustomsDuty(rLine.getCustomsDuty());
				nLine.setCustomsDutyAmt(customsDutyAmt);
				nLine.setRegulatoryDuty(rLine.getRegulatoryDuty());
				nLine.setRegulatoryDutyAmt(regulatoryDutyAmt);
				nLine.setSupplementaryDuty(rLine.getSupplementaryDuty());
				nLine.setSupplementaryDutyAmt(totalSupplementaryDuty);
				nLine.setAdvanceIncomeTax(rLine.getAdvanceIncomeTax());
				nLine.setAdvanceIncomeTaxAmt(advanceIncomeTaxAmt);
				nLine.setAdvanceTax(rLine.getAdvanceTax());
				nLine.setAdvanceTaxAmt(advanceTaxAmt);
				nLine.saveEx();

			} // if selected
		} // for all rows

		return true;
	} // saveInvoice

	private String setData(String value) {
		if (value == null)
			return "";
		return value;
	}

	protected Vector<String> getOISColumnNames() {
		// Header Info
		Vector<String> columnNames = new Vector<String>(15);
		columnNames.add(Msg.getMsg(Env.getCtx(), "Select"));
		columnNames.add(Msg.getElement(Env.getCtx(), "M_Product_ID", false));
		columnNames.add("UOM");
		columnNames.add("Orginal Quantity");
		columnNames.add("Orginal Unit Price");
		columnNames.add("VAT(%)");
		columnNames.add("Orginal Vat Value");
		columnNames.add("Total");
		columnNames.add("Net Total");
		columnNames.add("New Adjustment Qty");
		columnNames.add("New Adjustment Price");
		columnNames.add(Msg.translate(Env.getCtx(), "C_InvoiceLine_ID"));
		return columnNames;
	}
}
