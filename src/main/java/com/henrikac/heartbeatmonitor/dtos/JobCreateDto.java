package com.henrikac.heartbeatmonitor.dtos;

import com.henrikac.heartbeatmonitor.validations.NullOrNotBlank;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record JobCreateDto(
        @NotBlank
        @Size(max = 100)
        String name,
        @NullOrNotBlank
        String description,
        @Min(1)
        int intervalMinutes,
        @Min(0)
        int graceMinutes
) { }
