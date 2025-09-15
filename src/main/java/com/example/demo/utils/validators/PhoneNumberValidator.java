package com.example.demo.utils.validators;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PhoneNumberValidator implements ConstraintValidator<PhoneNumber, String> {

    @Override
    public boolean isValid(String phoneNumber, ConstraintValidatorContext context) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            return true; // optional field passes validation if empty
        }
        // Example regex: allows +254 or 0 local numbers
        return phoneNumber.matches("^(\\+254|0)\\d{9}$");
    }
}


