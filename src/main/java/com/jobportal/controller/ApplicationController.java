package com.jobportal.controller;

import com.jobportal.service.ApplicationService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    /** Only logged-in job seekers can reach this URL (see SecurityConfig). */
    @PostMapping("/apply/{jobId}")
    public String apply(@PathVariable("jobId") Long jobId,
                        Authentication authentication,
                        RedirectAttributes redirectAttributes) {
        try {
            applicationService.apply(jobId, authentication.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Your application was submitted successfully!");
        } catch (IllegalStateException | DataIntegrityViolationException ex) {
            String message = ex instanceof IllegalStateException
                    ? ex.getMessage()
                    : "You have already applied for this job.";
            redirectAttributes.addFlashAttribute("errorMessage", message);
        }
        return "redirect:/job/" + jobId;
    }
}
