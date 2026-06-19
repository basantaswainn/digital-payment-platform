package com.payment.wallet.exception;

public class WalletFrozenException extends RuntimeException {
    public WalletFrozenException(String message) { super(message); }
}
