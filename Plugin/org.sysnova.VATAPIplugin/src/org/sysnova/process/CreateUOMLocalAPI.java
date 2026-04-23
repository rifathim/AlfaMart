package org.sysnova.process;

import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.sysnova.model.UOMDataHolder;

/**
 * Process to create or update UOM (C_UOM) from JSON payload.
 */
public class CreateUOMLocalAPI extends SvrProcess {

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
			String msg = createUOM((JSONObject) parsed);
			if (msg.startsWith("error")) return msg;
			createdCount = 1;
		} else if (parsed instanceof JSONArray) {
			for (Object o : (JSONArray) parsed) {
				if (o instanceof JSONObject) {
					String msg = createUOM((JSONObject) o);
					if (msg.startsWith("error")) return msg;
					createdCount++;
				}
			}
		} else {
			throw new AdempiereException("Invalid JSON format");
		}

		return "Process completed successfully. " + createdCount + " UOMs created/updated.";
	}

	private String createUOM(JSONObject json) {
		try {
			Vector<Object> uomVector = new Vector<>();

			String name = (String) json.get("Name");
			String symbol = (String) json.get("Symbol");
			String code = (String) json.get("X12DE355");

			if (isEmpty(name)) return "error: 'Name' is missing";
			if (isEmpty(code)) return "error: 'X12DE355' (UOM code) is missing";
			if (isEmpty(symbol)) symbol = name;

			uomVector.add(name);
			uomVector.add(symbol);
			uomVector.add(code);

			UOMDataHolder holder = new UOMDataHolder(uomVector);
			return holder.saveAndCompleteUOM(get_TrxName());

		} catch (Exception e) {
			log.log(Level.SEVERE, "Error creating UOM", e);
			return "error: " + e.getMessage();
		}
	}

	private boolean isEmpty(String s) {
		return s == null || s.trim().isEmpty();
	}
}