package com.duoara.memory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateMemoryRequest(
        @NotBlank(message = "Memory title is required")
        @Size(max = 200, message = "Title must be at most 200 characters")
        String title,

        @Size(max = 5000, message = "Description must be at most 5000 characters")
        String description,

        @NotNull(message = "Event date is required")
        LocalDate eventDate,

        @Size(max = 255, message = "Location name must be at most 255 characters")
        String locationName,

        BigDecimal latitude,
        BigDecimal longitude
) {
}
