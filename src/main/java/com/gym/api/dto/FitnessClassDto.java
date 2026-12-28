package com.gym.api.dto;

import java.time.LocalDateTime;

public record FitnessClassDto(
        Long id,
        String name,
        String room,
        int capacity,
        LocalDateTime startTime,
        InstructorSummaryDto instructor
) {}