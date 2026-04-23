package com.trekglobal.idempiere.rest;

import org.compiere.process.ProcessInfo;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.util.Env;
import org.compiere.util.Trx;
import org.sysnova.process.CreateUOMLocalAPI;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Properties;

@Path("/uom")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CreateUOMEndPoint {

    private static final Logger log = LoggerFactory.getLogger(CreateUOMEndPoint.class);

    /**
     * Method to create a uom using the provided JSON payload.
     *
     * @param jsonPayload The JSON data to create a business partner
     * @return The response indicating success or failure
     */
    @POST
    @Path("/add")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createUOM(String jsonPayload) {
        Trx trx = null;
        try {
            log.info("Received request to create UOM with data: {}", jsonPayload);
            Properties ctx = Env.getCtx();
            ProcessInfo pi = new ProcessInfo("CreateUOMLocalAPI", 0);
            // This is the key parameter for passing JSON data to the process
            ProcessInfoParameter param = new ProcessInfoParameter("JSONData", jsonPayload, null, null, null);
            pi.setParameter(new ProcessInfoParameter[]{param});

            // Start a new transaction
            trx = Trx.get(Trx.createTrxName("CreateUOMLocalAPI"), true);
            CreateUOMLocalAPI process = new CreateUOMLocalAPI();
            process.startProcess(ctx, pi, trx);
            trx.commit();

            // Return a successful response with a message
            return Response.ok("{\"message\":\"UOM created successfully.\"}").build();
        } catch (Exception e) {
            if (trx != null) trx.rollback();
            log.error("Error occurred while creating UOM: {}", e.getMessage());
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
