package com.jobportal.controller;

import com.jobportal.dto.EmployerRegistrationForm;
import com.jobportal.dto.SeekerRegistrationForm;
import com.jobportal.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(@RequestParam(value = "type", defaultValue = "seeker") String type, Model model) {
        model.addAttribute("seekerForm", new SeekerRegistrationForm());
        model.addAttribute("employerForm", new EmployerRegistrationForm());
        model.addAttribute("activeTab", "employer".equals(type) ? "employer" : "seeker");
        return "register";
    }

    @PostMapping("/register/seeker")
    public String registerSeeker(@Valid @ModelAttribute("seekerForm") SeekerRegistrationForm form,
                                 BindingResult result,
                                 @RequestParam(value = "resume", required = false) MultipartFile resume,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {

        if (form.getEmail() != null && userService.emailExists(form.getEmail())) {
            result.rejectValue("email", "duplicate", "An account with this email already exists");
        }
        if (!result.hasErrors()) {
            try {
                userService.registerSeeker(form, resume);
                redirectAttributes.addFlashAttribute("successMessage",
                        "Registration successful! Please log in to continue.");
                return "redirect:/login";
            } catch (IllegalArgumentException ex) {
                model.addAttribute("resumeError", ex.getMessage());
            }
        }
        model.addAttribute("employerForm", new EmployerRegistrationForm());
        model.addAttribute("activeTab", "seeker");
        return "register";
    }

    @PostMapping("/register/employer")
    public String registerEmployer(@Valid @ModelAttribute("employerForm") EmployerRegistrationForm form,
                                   BindingResult result,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {

        if (form.getEmail() != null && userService.emailExists(form.getEmail())) {
            result.rejectValue("email", "duplicate", "An account with this email already exists");
        }
        if (result.hasErrors()) {
            model.addAttribute("seekerForm", new SeekerRegistrationForm());
            model.addAttribute("activeTab", "employer");
            return "register";
        }
        userService.registerEmployer(form);
        redirectAttributes.addFlashAttribute("successMessage",
                "Employer account created! Please log in to continue.");
        return "redirect:/login";
    }
}
