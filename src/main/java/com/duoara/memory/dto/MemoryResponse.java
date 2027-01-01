package com.duoara.memory.dto;

import com.duoara.memory.entity.Memory;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record MemoryResponse(
        UUID id,
        UUID spaceId,
        UUID createdBy,
        String title,
        String description,
        LocalDate eventDate,
        String locationName,
        BigDecimal latitude,
        BigDecimal longitude,
        Instant createdAt
) {
    public static MemoryResponse from(Memory memory) {
        return new MemoryResponse(
                memory.getId(),
                memory.getSpace().getId(),
                memory.getCreatedBy().getId(),
                memory.getTitle(),
                memory.getDescription(),
                memory.getEventDate(),
                memory.getLocationName(),
                memory.getLatitude(),
                memory.getLongitude(),
                memory.getCreatedAt()
        );
    }
}
