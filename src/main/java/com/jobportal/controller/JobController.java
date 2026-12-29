package com.jobportal.controller;

import com.jobportal.entity.Job;
import com.jobportal.service.ApplicationService;
import com.jobportal.service.JobService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class JobController {

    private final JobService jobService;
    private final ApplicationService applicationService;

    public JobController(JobService jobService, ApplicationService applicationService) {
        this.jobService = jobService;
        this.applicationService = applicationService;
    }

    /** Example: /jobs?keyword=java&location=hyderabad */
    @GetMapping("/jobs")
    public String searchJobs(@RequestParam(value = "keyword", required = false, defaultValue = "") String keyword,
                             @RequestParam(value = "location", required = false, defaultValue = "") String location,
                             Model model) {
        List<Job> jobs = jobService.search(keyword, location);
        model.addAttribute("jobs", jobs);
        model.addAttribute("keyword", keyword.trim());
        model.addAttribute("location", location.trim());
        return "jobs";
    }

    @GetMapping("/job/{id}")
    public String jobDetails(@PathVariable("id") Long id, Authentication authentication, Model model) {
        Job job = jobService.getById(id);

        boolean loggedIn = authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal());
        boolean seeker = loggedIn && authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_JOB_SEEKER"));
        boolean hasApplied = seeker && applicationService.hasApplied(job.getId(), authentication.getName());

        model.addAttribute("job", job);
        model.addAttribute("loggedIn", loggedIn);
        model.addAttribute("seeker", seeker);
        model.addAttribute("hasApplied", hasApplied);
        return "job-details";
    }
}
