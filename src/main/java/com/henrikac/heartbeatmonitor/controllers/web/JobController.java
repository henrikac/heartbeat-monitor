package com.henrikac.heartbeatmonitor.controllers.web;

import com.henrikac.heartbeatmonitor.dtos.JobCreateDto;
import com.henrikac.heartbeatmonitor.dtos.JobEditDto;
import com.henrikac.heartbeatmonitor.dtos.JobPingReadDto;
import com.henrikac.heartbeatmonitor.dtos.JobReadDto;
import com.henrikac.heartbeatmonitor.exceptions.ResourceNotFoundException;
import com.henrikac.heartbeatmonitor.exceptions.UnknownUserException;
import com.henrikac.heartbeatmonitor.mappers.JobMapper;
import com.henrikac.heartbeatmonitor.mappers.JobPingMapper;
import com.henrikac.heartbeatmonitor.models.Job;
import com.henrikac.heartbeatmonitor.security.AuthenticatedUser;
import com.henrikac.heartbeatmonitor.services.JobPingService;
import com.henrikac.heartbeatmonitor.services.JobService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/jobs")
public class JobController {
    private final JobMapper jobMapper;

    private final JobPingMapper jobPingMapper;

    private final JobPingService jobPingService;

    private final JobService jobService;

    public JobController(
            JobMapper jobMapper,
            JobPingMapper jobPingMapper,
            JobPingService jobPingService,
            JobService jobService
    ) {
        this.jobMapper = jobMapper;
        this.jobPingMapper = jobPingMapper;
        this.jobPingService = jobPingService;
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

    @GetMapping("/{id}")
    public String detail(
            Model model,
            @PathVariable UUID id,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        Job job = this.jobService.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Unable to find the requested job"));
        List<JobPingReadDto> pings = this.jobPingService.findRecentPings(job, 10)
                        .stream().map(this.jobPingMapper::toDto)
                        .toList();
        model.addAttribute("job", this.jobMapper.toDto(job));
        model.addAttribute("pings", pings);
        return "job/detail";
    }

    @PostMapping("/{id}/rotate-ping-token")
    public String rotatePingToken(
            @PathVariable UUID id,
            @AuthenticationPrincipal AuthenticatedUser user,
            RedirectAttributes redirectAttributes
    ) {
        this.jobService.rotatePingToken(id, user.getId());
        redirectAttributes.addFlashAttribute("success", "Ping token was successfully rotated");
        return "redirect:/jobs/{id}";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("form", new JobCreateDto("", "", 1, 0));
        return "job/create";
    }

    @PostMapping("/create")
    public String create(
            @Valid @ModelAttribute("form") JobCreateDto dto,
            BindingResult bindingResult,
            @AuthenticationPrincipal AuthenticatedUser user,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return "job/create";
        }

        try {
            this.jobService.create(dto, user.getId());
        } catch (UnknownUserException e) {
            bindingResult.reject("user.missing", "Something went wrong. Try again.");
            return "job/create";
        }

        redirectAttributes.addFlashAttribute("success", "Job created successfully");

        return "redirect:/jobs";
    }

    @GetMapping("/edit/{id}")
    public String edit(
            Model model,
            @PathVariable UUID id,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        Job job = this.jobService.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Unable to find the requested job"));
        JobEditDto dto = this.jobMapper.toEditDto(job);
        model.addAttribute("jobId", id);
        model.addAttribute("form", dto);
        return "job/edit";
    }

    @PostMapping("/edit/{id}")
    public String edit(
            @PathVariable UUID id,
            @Valid @ModelAttribute("form") JobEditDto jobEditDto,
            BindingResult bindingResult,
            Model model,
            @AuthenticationPrincipal AuthenticatedUser user,
            RedirectAttributes redirectAttributes
    ) {
        model.addAttribute("jobId", id);

        if (bindingResult.hasErrors()) {
            return "job/edit";
        }

        this.jobService.update(jobEditDto, id, user.getId());

        redirectAttributes.addFlashAttribute("success", "Job updated successfully");
        redirectAttributes.addAttribute("id", id);

        return "redirect:/jobs/{id}";
    }

    @PostMapping("/delete/{id}")
    public String delete(
            @PathVariable UUID id,
            @AuthenticationPrincipal AuthenticatedUser user,
            RedirectAttributes redirectAttributes
    ) {
        this.jobService.delete(id, user.getId());
        redirectAttributes.addFlashAttribute("success", "Job was deleted successfully");
        return "redirect:/jobs";
    }
}
