package com.jobportal.controller;

import com.jobportal.dto.JobForm;
import com.jobportal.entity.Application;
import com.jobportal.entity.ApplicationStatus;
import com.jobportal.entity.Company;
import com.jobportal.entity.Job;
import com.jobportal.entity.User;
import com.jobportal.service.ApplicationService;
import com.jobportal.service.FileStorageService;
import com.jobportal.service.JobService;
import jakarta.validation.Valid;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Controller
@RequestMapping("/employer")
public class EmployerController {

    private static final List<String> JOB_TYPES =
            List.of("Full-time", "Part-time", "Internship", "Contract", "Remote");

    private final JobService jobService;
    private final ApplicationService applicationService;
    private final FileStorageService fileStorageService;

    public EmployerController(JobService jobService,
                              ApplicationService applicationService,
                              FileStorageService fileStorageService) {
        this.jobService = jobService;
        this.applicationService = applicationService;
        this.fileStorageService = fileStorageService;
    }

    // ------------------------------------------------------------------ dashboard

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        Company company = jobService.getCompanyByOwnerEmail(authentication.getName());
        List<Job> jobs = jobService.getJobsForCompany(company);

        model.addAttribute("company", company);
        model.addAttribute("jobs", jobs);
        model.addAttribute("totalApplications", applicationService.countForCompany(company));
        return "employer-dashboard";
    }

    // ------------------------------------------------------------------ post / edit / delete job

    @GetMapping("/jobs/new")
    public String newJobForm(Model model) {
        model.addAttribute("jobForm", new JobForm());
        fillJobFormModel(model, "Post a New Job", "/employer/jobs");
        return "post-job";
    }

    @PostMapping("/jobs")
    public String createJob(@Valid @ModelAttribute("jobForm") JobForm form,
                            BindingResult result,
                            Authentication authentication,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            fillJobFormModel(model, "Post a New Job", "/employer/jobs");
            return "post-job";
        }
        jobService.createJob(form, authentication.getName());
        redirectAttributes.addFlashAttribute("successMessage", "Job posted successfully!");
        return "redirect:/employer/dashboard";
    }

    @GetMapping("/jobs/{id}/edit")
    public String editJobForm(@PathVariable("id") Long id, Authentication authentication, Model model) {
        Job job = jobService.getOwnedJob(id, authentication.getName());
        model.addAttribute("jobForm", JobForm.from(job));
        fillJobFormModel(model, "Edit Job", "/employer/jobs/" + id);
        return "post-job";
    }

    @PostMapping("/jobs/{id}")
    public String updateJob(@PathVariable("id") Long id,
                            @Valid @ModelAttribute("jobForm") JobForm form,
                            BindingResult result,
                            Authentication authentication,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            fillJobFormModel(model, "Edit Job", "/employer/jobs/" + id);
            return "post-job";
        }
        jobService.updateJob(id, form, authentication.getName());
        redirectAttributes.addFlashAttribute("successMessage", "Job updated successfully!");
        return "redirect:/employer/dashboard";
    }

    @PostMapping("/jobs/{id}/delete")
    public String deleteJob(@PathVariable("id") Long id,
                            Authentication authentication,
                            RedirectAttributes redirectAttributes) {
        jobService.deleteJob(id, authentication.getName());
        redirectAttributes.addFlashAttribute("successMessage", "Job deleted.");
        return "redirect:/employer/dashboard";
    }

    // ------------------------------------------------------------------ applications

    @GetMapping("/jobs/{id}/applications")
    public String applications(@PathVariable("id") Long id, Authentication authentication, Model model) {
        Job job = jobService.getOwnedJob(id, authentication.getName());
        model.addAttribute("job", job);
        model.addAttribute("applications", applicationService.getForJob(job));
        model.addAttribute("statuses", ApplicationStatus.values());
        return "employer-applications";
    }

    @PostMapping("/applications/{id}/status")
    public String updateStatus(@PathVariable("id") Long id,
                               @RequestParam("status") ApplicationStatus status,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        Application application = applicationService.updateStatus(id, status, authentication.getName());
        redirectAttributes.addFlashAttribute("successMessage",
                "Application status changed to " + status.getLabel() + ".");
        return "redirect:/employer/jobs/" + application.getJob().getId() + "/applications";
    }

    @GetMapping("/applications/{id}/resume")
    public ResponseEntity<Resource> downloadResume(@PathVariable("id") Long id, Authentication authentication) {
        Application application = applicationService.getOwnedApplication(id, authentication.getName());
        User applicant = application.getApplicant();

        if (applicant.getResumeFileName() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "This applicant did not upload a resume");
        }
        Path path = fileStorageService.load(applicant.getResumeFileName());
        if (!Files.exists(path)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Resume file not found");
        }
        String downloadName = applicant.getResumeOriginalName() != null
                ? applicant.getResumeOriginalName()
                : applicant.getResumeFileName();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(downloadName).build().toString())
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(new FileSystemResource(path));
    }

    // ------------------------------------------------------------------ helpers

    private void fillJobFormModel(Model model, String pageTitle, String formAction) {
        model.addAttribute("pageTitle", pageTitle);
        model.addAttribute("formAction", formAction);
        model.addAttribute("jobTypes", JOB_TYPES);
    }
}
