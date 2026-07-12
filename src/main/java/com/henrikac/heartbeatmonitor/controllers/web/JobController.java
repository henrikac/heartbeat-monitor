package com.henrikac.heartbeatmonitor.controllers.web;

import com.henrikac.heartbeatmonitor.dtos.JobReadDto;
import com.henrikac.heartbeatmonitor.mappers.JobMapper;
import com.henrikac.heartbeatmonitor.security.AuthenticatedUser;
import com.henrikac.heartbeatmonitor.services.JobService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/jobs")
public class JobController {
    private final JobMapper jobMapper;

    private final JobService jobService;

    public JobController(
            JobMapper jobMapper,
            JobService jobService
    ) {
        this.jobMapper = jobMapper;
        this.jobService = jobService;
    }

    @GetMapping
    public String index(
            Model model,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        List<JobReadDto> jobs = this.jobService.findAllByUserId(user.getId())
                .stream()
                .map(this.jobMapper::toDto)
                .toList();
        model.addAttribute("jobs", jobs);
        return "job/index";
    }
}
