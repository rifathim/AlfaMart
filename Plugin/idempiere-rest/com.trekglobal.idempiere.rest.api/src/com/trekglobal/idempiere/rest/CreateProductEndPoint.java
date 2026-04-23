package com.trekglobal.idempiere.rest;

import org.compiere.process.ProcessInfo;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.util.Env;
import org.compiere.util.Trx;
import org.sysnova.process.CreateProductLocalAPI;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Properties;

//@Path("v1/bpartner")
@Path("/product")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CreateProductEndPoint {

    private static final Logger log = LoggerFactory.getLogger(CreateProductEndPoint.class);

    /**
     * Method to create a Product using the provided JSON payload.
     *
     * @param jsonPayload The JSON data to create a business partner
     * @return The response indicating success or failure
     */
    @POST
    @Path("/add")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createProduct(String jsonPayload) {
        Trx trx = null;
        try {
            // Log the incoming payload for debugging purposes
            log.info("Received request to create Product with data: {}", jsonPayload);
            Properties ctx = Env.getCtx();
            ProcessInfo pi = new ProcessInfo("CreateProductLocalAPI", 0);

            // This is the key parameter for passing JSON data to the process
            ProcessInfoParameter param = new ProcessInfoParameter("JSONData", jsonPayload, null, null, null);
            pi.setParameter(new ProcessInfoParameter[]{param});

            // Start a new transaction
            trx = Trx.get(Trx.createTrxName("CreateProductLocalAPI"), true);
            CreateProductLocalAPI process = new CreateProductLocalAPI();
            process.startProcess(ctx, pi, trx);
            trx.commit();
            return Response.ok("{\"message\":\"Product created successfully.\"}").build();
        } catch (Exception e) {
            if (trx != null) trx.rollback();
            log.error("Error occurred while creating Product: {}", e.getMessage());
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
