package com.ridr.website.dto;

public record CoachResponse(
        String question,
        String reply,
        String bikeName,
        double odometerKm,
        int fuelLevel
) {
}
