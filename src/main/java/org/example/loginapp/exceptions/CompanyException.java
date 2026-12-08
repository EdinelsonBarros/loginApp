package org.example.loginapp.exceptions;

import org.example.loginapp.domain.Company;

public class CompanyException extends RuntimeException {
    public CompanyException(String companyName) {
        super("A empresa " + companyName + "já possui cadastro.");
    }
}
