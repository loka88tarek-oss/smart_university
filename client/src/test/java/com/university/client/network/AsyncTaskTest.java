
package com.university.client.network;

import com.university.common.protocol.Op;
import com.university.common.protocol.Request;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AsyncTaskTest {

    @Test
    void shouldRejectNullRequest() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new AsyncTask(null)
        );
    }

    @Test
    void shouldAcceptValidRequest() {
        Request request = Request.of(Op.LOGIN);

        AsyncTask task = new AsyncTask(request);

        assertNotNull(task);
    }
}

