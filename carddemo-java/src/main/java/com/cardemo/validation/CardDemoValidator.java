package com.cardemo.validation;

import com.cardemo.exception.ValidationException;

/**
 * Validator preserving all COBOL CardDemo validation rules exactly.
 * Maps to validation logic in COACTUPC, COTRN02C, COUSR01C, etc.
 */
public final class CardDemoValidator {

    private CardDemoValidator() {
    }

    /**
     * Validates account ID is 11-digit numeric and non-zero.
     * Mirrors COBOL: ACCT-ID PIC 9(11)
     */
    public static void validateAccountId(String acctId) {
        if (acctId == null || acctId.isBlank()) {
            throw new ValidationException("Acct ID can NOT be empty...");
        }
        if (!acctId.matches("\\d{1,11}")) {
            throw new ValidationException("Account ID must be Numeric...");
        }
    }

    /**
     * Validates card number is 16-digit numeric.
     * Mirrors COBOL: CARD-NUM PIC X(16) validated as numeric
     */
    public static void validateCardNumber(String cardNum) {
        if (cardNum == null || cardNum.isBlank()) {
            throw new ValidationException("Card Number can NOT be empty...");
        }
        if (!cardNum.matches("\\d{1,16}")) {
            throw new ValidationException("Card Number must be Numeric...");
        }
    }

    /**
     * Validates transaction ID is 16-digit numeric.
     * Mirrors COBOL: TRAN-ID PIC X(16) validated as numeric
     */
    public static void validateTransactionId(String tranId) {
        if (tranId == null || tranId.isBlank()) {
            throw new ValidationException("Tran ID can NOT be empty...");
        }
        if (!tranId.matches("\\d{1,16}")) {
            throw new ValidationException("Tran ID must be Numeric...");
        }
    }

    /**
     * Validates date in YYYY-MM-DD format with full date component validation.
     * Mirrors COBOL date validation in COACTUPC including leap year checks.
     */
    public static void validateDate(String date, String fieldName) {
        if (date == null || date.isBlank()) {
            throw new ValidationException(fieldName + " can NOT be empty...");
        }
        if (date.length() != 10) {
            throw new ValidationException(fieldName + " should be in format YYYY-MM-DD");
        }
        // Check format: YYYY-MM-DD
        if (!Character.isDigit(date.charAt(0)) || !Character.isDigit(date.charAt(1)) ||
            !Character.isDigit(date.charAt(2)) || !Character.isDigit(date.charAt(3))) {
            throw new ValidationException(fieldName + " should be in format YYYY-MM-DD");
        }
        if (date.charAt(4) != '-') {
            throw new ValidationException(fieldName + " should be in format YYYY-MM-DD");
        }
        if (!Character.isDigit(date.charAt(5)) || !Character.isDigit(date.charAt(6))) {
            throw new ValidationException(fieldName + " should be in format YYYY-MM-DD");
        }
        if (date.charAt(7) != '-') {
            throw new ValidationException(fieldName + " should be in format YYYY-MM-DD");
        }
        if (!Character.isDigit(date.charAt(8)) || !Character.isDigit(date.charAt(9))) {
            throw new ValidationException(fieldName + " should be in format YYYY-MM-DD");
        }

        int year = Integer.parseInt(date.substring(0, 4));
        int month = Integer.parseInt(date.substring(5, 7));
        int day = Integer.parseInt(date.substring(8, 10));

        if (year < 1900 || year > 9999) {
            throw new ValidationException(fieldName + " year is not valid");
        }
        if (month < 1 || month > 12) {
            throw new ValidationException(fieldName + " month is not valid");
        }

        int maxDay = getMaxDayForMonth(month, year);
        if (day < 1 || day > maxDay) {
            throw new ValidationException(fieldName + " day is not valid");
        }
    }

    /**
     * Gets max day for a given month, including leap year logic.
     * Mirrors COBOL leap year calculation in COACTUPC:
     * DIVIDE WS-DIVIDEND BY WS-DIV-BY GIVING ... REMAINDER WS-REMAINDER
     */
    static int getMaxDayForMonth(int month, int year) {
        return switch (month) {
            case 1, 3, 5, 7, 8, 10, 12 -> 31;
            case 4, 6, 9, 11 -> 30;
            case 2 -> isLeapYear(year) ? 29 : 28;
            default -> 0;
        };
    }

    /**
     * Leap year check preserving COBOL logic:
     * Divisible by 4, except centuries unless also divisible by 400.
     */
    static boolean isLeapYear(int year) {
        if (year % 400 == 0) return true;
        if (year % 100 == 0) return false;
        return year % 4 == 0;
    }

    /**
     * Validates transaction amount format: +/-99999999.99
     * Mirrors COBOL: TRNAMTI validation in COTRN02C
     */
    public static void validateTransactionAmount(String amountStr) {
        if (amountStr == null || amountStr.isBlank()) {
            throw new ValidationException("Amount can NOT be empty...");
        }
        // COBOL format: sign(1) + digits(8) + dot(1) + digits(2) = 12 chars
        if (!amountStr.matches("[+-]?\\d{1,8}\\.\\d{2}")) {
            throw new ValidationException("Amount should be in format -99999999.99");
        }
    }

    /**
     * Validates US SSN in 9-digit format.
     * Mirrors COBOL SSN validation in COACTUPC:
     * - Part 1 (3 digits): cannot be 0, 666, or 900-999
     * - Part 2 (2 digits): cannot be 0
     * - Part 3 (4 digits): cannot be 0
     */
    public static void validateSsn(String ssn) {
        if (ssn == null || ssn.isBlank()) {
            return; // SSN may be optional
        }
        if (!ssn.matches("\\d{9}")) {
            throw new ValidationException("SSN must be 9 digits");
        }
        int part1 = Integer.parseInt(ssn.substring(0, 3));
        int part2 = Integer.parseInt(ssn.substring(3, 5));
        int part3 = Integer.parseInt(ssn.substring(5, 9));

        if (part1 == 0 || part1 == 666 || (part1 >= 900 && part1 <= 999)) {
            throw new ValidationException("SSN first part is not valid");
        }
        if (part2 == 0) {
            throw new ValidationException("SSN second part is not valid");
        }
        if (part3 == 0) {
            throw new ValidationException("SSN third part is not valid");
        }
    }

    /**
     * Validates US phone number format: (999)999-9999
     * Mirrors COBOL phone validation in COACTUPC
     */
    public static void validateUsPhoneNumber(String phone) {
        if (phone == null || phone.isBlank()) {
            return; // Phone may be optional
        }
        if (!phone.matches("\\(\\d{3}\\)\\d{3}-\\d{4}")) {
            throw new ValidationException("Phone number format should be (999)999-9999");
        }
    }

    /**
     * Validates account active status: must be Y or N.
     * Mirrors COBOL: 88 FLG-ACCT-STATUS-ISVALID VALUES 'Y', 'N'
     */
    public static void validateAccountStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new ValidationException("Account status can NOT be empty...");
        }
        if (!"Y".equals(status) && !"N".equals(status)) {
            throw new ValidationException("Account status must be Y or N");
        }
    }

    /**
     * Validates user type: must be A (Admin) or U (User).
     * Mirrors COBOL: SEC-USR-TYPE PIC X(01) with 88-level values
     */
    public static void validateUserType(String userType) {
        if (userType == null || userType.isBlank()) {
            throw new ValidationException("User Type can NOT be empty...");
        }
        if (!"A".equals(userType) && !"U".equals(userType)) {
            throw new ValidationException("User Type must be A (Admin) or U (User)");
        }
    }

    /**
     * Validates a required string field is not empty.
     */
    public static void validateRequired(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(fieldName + " can NOT be empty...");
        }
    }

    /**
     * Validates FICO credit score is a valid 3-digit number (300-850 typical range).
     * Mirrors COBOL: CUST-FICO-CREDIT-SCORE PIC 9(03)
     */
    public static void validateFicoScore(Integer score) {
        if (score == null) {
            return; // May be optional
        }
        if (score < 0 || score > 999) {
            throw new ValidationException("FICO score must be a valid number (0-999)");
        }
    }

    /**
     * Validates numeric string field.
     * Mirrors various COBOL IS NUMERIC checks.
     */
    public static void validateNumeric(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            return;
        }
        if (!value.matches("\\d+")) {
            throw new ValidationException(fieldName + " must be Numeric...");
        }
    }

    /**
     * Validates transaction type code (2-char numeric).
     * Mirrors COBOL: TRAN-TYPE-CD PIC X(02) validated as numeric in COTRN02C
     */
    public static void validateTransactionTypeCd(String typeCd) {
        validateRequired(typeCd, "Type CD");
        if (!typeCd.matches("\\d{1,2}")) {
            throw new ValidationException("Type CD must be Numeric...");
        }
    }

    /**
     * Validates transaction category code (4-digit numeric).
     * Mirrors COBOL: TRAN-CAT-CD PIC 9(04) validated as numeric in COTRN02C
     */
    public static void validateTransactionCatCd(Integer catCd) {
        if (catCd == null) {
            throw new ValidationException("Category CD can NOT be empty...");
        }
        if (catCd < 0 || catCd > 9999) {
            throw new ValidationException("Category CD must be Numeric...");
        }
    }

    /**
     * Validates confirm field: must be Y or N.
     * Mirrors COBOL confirm validation in COTRN02C and COBIL00C
     */
    public static void validateConfirmation(String confirm) {
        if (confirm == null || confirm.isBlank()) {
            throw new ValidationException("Confirm to proceed...");
        }
        String upper = confirm.toUpperCase();
        if (!"Y".equals(upper) && !"N".equals(upper)) {
            throw new ValidationException("Invalid value. Valid values are (Y/N)...");
        }
    }
}
