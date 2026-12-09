package com.example.policeadmin.mapreport;

import jakarta.validation.constraints.*;

/** Request body for POST and PUT. */
public record MapReportRequest(
        @NotBlank(message = "category is required")
        @Pattern(regexp = "Traffic|Crime|General", message = "category must be one of: Traffic, Crime, General")
        String category,

        @NotBlank(message = "date is required")
        @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "date must be yyyy-MM-dd")
        String date,

        @NotBlank(message = "time is required")
        @Pattern(regexp = "([01]\\d|2[0-3]):[0-5]\\d(:[0-5]\\d)?", message = "time must be HH:mm")
        String time,

        @NotBlank(message = "description is required")
        @Size(max = 2000, message = "description must be at most 2000 characters")
        String description,

        @NotNull(message = "latitude is required")
        @DecimalMin(value = "-90.0", message = "latitude must be between -90 and 90")
        @DecimalMax(value = "90.0", message = "latitude must be between -90 and 90")
        Double latitude,

        @NotNull(message = "longitude is required")
        @DecimalMin(value = "-180.0", message = "longitude must be between -180 and 180")
        @DecimalMax(value = "180.0", message = "longitude must be between -180 and 180")
        Double longitude) {
}
