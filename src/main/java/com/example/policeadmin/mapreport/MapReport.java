package com.example.policeadmin.mapreport;

import java.time.Instant;

/** Response model. createdAt / updatedAt are serialised as ISO-8601 strings. */
public record MapReport(
        String id,
        String category,
        String date,
        String time,
        String description,
        double latitude,
        double longitude,
        Instant createdAt,
        Instant updatedAt) {
}
