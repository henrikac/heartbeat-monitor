package com.henrikac.heartbeatmonitor.services;

import com.henrikac.heartbeatmonitor.enums.JobStatus;
import com.henrikac.heartbeatmonitor.models.Job;
import com.henrikac.heartbeatmonitor.models.JobPing;
import com.henrikac.heartbeatmonitor.repositories.JobPingRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class JobStatusService {
    private final JobPingRepository jobPingRepository;

    public JobStatusService(JobPingRepository jobPingRepository) {
        this.jobPingRepository = jobPingRepository;
    }

    public JobStatus getStatus(Job job) {
        if (job.isPaused()) {
            return JobStatus.PAUSED;
        }

        return this.jobPingRepository.findFirstByJobOrderByReceivedAtDesc(job)
                .map(lastPing -> getStatusFromLastPing(job, lastPing))
                .orElse(JobStatus.UNKNOWN);
    }

    private JobStatus getStatusFromLastPing(Job job, JobPing lastPing) {
        Instant missedAfter = lastPing.getReceivedAt()
                .plus(job.getIntervalMinutes(), ChronoUnit.MINUTES)
                .plus(job.getGraceMinutes(), ChronoUnit.MINUTES);

        return Instant.now().isBefore(missedAfter)
                ? JobStatus.HEALTHY
                : JobStatus.MISSED;
    }
}
