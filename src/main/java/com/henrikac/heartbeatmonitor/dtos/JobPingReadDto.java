package com.henrikac.heartbeatmonitor.dtos;

import com.henrikac.heartbeatmonitor.enums.PingStatus;

import java.time.Instant;

public record JobPingReadDto(
        PingStatus status,
        Instant receivedAt
) {
}
