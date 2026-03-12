package com.GroupSix.SingleWallet.dto;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

class BankAccountDtoTests {

    private BankAccountDto dto;

    @BeforeEach
    void setUp() {
        dto = new BankAccountDto();
    }

    @Test
    void testDefaultConstructor() {
        // Test that the default constructor creates a non-null object
        assertNotNull(dto, "DTO should not be null");
    }

    @Test
    void testAccountNumberGetterAndSetter() {
        // Test account number setter and getter
        String testAccountNumber = "WF123456789012";
        dto.setAccountNumber(testAccountNumber);
        assertEquals(testAccountNumber, dto.getAccountNumber(), 
            "Account number should match the set value");
    }

    @Test
    void testBalanceGetterAndSetter() {
        // Test balance setter and getter
        double testBalance = 1500.75;
        dto.setBalance(testBalance);
        assertEquals(testBalance, dto.getBalance(), 0.001, 
            "Balance should match the set value");
    }

    @Test
    void testBankNameGetterAndSetter() {
        // Test bank name setter and getter
        String testBankName = "Wells Fargo";
        dto.setBankName(testBankName);
        assertEquals(testBankName, dto.getBankName(), 
            "Bank name should match the set value");
    }

    @Test
    void testInitialValues() {
        // Test that initial values are null/zero
        assertNull(dto.getAccountNumber(), "Initial account number should be null");
        assertEquals(0.0, dto.getBalance(), 0.001, "Initial balance should be 0.0");
        assertNull(dto.getBankName(), "Initial bank name should be null");
    }

    @Test
    void testMultipleBankNames() {
        // Test setting different bank names
        String[] bankNames = {"Wells Fargo", "Chase", "Bank of America"};
        
        for (String bankName : bankNames) {
            dto.setBankName(bankName);
            assertEquals(bankName, dto.getBankName(), 
                "Bank name should be " + bankName);
        }
    }

    @Test
    void testNegativeBalance() {
        // Test that negative balances (overdraft) are handled
        double overdraftBalance = -250.50;
        dto.setBalance(overdraftBalance);
        assertEquals(overdraftBalance, dto.getBalance(), 0.001, 
            "Negative balance should be allowed");
    }

    @Test
    void testCompleteAccount() {
        // Test setting all fields together
        String accountNumber = "CH234567890123";
        double balance = 5000.00;
        String bankName = "Chase";
        
        dto.setAccountNumber(accountNumber);
        dto.setBalance(balance);
        dto.setBankName(bankName);
        
        assertEquals(accountNumber, dto.getAccountNumber());
        assertEquals(balance, dto.getBalance(), 0.001);
        assertEquals(bankName, dto.getBankName());
    }
}
