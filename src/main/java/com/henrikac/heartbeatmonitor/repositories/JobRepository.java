package com.henrikac.heartbeatmonitor.repositories;

import com.henrikac.heartbeatmonitor.models.Job;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JobRepository extends JpaRepository<Job, UUID> {
    Optional<Job> findByPingTokenAndUserId(String pingToken, UUID userId);
    Optional<Job> findByIdAndUserId(UUID id, UUID userId);
    List<Job> findAllByUserId(UUID userId);
}
