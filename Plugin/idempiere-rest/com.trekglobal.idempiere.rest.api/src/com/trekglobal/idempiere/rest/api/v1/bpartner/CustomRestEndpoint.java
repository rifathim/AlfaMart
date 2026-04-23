package com.trekglobal.idempiere.rest.api.v1.bpartner;

import javax.ws.rs.Consumes;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import com.trekglobal.idempiere.rest.api.v1.bpartner.BaseResponse;


@Path("sys/custom")
public class CustomRestEndpoint {

    @GET
    @Path("/test")
    @Produces(MediaType.APPLICATION_JSON)
    public BaseResponse testEndpoint() {
        return new BaseResponse(true, "Custom REST endpoint is working in iDempiere 12");
    }

    // simple POJO response
    public static class BaseResponse {
        public boolean success;
        public String message;

        public BaseResponse(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }
}

