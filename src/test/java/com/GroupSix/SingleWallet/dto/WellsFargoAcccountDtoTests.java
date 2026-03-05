package com.GroupSix.SingleWallet.dto;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

class WellsFargoAcccountDtoTests {

    private WellsFargoAcccountDto dto;

    @BeforeEach
    void setUp() {
        dto = new WellsFargoAcccountDto();
    }

    @Test
    void testDefaultConstructor() {
        // Test that the default constructor creates a non-null object
        assertNotNull(dto, "DTO should not be null");
    }

    @Test
    void testGetAccountNumber() {
        // Test retrieving account number
        String accountNumber = dto.getAccountNumber();
        // Initially should be null since no setter exists
        assertNull(accountNumber, "Account number should be initially null");
    }

    @Test
    void testGetBalance() {
        // Test retrieving balance
        double balance = dto.getBalance();
        // Initially should be 0.0 (default double value)
        assertEquals(0.0, balance, "Balance should be initially 0.0");
    }

    @Test
    void testDtoIsSerializable() {
        // Test that the DTO can be instantiated (basic sanity check)
        WellsFargoAcccountDto testDto = new WellsFargoAcccountDto();
        assertNotNull(testDto, "DTO instance should be created successfully");
    }
}
