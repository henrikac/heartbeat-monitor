package com.henrikac.heartbeatmonitor.mappers;

import com.henrikac.heartbeatmonitor.dtos.JobCreateDto;
import com.henrikac.heartbeatmonitor.dtos.JobEditDto;
import com.henrikac.heartbeatmonitor.dtos.JobReadDto;
import com.henrikac.heartbeatmonitor.enums.JobStatus;
import com.henrikac.heartbeatmonitor.models.Job;
import com.henrikac.heartbeatmonitor.services.JobStatusService;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class JobMapper {
    private final JobStatusService jobStatusService;

    public JobMapper(JobStatusService jobStatusService) {
        this.jobStatusService = jobStatusService;
    }

    public Job fromCreateDto(JobCreateDto dto) {
        Job job = new Job();

        job.setName(dto.name());
        job.setDescription(dto.description());
        job.setIntervalMinutes(dto.intervalMinutes());
        job.setGraceMinutes(dto.graceMinutes());
        job.setPingToken(generatePingToken());
        job.setPaused(false);

        return job;
    }

    public JobEditDto toEditDto(Job job) {
        return new JobEditDto(
                job.getName(),
                job.getDescription(),
                job.isPaused(),
                job.getIntervalMinutes(),
                job.getGraceMinutes()
        );
    }

    public JobReadDto toDto(Job job) {
        JobStatus status = this.jobStatusService.getStatus(job);

        return new JobReadDto(
                job.getId(),
                job.getName(),
                job.getDescription(),
                job.getIntervalMinutes(),
                job.getGraceMinutes(),
                job.getPingToken(),
                job.isPaused(),
                status,
                job.getCreatedAt(),
                job.getUpdatedAt()
        );
    }

    private String generatePingToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
