package com.payment.wallet.controller;

import com.payment.wallet.dto.request.CreditRequest;
import com.payment.wallet.dto.request.DebitRequest;
import com.payment.wallet.dto.request.DepositRequest;
import com.payment.wallet.dto.response.TransactionResponse;
import com.payment.wallet.dto.response.WalletResponse;
import com.payment.wallet.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/wallets")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping("/me")
    public ResponseEntity<WalletResponse> me(Authentication authentication) {
        String principal = (String) authentication.getPrincipal();
        UUID userId = UUID.fromString(principal);
        WalletResponse resp = walletService.getMyWallet(userId);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/deposit")
    public ResponseEntity<WalletResponse> deposit(@RequestHeader(value = "idempotency-key", required = true) String idempotencyKey,
                                                  @Valid @RequestBody DepositRequest request,
                                                  Authentication authentication) {
        String principal = (String) authentication.getPrincipal();
        UUID userId = UUID.fromString(principal);
        WalletResponse resp = walletService.deposit(userId, request, idempotencyKey);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/debit")
    public ResponseEntity<TransactionResponse> debit(@Valid @RequestBody DebitRequest request) {
        TransactionResponse tx = walletService.debit(request);
        return ResponseEntity.ok(tx);
    }

    @PostMapping("/credit")
    public ResponseEntity<TransactionResponse> credit(@Valid @RequestBody CreditRequest request) {
        TransactionResponse tx = walletService.credit(request);
        return ResponseEntity.ok(tx);
    }

    @GetMapping("/me/transactions")
    public ResponseEntity<Page<TransactionResponse>> transactions(@RequestParam(defaultValue = "0") int page,
                                                                   @RequestParam(defaultValue = "20") int size,
                                                                   Authentication authentication) {
        String principal = (String) authentication.getPrincipal();
        UUID userId = UUID.fromString(principal);
        Pageable pageable = PageRequest.of(page, size);
        Page<TransactionResponse> resp = walletService.getTransactions(userId, pageable);
        return ResponseEntity.ok(resp);
    }
}
