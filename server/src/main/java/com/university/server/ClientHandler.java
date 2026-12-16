package com.university.server;

import com.google.gson.JsonParseException;
import com.university.common.protocol.ErrorCode;
import com.university.common.protocol.MessageIO;
import com.university.common.protocol.Request;
import com.university.common.protocol.Response;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.Socket;

/** Serves one client: read a request, dispatch it, write the response. */
public class ClientHandler implements Runnable {

    private final Socket socket;
    private final Dispatcher dispatcher;
    private final Session session = new Session(); // one per connection

    public ClientHandler(Socket socket, Dispatcher dispatcher) {
        this.socket = socket;
        this.dispatcher = dispatcher;
    }

    @Override
    public void run() {
        System.out.println("Client connected: " + socket.getRemoteSocketAddress());
        try (socket;
             DataInputStream in = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
             DataOutputStream out = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()))) {
            while (true) {
                Response response;
                try {
                    Request request = MessageIO.readRequest(in);
                    response = dispatcher.dispatch(request, session);
                } catch (JsonParseException e) {
                    response = Response.error(0, ErrorCode.INVALID_REQUEST, "Malformed JSON");
                }
                MessageIO.writeResponse(out, response);
            }
        } catch (EOFException e) {
            System.out.println("Client disconnected");
        } catch (IOException e) {
            System.out.println("Connection closed: " + e.getMessage());
        }
    }
}
