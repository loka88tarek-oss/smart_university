Person 5 – Multithreading, Integration & Testing

1. Responsibilities

My responsibilities in the Smart University Management System include:

- Implementing multithreading.
- Using ExecutorService for background tasks.
- Implementing synchronization to protect shared resources.
- Handling multiple clients simultaneously.
- Preventing conflicts during course registration.
- Ensuring JavaFX Application Thread is not blocked by network requests.
- Handling concurrent database operations safely.
- Implementing an AsyncTask helper using JavaFX Task.
- Integration and concurrency testing.

2. Implemented Work

AsyncTask.java

Created in:

"client/src/main/java/com/university/client/network/"

Features:

- Extends JavaFX "Task<Response>".
- Uses a fixed thread pool of 4 background threads.
- Sends requests through "ServerConnection".
- Keeps network waiting off the JavaFX Application Thread.
- Handles "InterruptedException" and "ExecutionException".
- Provides a shutdown method.

AsyncTaskTest.java

Created in:

"client/src/test/java/com/university/client/network/"

Includes tests for:

- Rejecting a null request.
- Accepting a valid LOGIN request.

3. Automated Testing

Created a GitHub Actions workflow:

".github/workflows/maven.yml"

The workflow:

- Runs on pushes and pull requests.
- Sets up JDK 17.
- Runs Maven tests using "mvn -B test".

Status: The Maven workflow completed successfully on GitHub.

4. Existing Network Support

The project also contains "ServerConnection.java", which uses:

- ExecutorService.
- CompletableFuture.
- AtomicInteger for request IDs.
- Platform.runLater for JavaFX UI callbacks.

5. Pending Work

The following tasks require integration with the completed server and database modules:

- Server-side ExecutorService.
- Synchronization for shared resources.
- Preventing simultaneous course registration conflicts.
- Safe concurrent database operations.
- Testing multiple clients simultaneously.
- Full integration testing from GUI to database.

6. Testing Limitations

The successful GitHub Actions run confirms that the current Maven test workflow passed.

However, actual runtime concurrency testing and full GUI-to-database integration testing are still pending.

7. Conclusion

Person 5 has implemented the client-side AsyncTask helper, basic unit tests, and automated Maven testing through GitHub Actions. Server-side concurrency, synchronization, and full integration testing remain pending.