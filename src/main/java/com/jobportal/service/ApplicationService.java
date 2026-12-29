package com.jobportal.service;

import com.jobportal.entity.Application;
import com.jobportal.entity.ApplicationStatus;
import com.jobportal.entity.Company;
import com.jobportal.entity.Job;
import com.jobportal.entity.User;
import com.jobportal.repository.ApplicationRepository;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    public ApplicationService(ApplicationRepository applicationRepository,
                              JobRepository jobRepository,
                              UserRepository userRepository) {
        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
    }

    /**
     * Applies the given user to the given job.
     *
     * @throws IllegalStateException if the job is closed or the user already applied
     */
    @Transactional
    public Application apply(Long jobId, String applicantEmail) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found"));
        User applicant = userRepository.findByEmail(applicantEmail.trim().toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (job.isExpired()) {
            throw new IllegalStateException("The last date to apply for this job has passed.");
        }
        if (applicationRepository.existsByJobAndApplicant(job, applicant)) {
            throw new IllegalStateException("You have already applied for this job.");
        }

        Application application = new Application();
        application.setJob(job);
        application.setApplicant(applicant);
        application.setApplicationDate(LocalDate.now());
        application.setStatus(ApplicationStatus.APPLIED);
        return applicationRepository.save(application);
    }

    public boolean hasApplied(Long jobId, String applicantEmail) {
        Job job = jobRepository.findById(jobId).orElse(null);
        User applicant = userRepository.findByEmail(applicantEmail.trim().toLowerCase()).orElse(null);
        return job != null && applicant != null && applicationRepository.existsByJobAndApplicant(job, applicant);
    }

    public List<Application> getForApplicant(User applicant) {
        return applicationRepository.findByApplicantOrderByApplicationDateDescIdDesc(applicant);
    }

    public List<Application> getForJob(Job job) {
        return applicationRepository.findByJobOrderByApplicationDateDescIdDesc(job);
    }

    public long countForCompany(Company company) {
        return applicationRepository.countByJobCompany(company);
    }

    /** Returns the application only if its job belongs to the given employer, otherwise 403. */
    public Application getOwnedApplication(Long applicationId, String employerEmail) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found"));
        String ownerEmail = application.getJob().getCompany().getOwner().getEmail();
        if (!ownerEmail.equalsIgnoreCase(employerEmail)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not allowed");
        }
        return application;
    }

    @Transactional
    public Application updateStatus(Long applicationId, ApplicationStatus status, String employerEmail) {
        Application application = getOwnedApplication(applicationId, employerEmail);
        application.setStatus(status);
        return applicationRepository.save(application);
    }
}
