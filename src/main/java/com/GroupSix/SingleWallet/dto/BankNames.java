package com.GroupSix.SingleWallet.dto;

/**
 * Constants for bank names used throughout the application.
 * Use these constants to ensure consistency in bank identification.
 * The frontend can use these values to determine which logo to display.
 * 
 * Author: Jose Balderas-Soto
 * Date: 3/11/2026
 */
public class BankNames {
    
    // Bank name constants
    public static final String WELLS_FARGO = "Wells Fargo";
    public static final String CHASE = "Chase";
    public static final String BANK_OF_AMERICA = "Bank of America";
    
    // Bank codes (for logo file naming: wellsfargo.png, chase.png, bankofamerica.png)
    public static final String WELLS_FARGO_CODE = "wellsfargo";
    public static final String CHASE_CODE = "chase";
    public static final String BANK_OF_AMERICA_CODE = "bankofamerica";
    
    /**
     * Get the logo code for a bank name
     * Useful for frontend to construct logo file paths
     * 
     * @param bankName The full bank name
     * @return The logo code (lowercase, no spaces)
     * 
     * Example: "Wells Fargo" -> "wellsfargo"
     *          Frontend can use: `/assets/logos/${logoCode}.png`
     */
    public static String getLogoCode(String bankName) {
        if (bankName == null) {
            return "unknown";
        }
        
        switch (bankName) {
            case WELLS_FARGO:
                return WELLS_FARGO_CODE;
            case CHASE:
                return CHASE_CODE;
            case BANK_OF_AMERICA:
                return BANK_OF_AMERICA_CODE;
            default:
                return bankName.toLowerCase().replace(" ", "");
        }
    }
    
    /**
     * Get display color for a bank (for UI theming)
     * 
     * @param bankName The full bank name
     * @return Hex color code
     */
    public static String getBankColor(String bankName) {
        if (bankName == null) {
            return "#6B7280"; // Gray for unknown
        }
        
        switch (bankName) {
            case WELLS_FARGO:
                return "#D71E28"; // Wells Fargo red
            case CHASE:
                return "#0070CC"; // Chase blue
            case BANK_OF_AMERICA:
                return "#E31837"; // BofA red
            default:
                return "#6B7280"; // Gray
        }
    }
    
    /**
     * Check if a bank name is valid
     * 
     * @param bankName The bank name to validate
     * @return true if the bank name is recognized
     */
    public static boolean isValidBankName(String bankName) {
        return WELLS_FARGO.equals(bankName) 
            || CHASE.equals(bankName) 
            || BANK_OF_AMERICA.equals(bankName);
    }
    
    // Prevent instantiation
    private BankNames() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
