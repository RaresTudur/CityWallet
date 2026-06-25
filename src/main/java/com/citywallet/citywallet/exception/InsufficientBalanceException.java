package com.citywallet.citywallet.exception;

public class InsufficientBalanceException extends RuntimeException
{
    public InsufficientBalanceException(String message)
    {
        super(message);
    }
}
