package com.henrikac.cronmonitor.repositories;

import com.henrikac.cronmonitor.models.Job;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JobRepository extends JpaRepository<Job, UUID> {
    Optional<Job> findByPingToken(String pingToken);
}
