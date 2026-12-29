package com.jobportal.config;

import com.jobportal.entity.Company;
import com.jobportal.entity.Job;
import com.jobportal.entity.Role;
import com.jobportal.entity.User;
import com.jobportal.repository.CompanyRepository;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Inserts demo data on start-up, but only when the jobs table is empty.
 * Disable with app.seed-data=false in application.properties.
 *
 * Demo logins:
 *   employer@jobportal.com / employer123   (employer)
 *   seeker@jobportal.com   / seeker123     (job seeker)
 */
@Component
@ConditionalOnProperty(name = "app.seed-data", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository,
                      CompanyRepository companyRepository,
                      JobRepository jobRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.jobRepository = jobRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (jobRepository.count() > 0) {
            return;
        }

        Company technova = employer("employer@jobportal.com", "TechNova Solutions", "9876543210",
                "TechNova Solutions builds enterprise software for banking and retail clients across India.");
        Company codeCrafters = employer("hr@codecrafters.in", "CodeCrafters Pvt Ltd", "9123456780",
                "CodeCrafters is a product engineering company focused on web and mobile applications.");
        Company dataWave = employer("careers@datawave.in", "DataWave Technologies", "9012345678",
                "DataWave Technologies provides data engineering, analytics and cloud services.");

        if (!userRepository.existsByEmail("seeker@jobportal.com")) {
            User seeker = new User();
            seeker.setName("Demo Job Seeker");
            seeker.setEmail("seeker@jobportal.com");
            seeker.setPassword(passwordEncoder.encode("seeker123"));
            seeker.setPhone("9000000000");
            seeker.setSkills("Java, Spring Boot, MySQL, HTML, CSS");
            seeker.setQualification("B.Tech - Computer Science");
            seeker.setRole(Role.JOB_SEEKER);
            userRepository.save(seeker);
        }

        job(technova, "Java Developer", "Hyderabad", "Full-time", "\u20B96 - 10 LPA", "2 - 4 years",
                "Java, Spring Boot, Hibernate, MySQL, REST APIs",
                "We are looking for a Java Developer to design, build and maintain high-performance backend services. "
                        + "You will work with Spring Boot, JPA/Hibernate and MySQL, write clean and testable code, "
                        + "and collaborate with the front-end and QA teams.", 45, 1);

        job(codeCrafters, "Full Stack Java Developer", "Bangalore", "Full-time", "\u20B98 - 14 LPA", "3 - 5 years",
                "Java, Spring Boot, Thymeleaf, JavaScript, Bootstrap, MySQL",
                "Join our product team as a Full Stack Java Developer. You will build end-to-end features using "
                        + "Spring Boot on the backend and Thymeleaf/JavaScript on the front end, and take part in "
                        + "code reviews and sprint planning.", 40, 2);

        job(dataWave, "Python Developer", "Hyderabad", "Full-time", "\u20B95 - 9 LPA", "1 - 3 years",
                "Python, Django, Flask, SQL, REST APIs",
                "DataWave is hiring a Python Developer to build data pipelines and REST services. "
                        + "Experience with Django or Flask and relational databases is required.", 35, 3);

        job(technova, "Software Engineer", "Chennai", "Full-time", "\u20B94 - 8 LPA", "0 - 2 years",
                "Java, Data Structures, SQL, Git",
                "As a Software Engineer you will develop and test new features, fix bugs and learn modern "
                        + "engineering practices from senior developers. Freshers with strong fundamentals are welcome.", 50, 4);

        job(codeCrafters, "Frontend Developer (React)", "Pune", "Full-time", "\u20B96 - 11 LPA", "2 - 4 years",
                "React, JavaScript, HTML5, CSS3, Bootstrap",
                "Build responsive and accessible user interfaces with React. You will work closely with designers "
                        + "and backend engineers to deliver a great user experience.", 30, 5);

        job(dataWave, "Data Analyst", "Hyderabad", "Full-time", "\u20B94 - 7 LPA", "1 - 2 years",
                "SQL, Excel, Python, Power BI",
                "Analyse business data, build dashboards and present insights to stakeholders. "
                        + "Knowledge of SQL and a BI tool such as Power BI is essential.", 28, 6);

        job(technova, "Java Intern", "Hyderabad", "Internship", "\u20B915,000 / month", "Fresher",
                "Core Java, OOP, SQL, Spring Boot basics",
                "A 6-month paid internship for final-year students. You will work on real projects with a mentor "
                        + "and may be converted to a full-time role based on performance.", 25, 7);

        job(dataWave, "DevOps Engineer", "Bangalore", "Contract", "\u20B910 - 16 LPA", "3 - 6 years",
                "Docker, Kubernetes, Jenkins, AWS, Linux",
                "Maintain CI/CD pipelines, containerise applications and manage cloud infrastructure on AWS. "
                        + "This is a 12-month contract with a possibility of extension.", 55, 8);
    }

    private Company employer(String email, String companyName, String phone, String description) {
        User user = userRepository.findByEmail(email).orElseGet(() -> {
            User u = new User();
            u.setName(companyName);
            u.setEmail(email);
            u.setPassword(passwordEncoder.encode("employer123"));
            u.setPhone(phone);
            u.setRole(Role.EMPLOYER);
            return userRepository.save(u);
        });
        return companyRepository.findByOwner(user).orElseGet(() -> {
            Company c = new Company();
            c.setName(companyName);
            c.setDescription(description);
            c.setOwner(user);
            return companyRepository.save(c);
        });
    }

    private void job(Company company, String title, String location, String type, String salary,
                     String experience, String skills, String description, int daysOpen, int postedDaysAgo) {
        Job job = new Job();
        job.setCompany(company);
        job.setTitle(title);
        job.setLocation(location);
        job.setJobType(type);
        job.setSalary(salary);
        job.setExperience(experience);
        job.setSkills(skills);
        job.setDescription(description);
        job.setPostedDate(LocalDate.now().minusDays(postedDaysAgo));
        job.setLastDate(LocalDate.now().plusDays(daysOpen));
        jobRepository.save(job);
    }
}
