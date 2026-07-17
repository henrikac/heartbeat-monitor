package com.henrikac.heartbeatmonitor.services;

import com.henrikac.heartbeatmonitor.dtos.JobCreateDto;
import com.henrikac.heartbeatmonitor.dtos.JobEditDto;
import com.henrikac.heartbeatmonitor.dtos.JobReadDto;
import com.henrikac.heartbeatmonitor.exceptions.ResourceNotFoundException;
import com.henrikac.heartbeatmonitor.exceptions.UnknownUserException;
import com.henrikac.heartbeatmonitor.mappers.JobMapper;
import com.henrikac.heartbeatmonitor.models.Job;
import com.henrikac.heartbeatmonitor.models.User;
import com.henrikac.heartbeatmonitor.repositories.JobRepository;
import com.henrikac.heartbeatmonitor.security.PingTokenGenerator;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class JobService {
    private final JobMapper jobMapper;

    private final JobRepository jobRepository;

    private final PingTokenGenerator pingTokenGenerator;

    private final UserService userService;

    public JobService(
            JobRepository jobRepository,
            JobMapper jobMapper,
            PingTokenGenerator pingTokenGenerator,
            UserService userService
    ) {
        this.jobRepository = jobRepository;
        this.jobMapper = jobMapper;
        this.pingTokenGenerator = pingTokenGenerator;
        this.userService = userService;
    }

    @Transactional
    public void create(JobCreateDto dto, UUID userId) throws UnknownUserException {
        User user = this.userService.findUserById(userId)
                .orElseThrow(() -> new UnknownUserException("Unable to find user with id " + userId));

        Job job = this.jobMapper.fromCreateDto(dto);
        job.setPingToken(this.pingTokenGenerator.generate());
        job.setUser(user);
        this.jobRepository.save(job);
    }

    @Transactional
    public void update(JobEditDto dto, UUID jobId, UUID userId) throws ResourceNotFoundException {
        Job job = this.jobRepository.findByIdAndUserId(jobId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Unable to find the requested job"));

        job.setName(dto.name());
        job.setDescription(dto.description());
        job.setPaused(dto.paused());
        job.setGraceMinutes(dto.graceMinutes());
        job.setIntervalMinutes(dto.intervalMinutes());

        this.jobRepository.save(job);
    }

    @Transactional
    public void delete(UUID jobId, UUID userId) {
        Job job = this.jobRepository.findByIdAndUserId(jobId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Unable to find the requested job"));
        this.jobRepository.delete(job);
    }

    @Transactional
    public void rotatePingToken(UUID jobId, UUID userId) {
        Job job = this.jobRepository.findByIdAndUserId(jobId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Unable to find the requested job"));
        job.setPingToken(this.pingTokenGenerator.generate());
        this.jobRepository.save(job);
    }

    public List<Job> findAllByUserId(UUID userId) {
        return this.jobRepository.findAllByUserId(userId);
    }

    public Optional<Job> findByIdAndUserId(UUID id, UUID userId) {
        return this.jobRepository.findByIdAndUserId(id, userId);
    }

    public Optional<Job> findByPingToken(String pingToken) {
        return this.jobRepository.findByPingToken(pingToken);
    }
}
