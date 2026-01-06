package com.vahaan.treasury.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * VIN Validation Service based on Indian ISO 3779 standards
 * 
 * Indian VIN Structure (17 characters):
 * - Positions 1-3: World Manufacturer Identifier (WMI) - India specific
 * - Position 4-9: Vehicle Descriptor Section (VDS)
 * - Position 10: Model Year (10th digit)
 * - Position 11: Plant Code
 * - Position 12-17: Sequential Number
 */
@Service
@Slf4j
public class VinValidationService {

    // Indian WMI codes (first 3 characters)
    private static final String[] INDIAN_WMI_PREFIXES = {
        "MA", "MB", "MC", "MD", "ME", "MF", "MG", "MH", "MJ", "MK", "ML", "MM", "MN", "MP", "MR", "MS", "MT", "MU", "MV", "MW", "MX", "MY", "MZ"
    };

    // Model year mapping for 10th digit (ISO 3779 standard)
    private static final Map<Character, Integer> MODEL_YEAR_MAP = new HashMap<>();
    
    static {
        // Mapping for years 1980-2030 (ISO 3779 standard)
        char[] yearChars = {'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'J', 'K', 
                           'L', 'M', 'N', 'P', 'R', 'S', 'T', 'V', 'W', 'X', 
                           'Y', '1', '2', '3', '4', '5', '6', '7', '8', '9'};
        int baseYear = 1980;
        for (int i = 0; i < yearChars.length; i++) {
            MODEL_YEAR_MAP.put(yearChars[i], baseYear + (i % 30));
        }
    }

    /**
     * Validates VIN structure based on Indian ISO 3779 standards
     * 
     * @param vin VIN/Chassis Number to validate
     * @return ValidationResult containing validation status and details
     */
    public VinValidationResult validateVin(String vin) {
        VinValidationResult result = new VinValidationResult();
        
        if (vin == null || vin.isEmpty()) {
            result.setValid(false);
            result.setErrorMessage("VIN cannot be null or empty");
            return result;
        }

        // Remove spaces and convert to uppercase
        vin = vin.trim().toUpperCase();
        result.setNormalizedVin(vin);

        // Check length
        if (vin.length() != 17) {
            result.setValid(false);
            result.setErrorMessage("VIN must be exactly 17 characters. Found: " + vin.length());
            return result;
        }

        // Check for invalid characters (I, O, Q are not allowed in VIN)
        if (vin.contains("I") || vin.contains("O") || vin.contains("Q")) {
            result.setValid(false);
            result.setErrorMessage("VIN contains invalid characters (I, O, Q are not allowed)");
            return result;
        }

        // Validate WMI (first 3 characters) - Indian vehicles
        String wmi = vin.substring(0, 3);
        if (!isValidIndianWMI(wmi)) {
            result.setValid(false);
            result.setErrorMessage("Invalid Indian WMI code: " + wmi + ". Must start with MA-MZ");
            return result;
        }
        result.setWmi(wmi);

        // Extract and validate model year (10th character, position 9 in 0-indexed)
        char yearChar = vin.charAt(9);
        Integer modelYear = MODEL_YEAR_MAP.get(yearChar);
        if (modelYear == null) {
            result.setValid(false);
            result.setErrorMessage("Invalid model year character: " + yearChar);
            return result;
        }
        result.setModelYear(modelYear);
        result.setManufactureDate(calculateManufactureDate(yearChar));

        // Validate check digit (9th character) - ISO 3779 standard
        if (!validateCheckDigit(vin)) {
            result.setValid(false);
            result.setErrorMessage("Invalid VIN check digit");
            return result;
        }

        // Extract VDS (positions 4-9)
        String vds = vin.substring(3, 9);
        result.setVds(vds);

        // Extract plant code (11th character, position 10 in 0-indexed)
        char plantCode = vin.charAt(10);
        result.setPlantCode(plantCode);

        // Extract sequential number (positions 12-17)
        String sequentialNumber = vin.substring(11, 17);
        result.setSequentialNumber(sequentialNumber);

        result.setValid(true);
        result.setErrorMessage(null);
        
        log.info("VIN validation successful for: {}", vin);
        return result;
    }

    /**
     * Validates if WMI is a valid Indian manufacturer code
     */
    private boolean isValidIndianWMI(String wmi) {
        if (wmi == null || wmi.length() < 2) {
            return false;
        }
        String prefix = wmi.substring(0, 2);
        for (String indianPrefix : INDIAN_WMI_PREFIXES) {
            if (prefix.startsWith(indianPrefix)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Validates VIN check digit (9th character) using ISO 3779 algorithm
     */
    private boolean validateCheckDigit(String vin) {
        // Weight values for each position (excluding check digit position 8)
        int[] weights = {8, 7, 6, 5, 4, 3, 2, 10, 0, 9, 8, 7, 6, 5, 4, 3, 2};
        
        // Character value mapping
        Map<Character, Integer> charValues = new HashMap<>();
        for (char c = '0'; c <= '9'; c++) {
            charValues.put(c, c - '0');
        }
        for (char c = 'A'; c <= 'Z'; c++) {
            if (c != 'I' && c != 'O' && c != 'Q') {
                int value = (c >= 'A' && c <= 'H') ? (c - 'A' + 1) :
                           (c >= 'J' && c <= 'N') ? (c - 'A') :
                           (c >= 'P' && c <= 'T') ? (c - 'A' - 1) :
                           (c >= 'U' && c <= 'Z') ? (c - 'A' - 2) : 0;
                charValues.put(c, value);
            }
        }

        int sum = 0;
        for (int i = 0; i < 17; i++) {
            if (i == 8) continue; // Skip check digit position
            char c = vin.charAt(i);
            Integer value = charValues.get(c);
            if (value == null) {
                return false;
            }
            sum += value * weights[i];
        }

        int checkDigitValue = sum % 11;
        char expectedCheckDigit = (checkDigitValue == 10) ? 'X' : (char) ('0' + checkDigitValue);
        char actualCheckDigit = vin.charAt(8);

        return actualCheckDigit == expectedCheckDigit;
    }

    /**
     * Calculates manufacture date from VIN's 10th digit (model year)
     */
    private LocalDate calculateManufactureDate(char yearChar) {
        Integer modelYear = MODEL_YEAR_MAP.get(yearChar);
        if (modelYear == null) {
            return null;
        }
        
        // For Indian vehicles, manufacture date is typically in the model year
        // Default to January 1st of the model year
        return LocalDate.of(modelYear, 1, 1);
    }

    /**
     * Inner class to hold validation result
     */
    public static class VinValidationResult {
        private boolean valid;
        private String errorMessage;
        private String normalizedVin;
        private String wmi;
        private String vds;
        private Integer modelYear;
        private LocalDate manufactureDate;
        private Character plantCode;
        private String sequentialNumber;

        // Getters and Setters
        public boolean isValid() {
            return valid;
        }

        public void setValid(boolean valid) {
            this.valid = valid;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        public void setErrorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
        }

        public String getNormalizedVin() {
            return normalizedVin;
        }

        public void setNormalizedVin(String normalizedVin) {
            this.normalizedVin = normalizedVin;
        }

        public String getWmi() {
            return wmi;
        }

        public void setWmi(String wmi) {
            this.wmi = wmi;
        }

        public String getVds() {
            return vds;
        }

        public void setVds(String vds) {
            this.vds = vds;
        }

        public Integer getModelYear() {
            return modelYear;
        }

        public void setModelYear(Integer modelYear) {
            this.modelYear = modelYear;
        }

        public LocalDate getManufactureDate() {
            return manufactureDate;
        }

        public void setManufactureDate(LocalDate manufactureDate) {
            this.manufactureDate = manufactureDate;
        }

        public Character getPlantCode() {
            return plantCode;
        }

        public void setPlantCode(Character plantCode) {
            this.plantCode = plantCode;
        }

        public String getSequentialNumber() {
            return sequentialNumber;
        }

        public void setSequentialNumber(String sequentialNumber) {
            this.sequentialNumber = sequentialNumber;
        }
    }
}

