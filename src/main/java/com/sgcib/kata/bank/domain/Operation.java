package com.sgcib.kata.bank.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Une ligne du relevé : opération horodatée, son montant et le solde
 * du compte juste après que l'opération a été enregistrée.
 */
public record Operation(OperationType type, LocalDate date, BigDecimal amount, BigDecimal balance) {

    public Operation {
        Objects.requireNonNull(type, "type is required");
        Objects.requireNonNull(date, "date is required");
        Objects.requireNonNull(amount, "amount is required");
        Objects.requireNonNull(balance, "balance is required");
    }
}
