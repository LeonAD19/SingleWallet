package com.GroupSix.SingleWallet.exception;

/**
 * Custom exception to indicate that an account is invalid.
 * Author: Jose Balderas-Soto
 */
public class InvalidAccountException extends Exception{
    public InvalidAccountException(String message) {
        super(message);
    }
    
}
