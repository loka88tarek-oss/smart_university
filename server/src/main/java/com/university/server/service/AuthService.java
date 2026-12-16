package com.university.server.service;

import com.google.gson.JsonElement;
import com.university.common.model.UserDTO;
import com.university.common.protocol.ErrorCode;
import com.university.common.protocol.Request;
import com.university.common.protocol.Response;
import com.university.database.DaoException;
import com.university.database.dao.UserDAO;
import com.university.server.Session;

public class AuthService {

    private final UserDAO users;

    public AuthService(UserDAO users) {
        this.users = users;
    }

    public Response login(Request request, Session session) throws DaoException {
        String username = required(request, "username");
        String password = required(request, "password");
        session.logout(); // a failed login must not keep the previous user
        UserDTO user = users.authenticate(username, password);
        session.login(user);
        return Response.ok(request.requestId, "Logged in", (Object) user);
    }

    public Response logout(Request request, Session session) {
        session.logout();
        return Response.ok(request.requestId, "Logged out", (JsonElement) null);
    }

    public Response getProfile(Request request, Session session) throws DaoException {
        UserDTO user = users.getById(session.getUser().userId);
        return Response.ok(request.requestId, "OK", (Object) user);
    }

    private static String required(Request request, String field) throws DaoException {
        JsonElement value = request.data.get(field);
        if (value == null || !value.isJsonPrimitive() || value.getAsString().isBlank()) {
            throw new DaoException(ErrorCode.VALIDATION_ERROR, field + " is required");
        }
        return value.getAsString();
    }
}
