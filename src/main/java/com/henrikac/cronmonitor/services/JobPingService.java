package com.henrikac.cronmonitor.services;

import com.henrikac.cronmonitor.enums.PingStatus;
import com.henrikac.cronmonitor.models.JobPing;
import com.henrikac.cronmonitor.repositories.JobPingRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
public class JobPingService {
    private final JobPingRepository jobPingRepository;

    private final JobService jobService;

    public JobPingService(JobPingRepository jobPingRepository, JobService jobService) {
        this.jobPingRepository = jobPingRepository;
        this.jobService = jobService;
    }

    public Optional<JobPing> recordPing(String pingToken) {
        return this.jobService.findByPingToken(pingToken)
                .map(job -> {
                    JobPing ping = new JobPing();
                    ping.setJob(job);
                    ping.setStatus(PingStatus.SUCCESS);
                    ping.setReceivedAt(Instant.now());

                    return this.jobPingRepository.save(ping);
                });
    }
}
