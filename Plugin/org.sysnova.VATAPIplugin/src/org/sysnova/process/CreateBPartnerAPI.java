package org.sysnova.process;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MBPartner;
import org.compiere.model.MBPartnerLocation;
import org.compiere.model.MLocation;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;

// Replacing org.json with org.json.simple
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

/**
 * iDempiere process that creates single or multiple Business Partners 
 * (C_BPartner) and their primary locations (C_BPartnerLocation) from a JSON payload.
 * * Now uses org.json.simple for parsing.
 */
public class CreateBPartnerAPI extends SvrProcess {

    // The JSON payload from the process parameter
    private String jsonInputData = null;
    private int recordsProcessed = 0;

    /**
     * Prepare method: Retrieves the JSON input from the process parameter "JSONData".
     */
    @Override
    protected void prepare() {
        ProcessInfoParameter[] pars = getParameter();
        for (ProcessInfoParameter par : pars) {
            String name = par.getParameterName();
            if (par.getParameter() == null) {
                continue;
            }
            if (name.equals("JSONData")) { // Assuming your parameter is named JSONData
                jsonInputData = par.getParameter().toString();
            }
        }
    }
    
    /**
     * Execution method: Parses JSON using JSONParser and initiates the save operations.
     */
    @Override
    protected String doIt() throws Exception {
        if (jsonInputData == null || jsonInputData.trim().isEmpty()) {
            return "Error: JSON Data is empty. Nothing processed.";
        }

        JSONParser parser = new JSONParser();
        Object parsedObject = null;
        try {
            // Parse the input string
            parsedObject = parser.parse(jsonInputData);
        } catch (ParseException e) {
            log.log(Level.SEVERE, "Error parsing JSON data.", e);
            throw new AdempiereException("JSON Parsing Error: " + e.getMessage());
        }

        try {
            if (parsedObject instanceof JSONArray) {
                // Multiple Data Save (JSON Array)
                JSONArray jsonArray = (JSONArray) parsedObject;
                log.info("Processing " + jsonArray.size() + " business partners from JSON array.");
                for (Object o : jsonArray) {
                    if (o instanceof JSONObject) {
                        JSONObject bpJson = (JSONObject) o;
                        createBPartnerAndLocation(bpJson);
                    }
                }
            } else if (parsedObject instanceof JSONObject) {
                // Single Data Save (JSON Object)
                JSONObject bpJson = (JSONObject) parsedObject;
                log.info("Processing single business partner from JSON object.");
                createBPartnerAndLocation(bpJson);
            } else {
                throw new AdempiereException("Input data is not a valid JSON Object or Array.");
            }

        } catch (Exception e) {
            log.log(Level.SEVERE, "Error processing JSON data after parsing.", e);
            throw new AdempiereException("Business Partner Creation Error: " + e.getMessage());
        }

        return "Process completed successfully. " + recordsProcessed + " Business Partners and Locations created/updated.";
    }
    
    /**
     * Core logic to create/update MBPartner, MLocation, and MBPartnerLocation from a single JSON object.
     * @param bpJson JSONObject containing BPartner and nested Location data (org.json.simple).
     */
    private void createBPartnerAndLocation(JSONObject bpJson) {
        
        // --- 1. Validate and Prepare MBPartner ---
        String name = (String) bpJson.get("Name");
        String value = (String) bpJson.get("Value");
        
        // org.json.simple returns Long for integer numbers
        //Long groupIDLong = (Long) bpJson.get("C_BP_Group_ID");
        int groupID = getGroupID(); //(groupIDLong != null) ? groupIDLong.intValue() : 0;
        

        if (name == null || name.isEmpty() || value == null || value.isEmpty() || groupID <= 0) {
            throw new AdempiereException("Missing required fields (Name, Value, C_BP_Group_ID) in JSON for BP: " + value);
        }

        // Check for existing BP by Value
        MBPartner bpartner = null;
        int C_BPartner_ID = DB.getSQLValue(get_TrxName(),
              "SELECT C_BPartner_ID FROM C_BPartner WHERE Value=? AND AD_Client_ID=?", 
              value, getAD_Client_ID());
        
        if (C_BPartner_ID > 0) {
           log.info("Updating existing BP: " + value);
           bpartner = new MBPartner(getCtx(), C_BPartner_ID, get_TrxName());
        } else {
           log.info("Creating new BP: " + value);
           bpartner = new MBPartner(getCtx(), 0, get_TrxName());
        }

        bpartner.setName(name);
	    bpartner.setValue(value);
	    bpartner.setC_BP_Group_ID(groupID);
	    
	    // Safely retrieve boolean flags using json.simple get()
        // If the key is present, it returns Boolean. If not, it returns null. Default to false.
	    Boolean isCustomer = (Boolean) bpJson.get("IsCustomer");
	    bpartner.setIsCustomer(isCustomer != null && isCustomer.booleanValue());
	    
	    Boolean isVendor = (Boolean) bpJson.get("IsVendor");
	    bpartner.setIsVendor(isVendor != null && isVendor.booleanValue());
	    
	    Boolean isEmployee = (Boolean) bpJson.get("IsEmployee");
	    bpartner.setIsEmployee(isEmployee != null && isEmployee.booleanValue());
	   
	    
        try {
            bpartner.saveEx(); // Use saveEx to throw AdempiereException on failure
        } catch (Exception e) {
            throw new AdempiereException("Failed to save Business Partner: " + name + ". Error: " + e.getMessage());
        }

        // --- 2. Process Location Data ---
        JSONObject locJson = (JSONObject) bpJson.get("Location");
        if (locJson != null) {
            processBPartnerLocation(bpartner, locJson);
        } else {
            log.warning("No location data found for Business Partner: " + bpartner.getName());
        }
        
        recordsProcessed++;
    }

    /**
     * Helper method to create MLocation (Address) and MBPartnerLocation.
     * @param bpartner The MBPartner object saved in the previous step.
     * @param locJson The JSON object containing location details (org.json.simple).
     */
    private void processBPartnerLocation(MBPartner bpartner, JSONObject locJson) {
        
        // 2a. Create MLocation (Address)
        MLocation location = new MLocation(getCtx(), 0, get_TrxName());
        
        // Set Address Fields, checking for null from json.simple.get()
        String addr1 = (String) locJson.get("Address1");
        location.setAddress1(addr1 != null ? addr1 : "");
        
        String addr2 = (String) locJson.get("Address2");
        location.setAddress2(addr2 != null ? addr2 : "");
        
        String city = (String) locJson.get("City");
        location.setCity(city != null ? city : "");
        
        String postal = (String) locJson.get("Postal");
        location.setPostal(postal != null ? postal : "");
        
        // C_Country_ID conversion
        Long countryIDLong = (Long) locJson.get("C_Country_ID");
        int C_Country_ID = (countryIDLong != null) ? countryIDLong.intValue() : 0;
        
        if (C_Country_ID > 0) {
            location.setC_Country_ID(C_Country_ID);
        } else {
             log.warning("Missing C_Country_ID in Location JSON. Location save may fail.");
        }

        try {
            location.saveEx(); // Use saveEx for MLocation
        } catch (Exception e) {
            throw new AdempiereException("Failed to save MLocation for BP: " + bpartner.getName() + ". Error: " + e.getMessage());
        }


        // 2b. Create MBPartnerLocation
        MBPartnerLocation bpl = new MBPartnerLocation(bpartner);
        bpl.setC_Location_ID(location.getC_Location_ID());
        bpl.setC_BPartner_ID(bpartner.getC_BPartner_ID()); // Set the link
        
        // Set location type flags with default values (using null check and ternary operator)
        Boolean isBillTo = (Boolean) locJson.get("IsBillTo");
        bpl.setIsBillTo(isBillTo != null ? isBillTo.booleanValue() : true); 
        
        Boolean isShipTo = (Boolean) locJson.get("IsShipTo");
        bpl.setIsShipTo(isShipTo != null ? isShipTo.booleanValue() : true); 
        
        Boolean isPayFrom = (Boolean) locJson.get("IsPayFrom");
        bpl.setIsPayFrom(isPayFrom != null ? isPayFrom.booleanValue() : false);
        
        String phone = (String) locJson.get("Phone");
        bpl.setPhone(phone != null ? phone : "");

        try {
            bpl.saveEx(); // Use saveEx for MBPartnerLocation
        } catch (Exception e) {
            throw new AdempiereException("Failed to save BPartner Location for BP: " + bpartner.getName() + ". Error: " + e.getMessage());
        }
    }
    
    private int getGroupID()
	{
		int invID=0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		String sql = "SELECT C_BP_Group_ID FROM C_BP_Group WHERE Name LIKE '%Registered%' ORDER BY C_BP_Group_ID desc FETCH FIRST 1 ROWS ONLY";

		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				invID=rs.getInt(1);
				if(invID > 0) break;
			}
		} 
		catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return invID;
	}
}
