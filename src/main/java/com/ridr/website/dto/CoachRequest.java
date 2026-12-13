package com.ridr.website.dto;

import jakarta.validation.constraints.NotBlank;

public record CoachRequest(
        @NotBlank(message = "Question is required")
        String question
) {
}
