package org.sysnova.process;

import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MBPartner;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.sysnova.model.BPartnerDataHolder;

/**
 * Process to create Business Partners and Locations from JSON payload.
 * Similar architecture to PurchaseInvoiceLocalAPI.
 */
public class CreateBPartnerLocalAPI extends SvrProcess {

	@Override
	protected void prepare() {
		// No parameters; JSON payload comes from SerializableObject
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

		if (parsed instanceof JSONObject) {
			String errormsg = createBusinessPartner((JSONObject) parsed);
			if (errormsg != null && errormsg.startsWith("error"))
				return errormsg;
			createdCount = 1;
		} else if (parsed instanceof JSONArray) {
			JSONArray array = (JSONArray) parsed;
			for (Object o : array) {
				if (o instanceof JSONObject) {
					String errormsg = createBusinessPartner((JSONObject) o);
					if (errormsg != null && errormsg.startsWith("error"))
						return errormsg;
					createdCount++;
				}
			}
		} else {
			throw new IllegalArgumentException("Invalid JSON: must be object or array");
		}

		return "Process completed successfully. " + createdCount + " Business Partners created/updated.";
	}

	/**
	 * Creates a Business Partner (and optional Location) from JSON.
	 */
	private String createBusinessPartner(JSONObject bpJson) {
		try {
			Vector<Object> bpHeaderVector = new Vector<>();
			Vector<Object> bpLocationVector = new Vector<>();

			// --- Read Header Fields ---
			String name = (String) bpJson.get("Name");
			String value = (String) bpJson.get("Value");

			Boolean isCustomer = (Boolean) bpJson.get("IsCustomer");
			Boolean isVendor = (Boolean) bpJson.get("IsVendor");
			Boolean isEmployee = (Boolean) bpJson.get("IsEmployee");

			if (isEmpty(name))
				return "error: 'Name' is missing";
			if (isEmpty(value))
				return "error: 'Value' is missing";

			// Fetch BP Group
			int C_BP_Group_ID = getGroupID();
			if (C_BP_Group_ID <= 0) {
				return "error: No valid BP Group found (Expected 'Registered')";
			}

			// Add header fields
			bpHeaderVector.add(name);
			bpHeaderVector.add(value);
			bpHeaderVector.add(C_BP_Group_ID);
			bpHeaderVector.add(isCustomer != null && isCustomer.booleanValue());
			bpHeaderVector.add(isVendor != null && isVendor.booleanValue());
			bpHeaderVector.add(isEmployee != null && isEmployee.booleanValue());

			// --- Read Location Object ---
			JSONObject locJson = (JSONObject) bpJson.get("Location");
			if (locJson != null) {
				String address1 = (String) locJson.get("Address1");
				String address2 = (String) locJson.get("Address2");
				String city = (String) locJson.get("City");
				String postal = (String) locJson.get("Postal");
				Long countryIDLong = (Long) locJson.get("C_Country_ID");
				int C_Country_ID = (countryIDLong != null) ? countryIDLong.intValue() : 0;

				Boolean isBillTo = (Boolean) locJson.get("IsBillTo");
				Boolean isShipTo = (Boolean) locJson.get("IsShipTo");
				Boolean isPayFrom = (Boolean) locJson.get("IsPayFrom");
				String phone = (String) locJson.get("Phone");

				bpLocationVector.add(address1);
				bpLocationVector.add(address2);
				bpLocationVector.add(city);
				bpLocationVector.add(postal);
				bpLocationVector.add(C_Country_ID);
				bpLocationVector.add(isBillTo != null && isBillTo.booleanValue());
				bpLocationVector.add(isShipTo != null && isShipTo.booleanValue());
				bpLocationVector.add(isPayFrom != null && isPayFrom.booleanValue());
				bpLocationVector.add(phone);
			}

			// Delegate to DataHolder
			BPartnerDataHolder holder = new BPartnerDataHolder(bpHeaderVector, bpLocationVector);
			return holder.saveAndCompleteBPartner(get_TrxName());

		} catch (Exception e) {
			log.log(Level.SEVERE, "Error creating BP from JSON", e);
			return "error: " + e.getMessage();
		}
	}

	private boolean isEmpty(String s) {
		return s == null || s.trim().isEmpty();
	}

	private int getGroupID() {
		int invID = 0;
		String sql = "SELECT C_BP_Group_ID FROM C_BP_Group WHERE Name LIKE '%Registered%' "
				+ "ORDER BY C_BP_Group_ID DESC FETCH FIRST 1 ROWS ONLY";
		try {
			invID = DB.getSQLValue(get_TrxName(), sql);
		} catch (Exception e) {
			log.log(Level.SEVERE, sql, e);
		}
		return invID;
	}
}
