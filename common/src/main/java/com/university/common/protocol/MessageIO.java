package com.university.common.protocol;

import com.google.gson.JsonParseException;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public final class MessageIO {
    public static final int MAX_FRAME = 1_048_576; // 1 MB

    private MessageIO() {}

    public static void write(DataOutputStream out, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        out.writeInt(bytes.length);
        out.write(bytes);
        out.flush();
    }

    public static String read(DataInputStream in) throws IOException {
        int length = in.readInt();
        if (length <= 0 || length > MAX_FRAME) {
            throw new IOException("Invalid frame length: " + length);
        }
        byte[] bytes = new byte[length];
        in.readFully(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    public static void writeRequest(DataOutputStream out, Request r) throws IOException {
        write(out, Json.GSON.toJson(r));
    }

    public static void writeResponse(DataOutputStream out, Response r) throws IOException {
        write(out, Json.GSON.toJson(r));
    }

    /**
     * IOException = frame غلط أو الـ client قفل (الـ connection تتقفل).
     * JsonParseException = JSON مش سليم (الـ handler يرد INVALID_REQUEST
     * والـ connection تفضل مفتوحة).
     */
    public static Request readRequest(DataInputStream in) throws IOException {
        Request r = Json.GSON.fromJson(read(in), Request.class);
        if (r == null) throw new JsonParseException("Empty request");
        return r;
    }

    public static Response readResponse(DataInputStream in) throws IOException {
        Response r = Json.GSON.fromJson(read(in), Response.class);
        if (r == null) throw new JsonParseException("Empty response");
        return r;
    }
}