package com.jobportal.repository;

import com.jobportal.entity.Company;
import com.jobportal.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {

    /**
     * Search open jobs by keyword (title, skills or company) and location.
     * Empty strings mean "no filter" (the service never passes null).
     */
    @Query("""
            SELECT j FROM Job j
            WHERE j.lastDate >= :today
              AND (:keyword = ''
                   OR LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(j.skills) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(j.company.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:location = ''
                   OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%')))
            ORDER BY j.postedDate DESC, j.id DESC
            """)
    List<Job> search(@Param("keyword") String keyword,
                     @Param("location") String location,
                     @Param("today") LocalDate today);

    List<Job> findTop6ByLastDateGreaterThanEqualOrderByPostedDateDescIdDesc(LocalDate date);

    List<Job> findByCompanyOrderByPostedDateDescIdDesc(Company company);

    long countByLastDateGreaterThanEqual(LocalDate date);
}
