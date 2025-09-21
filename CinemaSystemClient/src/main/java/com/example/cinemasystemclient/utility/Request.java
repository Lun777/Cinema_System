package com.example.cinemasystemclient.utility;

import com.example.cinemasystemclient.enums.RequestType;

public class Request {
    private RequestType requestType;
    private String requestMessage;

    public Request(RequestType type, String message) {
        this.requestType = type;
        this.requestMessage = message;
    }

    public Request() {

    }

    public void setRequestType(RequestType requestType) {
        this.requestType = requestType;
    }

    public void setRequestMessage(String requestMessage) {
        this.requestMessage = requestMessage;
    }

    public RequestType getRequestType() {
        return requestType;
    }

    public String getRequestMessage() {
        return requestMessage;
    }
}
