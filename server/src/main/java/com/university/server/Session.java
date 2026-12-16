package com.university.server;

import com.university.common.model.UserDTO;

/** Remembers who is logged in on this connection. */
public class Session {
    private UserDTO user;

    public UserDTO getUser() { return user; }

    public void login(UserDTO user) { this.user = user; }

    public void logout() { this.user = null; }

    public boolean isLoggedIn() { return user != null; }
}
