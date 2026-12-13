package com.ridr.website.dto;

public record BetaSignupResponse(
        Long id,
        String email,
        long totalSignups,
        boolean alreadyRegistered,
        String message
) {
}
