package com.henrikac.heartbeatmonitor.controllers.api;

import com.henrikac.heartbeatmonitor.enums.PingStatus;
import com.henrikac.heartbeatmonitor.services.JobPingService;
import lombok.NonNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pings")
public class PingApiController {
    private final JobPingService jobPingService;

    public PingApiController(JobPingService jobPingService) {
        this.jobPingService = jobPingService;
    }

    @PostMapping("/{pingToken}")
    public ResponseEntity<@NonNull Void> recordSuccessfulPing(@PathVariable String pingToken) {
        if (this.jobPingService.recordPing(pingToken, PingStatus.SUCCESS).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{pingToken}/failed")
    public ResponseEntity<@NonNull Void> recordFailedPing(@PathVariable String pingToken) {
        if (this.jobPingService.recordPing(pingToken, PingStatus.FAILURE).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}
