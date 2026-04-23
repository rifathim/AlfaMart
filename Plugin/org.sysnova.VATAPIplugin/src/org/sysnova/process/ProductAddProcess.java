package org.sysnova.process;

import java.math.BigDecimal;



import org.compiere.model.MProduct;
import org.compiere.process.ServerProcessCtl;
import org.compiere.process.SvrProcess;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

public class ProductAddProcess extends SvrProcess {

    @Override
    protected void prepare() {
        // No parameters needed; JSON comes from SerializableObject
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

    private String createProduct(JSONObject json) throws Exception {
    	String errormsg=null;
        String name = (String) json.get("name");
        String value = (String) json.get("value");

        if (name == null || value == null) {
            throw new IllegalArgumentException("Missing required JSON fields: name or value");
        }

        int uomId = ((Long) json.get("uomId")).intValue();
        int categoryId = ((Long) json.get("categoryId")).intValue();

        BigDecimal price = null;
        if (json.get("price") != null) {
            price = new BigDecimal(json.get("price").toString());
        }

        MProduct product = new MProduct(getCtx(), 0, get_TrxName());
        product.setName(name);
        product.setValue(value);
        product.setC_UOM_ID(uomId);
        product.setM_Product_Category_ID(categoryId);

		/*
		 * if (price != null) { product.setPriceList(price); }
		 */

        try {
            product.saveEx();
        } catch (Exception e) {
        	errormsg="Error saving product: " + e.getMessage();
        	
        }
        return errormsg;
    }
}
