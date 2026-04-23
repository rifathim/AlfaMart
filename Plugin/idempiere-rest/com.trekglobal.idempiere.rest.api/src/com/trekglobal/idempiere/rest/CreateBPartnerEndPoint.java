package com.trekglobal.idempiere.rest;

import org.compiere.process.ProcessInfo;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.util.Env;
import org.compiere.util.Trx;
import org.sysnova.process.CreateBPartnerLocalAPI;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Properties;

//@Path("v1/bpartner")
@Path("/bpartner")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CreateBPartnerEndPoint {

    private static final Logger log = LoggerFactory.getLogger(CreateBPartnerEndPoint.class);

    /**
     * Method to create a business partner using the provided JSON payload.
     *
     * @param jsonPayload The JSON data to create a business partner
     * @return The response indicating success or failure
     */
    @POST
    @Path("/add")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createBPartner(String jsonPayload) {
        Trx trx = null;
        try {
            // Log the incoming payload for debugging purposes
            log.info("Received request to create business partner with data: {}", jsonPayload);

            // Set the context for the current transaction
            Properties ctx = Env.getCtx();

            // Create ProcessInfo with a dummy ID (not needed if we instantiate directly)
            ProcessInfo pi = new ProcessInfo("CreateBPartnerLocalAPI", 0);

            // This is the key parameter for passing JSON data to the process
            ProcessInfoParameter param = new ProcessInfoParameter("JSONData", jsonPayload, null, null, null);
            pi.setParameter(new ProcessInfoParameter[]{param});

            // Start a new transaction
            trx = Trx.get(Trx.createTrxName("CreateBPartnerLocalAPI"), true);

            // Create and start the business partner creation process
            CreateBPartnerLocalAPI process = new CreateBPartnerLocalAPI();
            process.startProcess(ctx, pi, trx);

            // Commit the transaction if everything went well
            trx.commit();

            // Return a successful response with a message
            return Response.ok("{\"message\":\"Business Partners and Locations created successfully.\"}").build();
        } catch (Exception e) {
            // Rollback transaction if any error occurs
            if (trx != null) trx.rollback();

            // Log the error for debugging
            log.error("Error occurred while creating business partner: {}", e.getMessage());

            // Return an internal server error response with the error message
            String errorMessage = e.getMessage() != null ? e.getMessage().replace("\"", "'") : "Unknown Error";
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"" + errorMessage + "\"}")
                    .build();
        } finally {
            // Ensure transaction is closed if it's open
            if (trx != null) trx.close();
        }
    }
}
