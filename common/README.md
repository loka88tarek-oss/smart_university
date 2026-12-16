# Common module

Code shared by the client, the server and the database module, so all of them use the same data and message format.

## Contents

| Package or class | Responsibility |
|---|---|
| `model` | Data objects for users, courses, enrollments, grades and class lists |
| `protocol/Request` | Request ID, operation name and data |
| `protocol/Response` | Request ID, status, error code, message and data |
| `protocol/Op` | Operation names such as `LOGIN` and `REGISTER_COURSE` |
| `protocol/ErrorCode` | Error codes such as `COURSE_FULL` and `NOT_AUTHORIZED` |
| `protocol/MessageIO` | Reads and writes messages on the socket |
| `protocol/Json` | Shared Gson instance |

## Message format

A 4-byte length followed by UTF-8 JSON, at most 1 MB. See [`docs/protocol.md`](../docs/protocol.md).

## Adding an operation

1. Add its name to `Op`.
2. Allow the right roles and handle it in the server's `ServiceRouter`.
3. Send it from the client screen.
4. Update `docs/protocol.md`.

## Test

`MessageIOTest` checks message framing, Arabic text and invalid input.