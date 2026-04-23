package com.trekglobal.idempiere.rest.api.v1.bpartner;

import org.compiere.process.ProcessInfo;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.util.Env;
import org.compiere.util.Trx;
import org.sysnova.process.CreateBPartnerAPI;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.Properties;

@Path("/bpartner1")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CreateBPartnerResource {
	
	@POST
    @Path("/add1")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createBPartner(String jsonPayload) {
        Trx trx = null;
        try {
            Properties ctx = Env.getCtx();
            // Create ProcessInfo with a dummy ID (not needed if we instantiate directly)
            ProcessInfo pi = new ProcessInfo("CreateBPartnerAPI", 0);
            
            // --- THIS IS THE CHANGE ---
            // Changed parameterName from "JsonPayload" to "JSONData" 
            // to match the expected name in CreateBPartnerAPI.java
            ProcessInfoParameter param = new ProcessInfoParameter("JSONData", jsonPayload, null, null, null);
            // --- END OF CHANGE ---

            pi.setParameter(new ProcessInfoParameter[]{param});
            // Create and run process inside a trx
            trx = Trx.get(Trx.createTrxName("CreateBPartnerAPI"), true);
            CreateBPartnerAPI process = new CreateBPartnerAPI();
            process.startProcess(ctx, pi, trx);
            trx.commit();

            return Response.ok("{\"message\":\"Business Partners and Locations created successfully.\"}").build();
        } catch (Exception e) {
            if (trx != null) trx.rollback();
            // Using AdempiereException message for clean error reporting
            String errorMessage = e.getMessage() != null ? e.getMessage().replace("\"", "'") : "Unknown Error";
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                           .entity("{\"error\":\"" + errorMessage + "\"}")
                           .build();
        } finally {
            if (trx != null) trx.close();
        }
    }
}
