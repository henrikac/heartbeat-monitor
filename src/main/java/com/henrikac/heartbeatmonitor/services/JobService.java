package com.henrikac.heartbeatmonitor.services;

import com.henrikac.heartbeatmonitor.dtos.JobCreateDto;
import com.henrikac.heartbeatmonitor.dtos.JobReadDto;
import com.henrikac.heartbeatmonitor.mappers.JobMapper;
import com.henrikac.heartbeatmonitor.models.Job;
import com.henrikac.heartbeatmonitor.models.User;
import com.henrikac.heartbeatmonitor.repositories.JobRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class JobService {
    private final JobMapper jobMapper;

    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository, JobMapper jobMapper) {
        this.jobRepository = jobRepository;
        this.jobMapper = jobMapper;
    }

    public Job create(JobCreateDto dto, User user) {
        Job job = this.jobMapper.fromCreateDto(dto);
        job.setUser(user);
        return this.jobRepository.save(job);
    }

    public List<Job> findAllByUserId(UUID userId) {
        return this.jobRepository.findAllByUserId(userId);
    }

    public Optional<Job> findByIdAndUserId(UUID id, UUID userId) {
        return this.jobRepository.findByIdAndUserId(id, userId);
    }

    public Optional<Job> findByPingTokenAndUserId(String pingToken, UUID userId) {
        return this.jobRepository.findByPingTokenAndUserId(pingToken, userId);
    }

    public JobReadDto toReadDto(Job job) {
        return this.jobMapper.toDto(job);
    }
}
