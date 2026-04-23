package org.sysnova.process;

import java.math.BigDecimal;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.sysnova.model.ProductDataHolder;

/**
 * Process to create or update M_Product records from JSON payload.
 */
public class CreateProductLocalAPI extends SvrProcess {

	@Override
	protected void prepare() {
		// No parameters; JSON payload comes from SerializableObject
	}

	@Override
	protected String doIt() throws Exception {
		Object obj = getProcessInfo().getSerializableObject();
		if (obj == null)
			return "error: JsonPayload is missing";

		String jsonPayload = (String) obj;
		JSONParser parser = new JSONParser();
		Object parsed = parser.parse(jsonPayload);

		int createdCount = 0;

		if (parsed instanceof JSONObject) {
			String msg = createProduct((JSONObject) parsed);
			if (msg.startsWith("error")) return msg;
			createdCount = 1;
		} else if (parsed instanceof JSONArray) {
			for (Object o : (JSONArray) parsed) {
				if (o instanceof JSONObject) {
					String msg = createProduct((JSONObject) o);
					if (msg.startsWith("error")) return msg;
					createdCount++;
				}
			}
		} else {
			throw new AdempiereException("Invalid JSON format");
		}

		return "Process completed successfully. " + createdCount + " products created/updated.";
	}

	private String createProduct(JSONObject json) {
		try {
			Vector<Object> productVector = new Vector<>();

			String name = (String) json.get("Name");
			String value = (String) json.get("Value");
			String uomCode = (String) json.get("UOMCode");
			BigDecimal price = json.get("Price") != null ? new BigDecimal(json.get("Price").toString()) : BigDecimal.ZERO;

			if (isEmpty(name)) return "error: 'Name' is missing";
			if (isEmpty(value)) return "error: 'Value' is missing";
			if (isEmpty(uomCode)) return "error: 'UOMCode' is missing";

			int C_UOM_ID = DB.getSQLValue(get_TrxName(),
					"SELECT COALESCE(C_UOM_ID,0) FROM C_UOM WHERE isActive='Y' AND x12de355=?", uomCode);
			if (C_UOM_ID <= 0) {
				return "error: UOM not found for code: " + uomCode;
			}

			productVector.add(name);
			productVector.add(value);
			productVector.add(C_UOM_ID);
			productVector.add(price);

			ProductDataHolder holder = new ProductDataHolder(productVector);
			return holder.saveAndCompleteProduct(get_TrxName());

		} catch (Exception e) {
			log.log(Level.SEVERE, "Error creating product", e);
			return "error: " + e.getMessage();
		}
	}

	private boolean isEmpty(String s) {
		return s == null || s.trim().isEmpty();
	}
}
