# Server module

The TCP server. It accepts client connections, checks each user's role, and calls the DAOs in the `database` module. Protocol details are in [`docs/protocol.md`](../docs/protocol.md).

## Main classes

| Class | Responsibility |
|---|---|
| `Server` | Accepts connections and runs each one in an `ExecutorService` thread pool |
| `ClientHandler` | Reads requests from one client and writes the responses |
| `Session` | Remembers the logged-in user for one connection |
| `Dispatcher` | Requires login, handles `LOGIN` and `LOGOUT`, and turns failures into error responses |
| `service/ServiceRouter` | Checks the role and routes each operation to a service |
| `service/*Service` | Student, instructor, administrator and shared operations |
| `mock/MockServer` | Fake server with fixed data for GUI development, no database needed |

## Run

1. Start MySQL and run `database/sql/schema.sql`, then `database/sql/sample_data.sql`.
2. Copy `config.properties.example` to `config.properties` in the project root and set the database password.
3. Run `com.university.server.Server`.

The port is `server.port` in `config.properties` (default `5000`). Do not run `MockServer` at the same time on port `5000`.

## Behaviour

- Each client is served on its own thread.
- A connection with no requests for 30 minutes is closed.
- A failure while accepting one client does not stop the server.

## Test

`LastSeatRaceTest` logs in three clients over sockets and makes them register for a course with one seat, 20 times. Exactly one must succeed each time. It is skipped if the database is unavailable.