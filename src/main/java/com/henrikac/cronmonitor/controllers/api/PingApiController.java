package com.henrikac.cronmonitor.controllers.api;

import com.henrikac.cronmonitor.repositories.JobPingRepository;
import com.henrikac.cronmonitor.services.JobPingService;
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
    public ResponseEntity<@NonNull Void> ping(@PathVariable String pingToken) {
        if (this.jobPingService.recordPing(pingToken).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}
