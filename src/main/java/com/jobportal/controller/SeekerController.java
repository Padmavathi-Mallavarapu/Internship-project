package com.jobportal.controller;

import com.jobportal.entity.Application;
import com.jobportal.entity.ApplicationStatus;
import com.jobportal.entity.User;
import com.jobportal.service.ApplicationService;
import com.jobportal.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/seeker")
public class SeekerController {

    private final UserService userService;
    private final ApplicationService applicationService;

    public SeekerController(UserService userService, ApplicationService applicationService) {
        this.userService = userService;
        this.applicationService = applicationService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User user = userService.getByEmail(authentication.getName());
        List<Application> applications = applicationService.getForApplicant(user);

        model.addAttribute("user", user);
        model.addAttribute("applications", applications);
        model.addAttribute("totalApplied", applications.size());
        model.addAttribute("totalShortlisted", countByStatus(applications, ApplicationStatus.SHORTLISTED));
        model.addAttribute("totalRejected", countByStatus(applications, ApplicationStatus.REJECTED));
        return "seeker-dashboard";
    }

    private long countByStatus(List<Application> applications, ApplicationStatus status) {
        return applications.stream().filter(a -> a.getStatus() == status).count();
    }
}
