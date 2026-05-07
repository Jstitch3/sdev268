package com.abc.payroll.service;

import java.time.LocalDate;
import java.time.Period;

public class ValidationService {
    /**
     * Checks if the provided date of birth indicates that the person is an adult (18 years or older). This is used to validate employee eligibility based on age requirements.
     */
    public static boolean isAdult(LocalDate dob){
        return Period.between(dob, LocalDate.now()).getYears() >= 18;
    }

    /**
     * Validates that the provided email address is in a proper format. This is a basic check to ensure that the email contains an '@' symbol and a domain, which is essential for communication and account management purposes.
     */
    public static boolean validEmail(String email){
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }
}