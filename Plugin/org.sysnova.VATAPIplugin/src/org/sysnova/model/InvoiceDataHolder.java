package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Vector;

import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MOrg;
import org.compiere.model.MProduct;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Trx;
import org.sysnova.callout.CallOutInvoiceLineExt;
//import org.sysnova.process.PurchaseInvoiceLocalAPI.InvoiceLineData;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
/**Create by Shanzida 2025-11-01**/
public class InvoiceDataHolder {
    private static final CLogger log = CLogger.getCLogger(InvoiceDataHolder.class);

	private Trx trx = null;
	private Properties ctx = Env.getCtx();
	private String m_trxName = null;
	private String info = "";
	private boolean isSave = false;

	public static class InvoiceHeader {
        public String bin;
        public String branch;
        public Timestamp challandate;
        public String challanno;
        public Timestamp invoicedate;
        public Timestamp extrefdate;
        public String bpcode;
        public String partnerlocation;
        public String vendortype;
        public String extreference;
        public String vehicleinfo;
        public String vehicledestination;
        public String remarks;
        public String currencycode;
    }

    public static class InvoiceLine {
        public String location;
        public String pcode;
        public String quantity;
        public String price;
        public String vatexemption;
        public String tariffrate;
        public String vat;
        public String sd;
        public String rebate;
        public String lineremarks;
    }

    private InvoiceHeader header;
    private Vector<InvoiceLine> lines;

    public InvoiceDataHolder(InvoiceHeader header, Vector<InvoiceLine> lines) {
        this.header = header;
        this.lines = lines;
    }
    
    public String processAndSaveInvoice() {
        Trx trx = Trx.get(Trx.createTrxName("Invoice"), true);
        try {
            trx.start();
            String trxName = trx.getTrxName();
            // --- VALIDATIONS AND LOOKUPS HERE ---
            int AD_Org_ID = DB.getSQLValue(trxName,
                    "SELECT AD_Org_ID FROM AD_Org WHERE isActive='Y' AND Name=?", header.bin);
            if (AD_Org_ID <= 0)
                return rollback(trx, "error: Org not found for " + header.bin);

            int M_Warehouse_ID = DB.getSQLValue(trxName,
                    "SELECT M_Warehouse_ID FROM M_Warehouse WHERE isActive='Y' AND Value=?", header.branch);
            if (M_Warehouse_ID <= 0)
                return rollback(trx, "error: Warehouse not found for " + header.branch);

            int C_BPartner_ID = DB.getSQLValue(trxName,
                    "SELECT C_BPartner_ID FROM C_BPartner WHERE isActive='Y' AND Value=?", header.bpcode);
            if (C_BPartner_ID <= 0)
                return rollback(trx, "error: BPartner not found for " + header.bpcode);

            int C_BPartner_Location_ID = DB.getSQLValue(trxName,
                    "SELECT COALESCE(MAX(b.C_BPartner_Location_ID),0) FROM C_BPartner_Location b "
                    + "JOIN C_Location cl ON cl.C_Location_ID=b.C_Location_ID "
                    + "WHERE cl.address1 ILIKE ? AND b.C_BPartner_ID=?", "%" + header.partnerlocation + "%",
                    C_BPartner_ID);
            if (C_BPartner_Location_ID <= 0)
                return rollback(trx, "error: Partner location not found for " + header.partnerlocation);

            int C_Currency_ID = DB.getSQLValue(trxName,
                    "SELECT C_Currency_ID FROM C_Currency WHERE iso_code=? AND isActive='Y'",
                    header.currencycode);
            if (C_Currency_ID <= 0)
                C_Currency_ID = 322; // default fallback

            // --- CREATE INVOICE HEADER ---
            MInvoiceExt invoice = new MInvoiceExt(Env.getCtx(), 0, trxName);
            invoice.setAD_Org_ID(AD_Org_ID);
            invoice.setC_BPartner_ID(C_BPartner_ID);
            invoice.setC_BPartner_Location_ID(C_BPartner_Location_ID);
            invoice.setM_Warehouse_ID(M_Warehouse_ID);
            invoice.setDateAcct(header.invoicedate);
            invoice.setDateInvoiced(header.invoicedate);
            invoice.setChallanDate(header.challandate);
            invoice.setChallanNo(header.challanno);
            invoice.setPOReference(header.extreference);
            invoice.setDescription(header.remarks);
            invoice.setC_Currency_ID(C_Currency_ID);
            invoice.setIsSOTrx(false);
            invoice.setDocAction(MInvoiceExt.DOCACTION_Complete);
            invoice.set_ValueOfColumn("vehicleinfo", header.vehicleinfo);
            invoice.set_ValueOfColumn("destination", header.vehicledestination);

            if (!invoice.save()) {
                return rollback(trx, "error: Failed to save invoice header");
            }
            // --- LINES ---
            int lineNo = 10;
            for (InvoiceLine l : lines) {
                int M_Product_ID = DB.getSQLValue(trxName,
                        "SELECT M_Product_ID FROM M_Product WHERE Value=? AND IsActive='Y'", l.pcode);
                if (M_Product_ID <= 0)
                    return rollback(trx, "error: Product not found for code: " + l.pcode);

                MInvoiceLineExt invLine = new MInvoiceLineExt(Env.getCtx(), 0, trxName);
                invLine.setC_Invoice_ID(invoice.getC_Invoice_ID());
                invLine.setLine(lineNo);
                invLine.setM_Product_ID(M_Product_ID);
                invLine.setQty(new BigDecimal(l.quantity));
                invLine.setPrice(new BigDecimal(l.price));
                invLine.setValueAddedTax(new BigDecimal(l.vat));
                invLine.setRebate(new BigDecimal(l.rebate));
                invLine.setSupplementaryDuty(new BigDecimal(l.sd));
                invLine.setIsExemption(Boolean.parseBoolean(l.vatexemption));
                invLine.setIsTariff(Boolean.parseBoolean(l.tariffrate));
                invLine.setDescription(l.lineremarks);

                if (!invLine.save()) {
                    return rollback(trx, "error: Failed to save line " + l.pcode);
                }
                lineNo += 10;
            }

            trx.commit();
            return "Invoice created successfully: " + invoice.getDocumentNo();

        } catch (Exception e) {
            e.printStackTrace();
            trx.rollback();
            return "error: " + e.getMessage();
        } finally {
            trx.close();
        }
    }
    
	/**
	 * Process and save invoice + invoice lines
	 */
	public String saveAndCompleteInvoice(String trxNameParam) {
		BigDecimal grandTotal = Env.ZERO;
		boolean isCommit = true;
		int Invoice_ID = 0;
		String DocumentNo = "";
		try {
			trx = Trx.get(Trx.createTrxName("Invoice"), true);
			trx.start();

			if (!trx.isActive()) {
				closeTrx("Transaction not active");
				return "Error: Transaction could not be activated. Try again later.";
			}
			String msg="";
			set_TrxName(trx.getTrxName());
			if (header.bin  == null || header.bin.trim().isEmpty())
				    return "error: 'bin' is missing";
			if (header.branch == null || header.branch.trim().isEmpty())
				return "error: 'branch' is missing";
			if (header.challandate == null)
				return "error: 'challandate' is missing";
			if (header.challanno == null || header.challanno.trim().isEmpty())
				return "error: 'challanno' is missing";
			if (header.invoicedate == null) {
			    return "error: 'invoicedate' is missing";
			}
			if (header.bpcode == null || header.bpcode.trim().isEmpty())
				return "error: 'bpcode' is missing";
			if (header.partnerlocation == null || header.partnerlocation.trim().isEmpty())
				return "error: 'partnerlocation' is missing";
			if (header.vendortype == null || header.vendortype.trim().isEmpty())
			    return "error: 'vendortype' is missing";
	
			int AD_Org_ID = DB.getSQLValue(get_TrxName(), "SELECT COALESCE(AD_Org_ID,0)  FROM AD_Org WHERE isActive='Y' and Name=?", header.bin);
			if (AD_Org_ID <= 0) {
				return " error : bpcode not found for code: " + header.bin;
			}
			int M_warehouse_ID = DB.getSQLValue(get_TrxName(),
					"SELECT COALESCE(M_warehouse_ID,0) FROM M_warehouse WHERE isActive='Y' and VALUE=?", header.branch);
			if (M_warehouse_ID <= 0) {
				return " error : branch not found for code: " + header.branch;
			}
			int C_BPartner_ID = DB.getSQLValue(get_TrxName(),
					"SELECT COALESCE( C_BPARTNER_ID,0) FROM C_BPARTNER WHERE isActive='Y' and VALUE=?", header.bpcode);
			if (C_BPartner_ID <= 0) {
				return " error : bpcode not found for code: " + header.bpcode;
			}
			int C_BPartner_Location_ID = DB.getSQLValue(get_TrxName(),
					" SELECT COALESCE(MAX(b.C_BPartner_Location_ID),0) FROM C_BPartner_Location b"
					+ " JOIN C_Location cl ON cl.C_Location_ID=b.C_Location_ID"
					+ " WHERE cl.address1 ILIKE '%"+header.partnerlocation+"%'  AND b.C_BPartner_ID="+C_BPartner_ID);
			if (C_BPartner_Location_ID <= 0) {
				return " error : C_BPartner_Location not found for partnerlocation: " + header.partnerlocation;
			}
			int C_Currency_ID =322;
			if (header.currencycode == null || header.currencycode.trim().isEmpty()) {
				C_Currency_ID = DB.getSQLValue(get_TrxName(),
						"select  COALESCE(c_currency_ID,0) from c_currency where iso_code ='"+header.currencycode+"' and isActive='Y' ");
				if (C_Currency_ID <= 0) {
					return " error : c_currency not found for code: " + header.currencycode;
				}
			}
			String docType = "";
			if ("Local".equalsIgnoreCase(header.vendortype)) {
				docType = MDocType.DOCBASETYPE_APInvoice;
			}

			MOrg org = new MOrg(ctx, AD_Org_ID, trx.getTrxName());
			String sql = "SELECT C_DocType_ID FROM C_DocType "
					+ "WHERE AD_Client_ID=? AND AD_Org_ID IN (0, ?) AND DocBaseType=? "
					+ "AND IsActive='Y' ORDER BY IsDefault DESC, AD_Org_ID DESC";
			int C_DocType_ID = DB.getSQLValueEx(null, sql, org.getAD_Client_ID(), AD_Org_ID, docType);

			if (C_DocType_ID <= 0 && isCommit) {
				closeTrx("C_DocType_ID not found");
				msg=msg+ "Error: C_DocType_ID not found for organization " + AD_Org_ID;
				isCommit=false;
			}
			
			String sql1 = "SELECT m_pricelist_id FROM m_pricelist where  name like '%Base Price List%' and isactive ='Y'";
			int M_PriceList_ID = DB.getSQLValueEx(null, sql1);


			if(isCommit) {
				// Create Invoice
				MInvoiceExt invoice = new MInvoiceExt(ctx, 0, trx.getTrxName());
				invoice.setAD_Org_ID(AD_Org_ID);
				invoice.setC_BPartner_ID(C_BPartner_ID);
				invoice.setM_PriceList_ID(M_PriceList_ID); //1000000); // static default; ideally use BP's PO_PriceList_ID
				invoice.setC_BPartner_Location_ID(C_BPartner_Location_ID);
				invoice.setM_Warehouse_ID(M_warehouse_ID);
				invoice.setDateAcct(header.invoicedate);
				invoice.setDateInvoiced(header.invoicedate);
				invoice.setDescription(header.remarks);
				invoice.setC_Currency_ID(C_Currency_ID);
				invoice.setDocStatus(MInvoiceExt.DOCSTATUS_Drafted);
				invoice.setDocAction(MInvoiceExt.DOCACTION_Complete);
				invoice.setDateOrdered(header.extrefdate);
				invoice.setChallanDate(header.challandate);
				invoice.setChallanNo(header.challanno);
				invoice.set_ValueOfColumn("vehicleinfo", header.vehicleinfo);
	            invoice.set_ValueOfColumn("destination", header.vehicledestination);
				invoice.setIsSOTrx(false);
				// Vendor Type
				String vendorTypeCode = header.vendortype;
				if ("Local".equalsIgnoreCase(header.vendortype)) {
					vendorTypeCode = "M";
				}
				invoice.setVendorType(vendorTypeCode);
				invoice.setC_DocType_ID(C_DocType_ID);

				if (!invoice.save()) {
					String msg1 = invoice.getProcessMsg();
					//closeTrx("Invoice save failed");
					msg=msg+ "Error creating invoice " + header.challanno + (msg1 != null ? " | " + msg1 : "");
					isCommit=false;
				}
				Invoice_ID=invoice.getC_Invoice_ID();
				DocumentNo=invoice.getDocumentNo();
			}
			// Create Lines
			int lineNo = 10;
			if(isCommit) {
				for (InvoiceLine line : lines) {
					try {
						int M_Product_ID = DB.getSQLValue(trx.getTrxName(),
		                        "SELECT M_Product_ID FROM M_Product WHERE Value=? AND IsActive='Y'", line.pcode);
		                if (M_Product_ID <= 0)
		                    return rollback(trx, "error: Product not found for code: " + line.pcode);
		                int M_Locator_ID = DB.getSQLValue(get_TrxName(),
								"SELECT COALESCE(M_Locator_ID,0) FROM M_Locator WHERE isActive='Y' and value ILIKE ?", line.location);
						if (M_Locator_ID <= 0) {
							return rollback(trx, " error : Locator not found for code: " + line.location);
						}
						//MLocation loc = MLocation.get(Env.getCtx() ,C_Location_ID, null);
						MInvoiceLineExt invoiceLineExt = new MInvoiceLineExt(ctx, 0, trx.getTrxName());
						invoiceLineExt.setC_Invoice_ID(Invoice_ID);
						invoiceLineExt.setLine(lineNo);
						invoiceLineExt.setM_Product_ID(M_Product_ID);
						invoiceLineExt.setM_Locator_ID(M_Locator_ID);
						invoiceLineExt.setQty(new BigDecimal(line.quantity));
						invoiceLineExt.setPrice(new BigDecimal(line.price));
						invoiceLineExt.setIsExemption(Boolean.parseBoolean(line.vatexemption));
						invoiceLineExt.setIsTariff(Boolean.parseBoolean(line.tariffrate));
						invoiceLineExt.setValueAddedTax(new BigDecimal(line.vat));
						invoiceLineExt.setSupplementaryDuty(new BigDecimal(line.sd));
						invoiceLineExt.setRebate(new BigDecimal(line.rebate));
						invoiceLineExt.setDescription(line.lineremarks);

						if (!invoiceLineExt.save()) {
							msg=msg+ "Error creating invoice line "+Invoice_ID;
							isCommit=false;
						}
						else {
							// Create initial values map
							Map<String, Object> initialValues = new HashMap<>();
							initialValues.put(invoiceLineExt.COLUMNNAME_C_Invoice_ID, Invoice_ID);
							initialValues.put(invoiceLineExt.COLUMNNAME_M_Product_ID, M_Product_ID);
							initialValues.put(invoiceLineExt.COLUMNNAME_QtyEntered, new BigDecimal(line.quantity));
							initialValues.put(invoiceLineExt.COLUMNNAME_PriceEntered, new BigDecimal(line.price));
							initialValues.put(invoiceLineExt.COLUMNNAME_IsExemption, Boolean.parseBoolean(line.vatexemption));
							initialValues.put(invoiceLineExt.COLUMNNAME_IsTariff, Boolean.parseBoolean(line.tariffrate));
							initialValues.put(invoiceLineExt.COLUMNNAME_ValueAddedTax, new BigDecimal(line.vat));
							initialValues.put(invoiceLineExt.COLUMNNAME_SupplementaryDuty, new BigDecimal(line.sd));
							initialValues.put(invoiceLineExt.COLUMNNAME_Rebate, new BigDecimal(line.rebate));
	
							GridTabExt mTab = CalloutUtils.createDummyTab(ctx, initialValues,
									invoiceLineExt.COLUMNNAME_C_Invoice_ID, invoiceLineExt.COLUMNNAME_M_Product_ID, invoiceLineExt.COLUMNNAME_QtyEntered, 
									invoiceLineExt.COLUMNNAME_PriceEntered,invoiceLineExt.COLUMNNAME_IsExemption, invoiceLineExt.COLUMNNAME_IsTariff, invoiceLineExt.COLUMNNAME_ValueAddedTax,
									invoiceLineExt.COLUMNNAME_SupplementaryDuty, invoiceLineExt.COLUMNNAME_Rebate
							);
	
							CallOutInvoiceLineExt callout = new CallOutInvoiceLineExt();
							callout.calculateVATData(mTab, trx.getTrxName());
							
							BigDecimal calculatedTaxAmt = (BigDecimal) mTab.getValue("TaxAmt");
							BigDecimal calculatedSDAmt = (BigDecimal) mTab.getValue(invoiceLineExt.COLUMNNAME_SupplementaryDutyAmt);
							BigDecimal calculatedVATAmt = (BigDecimal) mTab.getValue(invoiceLineExt.COLUMNNAME_VATAmt); //"VATAmt");
							BigDecimal calculated_RebateAmt = (BigDecimal) mTab.getValue(invoiceLineExt.COLUMNNAME_RebateAmt);
							BigDecimal calculated_VDSAmt = (BigDecimal) mTab.getValue(invoiceLineExt.COLUMNNAME_VDSAmt);
							BigDecimal calculated_LineTotalAmt = (BigDecimal) mTab.getValue(invoiceLineExt.COLUMNNAME_LineTotalAmt);
							BigDecimal calculated_LineNetAmt = (BigDecimal) mTab.getValue(invoiceLineExt.COLUMNNAME_LineNetAmt);

							if (calculatedTaxAmt != null)
								invoiceLineExt.setTaxAmt(calculatedTaxAmt);
							if (calculatedVATAmt != null)
								invoiceLineExt.setVATAmt(calculatedVATAmt);
							if (calculated_RebateAmt != null)
								invoiceLineExt.setRebateAmt(calculated_RebateAmt);
							if (calculatedSDAmt != null)
								invoiceLineExt.setSupplementaryDutyAmt(calculatedSDAmt);
							if (calculated_LineTotalAmt != null)
								invoiceLineExt.setLineTotalAmt(calculated_LineTotalAmt);
							if (calculated_LineNetAmt != null)
								invoiceLineExt.setLineNetAmt(calculated_LineNetAmt);
							if (calculated_VDSAmt != null)
								invoiceLineExt.setVDSAmt(calculated_VDSAmt);

							if (!invoiceLineExt.save()) {
								msg=msg+ "Error saving invoice line for " + header.challanno;
								isCommit=false;
							}
						}
						lineNo += 10;
					} catch (Exception e) {
						msg=msg+ "Error Saving Invoice for " + header.challanno;
						isCommit=false;
					}
				}
			}
			// Commit
			if (isCommit) {
				trx.commit();
				isSave = true;
				return "Invoice saved successfully. Document No: "+DocumentNo;
			} else {
				trx.rollback();
				return "Error: Document not saved (rollback)";
			}

		} catch (Exception e) {
			try {
				if (trx != null) trx.rollback();
			} catch (Exception ignore) {}
			return "Error saving invoice: " + e.getMessage();
		} finally {
			if (trx != null) trx.close();
		}
	}

	private void closeTrx(String msg) {
		try {
			if (trx != null) {
				trx.rollback();
				trx.close();
			}
		} catch (Exception ignored) {}
		info += "<br><font color=red>" + msg + "</font>";
	}

	public void set_TrxName(String trxName) {
		m_trxName = trxName;
	}

	public String get_TrxName() {
		return m_trxName;
	}
	private String rollback(Trx trx, String msg) {
        try { if (trx != null) trx.rollback(); } catch (Exception ignore) {}
        log.warning(msg);
        return msg;
    }
}
