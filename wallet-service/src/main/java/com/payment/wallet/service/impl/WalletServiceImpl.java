package com.payment.wallet.service.impl;

import com.payment.wallet.dto.request.CreditRequest;
import com.payment.wallet.dto.request.DebitRequest;
import com.payment.wallet.dto.request.DepositRequest;
import com.payment.wallet.dto.response.TransactionResponse;
import com.payment.wallet.dto.response.WalletResponse;
import com.payment.wallet.entity.LedgerEntry;
import com.payment.wallet.entity.Wallet;
import com.payment.wallet.entity.WalletTransaction;
import com.payment.wallet.exception.InsufficientFundsException;
import com.payment.wallet.exception.WalletFrozenException;
import com.payment.wallet.exception.WalletNotFoundException;
import com.payment.wallet.repository.LedgerEntryRepository;
import com.payment.wallet.repository.WalletRepository;
import com.payment.wallet.repository.WalletTransactionRepository;
import com.payment.wallet.service.WalletService;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class WalletServiceImpl implements WalletService {

    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final LedgerEntryRepository ledgerEntryRepository;

    public WalletServiceImpl(WalletRepository walletRepository,
                             WalletTransactionRepository walletTransactionRepository,
                             LedgerEntryRepository ledgerEntryRepository) {
        this.walletRepository = walletRepository;
        this.walletTransactionRepository = walletTransactionRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
    }

    @Override
    public WalletResponse getMyWallet(UUID userId) {
        Wallet wallet = walletRepository.findByUserId(userId).orElseThrow(() -> new WalletNotFoundException("Wallet not found"));
        return toResponse(wallet);
    }

    @Override
    @Transactional
    public WalletResponse deposit(UUID userId, DepositRequest request, String idempotencyKey) {
        Wallet wallet = walletRepository.findByUserId(userId).orElseThrow(() -> new WalletNotFoundException("Wallet not found"));
        if (wallet.getStatus() != null && (wallet.getStatus().name().equals("FROZEN") || wallet.getStatus().name().equals("CLOSED"))) {
            throw new WalletFrozenException("Wallet is not active");
        }

        // Idempotency check
        if (idempotencyKey != null) {
            var existing = walletTransactionRepository.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                return toResponse(existing.get().getWallet());
            }
        }

        BigDecimal newBalance = wallet.getBalance().add(request.getAmount());
        wallet.setBalance(newBalance);
        wallet = walletRepository.save(wallet);

        WalletTransaction tx = new WalletTransaction();
        tx.setWallet(wallet);
        tx.setType("CREDIT");
        tx.setAmount(request.getAmount());
        tx.setBalanceAfter(newBalance);
        tx.setReferenceId(request.getReferenceId());
        tx.setDescription(request.getDescription());
        tx.setIdempotencyKey(idempotencyKey);
        walletTransactionRepository.save(tx);

        LedgerEntry entry = new LedgerEntry();
        entry.setWallet(wallet);
        entry.setEntryType("CREDIT");
        entry.setAmount(request.getAmount());
        entry.setReference(request.getReferenceId());
        ledgerEntryRepository.save(entry);

        return toResponse(wallet);
    }

    @Override
    @Transactional
    public TransactionResponse debit(DebitRequest request) {
        Wallet wallet = walletRepository.findById(request.getWalletId()).orElseThrow(() -> new WalletNotFoundException("Wallet not found"));
        if (wallet.getStatus() != null && (wallet.getStatus().name().equals("FROZEN") || wallet.getStatus().name().equals("CLOSED"))) {
            throw new WalletFrozenException("Wallet is not active");
        }
        if (wallet.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientFundsException("Insufficient funds");
        }

        BigDecimal newBalance = wallet.getBalance().subtract(request.getAmount());
        wallet.setBalance(newBalance);
        wallet = walletRepository.save(wallet);

        WalletTransaction tx = new WalletTransaction();
        tx.setWallet(wallet);
        tx.setType("DEBIT");
        tx.setAmount(request.getAmount());
        tx.setBalanceAfter(newBalance);
        tx.setReferenceId(request.getReferenceId());
        tx.setDescription(request.getDescription());
        walletTransactionRepository.save(tx);

        LedgerEntry entry = new LedgerEntry();
        entry.setWallet(wallet);
        entry.setEntryType("DEBIT");
        entry.setAmount(request.getAmount());
        entry.setReference(request.getReferenceId());
        ledgerEntryRepository.save(entry);

        return toTxResponse(tx);
    }

    @Override
    @Transactional
    public TransactionResponse credit(CreditRequest request) {
        Wallet wallet = walletRepository.findById(request.getWalletId()).orElseThrow(() -> new WalletNotFoundException("Wallet not found"));
        if (wallet.getStatus() != null && (wallet.getStatus().name().equals("FROZEN") || wallet.getStatus().name().equals("CLOSED"))) {
            throw new WalletFrozenException("Wallet is not active");
        }

        BigDecimal newBalance = wallet.getBalance().add(request.getAmount());
        wallet.setBalance(newBalance);
        wallet = walletRepository.save(wallet);

        WalletTransaction tx = new WalletTransaction();
        tx.setWallet(wallet);
        tx.setType("CREDIT");
        tx.setAmount(request.getAmount());
        tx.setBalanceAfter(newBalance);
        tx.setReferenceId(request.getReferenceId());
        tx.setDescription(request.getDescription());
        walletTransactionRepository.save(tx);

        LedgerEntry entry = new LedgerEntry();
        entry.setWallet(wallet);
        entry.setEntryType("CREDIT");
        entry.setAmount(request.getAmount());
        entry.setReference(request.getReferenceId());
        ledgerEntryRepository.save(entry);

        return toTxResponse(tx);
    }

    @Override
    public Page<TransactionResponse> getTransactions(UUID userId, Pageable pageable) {
        Wallet wallet = walletRepository.findByUserId(userId).orElseThrow(() -> new WalletNotFoundException("Wallet not found"));
        return walletTransactionRepository.findAllByWalletId(wallet.getId(), pageable)
                .map(this::toTxResponse);
    }

    private WalletResponse toResponse(Wallet w) {
        return new WalletResponse(
            w.getId(),
            w.getUserId(),
            w.getBalance(),
            w.getCurrency(),
            w.getStatus() != null ? w.getStatus().name() : null,
            w.getCreatedAt(),
            w.getUpdatedAt()
        );
    }

    private TransactionResponse toTxResponse(WalletTransaction tx) {
        return new TransactionResponse(
            tx.getId(),
            tx.getType(),
            tx.getAmount(),
            tx.getBalanceAfter(),
            tx.getReferenceId(),
            tx.getDescription(),
            tx.getCreatedAt()
        );
    }
}
