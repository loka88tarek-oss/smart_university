package com.university.database;

public final class RegistrationResult {
    public final int enrollmentId;
    public final int availableSeats;

    public RegistrationResult(int enrollmentId, int availableSeats) {
        this.enrollmentId = enrollmentId;
        this.availableSeats = availableSeats;
    }
}
