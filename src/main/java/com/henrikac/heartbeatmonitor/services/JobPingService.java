package com.henrikac.heartbeatmonitor.services;

import com.henrikac.heartbeatmonitor.enums.PingStatus;
import com.henrikac.heartbeatmonitor.models.Job;
import com.henrikac.heartbeatmonitor.models.JobPing;
import com.henrikac.heartbeatmonitor.repositories.JobPingRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class JobPingService {
    private final JobPingRepository jobPingRepository;

    private final JobService jobService;

    public JobPingService(JobPingRepository jobPingRepository, JobService jobService) {
        this.jobPingRepository = jobPingRepository;
        this.jobService = jobService;
    }

    public Optional<JobPing> recordPing(String pingToken, UUID userId) {
        return this.jobService.findByPingTokenAndUserId(pingToken, userId)
                .map(job -> {
                    JobPing ping = new JobPing();
                    ping.setJob(job);
                    ping.setStatus(PingStatus.SUCCESS);
                    ping.setReceivedAt(Instant.now());

                    return this.jobPingRepository.save(ping);
                });
    }

    public List<JobPing> findRecentPings(Job job, int limit) {
        return this.jobPingRepository.findByJobOrderByReceivedAtDesc(job, PageRequest.of(0, limit));
    }
}
