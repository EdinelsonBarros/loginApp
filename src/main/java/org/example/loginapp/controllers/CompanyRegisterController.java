package org.example.loginapp.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.loginapp.domain.Company;
import org.example.loginapp.domain.CompanyManaging;
import org.example.loginapp.domain.UserEntity;
import org.example.loginapp.dto.CompanyRegistrationRequest;
import org.example.loginapp.exceptions.CompanyException;
import org.example.loginapp.repositories.CompanyManagingRepository;
import org.example.loginapp.repositories.CompanyRepository;
import org.example.loginapp.repositories.UserRepository;
import org.example.loginapp.services.CompanyRegisterService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class CompanyRegisterController {

    private final UserRepository userRepository;
    private final CompanyRegisterService companyService;

    @GetMapping("/companyRegister")
    public String companyRegister(
            org.springframework.ui.Model model
    ) {
        model.addAttribute(
                "companyForm",
                new CompanyRegistrationRequest(
                        "", "", "", "", "", "", "", ""
                )
        );

        return "companyRegister";
    }

    @PostMapping("/companyRegister")
    public String registerCompany(
            @Valid @ModelAttribute("companyForm")
            CompanyRegistrationRequest form,
            BindingResult bindingResult,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        if (companyService.companyExist(form)) {
            bindingResult.rejectValue(
                    "cnpj",
                    "company.cnpj.duplicate",
                    "Já existe uma empresa cadastrada com este CNPJ."
            );
        }

        if (bindingResult.hasErrors()) {
            return "companyRegister";
        }

        UserEntity user = userRepository.findByUserEmail(authentication.getName())
                .orElseThrow();
        try {
            companyService.saveCompany(form, user);
            return "redirect:/companyRegister?registered";
        } catch (CompanyException e){
            redirectAttributes.addFlashAttribute("registrationError",e.getMessage());
            return "companyRegister";

        }


    }
}