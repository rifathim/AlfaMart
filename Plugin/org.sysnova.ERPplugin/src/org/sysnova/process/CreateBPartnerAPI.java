package org.sysnova.process;

import java.math.BigDecimal;

import org.compiere.model.MBPartner;
import org.compiere.model.MProduct;
import org.compiere.process.SvrProcess;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.util.DB;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

/**
 * iDempiere process that creates multiple Business Partners from JSON payload.
 * Reads parameter "JsonPayload" safely.
 */
public class CreateBPartnerAPI extends SvrProcess {

    private String jsonPayload;

    @Override
    protected void prepare() {
        ProcessInfoParameter[] parameters = getParameter();
        if (parameters != null) {
            for (ProcessInfoParameter param : parameters) {
                String name = param.getParameterName();
                if ("JsonPayload".equals(name)) {
                    jsonPayload = (String) param.getParameter();
                }
            }
        }
    }
    
    @Override
    protected String doIt() throws Exception {
        Object obj = getProcessInfo().getSerializableObject();
        if (obj == null) {
            throw new IllegalArgumentException("JsonPayload is missing");
        }

        String jsonPayload = (String) obj;

        JSONParser parser = new JSONParser();
        Object parsed = parser.parse(jsonPayload);

        int createdCount = 0;

        if (parsed instanceof JSONObject) {
            // Single product
        	String errormsg=createProduct((JSONObject) parsed);
        	if(errormsg!=null) {
        		return errormsg;
        	}
            createdCount = 1;
        } else if (parsed instanceof JSONArray) {
            // Multiple products
            JSONArray array = (JSONArray) parsed;
            for (Object o : array) {
                if (o instanceof JSONObject) {
                	String errormsg=createProduct((JSONObject) o);
                    if(errormsg!=null) {
                    	return errormsg;
                    }
                    createdCount++;
                }
            }
        } else {
            throw new IllegalArgumentException("Invalid JSON: must be object or array");
        }

        return "Products created: " + createdCount;
    }
    
    
    private String createProduct(JSONObject bpData) throws Exception {
    	String errormsg=null;
//        String name = (String) json.get("name");
//        String value = (String) json.get("value");

//        if (name == null || value == null) {
//            throw new IllegalArgumentException("Missing required JSON fields: name or value");
//        }
//
//        int uomId = ((Long) json.get("uomId")).intValue();
//        int categoryId = ((Long) json.get("categoryId")).intValue();
//
//        BigDecimal price = null;
//        if (json.get("price") != null) {
//            price = new BigDecimal(json.get("price").toString());
//        }
        String name = (String) bpData.get("Name");
        String value = (String) bpData.get("Value");
        Boolean isCustomer = (Boolean) bpData.get("IsCustomer");
        Boolean isVendor = (Boolean) bpData.get("IsVendor");
        Long groupIDLong = (Long) bpData.get("C_BP_Group_ID");
        int groupID = (groupIDLong != null) ? groupIDLong.intValue() : 0;

        if (name == null || name.isEmpty() || value == null || value.isEmpty() || groupID <= 0) {
          throw new Exception("Missing required fields (Name, Value, C_BP_Group_ID)");
        }

        int existingID = DB.getSQLValue(get_TrxName(),
              "SELECT C_BPartner_ID FROM C_BPartner WHERE Value=?", value);
        if (existingID > 0) {
           addLog("Skipped existing BP: " + value);
        }

        MBPartner bp = new MBPartner(getCtx(), 0, get_TrxName());
        bp.setName(name);
	    bp.setValue(value);
	    bp.setC_BP_Group_ID(groupID);
	    bp.setIsCustomer(isCustomer != null && isCustomer);
	    bp.setIsVendor(isVendor != null && isVendor);
	    

		/*
		 * if (price != null) { product.setPriceList(price); }
		 */

        try {
        	bp.saveEx();
        } catch (Exception e) {
        	errormsg="Error saving product: " + e.getMessage();
        	
        }
        return errormsg;
    }
}
