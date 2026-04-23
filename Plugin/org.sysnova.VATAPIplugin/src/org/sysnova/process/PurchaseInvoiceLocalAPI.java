package org.sysnova.process;

import java.sql.Timestamp;
import java.util.Vector;
import org.compiere.process.SvrProcess;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.sysnova.model.InvoiceDataHolder;
/**Create by Shanzida 2025-10-30**/
public class PurchaseInvoiceLocalAPI extends SvrProcess {

    @Override
    protected void prepare() {
        // No parameters; JSON is from SerializableObject
    }

    @Override
    protected String doIt() throws Exception {
        Object obj = getProcessInfo().getSerializableObject();
        if (obj == null) {
            return "error: JsonPayload is missing";
        }

        String jsonPayload = (String) obj;
        JSONParser parser = new JSONParser();
        Object parsed = parser.parse(jsonPayload);

        int createdCount = 0;
        String errormsg = null;

        if (parsed instanceof JSONObject) {
            errormsg = createPurchaseInvoice((JSONObject) parsed);
            if (errormsg != null) return errormsg;
            createdCount++;
        } else if (parsed instanceof JSONArray) {
            JSONArray array = (JSONArray) parsed;
            for (Object o : array) {
                if (o instanceof JSONObject) {
                    errormsg = createPurchaseInvoice((JSONObject) o);
                    if (errormsg != null) return errormsg;
                    createdCount++;
                }
            }
        } else {
            throw new IllegalArgumentException("Invalid JSON: must be object or array");
        }

        return "Invoices created: " + createdCount;
    }

    private String createPurchaseInvoice(JSONObject invoiceJson) {
        try {
            // Header data
            InvoiceDataHolder.InvoiceHeader header = new InvoiceDataHolder.InvoiceHeader();
            header.bin = (String) invoiceJson.get("bin");
            header.branch = (String) invoiceJson.get("branch");
            header.challandate = Timestamp.valueOf(((String) invoiceJson.get("challandate")).trim());
            header.challanno = (String) invoiceJson.get("challanno");
            header.invoicedate = Timestamp.valueOf(((String) invoiceJson.get("invoicedate")).trim());
            header.extrefdate = Timestamp.valueOf(((String) invoiceJson.get("extrefdate")).trim());
            header.bpcode = (String) invoiceJson.get("bpcode");
            header.partnerlocation = (String) invoiceJson.get("partnerlocation");
            header.vendortype = (String) invoiceJson.get("vendortype");
            header.extreference = (String) invoiceJson.get("extreference");
            header.vehicleinfo = (String) invoiceJson.get("vehicleinfo");
            header.vehicledestination = (String) invoiceJson.get("vehicledestination");
            header.remarks = (String) invoiceJson.get("remarks");
            header.currencycode = (String) invoiceJson.get("currency");
            //header.doctype=(String) invoiceJson.get("doctype");//"Local"

            // Lines
            JSONArray lines = (JSONArray) invoiceJson.get("lines");
            Vector<InvoiceDataHolder.InvoiceLine> lineVector = new Vector<>();

            for (Object l : lines) {
                if (l instanceof JSONObject) {
                    JSONObject lineJson = (JSONObject) l;
                    InvoiceDataHolder.InvoiceLine line = new InvoiceDataHolder.InvoiceLine();

                    line.location = (String) lineJson.get("location");
                    line.pcode = (String) lineJson.get("code");
                    line.quantity = lineJson.get("quantity").toString();
                    line.price = lineJson.get("price").toString();
                    line.vatexemption = lineJson.get("vatexemption").toString();
                    line.tariffrate = lineJson.get("tariffrate").toString();
                    line.vat = lineJson.get("vat").toString();
                    line.sd = lineJson.get("sd").toString();
                    line.rebate = lineJson.get("rebate").toString();
                    line.lineremarks = (String) lineJson.get("remarks");
                    lineVector.add(line);
                }
            }

            InvoiceDataHolder dataHolder = new InvoiceDataHolder(header, lineVector);
            //return dataHolder.processAndSaveInvoice();
            return dataHolder.saveAndCompleteInvoice(get_TrxName());

        } catch (Exception e) {
            e.printStackTrace();
            return "error: " + e.getMessage();
        }
    }
}


//package org.sysnova.process;
//
//import java.math.BigDecimal;
//import java.sql.Timestamp;
//import java.util.ArrayList;
//import java.util.Vector;
//
//import org.compiere.model.MCurrency;
//import org.compiere.model.MInvoice;
//import org.compiere.model.MInvoiceLine;
//import org.compiere.model.MLocation;
//import org.compiere.model.MProduct;
//import org.compiere.process.ServerProcessCtl;
//import org.compiere.process.SvrProcess;
//import org.compiere.util.DB;
//import org.compiere.util.Env;
//import org.compiere.util.Trx;
//import org.json.simple.JSONArray;
//import org.json.simple.JSONObject;
//import org.json.simple.parser.JSONParser;
//import org.sysnova.model.InvoiceDataHolder;
//
//public class PurchaseInvoiceLocalAPI extends SvrProcess {
//
//	@Override
//	protected void prepare() {
//		// No parameters needed; JSON comes from SerializableObject
//	}
//
//	@Override
//	protected String doIt() throws Exception {
//		Object obj = getProcessInfo().getSerializableObject();
//		if (obj == null) {
//			return "error: JsonPayload is missing";
//		}
//
//		String jsonPayload = (String) obj;
//
//		JSONParser parser = new JSONParser();
//		Object parsed = parser.parse(jsonPayload);
//
//		int createdCount = 0;
//
//		if (parsed instanceof JSONObject) {
//			// Single product
//			String errormsg = createPurchaseInvoiceLocal((JSONObject) parsed);
//			if (errormsg != null) {
//				return errormsg;
//			}
//			createdCount = 1;
//		} else if (parsed instanceof JSONArray) {
//			// Multiple products
//			JSONArray array = (JSONArray) parsed;
//			for (Object o : array) {
//				if (o instanceof JSONObject) {
//					String errormsg = createPurchaseInvoiceLocal((JSONObject) o);
//					if (errormsg != null) {
//						return errormsg;
//					}
//					createdCount++;
//				}
//			}
//		} else {
//			throw new IllegalArgumentException("Invalid JSON: must be object or array");
//		}
//
//		return "Products created: " + createdCount;
//	}
//
//	private String createPurchaseInvoiceLocal(JSONObject invoiceJson) throws Exception {
//		try {
//			// ArrayList<InvoiceLineData> invoiceLineList = new ArrayList<>();
//			Vector<InvoiceLineData> invoiceLineVector = new Vector<>();
//			// bin, branch, extreference
//			String bin = (String) invoiceJson.get("bin");
//			String branch = (String) invoiceJson.get("branch");
//			String challanDateStr = (String) invoiceJson.get("challandate");
//			Timestamp challandate = Timestamp.valueOf(challanDateStr);
//
//			String challanno = (String) invoiceJson.get("challanno");
//			// Extract as String
//			String invoiceDateStr = (String) invoiceJson.get("invoicedate");
//			String extRefDateStr  = (String) invoiceJson.get("extrefdate");
//
//			// Convert to Timestamp
//			Timestamp invoicedate = Timestamp.valueOf(invoiceDateStr.trim());
//			Timestamp extrefdate  = Timestamp.valueOf(extRefDateStr.trim());
//
//			String bpcode = (String) invoiceJson.get("bpcode");// code
//			String partnerlocation = (String) invoiceJson.get("partnerlocation");
//			String vendoryype = (String) invoiceJson.get("vendoryype");
//
//			// optional
//			String extreference = (String) invoiceJson.get("extreference");
//			
//			String vehicleinfo = (String) invoiceJson.get("vehicleinfo");
//			String vehicledestination = (String) invoiceJson.get("vehicledestination");
//			String remarks = (String) invoiceJson.get("remarks");// description
//			String currencyCode = (String) invoiceJson.get("currency");
//
//			// Check mandatory fields
//			if (isEmpty(bin))
//				return "error: 'bin' is missing";
//			if (isEmpty(branch))
//				return "error: 'branch' is missing";
//			if (isEmpty(challandate == null ? null : challandate.toString()))
//				return "error: 'challandate' is missing";
//			if (isEmpty(challanno))
//				return "error: 'challanno' is missing";
//			if (isEmpty(invoicedate == null ? null : invoicedate.toString())) {
//			    return "error: 'invoicedate' is missing";
//			}
//			if (isEmpty(bpcode))
//				return "error: 'bpcode' is missing";
//			if (isEmpty(partnerlocation))
//				return "error: 'partnerlocation' is missing";
//			if (isEmpty(vendoryype))
//				return "error: 'vendoryype' is missing";
//
//			int AD_Org_ID = DB.getSQLValue(get_TrxName(), "SELECT COALESCE(AD_Org_ID,0)  FROM AD_Org WHERE isActive='Y' and Name=?", bin);
//			if (AD_Org_ID <= 0) {
//				return " error : bpcode not found for code: " + bin;
//			}
//			int M_warehouse_ID = DB.getSQLValue(get_TrxName(),
//					"SELECT COALESCE(M_warehouse_ID,0) FROM M_warehouse WHERE isActive='Y' and VALUE=?", branch);
//			if (M_warehouse_ID <= 0) {
//				return " error : branch not found for code: " + branch;
//			}
//			int C_BPartner_ID = DB.getSQLValue(get_TrxName(),
//					"SELECT COALESCE( C_BPARTNER_ID,0) FROM C_BPARTNER WHERE isActive='Y' and VALUE=?", bpcode);
//			if (C_BPartner_ID <= 0) {
//				return " error : bpcode not found for code: " + bpcode;
//			}
//			int C_BPartner_Location_ID = DB.getSQLValue(get_TrxName(),
//					" SELECT COALESCE(MAX(b.C_BPartner_Location_ID),0) FROM C_BPartner_Location b"
//					+ " JOIN C_Location cl ON cl.C_Location_ID=b.C_Location_ID"
//					+ " WHERE cl.address1 ILIKE '%"+partnerlocation+"%'  AND b.C_BPartner_ID="+C_BPartner_ID);
//			if (C_BPartner_Location_ID <= 0) {
//				return " error : C_BPartner_Location not found for partnerlocation: " + partnerlocation;
//			}
//			int C_currency_ID =322;
//			if (!isEmpty(currencyCode)) {
//				C_currency_ID = DB.getSQLValue(get_TrxName(),
//						"select  COALESCE(c_currency_ID,0) from c_currency where iso_code ='"+currencyCode+"' and isActive='Y' ");
//				if (C_currency_ID <= 0) {
//					return " error : c_currency not found for code: " + currencyCode;
//				}
//			}
//			
//			Vector<Object> invoiceHeaderVector = new Vector<>();
//			// mandatory fields
//			invoiceHeaderVector.add(AD_Org_ID);
//			invoiceHeaderVector.add(M_warehouse_ID);
//			invoiceHeaderVector.add(challandate);
//			invoiceHeaderVector.add(challanno);
//			invoiceHeaderVector.add(invoicedate);
//			invoiceHeaderVector.add(C_BPartner_ID);
//			invoiceHeaderVector.add(C_BPartner_Location_ID);
//			invoiceHeaderVector.add(vendoryype);
//
//			// optional fields
//			invoiceHeaderVector.add(extreference);
//			invoiceHeaderVector.add(extrefdate);
//			invoiceHeaderVector.add(vehicleinfo);
//			invoiceHeaderVector.add(vehicledestination);
//			invoiceHeaderVector.add(remarks);
//			invoiceHeaderVector.add(C_currency_ID);
//			invoiceHeaderVector.add("Local");
//
//			// Invoice lines
//			JSONArray lines = (JSONArray) invoiceJson.get("lines");
//			for (Object l : lines) {
//				if (l instanceof JSONObject) {
//					JSONObject lineJson = (JSONObject) l;
//
//					String location = (String) lineJson.get("location");
//					int C_Location_ID = DB.getSQLValue(get_TrxName(),
//							"SELECT COALESCE(C_Location_ID,0) FROM C_Location WHERE isActive='Y' and address1=?", location);
//					if (C_Location_ID <= 0) {
//						return " error : branch not found for code: " + location;
//					}
//					MLocation loc = MLocation.get(Env.getCtx() ,C_Location_ID, null);
//						
//					String pcode = (String) lineJson.get("code");
//					int product_ID = DB.getSQLValue(get_TrxName(),
//							"SELECT M_Product_ID FROM M_Product WHERE Isactive='Y' and Value=?", pcode);
//					if (product_ID <= 0) {
//						return " error : product/service not found for code: " + bpcode;
//					}
//
//					MProduct product = MProduct.get(Env.getCtx() ,product_ID);
//					BigDecimal qty = new BigDecimal(lineJson.get("quantity").toString());
//					BigDecimal price = new BigDecimal(lineJson.get("price").toString());
//					boolean vatexemption = Boolean.parseBoolean(lineJson.get("vatexemption").toString());
//					boolean tariffrate = Boolean.parseBoolean(lineJson.get("tariffrate").toString());
//					BigDecimal vat = new BigDecimal(lineJson.get("vat").toString());
//					// Optional fields
//					BigDecimal sd = lineJson.get("sd").toString().isEmpty() ? BigDecimal.ZERO
//							: new BigDecimal(lineJson.get("sd").toString());
//					BigDecimal rebate = new BigDecimal(lineJson.get("rebate").toString());
//					String lineremarks = (String) lineJson.get("remarks");// description
//					// Create object
//					InvoiceLineData line = new InvoiceLineData(loc, product, qty, price, vatexemption, tariffrate, vat, sd, rebate,lineremarks);
//					// Add to collections
//					// invoiceLineList.add(line);
//					invoiceLineVector.add(line);
//				}
//			}
//
//			InvoiceDataHolder dataHolder = new InvoiceDataHolder(invoiceHeaderVector, invoiceLineVector);
//			return dataHolder.saveAndCompleteInvoice(get_TrxName());
//
//		} catch (Exception e) {
//			e.printStackTrace();
//			return "error creating invoice: " + e.getMessage();
//		}
//	}
//
//	private boolean isEmpty(String s) {
//		return s == null || s.trim().isEmpty();
//	}
//
//	public class InvoiceLineData {
//		//public String location;
//		public MLocation mlocation;
//		public MProduct mproduct;
//		public BigDecimal qty;
//		public BigDecimal price;
//		public boolean vatexemption;
//		public boolean tariffrate;
//		public BigDecimal vat;
//		public BigDecimal sd;
//		public BigDecimal rebate;
//		public String lineremarks;
//		public InvoiceLineData(MLocation mlocation, MProduct mproduct, BigDecimal qty, BigDecimal price, boolean vatexemption,
//				boolean tariffrate, BigDecimal vat, BigDecimal sd, BigDecimal rebate, String lineremarks) {
//			this.mlocation = mlocation;
//			this.mproduct = mproduct;
//			this.qty = qty;
//			this.price = price;
//			this.vatexemption = vatexemption;
//			this.tariffrate = tariffrate;
//			this.vat = vat;
//			this.sd = sd;
//			this.rebate = rebate;
//			this.lineremarks = lineremarks;
//		}
//	}
//}