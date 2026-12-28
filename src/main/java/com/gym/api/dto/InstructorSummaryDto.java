package com.gym.api.dto;

public record InstructorSummaryDto(
        Long id,
        String specialty,
        Long userId,
        String fullName,
        String email,
        String role
) {}