package com.henrikac.heartbeatmonitor.dtos;

import com.henrikac.heartbeatmonitor.enums.JobStatus;

import java.time.Instant;
import java.util.UUID;

public record JobReadDto(
        UUID id,
        String name,
        String description,
        int intervalMinutes,
        int graceMinutes,
        String pingToken,
        boolean paused,
        JobStatus status,
        Instant createdAt,
        Instant updatedAt
) { }
