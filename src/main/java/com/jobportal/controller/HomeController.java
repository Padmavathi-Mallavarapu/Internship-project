package com.jobportal.controller;

import com.jobportal.service.JobService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final JobService jobService;

    public HomeController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping({"/", "/home"})
    public String home(Model model) {
        model.addAttribute("recentJobs", jobService.getRecentJobs());
        model.addAttribute("openJobs", jobService.countOpenJobs());
        return "home";
    }

    /** After login every user lands here and is forwarded to the dashboard of their role. */
    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication) {
        boolean employer = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_EMPLOYER"));
        return employer ? "redirect:/employer/dashboard" : "redirect:/seeker/dashboard";
    }
}
