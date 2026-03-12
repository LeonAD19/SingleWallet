package com.GroupSix.SingleWallet.service;

import com.GroupSix.SingleWallet.dto.BankAccountDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

class MockWellsFargoServiceTests {

    private MockWellsFargoService service;

    @BeforeEach
    void setUp() {
        service = new MockWellsFargoService();
    }

    @Test
    void testServiceInitialization() {
        // Test that the service initializes with sample data
        assertNotNull(service, "Service should not be null");
        
        // Verify sample accounts are loaded
        List<BankAccountDto> accounts = service.getAccountsByUsername("john_doe");
        assertNotNull(accounts, "Accounts should not be null");
        assertFalse(accounts.isEmpty(), "Should have pre-loaded accounts");
    }

    @Test
    void testGetAccountsByUsername() {
        // Test retrieving accounts for a known user
        List<BankAccountDto> accounts = service.getAccountsByUsername("john_doe");
        
        assertNotNull(accounts, "Accounts list should not be null");
        assertTrue(accounts.size() > 0, "User should have accounts");
        
        // Verify all accounts have Wells Fargo bank name
        for (BankAccountDto account : accounts) {
            assertEquals("Wells Fargo", account.getBankName(), 
                "All accounts should be from Wells Fargo");
            assertTrue(account.getAccountNumber().startsWith("WF"), 
                "Wells Fargo account numbers should start with WF");
        }
    }

    @Test
    void testGetAccountsByUsernameNotFound() {
        // Test retrieving accounts for non-existent user
        List<BankAccountDto> accounts = service.getAccountsByUsername("nonexistent_user");
        
        assertNotNull(accounts, "Should return empty list, not null");
        assertTrue(accounts.isEmpty(), "Non-existent user should have empty account list");
    }

    @Test
    void testGetAccountByNumber() {
        // Get a valid account first
        List<BankAccountDto> accounts = service.getAccountsByUsername("john_doe");
        assertFalse(accounts.isEmpty(), "Should have test accounts");
        
        String testAccountNumber = accounts.get(0).getAccountNumber();
        
        // Test retrieving by account number
        BankAccountDto account = service.getAccountByNumber(testAccountNumber);
        assertNotNull(account, "Should find account by number");
        assertEquals(testAccountNumber, account.getAccountNumber(), 
            "Account number should match");
        assertEquals("Wells Fargo", account.getBankName(), 
            "Bank name should be Wells Fargo");
    }

    @Test
    void testGetAccountByNumberNotFound() {
        // Test retrieving non-existent account
        BankAccountDto account = service.getAccountByNumber("WF999999999999");
        assertNull(account, "Non-existent account should return null");
    }

    @Test
    void testGetAllAccounts() {
        // Test retrieving all accounts
        List<BankAccountDto> allAccounts = service.getAllAccounts();
        
        assertNotNull(allAccounts, "All accounts list should not be null");
        assertFalse(allAccounts.isEmpty(), "Should have accounts for at least one user");
        
        // Verify all accounts have correct bank name
        for (BankAccountDto account : allAccounts) {
            assertEquals("Wells Fargo", account.getBankName());
        }
    }

    @Test
    void testGetBalance() {
        // Get a valid account
        List<BankAccountDto> accounts = service.getAccountsByUsername("john_doe");
        assertFalse(accounts.isEmpty());
        
        String accountNumber = accounts.get(0).getAccountNumber();
        
        // Test getting balance
        Double balance = service.getBalance(accountNumber);
        assertNotNull(balance, "Balance should not be null");
        assertTrue(balance >= 0 || balance < 0, "Balance should be a valid number");
    }

    @Test
    void testGetBalanceNotFound() {
        // Test getting balance for non-existent account
        Double balance = service.getBalance("WF999999999999");
        assertNull(balance, "Balance should be null for non-existent account");
    }

    @Test
    void testValidateAccount() {
        // Get a valid account
        List<BankAccountDto> accounts = service.getAccountsByUsername("john_doe");
        assertFalse(accounts.isEmpty());
        
        String accountNumber = accounts.get(0).getAccountNumber();
        
        // Test validation
        boolean isValid = service.validateAccount(accountNumber);
        assertTrue(isValid, "Account should be valid");
    }

    @Test
    void testValidateAccountNotFound() {
        // Test validation for non-existent account
        boolean isValid = service.validateAccount("WF999999999999");
        assertFalse(isValid, "Non-existent account should not be valid");
    }

    @Test
    void testCreateAccount() {
        // Create a new account
        String testUsername = "test_create_user";
        String newAccountNumber = "WF999888777666";
        double initialBalance = 2500.00;
        
        BankAccountDto newAccount = service.createAccount(testUsername, newAccountNumber, initialBalance);
        
        assertNotNull(newAccount, "Created account should not be null");
        assertEquals(newAccountNumber, newAccount.getAccountNumber());
        assertEquals(initialBalance, newAccount.getBalance(), 0.001);
        assertEquals("Wells Fargo", newAccount.getBankName(), 
            "Bank name should be auto-set");
        
        // Verify account was added
        List<BankAccountDto> accounts = service.getAccountsByUsername(testUsername);
        assertNotNull(accounts);
        assertEquals(1, accounts.size(), "Should have one account");
    }

    @Test
    void testCreateAccountDuplicate() {
        // Try to create account with existing account number
        List<BankAccountDto> accounts = service.getAccountsByUsername("john_doe");
        String existingAccountNumber = accounts.get(0).getAccountNumber();
        
        // Should throw exception
        assertThrows(RuntimeException.class, () -> {
            service.createAccount("another_user", existingAccountNumber, 1000.00);
        }, "Creating duplicate account should throw exception");
    }

    @Test
    void testUpdateBalance() {
        // Get an existing account
        List<BankAccountDto> accounts = service.getAccountsByUsername("john_doe");
        assertFalse(accounts.isEmpty());
        
        String accountNumber = accounts.get(0).getAccountNumber();
        double originalBalance = accounts.get(0).getBalance();
        double newBalance = originalBalance + 500.00;
        
        // Update balance
        boolean updated = service.updateBalance(accountNumber, newBalance);
        assertTrue(updated, "Balance update should succeed");
        
        // Verify balance was updated
        BankAccountDto updatedAccount = service.getAccountByNumber(accountNumber);
        assertEquals(newBalance, updatedAccount.getBalance(), 0.001, 
            "Balance should be updated");
    }

    @Test
    void testUpdateBalanceNotFound() {
        // Try to update balance for non-existent account
        boolean updated = service.updateBalance("WF999999999999", 1000.00);
        assertFalse(updated, "Update should fail for non-existent account");
    }

    @Test
    void testTransfer() {
        // Get two accounts from the same user
        List<BankAccountDto> accounts = service.getAccountsByUsername("john_doe");
        assertTrue(accounts.size() >= 2, "Need at least 2 accounts for transfer test");
        
        String fromAccount = accounts.get(0).getAccountNumber();
        String toAccount = accounts.get(1).getAccountNumber();
        
        double fromBalanceBefore = service.getBalance(fromAccount);
        double toBalanceBefore = service.getBalance(toAccount);
        double transferAmount = 100.00;
        
        // Perform transfer
        boolean transferred = service.transfer(fromAccount, toAccount, transferAmount);
        assertTrue(transferred, "Transfer should succeed");
        
        // Verify balances updated correctly
        assertEquals(fromBalanceBefore - transferAmount, 
            service.getBalance(fromAccount), 0.001, 
            "From account balance should decrease");
        assertEquals(toBalanceBefore + transferAmount, 
            service.getBalance(toAccount), 0.001, 
            "To account balance should increase");
    }

    @Test
    void testTransferInsufficientFunds() {
        // Get an account with insufficient funds
        List<BankAccountDto> accounts = service.getAccountsByUsername("test_user");
        String fromAccount = accounts.stream()
            .filter(a -> service.getBalance(a.getAccountNumber()) == 0.0)
            .findFirst()
            .map(BankAccountDto::getAccountNumber)
            .orElse(null);
        
        assertNotNull(fromAccount, "Should find zero balance account");
        
        String toAccount = service.getAccountsByUsername("john_doe").get(0).getAccountNumber();
        
        // Should throw exception for insufficient funds
        assertThrows(RuntimeException.class, () -> {
            service.transfer(fromAccount, toAccount, 100.00);
        }, "Transfer with insufficient funds should throw exception");
    }

    @Test
    void testTransferAccountNotFound() {
        // Try transfer with non-existent account
        String fromAccount = "WF999999999999";
        String toAccount = service.getAccountsByUsername("john_doe").get(0).getAccountNumber();
        
        // Should throw exception
        assertThrows(RuntimeException.class, () -> {
            service.transfer(fromAccount, toAccount, 100.00);
        }, "Transfer with non-existent account should throw exception");
    }

    @Test
    void testResetData() {
        // Create a new account
        service.createAccount("temp_user", "WF888777666555", 1000.00);
        
        // Verify account exists
        assertNotNull(service.getAccountByNumber("WF888777666555"));
        
        // Reset data
        service.resetData();
        
        // Verify new account is gone (reset to initial state)
        assertNull(service.getAccountByNumber("WF888777666555"), 
            "Custom account should be removed after reset");
        
        // Verify sample data is restored
        List<BankAccountDto> johnAccounts = service.getAccountsByUsername("john_doe");
        assertFalse(johnAccounts.isEmpty(), 
            "Sample accounts should be restored after reset");
    }

    @Test
    void testZeroBalanceAccount() {
        // Test account with zero balance
        List<BankAccountDto> accounts = service.getAccountsByUsername("test_user");
        BankAccountDto zeroBalanceAccount = accounts.stream()
            .filter(a -> a.getBalance() == 0.0)
            .findFirst()
            .orElse(null);
        
        assertNotNull(zeroBalanceAccount, "Should have zero balance test account");
        assertEquals(0.0, zeroBalanceAccount.getBalance(), 0.001);
    }

    @Test
    void testHighBalanceAccount() {
        // Test account with very high balance
        List<BankAccountDto> accounts = service.getAccountsByUsername("test_user");
        BankAccountDto highBalanceAccount = accounts.stream()
            .filter(a -> a.getBalance() > 100000.0)
            .findFirst()
            .orElse(null);
        
        assertNotNull(highBalanceAccount, "Should have high balance test account");
        assertTrue(highBalanceAccount.getBalance() > 100000.0);
    }
}
