package com.duoara.memory.dto;

import com.duoara.media.dto.MediaResponse;
import com.duoara.memory.entity.Memory;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record MemoryDetailResponse(
        UUID id,
        UUID spaceId,
        UUID createdBy,
        String createdByName,
        String title,
        String description,
        LocalDate eventDate,
        String locationName,
        BigDecimal latitude,
        BigDecimal longitude,
        Instant createdAt,
        List<MediaResponse> media,
        List<String> contributors
) {
    public static MemoryDetailResponse from(Memory memory, List<MediaResponse> media, List<String> contributors) {
        return new MemoryDetailResponse(
                memory.getId(),
                memory.getSpace().getId(),
                memory.getCreatedBy().getId(),
                memory.getCreatedBy().getName(),
                memory.getTitle(),
                memory.getDescription(),
                memory.getEventDate(),
                memory.getLocationName(),
                memory.getLatitude(),
                memory.getLongitude(),
                memory.getCreatedAt(),
                media,
                contributors
        );
    }
}
