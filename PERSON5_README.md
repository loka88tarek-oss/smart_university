Person 5 – Multithreading, Integration & Testing

1. Responsibilities

My responsibilities in the Smart University Management System project include:

- Implementing Multithreading.
- Using ExecutorService to manage background tasks.
- Implementing Synchronization to protect shared resources.
- Handling multiple clients simultaneously.
- Preventing conflicts during course registration.
- Ensuring JavaFX Application Thread is not blocked by network requests.
- Handling concurrent database operations safely.
- Implementing an AsyncTask helper using JavaFX Task.
- Integration and concurrency testing.

2. Implemented Work

AsyncTask.java

Created "AsyncTask.java" inside:

"client/src/main/java/com/university/client/network/"

This class extends JavaFX "Task<Response>" and executes server requests in background threads.

Main features:

- Uses ExecutorService with a fixed thread pool of 4 threads.
- Sends requests through ServerConnection.
- Prevents blocking the JavaFX Application Thread while waiting for server responses.
- Handles InterruptedException and ExecutionException.
- Provides a shutdown method to stop the executor.

3. Existing Network Support

The project contains "ServerConnection.java", which uses:

- ExecutorService.
- CompletableFuture.
- AtomicInteger for request IDs.
- Platform.runLater to update the JavaFX interface.

4. Pending Work

The following tasks require integration with the server and database modules:

- Server-side ExecutorService.
- Synchronization for shared resources.
- Preventing simultaneous registration conflicts.
- Concurrent database operation testing.
- Testing multiple clients simultaneously.
- Full integration testing from GUI to database.

5. Testing Status

AsyncTask has been created but still requires compilation and runtime testing.

Full concurrency and integration tests are pending.

6. Conclusion

Person 5 is responsible for background task execution, multithreading, synchronization, integration, and testing to ensure safe and reliable concurrent operations.