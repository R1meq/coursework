package org.iot.coursework.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

public class UkrainianPhoneNumberValidator implements ConstraintValidator<UkrainianPhoneNumber, String> {
    
    // Ukrainian phone number patterns:
    // +380XXXXXXXXX (international format with +)
    // 380XXXXXXXXX (international format without +)
    // 0XXXXXXXXX (national format)
    private static final Pattern UKRAINIAN_PHONE_PATTERN = Pattern.compile(
        "^(\\+?380|0)[0-9]{9}$"
    );
    
    @Override
    public void initialize(UkrainianPhoneNumber constraintAnnotation) {
        // No initialization needed
    }
    
    @Override
    public boolean isValid(String phoneNumber, ConstraintValidatorContext context) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return false;
        }
        
        // Remove spaces, dashes, and parentheses for validation
        String cleaned = phoneNumber.replaceAll("[\\s\\-\\(\\)]", "");
        
        return UKRAINIAN_PHONE_PATTERN.matcher(cleaned).matches();
    }
}

