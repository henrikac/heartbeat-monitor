package com.henrikac.cronmonitor.dtos;

import com.henrikac.cronmonitor.validations.NullOrNotBlank;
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
