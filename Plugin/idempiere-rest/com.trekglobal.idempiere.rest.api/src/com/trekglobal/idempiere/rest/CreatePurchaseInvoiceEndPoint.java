package com.trekglobal.idempiere.rest;

import org.compiere.process.ProcessInfo;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.util.Env;
import org.compiere.util.Trx;

import org.sysnova.process.PurchaseInvoiceLocalAPI;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Properties;

/**
 * REST endpoint for creating Purchase Invoices via JSON payload.
 * Works under /api/v1/purchaseinvoice/add
 */
/**Create by Shanzida 2025-10-30**/
@Path("/purchaseinvoice") 
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CreatePurchaseInvoiceEndPoint {

    private static final Logger log = LoggerFactory.getLogger(CreatePurchaseInvoiceEndPoint.class);

    /**
     * Create Purchase Invoice from JSON payload.
     * @param jsonPayload JSON data for purchase invoice and its lines
     * @return JSON response message
     */
    @POST
    @Path("/add")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createPurchaseInvoice(String jsonPayload) {
        Trx trx = null;
        try {
            // Log payload for debugging
            log.info("Received request to create Purchase Invoice with data: {}", jsonPayload);

            // Get iDempiere context
            Properties ctx = Env.getCtx();

            // Prepare process info
            ProcessInfo pi = new ProcessInfo("PurchaseInvoiceLocalAPI", 0);
            
            // ✅ Pass JSON directly to the process as serializable object
            pi.setSerializableObject(jsonPayload);

            // Begin new transaction
            trx = Trx.get(Trx.createTrxName("PurchaseInvoiceLocalAPI"), true);

            // Instantiate and execute the process
            PurchaseInvoiceLocalAPI process = new PurchaseInvoiceLocalAPI();
            
            // Execute the process. The boolean result only indicates if the runner started successfully.
            process.startProcess(ctx, pi, trx); 

            // --- CRITICAL FIX: CHECK PROCESSINFO STATUS ---
            String processSummary = pi.getSummary() != null ? pi.getSummary() : "Process completed with no summary message.";
            boolean isSuccessful = !pi.isError();
            
            log.info("Process completed. Success: {}, Summary: {}", isSuccessful, processSummary);

            // Prepare response based on actual process outcome
            if (isSuccessful) {
                trx.commit();
                // Return 200 OK with the success message from the process summary
                String responseMsg = "" + processSummary;
                return Response.ok("{\"message\": \"" + responseMsg + "\"}").build();
            } else {
                if (trx != null) trx.rollback();
                // Return 400 BAD REQUEST with the error message from the process summary
                String errorMsg = "Error creating Purchase Invoice: " + processSummary;
                // Sanitize the message to prevent JSON breaking
                errorMsg = errorMsg.replace("\"", "'").replace("\n", " ");
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\": \"" + errorMsg + "\"}")
                        .build();
            }


        } catch (Exception e) {
            if (trx != null) trx.rollback();
            log.error("Error creating Purchase Invoice: {}", e.getMessage(), e);
            String msg = e.getMessage() != null ? e.getMessage().replace("\"", "'") : "Unknown error";
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"" + msg + "\"}")
                    .build();
        } finally {
            if (trx != null) trx.close();
        }
    }
}
