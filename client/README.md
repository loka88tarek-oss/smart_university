# Client: Student Screens

JavaFX client for the student role of the Smart University system.

## Screens
- **Login**: username/password with input validation. Error messages are shown based on the error code returned by the server.
- **Dashboard**: main student screen, with navigation to the screens below.
- **Courses**: available courses with search and filter. Shows instructor, schedule and available seats. Students register from here.
- **My Courses**: registered courses, with Drop.
- **Grades**: academic results.
- **Profile**: view and update personal info.
- **Logout**: returns to Login.

## Configuration
Copy `config.properties.example` to `config.properties` in the project root:

    client.server.host=localhost
    client.server.port=5000

`config.properties` is git-ignored. If the file is missing, the client falls back to `localhost:5000`.

## How to run
1. Start the real server, or `MockServer` for UI testing, on port 5000.
2. Run `com.university.client.Launcher`.

With `MockServer`, any username works for login. The password `wrong` returns `INVALID_CREDENTIALS`.

## Notes
All requests go through `ServerConnection.sendAsync`, so the JavaFX thread is never blocked.