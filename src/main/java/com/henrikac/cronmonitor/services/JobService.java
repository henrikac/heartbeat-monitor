package com.henrikac.cronmonitor.services;

import com.henrikac.cronmonitor.dtos.JobCreateDto;
import com.henrikac.cronmonitor.dtos.JobReadDto;
import com.henrikac.cronmonitor.mappers.JobMapper;
import com.henrikac.cronmonitor.models.Job;
import com.henrikac.cronmonitor.repositories.JobRepository;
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

    public Job create(JobCreateDto dto) {
        Job job = this.jobMapper.fromCreateDto(dto);
        return this.jobRepository.save(job);
    }

    public List<Job> findAll() {
        return this.jobRepository.findAll();
    }

    public Optional<Job> findById(UUID id) {
        return this.jobRepository.findById(id);
    }

    public Optional<Job> findByPingToken(String pingToken) {
        return this.jobRepository.findByPingToken(pingToken);
    }

    public JobReadDto toReadDto(Job job) {
        return this.jobMapper.toDto(job);
    }
}
