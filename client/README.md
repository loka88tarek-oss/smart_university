# Client: student screens

Run `MockServer` (or the real server) on port 5000, then run `com.university.client.Launcher`.

Screens: login, dashboard, courses (search, filter, register), my courses (drop), grades, profile, logout.

All requests go through `ServerConnection.sendAsync`, so the JavaFX thread is never blocked.
