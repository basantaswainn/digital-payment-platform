package com.payment.wallet.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public class DepositRequest {
    @NotNull
    @Positive
    private BigDecimal amount;

    private String currency;

    private String referenceId;

    private String description;

    public DepositRequest() {}

    public DepositRequest(BigDecimal amount, String currency, String referenceId, String description) {
        this.amount = amount;
        this.currency = currency;
        this.referenceId = referenceId;
        this.description = description;
    }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getReferenceId() { return referenceId; }
    public void setReferenceId(String referenceId) { this.referenceId = referenceId; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
