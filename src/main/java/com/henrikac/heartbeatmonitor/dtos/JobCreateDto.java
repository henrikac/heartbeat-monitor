package com.henrikac.heartbeatmonitor.dtos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record JobCreateDto(
        @NotBlank
        @Size(max = 100)
        String name,
        String description,
        @Min(1)
        int intervalMinutes,
        @Min(0)
        int graceMinutes
) {
    public JobCreateDto {
        if (description != null) {
            description = description.strip();

            if (description.isEmpty()) {
                description = null;
            }
        }
    }
}
