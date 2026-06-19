package com.payment.wallet.service;

import com.payment.wallet.dto.request.CreditRequest;
import com.payment.wallet.dto.request.DebitRequest;
import com.payment.wallet.dto.request.DepositRequest;
import com.payment.wallet.dto.response.TransactionResponse;
import com.payment.wallet.dto.response.WalletResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface WalletService {
    WalletResponse getMyWallet(UUID userId);
    WalletResponse deposit(UUID userId, DepositRequest request, String idempotencyKey);
    TransactionResponse debit(DebitRequest request);
    TransactionResponse credit(CreditRequest request);
    Page<TransactionResponse> getTransactions(UUID userId, Pageable pageable);
}
