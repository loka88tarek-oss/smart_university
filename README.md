# Smart University Management System

A Java 17 desktop application for managing university courses, enrollments, grades, users, and reports. The system uses JavaFX for the client, TCP sockets for communication, JSON messages, and MySQL for persistent storage.

## Features

- **Students:** browse courses, view course details, register or drop courses, view their courses and grades, and manage their profile.
- **Instructors:** view assigned courses and class lists, and update student grades.
- **Administrators:** manage users and courses, assign instructors, set course capacity, and view reports.
- **Networking:** client-server communication over TCP using length-prefixed UTF-8 JSON messages.
- **Access control:** server-side role checks protect operations.

## Project Modules

| Module | Purpose |
|---|---|
| `common` | Shared DTOs and request/response protocol |
| `database` | MySQL schema, JDBC DAOs, and database configuration |
| `server` | TCP server, client sessions, dispatcher, authorization, and services |
| `client` | JavaFX user interface and asynchronous server communication |

## Requirements

- Java 17
- MySQL Server 8.x
- Maven
- MySQL Workbench is recommended for running the SQL setup files

## Database Setup

1. Start MySQL Server and connect to the local instance in MySQL Workbench.
2. Open and run `database/sql/schema.sql`.
3. Open and run `database/sql/sample_data.sql`.
4. In the project root, copy `config.properties.example` to a new file named `config.properties`.
5. In `config.properties`, replace `CHANGE_ME` with the password for your MySQL `root` account.

The default configuration connects to `localhost:3306` and uses the `smart_university` database. Keep your real `config.properties` private; it is excluded from Git.

> **Warning:** `schema.sql` drops and recreates the project tables in `smart_university`. Running it again deletes existing data in those tables.

## Sample Accounts

The sample data uses the password `1234` for each account:

| Role | Username |
|---|---|
| Student | `student1`, `student2`, `student3` |
| Instructor | `instructor1`, `instructor2` |
| Administrator | `admin` |

These accounts are for local development and demonstration only.

## Build and Test

From the project root, run:

```bash
mvn test
```

The GitHub Actions workflow also runs the Maven test suite on pushes and pull requests. Database-dependent tests are skipped when the configured MySQL database is unavailable.

## Run the Application

Start the **Server** first, then start the JavaFX **Client**.

In IntelliJ IDEA:

1. Load the Maven project.
2. Run `com.university.server.Server`.
3. Run `com.university.client.Launcher`.

The default server port is `5000`. The client connects to `localhost:5000` unless changed in `config.properties`:

```properties
server.port=5000                # port the server listens on
client.server.host=localhost    # where the client connects
client.server.port=5000         # must match server.port
```

To run the client on another machine, set `client.server.host` to the server machine's IP address. If `config.properties` or a key is missing, the client falls back to `localhost:5000`.

## Protocol

Each TCP message contains a 4-byte length prefix followed by a UTF-8 JSON payload. The protocol limits a message to 1 MiB. See [`docs/protocol.md`](docs/protocol.md) for the request and response format and supported operations.