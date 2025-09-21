package com.example.cinemasystemclient.utility;

import com.example.cinemasystemclient.enums.ResponseStatus;

public class Response {
    private ResponseStatus responseStatus;
    private String responseMessage;

    public Response() {
    }

    public Response(ResponseStatus responseType, String responseMessage) {
        this.responseStatus = responseType;
        this.responseMessage = responseMessage;
    }

    public void setResponseStatus(ResponseStatus responseStatus) {
        this.responseStatus = responseStatus;
    }

    public void setResponseMessage(String responseMessage) {
        this.responseMessage = responseMessage;
    }

    public ResponseStatus getResponseStatus() {
        return responseStatus;
    }

    public String getResponseMessage() {
        return responseMessage;
    }
}
