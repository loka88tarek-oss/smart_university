package com.university.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public final class SeedPasswords {
    private SeedPasswords() { }

    public static void main(String[] args) throws SQLException {
        String[] usernames = {"admin", "instructor1", "instructor2", "student1", "student2", "student3"};
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE Users SET password_hash = ? WHERE username = ?")) {
            for (String username : usernames) {
                String hash = PasswordUtil.hash("1234");
                ps.setString(1, hash);
                ps.setString(2, username);
                ps.executeUpdate();
                System.out.println("UPDATE Users SET password_hash = '" + hash + "' WHERE username = '" + username + "';");
            }
        }
    }
}
