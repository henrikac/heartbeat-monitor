package com.henrikac.cronmonitor.services;

import com.henrikac.cronmonitor.enums.JobStatus;
import com.henrikac.cronmonitor.models.Job;
import com.henrikac.cronmonitor.models.JobPing;
import com.henrikac.cronmonitor.repositories.JobPingRepository;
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
