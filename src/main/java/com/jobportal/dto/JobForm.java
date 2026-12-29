package com.jobportal.dto;

import com.jobportal.entity.Job;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class JobForm {

    @NotBlank(message = "Job title is required")
    @Size(max = 200, message = "Job title is too long")
    private String title;

    @NotBlank(message = "Location is required")
    @Size(max = 150, message = "Location is too long")
    private String location;

    @NotBlank(message = "Job type is required")
    @Size(max = 50, message = "Job type is too long")
    private String jobType;

    @NotBlank(message = "Salary is required")
    @Size(max = 100, message = "Salary text is too long")
    private String salary;

    @NotBlank(message = "Experience is required")
    @Size(max = 100, message = "Experience text is too long")
    private String experience;

    @NotBlank(message = "Skills are required")
    @Size(max = 500, message = "Skills text is too long")
    private String skills;

    @NotBlank(message = "Description is required")
    @Size(max = 4000, message = "Description must be at most 4000 characters")
    private String description;

    @NotNull(message = "Last date to apply is required")
    @FutureOrPresent(message = "Last date cannot be in the past")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate lastDate;

    public static JobForm from(Job job) {
        JobForm form = new JobForm();
        form.setTitle(job.getTitle());
        form.setLocation(job.getLocation());
        form.setJobType(job.getJobType());
        form.setSalary(job.getSalary());
        form.setExperience(job.getExperience());
        form.setSkills(job.getSkills());
        form.setDescription(job.getDescription());
        form.setLastDate(job.getLastDate());
        return form;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getJobType() { return jobType; }
    public void setJobType(String jobType) { this.jobType = jobType; }

    public String getSalary() { return salary; }
    public void setSalary(String salary) { this.salary = salary; }

    public String getExperience() { return experience; }
    public void setExperience(String experience) { this.experience = experience; }

    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getLastDate() { return lastDate; }
    public void setLastDate(LocalDate lastDate) { this.lastDate = lastDate; }
}
