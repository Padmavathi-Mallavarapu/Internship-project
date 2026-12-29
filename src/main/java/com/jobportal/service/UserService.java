package com.jobportal.service;

import com.jobportal.dto.EmployerRegistrationForm;
import com.jobportal.dto.SeekerRegistrationForm;
import com.jobportal.entity.Company;
import com.jobportal.entity.Role;
import com.jobportal.entity.User;
import com.jobportal.repository.CompanyRepository;
import com.jobportal.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService fileStorageService;

    public UserService(UserRepository userRepository,
                       CompanyRepository companyRepository,
                       PasswordEncoder passwordEncoder,
                       FileStorageService fileStorageService) {
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.passwordEncoder = passwordEncoder;
        this.fileStorageService = fileStorageService;
    }

    public boolean emailExists(String email) {
        return userRepository.existsByEmail(normalize(email));
    }

    public User getByEmail(String email) {
        return userRepository.findByEmail(normalize(email))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    /**
     * Registers a job seeker. The resume is optional.
     *
     * @throws IllegalArgumentException when the resume file type is not allowed
     */
    @Transactional
    public User registerSeeker(SeekerRegistrationForm form, MultipartFile resume) {
        User user = new User();
        user.setName(form.getName().trim());
        user.setEmail(normalize(form.getEmail()));
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setPhone(form.getPhone().trim());
        user.setSkills(form.getSkills().trim());
        user.setQualification(form.getQualification().trim());
        user.setRole(Role.JOB_SEEKER);

        if (resume != null && !resume.isEmpty()) {
            user.setResumeFileName(fileStorageService.store(resume));
            user.setResumeOriginalName(fileStorageService.originalName(resume));
        }
        return userRepository.save(user);
    }

    @Transactional
    public User registerEmployer(EmployerRegistrationForm form) {
        User user = new User();
        user.setName(form.getCompanyName().trim());
        user.setEmail(normalize(form.getEmail()));
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setPhone(form.getPhone().trim());
        user.setRole(Role.EMPLOYER);
        user = userRepository.save(user);

        Company company = new Company();
        company.setName(form.getCompanyName().trim());
        company.setDescription(form.getCompanyDescription().trim());
        company.setOwner(user);
        companyRepository.save(company);
        return user;
    }

    private String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }
}
