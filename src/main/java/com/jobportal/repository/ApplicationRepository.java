package com.jobportal.repository;

import com.jobportal.entity.Application;
import com.jobportal.entity.Company;
import com.jobportal.entity.Job;
import com.jobportal.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    boolean existsByJobAndApplicant(Job job, User applicant);

    List<Application> findByApplicantOrderByApplicationDateDescIdDesc(User applicant);

    List<Application> findByJobOrderByApplicationDateDescIdDesc(Job job);

    long countByJobCompany(Company company);
}
