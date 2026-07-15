package com.henrikac.heartbeatmonitor.mappers;

import com.henrikac.heartbeatmonitor.dtos.JobPingReadDto;
import com.henrikac.heartbeatmonitor.models.JobPing;
import org.springframework.stereotype.Component;

@Component
public class JobPingMapper {
    public JobPingReadDto toDto(JobPing ping) {
        return new JobPingReadDto(ping.getStatus(), ping.getReceivedAt());
    }
}
