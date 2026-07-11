package com.henrikac.heartbeatmonitor.controllers.api;

import com.henrikac.heartbeatmonitor.security.AuthenticatedUser;
import com.henrikac.heartbeatmonitor.services.JobPingService;
import lombok.NonNull;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
    public ResponseEntity<@NonNull Void> ping(
            @PathVariable String pingToken,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        if (this.jobPingService.recordPing(pingToken, user.getId()).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}
