package com.trekglobal.idempiere.rest.api.v1.bpartner;

import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.util.Env;
import org.compiere.util.Trx;
import com.sysnova.idempiere.rest.dto.*;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.Properties;

@Path("/custom")
public class OrderSaveService {

    @POST
    @Path("/ordersave")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response saveOrder(OrderDTO orderDto) {
        String trxName = Trx.createTrxName("REST_OrderSave");
        Trx trx = Trx.get(trxName, true);
        Properties ctx = Env.getCtx();

        try {
            MOrder order = new MOrder(ctx, 0, trxName);
            order.setAD_Org_ID(orderDto.AD_Org_ID);
            order.setC_DocTypeTarget_ID(orderDto.C_DocTypeTarget_ID);
            order.setC_BPartner_ID(orderDto.C_BPartner_ID);
            order.setDescription(orderDto.Description);

            if (!order.save()) {
                trx.rollback();
                return Response.status(400).entity("{\"error\": \"Failed to save order: " + order.getProcessMsg() + "\"}").build();
            }

            if (orderDto.lines != null) {
                for (OrderDTO.OrderLineDTO lineDto : orderDto.lines) {
                    MOrderLine line = new MOrderLine(order);
                    line.setM_Product_ID(lineDto.M_Product_ID);
                    line.setQtyOrdered(lineDto.QtyOrdered);
                    line.setPriceActual(lineDto.PriceActual);

                    if (!line.save()) {
                        trx.rollback();
                        //return Response.status(400).entity("{\"error\": \"Failed to save order line: " + line.getProcessMsg() + "\"}").build();
                        String errorMsg = order.getProcessMsg();
                        if (errorMsg == null) errorMsg = "Unknown error";
                        errorMsg = errorMsg.replace("\"", "'");
                        return Response.status(400).entity("{\"error\": \"Failed to save order: " + errorMsg + "\"}").build();
                    }
                }
            }
            trx.commit(true);
            return Response.ok("{\"success\": true, \"Order_ID\": " + order.get_ID() + "}").build();

        } catch (Exception e) {
            trx.rollback();
            return Response.status(500).entity("{\"error\": \"" + e.getMessage() + "\"}").build();
        } finally {
            trx.close();
        }
    }
}