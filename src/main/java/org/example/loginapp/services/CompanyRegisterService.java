package org.example.loginapp.services;

import org.example.loginapp.domain.Company;
import org.example.loginapp.domain.CompanyManaging;
import org.example.loginapp.domain.UserEntity;
import org.example.loginapp.dto.CompanyRegistrationRequest;
import org.example.loginapp.repositories.CompanyManagingRepository;
import org.example.loginapp.repositories.CompanyRepository;
import org.springframework.stereotype.Service;

@Service
public class CompanyRegisterService {
    CompanyManagingRepository companyManagingRepository;
    CompanyRepository companyRepository;

    public Company saveCompany(CompanyRegistrationRequest companyRequest, UserEntity user){
        Company company = new Company();
        company.setNomeFantasia(companyRequest.nomeFantasia());
        company.setCompanySocialName(companyRequest.companySocialName());
        company.setCnpj(companyRequest.cnpj());
        company.setEmail(companyRequest.email());
        company.setPostalCode(companyRequest.postalCode());
        company.setAddress(companyRequest.address());
        company.setAddressNumber(companyRequest.addressNumber());
        company.setCity(companyRequest.city());

        companyRepository.save(company);

        CompanyManaging companyManaging = new CompanyManaging();
        companyManaging.setCompany(company);
        companyManaging.setUserEntity(user);

        companyManagingRepository.save(companyManaging);

        return company;
    }

    public boolean companyExist(CompanyRegistrationRequest companyRequest){
        return companyRepository.existsByCnpj(companyRequest.cnpj());
    }
}
