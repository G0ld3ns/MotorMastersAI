package com.motormasters.MotorMastersAI.service;

import org.springframework.stereotype.Service;

@Service
public class VinValidatorService {

    private static final String FORBIDDEN_CHARS = "IOQ";

    public boolean isValid(String vin) {
        if (vin == null || vin.length() != 17) {
            return false;
        }
        String upper = vin.toUpperCase();
        for (char c : upper.toCharArray()) {
            if (FORBIDDEN_CHARS.indexOf(c) >= 0) {
                return false;
            }
            if (!Character.isLetterOrDigit(c)) {
                return false;
            }
        }
        return true;
    }
}