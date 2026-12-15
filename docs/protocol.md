# Smart University: Client/Server Protocol

> Draft v1. Owner: Person 4 (Networking). Any change to this file must be announced to the team, because the client, server and Mock Server all depend on it.

## 1. Transport

- TCP socket, default port `5000` (see `config.properties`).
- Encoding: UTF-8.
- Framing: **one JSON message per line** (messages end with `\n`). JSON must never contain raw newlines (Gson's default output is compact, so this holds).
- The client sends a **Request**, the server replies with exactly one **Response**.
- Serialization: Gson. All message classes live in the `common` module.

## 2. Message format

### Request

```json
{
  "id": "b7f3c1d2",
  "action": "LOGIN",
  "token": null,
  "data": { "username": "s1001", "password": "secret" }
}
```

| Field    | Type   | Notes                                                              |
|----------|--------|--------------------------------------------------------------------|
| `id`     | string | Unique per request (e.g. UUID). Echoed back in the response.       |
| `action` | string | One of the actions in section 4.                                   |
| `token`  | string | Session token from `LOGIN`. `null` for `LOGIN` itself.             |
| `data`   | object | Action-specific payload. Use `{}` if empty.                        |

### Response

Success:

```json
{
  "id": "b7f3c1d2",
  "status": "OK",
  "data": { "token": "a1b2c3", "role": "STUDENT", "userId": 12 },
  "error": null
}
```

Failure:

```json
{
  "id": "b7f3c1d2",
  "status": "ERROR",
  "data": null,
  "error": { "code": "INVALID_CREDENTIALS", "message": "Wrong username or password" }
}
```

| Field    | Type   | Notes                                           |
|----------|--------|-------------------------------------------------|
| `id`     | string | Same as the request `id`.                       |
| `status` | string | `OK` or `ERROR`.                                |
| `data`   | object | Payload on success, `null` on error.            |
| `error`  | object | `code` (machine readable) + `message` (human).  |

## 3. Error codes

| Code                  | Meaning                                       |
|-----------------------|-----------------------------------------------|
| `INVALID_REQUEST`     | Malformed JSON or missing fields              |
| `UNKNOWN_ACTION`      | Action not recognized                         |
| `INVALID_CREDENTIALS` | Wrong username or password                    |
| `UNAUTHORIZED`        | Missing, invalid or expired token             |
| `FORBIDDEN`           | Role is not allowed to perform this action    |
| `NOT_FOUND`           | Requested record does not exist               |
| `CONFLICT`            | Duplicate or rule violation (e.g. course full)|
| `SERVER_ERROR`        | Unexpected server/database failure            |

## 4. Actions

Roles: `STUDENT`, `INSTRUCTOR`, `ADMIN`.

> The payloads below are a starting point. Adjust field names with the team, then keep this file as the single source of truth.

| Action             | Roles              | Request `data`                              | Response `data`                          |
|--------------------|--------------------|---------------------------------------------|------------------------------------------|
| `LOGIN`            | any                | `username`, `password`                      | `token`, `role`, `userId`, `fullName`    |
| `LOGOUT`           | any                | `{}`                                        | `{}`                                     |
| `GET_COURSES`      | any                | optional `semester`                         | `courses[]`                              |
| `GET_MY_COURSES`   | STUDENT            | `{}`                                        | `courses[]`                              |
| `ENROLL`           | STUDENT            | `courseId`                                  | `{}`                                     |
| `DROP_COURSE`      | STUDENT            | `courseId`                                  | `{}`                                     |
| `GET_GRADES`       | STUDENT            | optional `semester`                         | `grades[]`                               |
| `GET_TAUGHT_COURSES` | INSTRUCTOR       | `{}`                                        | `courses[]`                              |
| `GET_COURSE_STUDENTS` | INSTRUCTOR      | `courseId`                                  | `students[]`                             |
| `SUBMIT_GRADE`     | INSTRUCTOR         | `courseId`, `studentId`, `grade`            | `{}`                                     |
| `CREATE_USER`      | ADMIN              | `username`, `password`, `role`, `fullName`  | `userId`                                 |
| `UPDATE_USER`      | ADMIN              | `userId`, fields to change                  | `{}`                                     |
| `DELETE_USER`      | ADMIN              | `userId`                                    | `{}`                                     |
| `CREATE_COURSE`    | ADMIN              | `code`, `title`, `capacity`, `instructorId` | `courseId`                               |
| `UPDATE_COURSE`    | ADMIN              | `courseId`, fields to change                | `{}`                                     |
| `DELETE_COURSE`    | ADMIN              | `courseId`                                  | `{}`                                     |

## 5. Rules

1. Every action except `LOGIN` requires a valid `token`.
2. The server checks the role for every action and returns `FORBIDDEN` if not allowed.
3. Passwords are sent only in `LOGIN` and `CREATE_USER`, and stored hashed with jBCrypt. Never log passwords.
4. Dates use ISO 8601 (`2026-12-15`). IDs are integers unless stated otherwise.
5. The client must never block the JavaFX thread while waiting for a response (use `AsyncTask`).
6. One connection per client session. The server handles each connection in its own thread.

## 6. Mock Server

Until the real server and database are ready, the Mock Server implements this same protocol with hard-coded data. Client developers should code against this document, not against the mock's internals, so switching to the real server needs only a config change (`client.server.host` / `client.server.port`).

## 7. Change log

| Version | Date       | Change        |
|---------|------------|---------------|
| v1      | 2026-12-15 | First draft   |
