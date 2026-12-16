package com.university.server;
import com.university.server.service.ServiceRouter;
import com.university.common.protocol.ErrorCode;
import com.university.common.protocol.Op;
import com.university.common.protocol.Request;
import com.university.common.protocol.Response;
import com.university.database.DaoException;
import com.university.server.service.AuthService;


/** Routes each op to its service and turns every failure into an error Response. */
public class Dispatcher {
    private final ServiceRouter router = new ServiceRouter();
    private final AuthService auth;

    public Dispatcher(AuthService auth) {
        this.auth = auth;
    }

    public Response dispatch(Request request, Session session) {
        int id = request.requestId;
        if (request.op == null || request.data == null) {
            return Response.error(id, ErrorCode.INVALID_REQUEST, "Missing op or data");
        }
        // Everything except LOGIN needs a logged-in user.
        if (!Op.LOGIN.equals(request.op) && !session.isLoggedIn()) {
            return Response.error(id, ErrorCode.NOT_LOGGED_IN, "Please log in first");
        }

        try {
            switch (request.op) {
                case Op.LOGIN:
                    return auth.login(request, session);
                case Op.LOGOUT:
                    return auth.logout(request, session);
                default:
                    return router.handle(request, session.getUser());
            }
        } catch (DaoException e) {
            return Response.error(id, e.getCode(), e.getMessage());
        } catch (RuntimeException e) {
            System.err.println("Error while handling " + request.op + ": " + e);
            return Response.error(id, ErrorCode.SERVER_ERROR, "Unexpected server error");
        }
    }
}
