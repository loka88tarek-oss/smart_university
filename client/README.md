# Client: student screens

Run `MockServer` (or the real server) on port 5000, then run `com.university.client.Launcher`.

The server address comes from `config.properties` (`client.server.host`, `client.server.port`), found by searching from the working directory upwards. Defaults: `localhost:5000`. See `ClientConfig`.

Screens: login, dashboard, courses (search, filter, register), my courses (drop), grades, profile, logout.

All requests go through `ServerConnection.sendAsync`, so the JavaFX thread is never blocked.
