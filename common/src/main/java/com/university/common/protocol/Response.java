package com.university.common.protocol;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import java.util.List;

public class Response {
    public static final String SUCCESS = "SUCCESS";
    public static final String ERROR = "ERROR";

    public int requestId;
    public String status;   // SUCCESS | ERROR
    public String code;     // null on success
    public String message;
    public JsonElement data;

    public Response() {}

    public static Response ok(int requestId, String message, JsonElement data) {
        Response r = new Response();
        r.requestId = requestId;
        r.status = SUCCESS;
        r.message = message;
        r.data = data == null ? new JsonObject() : data;
        return r;
    }

    public static Response ok(int requestId, String message, Object payload) {
        return ok(requestId, message, Json.GSON.toJsonTree(payload));
    }

    public static Response error(int requestId, String code, String message) {
        Response r = new Response();
        r.requestId = requestId;
        r.status = ERROR;
        r.code = code;
        r.message = message;
        r.data = null;
        return r;
    }

    public boolean isSuccess() {
        return SUCCESS.equals(status);
    }

    public <T> T getData(Class<T> type) {
        return Json.GSON.fromJson(data, type);
    }

    public <T> List<T> getDataList(Class<T> elementType) {
        return Json.GSON.fromJson(
                data, TypeToken.getParameterized(List.class, elementType).getType());
    }
}