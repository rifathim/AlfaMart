package com.trekglobal.idempiere.rest.api.v1.bpartner;

import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement
public class BaseResponse {
    private boolean success;
    private String message;
    private Object data;

    public BaseResponse() {}

    public BaseResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public BaseResponse(boolean success, String message, Object data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    // Getters and Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Object getData() { return data; }
    public void setData(Object data) { this.data = data; }
}