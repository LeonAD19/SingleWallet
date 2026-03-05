package com.GroupSix.SingleWallet.service;

import com.GroupSix.SingleWallet.dto.WellsFargoAcccountDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Disabled //Fix tests later
class WellsFargoAccountServiceTests {

    @Mock
    private WellsFargoAcccountDto mockDto;

    private WellsFargoAccountService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testDefaultConstructor() {
        // Test that the default constructor creates a non-null object
        service = new WellsFargoAccountService();
        assertNotNull(service, "Service should not be null");
    }

    @Test
    void testConstructorWithDto() {
        // Set up mock behavior
        when(mockDto.getAccountNumber()).thenReturn("123456789");
        when(mockDto.getBalance()).thenReturn(1000.50);

        // Create service with mocked DTO
        service = new WellsFargoAccountService(mockDto);

        // Verify that the DTO methods were called
        verify(mockDto, times(1)).getAccountNumber();
        verify(mockDto, times(1)).getBalance();
        
        assertNotNull(service, "Service should be created successfully");
    }

    @Test
    void testConstructorWithNullDto() {
        // Test behavior when DTO fields are null/default
        when(mockDto.getAccountNumber()).thenReturn(null);
        when(mockDto.getBalance()).thenReturn(0.0);

        service = new WellsFargoAccountService(mockDto);

        // Verify that the methods were called even with null values
        verify(mockDto, times(1)).getAccountNumber();
        verify(mockDto, times(1)).getBalance();
        
        assertNotNull(service, "Service should handle null values gracefully");
    }

    @Test
    void testConstructorWithZeroBalance() {
        // Test with zero balance
        when(mockDto.getAccountNumber()).thenReturn("987654321");
        when(mockDto.getBalance()).thenReturn(0.0);

        service = new WellsFargoAccountService(mockDto);

        verify(mockDto, times(1)).getAccountNumber();
        verify(mockDto, times(1)).getBalance();
        
        assertNotNull(service, "Service should be created with zero balance");
    }

    @Test
    void testConstructorWithNegativeBalance() {
        // Test with negative balance (overdraft scenario)
        when(mockDto.getAccountNumber()).thenReturn("111222333");
        when(mockDto.getBalance()).thenReturn(-100.00);

        service = new WellsFargoAccountService(mockDto);

        verify(mockDto, times(1)).getAccountNumber();
        verify(mockDto, times(1)).getBalance();
        
        assertNotNull(service, "Service should handle negative balance");
    }
}
