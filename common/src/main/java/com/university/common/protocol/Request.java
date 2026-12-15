package com.university.common.protocol;

import com.google.gson.JsonObject;

public class Request {
    public int requestId;
    public String op;
    public JsonObject data = new JsonObject();

    public Request() {}

    public Request(int requestId, String op, JsonObject data) {
        this.requestId = requestId;
        this.op = op;
        this.data = data == null ? new JsonObject() : data;
    }


    public static Request of(String op) {
        Request r = new Request();
        r.op = op;
        return r;
    }

    public Request with(String key, String value) {
        data.addProperty(key, value);
        return this;
    }

    public Request with(String key, Number value) {
        data.addProperty(key, value);
        return this;
    }

    public Request with(String key, Boolean value) {
        data.addProperty(key, value);
        return this;
    }
}