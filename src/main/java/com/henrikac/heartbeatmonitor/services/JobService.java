package com.henrikac.heartbeatmonitor.services;

import com.henrikac.heartbeatmonitor.dtos.JobCreateDto;
import com.henrikac.heartbeatmonitor.dtos.JobReadDto;
import com.henrikac.heartbeatmonitor.exceptions.UnknownUserException;
import com.henrikac.heartbeatmonitor.mappers.JobMapper;
import com.henrikac.heartbeatmonitor.models.Job;
import com.henrikac.heartbeatmonitor.models.User;
import com.henrikac.heartbeatmonitor.repositories.JobRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class JobService {
    private final JobMapper jobMapper;

    private final JobRepository jobRepository;

    private final UserService userService;

    public JobService(
            JobRepository jobRepository,
            JobMapper jobMapper,
            UserService userService
    ) {
        this.jobRepository = jobRepository;
        this.jobMapper = jobMapper;
        this.userService = userService;
    }

    @Transactional
    public void create(JobCreateDto dto, UUID userId) throws UnknownUserException {
        User user = this.userService.findUserById(userId)
                .orElseThrow(() -> new UnknownUserException("Unable to find user with id " + userId));

        Job job = this.jobMapper.fromCreateDto(dto);
        job.setUser(user);
        this.jobRepository.save(job);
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
