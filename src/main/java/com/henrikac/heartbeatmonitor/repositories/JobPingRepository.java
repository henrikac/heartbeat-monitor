package com.henrikac.heartbeatmonitor.repositories;

import com.henrikac.heartbeatmonitor.models.Job;
import com.henrikac.heartbeatmonitor.models.JobPing;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JobPingRepository extends JpaRepository<JobPing, UUID> {
    List<JobPing> findByJobOrderByReceivedAtDesc(Job job, Pageable pageable);
    Optional<JobPing> findFirstByJobOrderByReceivedAtDesc(Job job);
}
