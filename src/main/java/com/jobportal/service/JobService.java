package com.jobportal.service;

import com.jobportal.dto.JobForm;
import com.jobportal.entity.Company;
import com.jobportal.entity.Job;
import com.jobportal.entity.User;
import com.jobportal.repository.CompanyRepository;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;

    public JobService(JobRepository jobRepository,
                      CompanyRepository companyRepository,
                      UserRepository userRepository) {
        this.jobRepository = jobRepository;
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
    }

    // ------------------------------------------------------------------ public queries

    public List<Job> search(String keyword, String location) {
        String k = keyword == null ? "" : keyword.trim();
        String l = location == null ? "" : location.trim();
        return jobRepository.search(k, l, LocalDate.now());
    }

    public List<Job> getRecentJobs() {
        return jobRepository.findTop6ByLastDateGreaterThanEqualOrderByPostedDateDescIdDesc(LocalDate.now());
    }

    public long countOpenJobs() {
        return jobRepository.countByLastDateGreaterThanEqual(LocalDate.now());
    }

    public Job getById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found"));
    }

    // ------------------------------------------------------------------ employer operations

    public Company getCompanyByOwnerEmail(String email) {
        User owner = userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employer not found"));
        return companyRepository.findByOwner(owner)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Company profile not found"));
    }

    public List<Job> getJobsForCompany(Company company) {
        return jobRepository.findByCompanyOrderByPostedDateDescIdDesc(company);
    }

    /** Returns the job only if it belongs to the given employer, otherwise 403. */
    public Job getOwnedJob(Long jobId, String employerEmail) {
        Job job = getById(jobId);
        String ownerEmail = job.getCompany().getOwner().getEmail();
        if (!ownerEmail.equalsIgnoreCase(employerEmail)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only manage your own jobs");
        }
        return job;
    }

    @Transactional
    public Job createJob(JobForm form, String employerEmail) {
        Job job = new Job();
        job.setCompany(getCompanyByOwnerEmail(employerEmail));
        job.setPostedDate(LocalDate.now());
        applyForm(job, form);
        return jobRepository.save(job);
    }

    @Transactional
    public Job updateJob(Long jobId, JobForm form, String employerEmail) {
        Job job = getOwnedJob(jobId, employerEmail);
        applyForm(job, form);
        return jobRepository.save(job);
    }

    @Transactional
    public void deleteJob(Long jobId, String employerEmail) {
        Job job = getOwnedJob(jobId, employerEmail);
        jobRepository.delete(job);   // applications are removed through cascade
    }

    private void applyForm(Job job, JobForm form) {
        job.setTitle(form.getTitle().trim());
        job.setLocation(form.getLocation().trim());
        job.setJobType(form.getJobType().trim());
        job.setSalary(form.getSalary().trim());
        job.setExperience(form.getExperience().trim());
        job.setSkills(form.getSkills().trim());
        job.setDescription(form.getDescription().trim());
        job.setLastDate(form.getLastDate());
    }
}
