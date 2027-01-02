package com.example.boxtruck;

// Thrown when the truck already has a job that day.
public class BookingConflictException extends RuntimeException {

    public BookingConflictException(String message) {
        super(message);
    }
}
