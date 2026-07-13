package com.henrikac.heartbeatmonitor.controllers.web;

import com.henrikac.heartbeatmonitor.dtos.JobCreateDto;
import com.henrikac.heartbeatmonitor.dtos.JobReadDto;
import com.henrikac.heartbeatmonitor.exceptions.UnknownUserException;
import com.henrikac.heartbeatmonitor.mappers.JobMapper;
import com.henrikac.heartbeatmonitor.security.AuthenticatedUser;
import com.henrikac.heartbeatmonitor.services.JobService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
}
