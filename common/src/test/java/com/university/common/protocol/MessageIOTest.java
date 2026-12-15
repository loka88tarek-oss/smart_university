package com.university.common.protocol;

import com.google.gson.JsonParseException;
import org.junit.jupiter.api.Test;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;

class MessageIOTest {

    private static DataInputStream inputOf(ByteArrayOutputStream bytes) {
        return new DataInputStream(new ByteArrayInputStream(bytes.toByteArray()));
    }

    @Test
    void requestRoundTrip() throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        Request req = Request.of(Op.REGISTER_COURSE).with("courseId", 12);
        req.requestId = 17;
        MessageIO.writeRequest(new DataOutputStream(bytes), req);

        Request back = MessageIO.readRequest(inputOf(bytes));
        assertEquals(17, back.requestId);
        assertEquals("REGISTER_COURSE", back.op);
        assertEquals(12, back.data.get("courseId").getAsInt());
    }

    @Test
    void errorResponseRoundTrip() throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        MessageIO.writeResponse(new DataOutputStream(bytes),
                Response.error(17, ErrorCode.COURSE_FULL, "No seats available in this course"));

        Response back = MessageIO.readResponse(inputOf(bytes));
        assertFalse(back.isSuccess());
        assertEquals(17, back.requestId);
        assertEquals("COURSE_FULL", back.code);
        assertNull(back.data);
    }

    @Test
    void successResponseCarriesData() throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        java.util.Map<String, Integer> payload = new java.util.HashMap<>();
        payload.put("enrollmentId", 88);
        payload.put("availableSeats", 3);
        MessageIO.writeResponse(new DataOutputStream(bytes),
                Response.ok(17, "Registered successfully", payload));

        Response back = MessageIO.readResponse(inputOf(bytes));
        assertTrue(back.isSuccess());
        assertNull(back.code);
        assertEquals(88, back.data.getAsJsonObject().get("enrollmentId").getAsInt());
    }

    @Test
    void arabicTextSurvivesUtf8() throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        MessageIO.writeResponse(new DataOutputStream(bytes),
                Response.error(1, ErrorCode.NOT_FOUND, "الكورس مش موجود"));
        assertEquals("الكورس مش موجود", MessageIO.readResponse(inputOf(bytes)).message);
    }

    @Test
    void invalidFrameLengthThrowsIOException() {
        byte[] bad = {0, 0, 0, 0}; // length = 0
        assertThrows(IOException.class,
                () -> MessageIO.read(new DataInputStream(new ByteArrayInputStream(bad))));
    }

    @Test
    void oversizedFrameThrowsIOException() throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        new DataOutputStream(bytes).writeInt(MessageIO.MAX_FRAME + 1);
        assertThrows(IOException.class, () -> MessageIO.read(inputOf(bytes)));
    }

    @Test
    void malformedJsonThrowsJsonParseException() throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        MessageIO.write(new DataOutputStream(bytes), "{not json");
        assertThrows(JsonParseException.class, () -> MessageIO.readRequest(inputOf(bytes)));
    }

    @Test
    void cutOffStreamThrowsEOF() {
        assertThrows(EOFException.class,
                () -> MessageIO.read(new DataInputStream(new ByteArrayInputStream(new byte[0]))));
    }
}