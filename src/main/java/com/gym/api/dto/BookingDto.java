package com.gym.api.dto;

import java.time.LocalDateTime;

public record BookingDto(
        Long id,
        Long classId,
        String className,
        Long memberId,
        String memberName,
        String status,
        LocalDateTime createdAt
) {}