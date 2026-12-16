Person 5 – Final Report

Multithreading, Integration & Testing

1. Introduction

This report describes the work assigned to Person 5 in the Smart University Management System project, focusing on multithreading, asynchronous network operations, integration, and testing.

2. AsyncTask Implementation

Created "AsyncTask.java" in:

"client/src/main/java/com/university/client/network/"

The class extends JavaFX "Task<Response>" and uses an "ExecutorService" with a fixed thread pool of four threads.

Main features:

- Executes server requests in background threads.
- Uses "ServerConnection" to send requests.
- Prevents waiting for network responses on the JavaFX Application Thread when started through its background executor.
- Handles "InterruptedException" and "ExecutionException".
- Provides a shutdown method.

3. Unit Testing

Created "AsyncTaskTest.java" in:

"client/src/test/java/com/university/client/network/"

The tests check:

- Rejecting a null request.
- Creating an AsyncTask using a valid LOGIN request.

4. Automated Testing with GitHub Actions

Created the workflow:

".github/workflows/maven.yml"

The workflow:

- Runs on pushes and pull requests.
- Sets up JDK 17.
- Executes Maven tests using "mvn -B test".

Result: The GitHub Actions Maven workflow completed successfully.

5. Existing Network Support

The project includes "ServerConnection.java", which uses:

- ExecutorService.
- CompletableFuture.
- AtomicInteger for request IDs.
- Platform.runLater for JavaFX callbacks.

6. Pending Integration and Concurrency Work

The following tasks require the completed server and database implementations:

- Server-side thread management.
- Synchronization of shared resources.
- Handling multiple clients simultaneously.
- Preventing conflicts when two students register for the last available course seat.
- Safe concurrent database operations.
- Testing two clients competing for the last seat.
- Testing every operation from the GUI through the server to the database.
- Integrating AsyncTask into the client screens.

7. Limitations

The current successful Maven workflow confirms that the configured Maven test run passed. It does not confirm that all runtime concurrency scenarios or full GUI-to-database integration have been tested.

Server-side concurrency and full integration testing remain pending until the server and database modules are ready.

8. Conclusion

The client-side AsyncTask helper, basic unit tests, and automated Maven testing workflow have been created.

Further work is required to complete server-side multithreading, synchronization, concurrency testing, and full system integration.