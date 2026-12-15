# Smart University: Client/Server Protocol

> Version 1.0 — This document describes the protocol implemented by the current `common` module. Update it whenever the shared protocol classes change, and tell the team so the client, server, and Mock Server stay in sync.

## 1. Transport and framing

- Communication uses TCP sockets.
- The default port is `5000`, configured with `server.port` and `client.server.port` in `config.properties`.
- JSON is encoded as UTF-8.
- Each message is framed as:
    1. A 4-byte signed integer containing the number of JSON bytes (`DataOutputStream.writeInt`).
    2. The JSON bytes.
- The frame length must be between 1 byte and 1,048,576 bytes (1 MB).
- A client sends one `Request` and receives one `Response` for each operation. The connection can carry multiple request/response pairs.
- JSON is serialized and parsed with Gson. The shared message classes are in the `common` module.

## 2. Request

A request has these fields:

| Field | Type | Description |
|---|---|---|
| `requestId` | integer | Set by `ServerConnection`; the server must copy it into the matching response. |
| `op` | string | Operation name, such as `LOGIN` or `GET_COURSES`. |
| `data` | JSON object | Operation-specific values. Defaults to an empty object. |

Example:

```json
{
  "requestId": 1,
  "op": "LOGIN",
  "data": {
    "username": "student1",
    "password": "secret"
  }
}
```

The client can build requests with `Request.of(Op.LOGIN)` and add primitive fields with `.with("username", "student1")`. For fields that need other JSON types, populate the public `data` object directly.

## 3. Response

A response has these fields:

| Field | Type | Description |
|---|---|---|
| `requestId` | integer | Must match the request's `requestId`. |
| `status` | string | `SUCCESS` or `ERROR`. |
| `code` | string or null | Error code on failure; null on success. |
| `message` | string | Human-readable result or error message. |
| `data` | JSON value or null | Result payload on success; null on error. |

Success example:

```json
{
  "requestId": 1,
  "status": "SUCCESS",
  "code": null,
  "message": "Logged in",
  "data": {
    "id": 1,
    "username": "student1",
    "fullName": "Test Student",
    "role": "STUDENT"
  }
}
```

Error example:

```json
{
  "requestId": 1,
  "status": "ERROR",
  "code": "INVALID_CREDENTIALS",
  "message": "Wrong username or password",
  "data": null
}
```

Use `Response.ok(requestId, message, payload)` for success and `Response.error(requestId, code, message)` for failure.

## 4. Operations

Operation names are defined in `Op.java`. The payload details below are agreed field names for the client and server; the server must validate required fields and permissions.

| Operation | Expected request data |
|---|---|
| `LOGIN` | `username`, `password` |
| `LOGOUT` | Empty object |
| `GET_PROFILE` | Empty object |
| `UPDATE_PROFILE` | Profile fields to update |
| `GET_COURSES` | Optional filters, such as `semester` |
| `GET_COURSE_DETAILS` | `courseId` |
| `REGISTER_COURSE` | `courseId` |
| `DROP_COURSE` | `courseId` |
| `GET_MY_COURSES` | Empty object |
| `VIEW_GRADES` | Optional filters, such as `semester` |
| `GET_ASSIGNED_COURSES` | Empty object |
| `GET_COURSE_STUDENTS` | `courseId` |
| `UPDATE_GRADE` | `courseId`, `studentId`, `grade` |
| `GET_USERS` | Optional filters |
| `CREATE_USER` | User fields, including `username`, `password`, `role`, and `fullName` |
| `UPDATE_USER` | `userId` and fields to update |
| `DELETE_USER` | `userId` |
| `ADD_COURSE` | Course fields |
| `UPDATE_COURSE` | `courseId` and fields to update |
| `DELETE_COURSE` | `courseId` |
| `ASSIGN_INSTRUCTOR` | `courseId`, `instructorId` |
| `SET_CAPACITY` | `courseId`, `capacity` |
| `GET_REPORTS` | Optional report filters |

The response `data` shape depends on the operation. For example, course-list operations should return course data, while operations without a result may return an empty JSON object.

## 5. Error codes

The constants are defined in `ErrorCode.java`.

| Code | Use |
|---|---|
| `INVALID_REQUEST` | The JSON request cannot be parsed or the request is invalid. |
| `VALIDATION_ERROR` | A field is missing or has an invalid value. |
| `INVALID_CREDENTIALS` | Login details are incorrect. |
| `NOT_LOGGED_IN` | The operation requires a logged-in user. |
| `NOT_AUTHORIZED` | The user does not have permission for the operation. |
| `NOT_FOUND` | The requested record does not exist. |
| `ALREADY_REGISTERED` | The student is already registered in the course. |
| `COURSE_FULL` | The course has no available seats. |
| `DUPLICATE` | The operation would create a duplicate record. |
| `CONFLICT` | The operation conflicts with a project rule or current data. |
| `DB_ERROR` | A database operation failed. |
| `SERVER_ERROR` | An unexpected server error occurred. |

## 6. Connection and error handling

- `ServerConnection` performs socket I/O on a single background thread, so requests on the connection stay in order and do not block the JavaFX Application Thread.
- The current client uses a 5-second connection timeout and a 15-second read timeout.
- If a frame has an invalid length, or the connection closes while a frame is being read, the I/O layer throws `IOException`; the connection should be closed.
- If the frame is valid but its contents are malformed JSON, parsing throws `JsonParseException`. The server should respond with `INVALID_REQUEST` and may keep the connection open.
- The server should return one response for each validly framed request and preserve its `requestId`.
- The server must validate request fields and check the user's role before performing an operation.

## 7. Authentication and roles

The current `Request` class has no token or session field. After login, the server and team must agree how the authenticated user/session will be associated with later requests before implementing protected operations.

Project roles are `STUDENT`, `INSTRUCTOR`, and `ADMIN`. The server is responsible for checking that the authenticated role can perform each operation.

Passwords are sent only for login and account creation. Store passwords as BCrypt hashes and never log plaintext passwords.

## 8. Mock Server

`MockServer` listens on port `5000` and returns fixed sample data for `LOGIN` and `GET_COURSES`. Other recognized or unrecognized operations currently receive a generic mock success response. This behavior is only for UI development; the real server must validate operations and return the appropriate response and error codes.

## 9. Change log

| Version | Date | Change |
|---|---|---|
| 1.0 | 2026-12-15 | Documented the current length-prefixed JSON protocol and shared message classes. |