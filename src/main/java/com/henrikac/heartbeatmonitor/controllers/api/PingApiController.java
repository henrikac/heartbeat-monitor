package com.henrikac.heartbeatmonitor.controllers.api;

import com.henrikac.heartbeatmonitor.models.User;
import com.henrikac.heartbeatmonitor.services.JobPingService;
import com.henrikac.heartbeatmonitor.services.UserService;
import lombok.NonNull;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pings")
public class PingApiController {
    private final JobPingService jobPingService;

    private final UserService userService;

    public PingApiController(JobPingService jobPingService, UserService userService) {
        this.jobPingService = jobPingService;
        this.userService = userService;
    }

    @PostMapping("/{pingToken}")
    public ResponseEntity<@NonNull Void> ping(
            @PathVariable String pingToken,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        // TODO: Create custom user details
        User user = this.userService.findByEmail(userDetails.getUsername())
                .orElseThrow();

        if (this.jobPingService.recordPing(pingToken, user.getId()).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}
