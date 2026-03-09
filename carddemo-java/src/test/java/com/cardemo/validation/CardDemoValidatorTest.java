package com.cardemo.validation;

import com.cardemo.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive tests for CardDemoValidator - validates all COBOL validation rules are preserved.
 */
class CardDemoValidatorTest {

    // ========== Account ID Validation ==========

    @Test
    void validateAccountId_validId() {
        assertDoesNotThrow(() -> CardDemoValidator.validateAccountId("00000000001"));
    }

    @Test
    void validateAccountId_shortNumeric() {
        assertDoesNotThrow(() -> CardDemoValidator.validateAccountId("123"));
    }

    @Test
    void validateAccountId_null() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateAccountId(null));
        assertEquals("Acct ID can NOT be empty...", ex.getMessage());
    }

    @Test
    void validateAccountId_blank() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateAccountId("   "));
        assertEquals("Acct ID can NOT be empty...", ex.getMessage());
    }

    @Test
    void validateAccountId_nonNumeric() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateAccountId("ABC12345678"));
        assertEquals("Account ID must be Numeric...", ex.getMessage());
    }

    @Test
    void validateAccountId_tooLong() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateAccountId("123456789012"));
        assertEquals("Account ID must be Numeric...", ex.getMessage());
    }

    // ========== Card Number Validation ==========

    @Test
    void validateCardNumber_valid16Digit() {
        assertDoesNotThrow(() -> CardDemoValidator.validateCardNumber("4111111111111111"));
    }

    @Test
    void validateCardNumber_null() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateCardNumber(null));
        assertEquals("Card Number can NOT be empty...", ex.getMessage());
    }

    @Test
    void validateCardNumber_nonNumeric() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateCardNumber("411111111111ABCD"));
        assertEquals("Card Number must be Numeric...", ex.getMessage());
    }

    @Test
    void validateCardNumber_tooLong() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateCardNumber("41111111111111111"));
        assertEquals("Card Number must be Numeric...", ex.getMessage());
    }

    // ========== Transaction ID Validation ==========

    @Test
    void validateTransactionId_valid() {
        assertDoesNotThrow(() -> CardDemoValidator.validateTransactionId("0000000000000001"));
    }

    @Test
    void validateTransactionId_null() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateTransactionId(null));
        assertEquals("Tran ID can NOT be empty...", ex.getMessage());
    }

    @Test
    void validateTransactionId_nonNumeric() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateTransactionId("ABCDEF"));
        assertEquals("Tran ID must be Numeric...", ex.getMessage());
    }

    // ========== Date Validation (YYYY-MM-DD with leap year) ==========

    @Test
    void validateDate_validDate() {
        assertDoesNotThrow(() -> CardDemoValidator.validateDate("2024-01-15", "Test Date"));
    }

    @Test
    void validateDate_null() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateDate(null, "Test Date"));
        assertEquals("Test Date can NOT be empty...", ex.getMessage());
    }

    @Test
    void validateDate_wrongLength() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateDate("2024-1-15", "Test Date"));
        assertTrue(ex.getMessage().contains("format YYYY-MM-DD"));
    }

    @Test
    void validateDate_invalidFormat() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateDate("ABCD-01-15", "Test Date"));
        assertTrue(ex.getMessage().contains("format YYYY-MM-DD"));
    }

    @Test
    void validateDate_invalidMonth0() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateDate("2024-00-15", "Test Date"));
        assertEquals("Test Date month is not valid", ex.getMessage());
    }

    @Test
    void validateDate_invalidMonth13() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateDate("2024-13-15", "Test Date"));
        assertEquals("Test Date month is not valid", ex.getMessage());
    }

    @Test
    void validateDate_invalidDay0() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateDate("2024-01-00", "Test Date"));
        assertEquals("Test Date day is not valid", ex.getMessage());
    }

    @Test
    void validateDate_invalidDay32Jan() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateDate("2024-01-32", "Test Date"));
        assertEquals("Test Date day is not valid", ex.getMessage());
    }

    @Test
    void validateDate_feb29LeapYear() {
        assertDoesNotThrow(() -> CardDemoValidator.validateDate("2024-02-29", "Test Date"));
    }

    @Test
    void validateDate_feb29NonLeapYear() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateDate("2023-02-29", "Test Date"));
        assertEquals("Test Date day is not valid", ex.getMessage());
    }

    @Test
    void validateDate_feb28NonLeapYear() {
        assertDoesNotThrow(() -> CardDemoValidator.validateDate("2023-02-28", "Test Date"));
    }

    @Test
    void validateDate_feb29CenturyLeapYear() {
        // Year 2000 is a leap year (divisible by 400)
        assertDoesNotThrow(() -> CardDemoValidator.validateDate("2000-02-29", "Test Date"));
    }

    @Test
    void validateDate_feb29CenturyNonLeapYear() {
        // Year 1900 is NOT a leap year (divisible by 100 but not 400)
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateDate("1900-02-29", "Test Date"));
        assertEquals("Test Date day is not valid", ex.getMessage());
    }

    @Test
    void validateDate_apr30Valid() {
        assertDoesNotThrow(() -> CardDemoValidator.validateDate("2024-04-30", "Test Date"));
    }

    @Test
    void validateDate_apr31Invalid() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateDate("2024-04-31", "Test Date"));
        assertEquals("Test Date day is not valid", ex.getMessage());
    }

    @Test
    void validateDate_dec31Valid() {
        assertDoesNotThrow(() -> CardDemoValidator.validateDate("2024-12-31", "Test Date"));
    }

    @Test
    void validateDate_missingDash() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateDate("20240115xx", "Test Date"));
        assertTrue(ex.getMessage().contains("format YYYY-MM-DD"));
    }

    // ========== Leap Year Logic ==========

    @Test
    void isLeapYear_divisibleBy400() {
        assertTrue(CardDemoValidator.isLeapYear(2000));
    }

    @Test
    void isLeapYear_divisibleBy100Not400() {
        assertFalse(CardDemoValidator.isLeapYear(1900));
    }

    @Test
    void isLeapYear_divisibleBy4Not100() {
        assertTrue(CardDemoValidator.isLeapYear(2024));
    }

    @Test
    void isLeapYear_notDivisibleBy4() {
        assertFalse(CardDemoValidator.isLeapYear(2023));
    }

    // ========== Max Days For Month ==========

    @Test
    void getMaxDayForMonth_31DayMonths() {
        int[] months31 = {1, 3, 5, 7, 8, 10, 12};
        for (int month : months31) {
            assertEquals(31, CardDemoValidator.getMaxDayForMonth(month, 2024),
                    "Month " + month + " should have 31 days");
        }
    }

    @Test
    void getMaxDayForMonth_30DayMonths() {
        int[] months30 = {4, 6, 9, 11};
        for (int month : months30) {
            assertEquals(30, CardDemoValidator.getMaxDayForMonth(month, 2024),
                    "Month " + month + " should have 30 days");
        }
    }

    @Test
    void getMaxDayForMonth_febLeapYear() {
        assertEquals(29, CardDemoValidator.getMaxDayForMonth(2, 2024));
    }

    @Test
    void getMaxDayForMonth_febNonLeapYear() {
        assertEquals(28, CardDemoValidator.getMaxDayForMonth(2, 2023));
    }

    // ========== Transaction Amount Validation ==========

    @Test
    void validateTransactionAmount_validPositive() {
        assertDoesNotThrow(() -> CardDemoValidator.validateTransactionAmount("12345678.99"));
    }

    @Test
    void validateTransactionAmount_validNegative() {
        assertDoesNotThrow(() -> CardDemoValidator.validateTransactionAmount("-12345678.99"));
    }

    @Test
    void validateTransactionAmount_validWithPlus() {
        assertDoesNotThrow(() -> CardDemoValidator.validateTransactionAmount("+100.00"));
    }

    @Test
    void validateTransactionAmount_null() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateTransactionAmount(null));
        assertEquals("Amount can NOT be empty...", ex.getMessage());
    }

    @Test
    void validateTransactionAmount_invalid() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateTransactionAmount("ABC"));
        assertTrue(ex.getMessage().contains("format"));
    }

    @Test
    void validateTransactionAmount_tooManyDigits() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateTransactionAmount("123456789.00"));
        assertTrue(ex.getMessage().contains("format"));
    }

    @Test
    void validateTransactionAmount_missingDecimals() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateTransactionAmount("100"));
        assertTrue(ex.getMessage().contains("format"));
    }

    // ========== SSN Validation ==========

    @Test
    void validateSsn_valid() {
        assertDoesNotThrow(() -> CardDemoValidator.validateSsn("123456789"));
    }

    @Test
    void validateSsn_nullOptional() {
        assertDoesNotThrow(() -> CardDemoValidator.validateSsn(null));
    }

    @Test
    void validateSsn_blankOptional() {
        assertDoesNotThrow(() -> CardDemoValidator.validateSsn(""));
    }

    @Test
    void validateSsn_wrongLength() {
        assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateSsn("12345"));
    }

    @Test
    void validateSsn_part1Zero() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateSsn("000456789"));
        assertEquals("SSN first part is not valid", ex.getMessage());
    }

    @Test
    void validateSsn_part1Is666() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateSsn("666456789"));
        assertEquals("SSN first part is not valid", ex.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"900456789", "950456789", "999456789"})
    void validateSsn_part1Range900to999(String ssn) {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateSsn(ssn));
        assertEquals("SSN first part is not valid", ex.getMessage());
    }

    @Test
    void validateSsn_part2Zero() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateSsn("123006789"));
        assertEquals("SSN second part is not valid", ex.getMessage());
    }

    @Test
    void validateSsn_part3Zero() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateSsn("123450000"));
        assertEquals("SSN third part is not valid", ex.getMessage());
    }

    // ========== Phone Number Validation ==========

    @Test
    void validateUsPhoneNumber_valid() {
        assertDoesNotThrow(() -> CardDemoValidator.validateUsPhoneNumber("(212)555-1234"));
    }

    @Test
    void validateUsPhoneNumber_nullOptional() {
        assertDoesNotThrow(() -> CardDemoValidator.validateUsPhoneNumber(null));
    }

    @Test
    void validateUsPhoneNumber_blankOptional() {
        assertDoesNotThrow(() -> CardDemoValidator.validateUsPhoneNumber(""));
    }

    @Test
    void validateUsPhoneNumber_wrongFormat() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateUsPhoneNumber("212-555-1234"));
        assertTrue(ex.getMessage().contains("(999)999-9999"));
    }

    @Test
    void validateUsPhoneNumber_missingParens() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateUsPhoneNumber("2125551234"));
        assertTrue(ex.getMessage().contains("(999)999-9999"));
    }

    // ========== Account Status Validation ==========

    @Test
    void validateAccountStatus_Y() {
        assertDoesNotThrow(() -> CardDemoValidator.validateAccountStatus("Y"));
    }

    @Test
    void validateAccountStatus_N() {
        assertDoesNotThrow(() -> CardDemoValidator.validateAccountStatus("N"));
    }

    @Test
    void validateAccountStatus_null() {
        assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateAccountStatus(null));
    }

    @Test
    void validateAccountStatus_invalid() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateAccountStatus("X"));
        assertEquals("Account status must be Y or N", ex.getMessage());
    }

    // ========== User Type Validation ==========

    @Test
    void validateUserType_admin() {
        assertDoesNotThrow(() -> CardDemoValidator.validateUserType("A"));
    }

    @Test
    void validateUserType_user() {
        assertDoesNotThrow(() -> CardDemoValidator.validateUserType("U"));
    }

    @Test
    void validateUserType_null() {
        assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateUserType(null));
    }

    @Test
    void validateUserType_invalid() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateUserType("X"));
        assertEquals("User Type must be A (Admin) or U (User)", ex.getMessage());
    }

    // ========== Required Field Validation ==========

    @Test
    void validateRequired_valid() {
        assertDoesNotThrow(() -> CardDemoValidator.validateRequired("value", "Field"));
    }

    @Test
    void validateRequired_null() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateRequired(null, "Field"));
        assertEquals("Field can NOT be empty...", ex.getMessage());
    }

    @Test
    void validateRequired_blank() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateRequired("   ", "Field"));
        assertEquals("Field can NOT be empty...", ex.getMessage());
    }

    // ========== FICO Score Validation ==========

    @Test
    void validateFicoScore_valid() {
        assertDoesNotThrow(() -> CardDemoValidator.validateFicoScore(750));
    }

    @Test
    void validateFicoScore_nullOptional() {
        assertDoesNotThrow(() -> CardDemoValidator.validateFicoScore(null));
    }

    @Test
    void validateFicoScore_negative() {
        assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateFicoScore(-1));
    }

    @Test
    void validateFicoScore_tooHigh() {
        assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateFicoScore(1000));
    }

    @Test
    void validateFicoScore_boundary0() {
        assertDoesNotThrow(() -> CardDemoValidator.validateFicoScore(0));
    }

    @Test
    void validateFicoScore_boundary999() {
        assertDoesNotThrow(() -> CardDemoValidator.validateFicoScore(999));
    }

    // ========== Transaction Type CD Validation ==========

    @Test
    void validateTransactionTypeCd_valid() {
        assertDoesNotThrow(() -> CardDemoValidator.validateTransactionTypeCd("01"));
    }

    @Test
    void validateTransactionTypeCd_singleDigit() {
        assertDoesNotThrow(() -> CardDemoValidator.validateTransactionTypeCd("1"));
    }

    @Test
    void validateTransactionTypeCd_nonNumeric() {
        assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateTransactionTypeCd("AB"));
    }

    // ========== Transaction Category CD Validation ==========

    @Test
    void validateTransactionCatCd_valid() {
        assertDoesNotThrow(() -> CardDemoValidator.validateTransactionCatCd(1));
    }

    @Test
    void validateTransactionCatCd_null() {
        assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateTransactionCatCd(null));
    }

    @Test
    void validateTransactionCatCd_negative() {
        assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateTransactionCatCd(-1));
    }

    @Test
    void validateTransactionCatCd_tooLarge() {
        assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateTransactionCatCd(10000));
    }

    // ========== Numeric Validation ==========

    @Test
    void validateNumeric_valid() {
        assertDoesNotThrow(() -> CardDemoValidator.validateNumeric("12345", "Field"));
    }

    @Test
    void validateNumeric_nullOptional() {
        assertDoesNotThrow(() -> CardDemoValidator.validateNumeric(null, "Field"));
    }

    @Test
    void validateNumeric_nonNumeric() {
        assertThrows(ValidationException.class,
                () -> CardDemoValidator.validateNumeric("12AB", "Field"));
    }
}
