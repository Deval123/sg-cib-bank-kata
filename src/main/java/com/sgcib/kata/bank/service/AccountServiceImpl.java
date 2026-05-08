package com.sgcib.kata.bank.service;

import com.sgcib.kata.bank.domain.Operation;
import com.sgcib.kata.bank.domain.OperationType;
import com.sgcib.kata.bank.repository.OperationRepository;
import com.sgcib.kata.bank.statement.StatementPrinter;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;

public class AccountServiceImpl implements AccountService {

    private final OperationRepository repository;
    private final StatementPrinter printer;
    private final Clock clock;

    public AccountServiceImpl(OperationRepository repository,
                              StatementPrinter printer,
                              Clock clock) {
        this.repository = Objects.requireNonNull(repository, "repository is required");
        this.printer = Objects.requireNonNull(printer, "printer is required");
        this.clock = Objects.requireNonNull(clock, "clock is required");
    }

    @Override
    public void deposit(BigDecimal amount) {
        requireStrictlyPositive(amount);
        BigDecimal newBalance = currentBalance().add(amount);
        repository.save(new Operation(OperationType.DEPOSIT, today(), amount, newBalance));
    }

    @Override
    public void withdraw(BigDecimal amount) {
        requireStrictlyPositive(amount);
        BigDecimal balance = currentBalance();
        if (amount.compareTo(balance) > 0) {
            throw new IllegalStateException("Insufficient funds");
        }
        BigDecimal newBalance = balance.subtract(amount);
        repository.save(new Operation(OperationType.WITHDRAWAL, today(), amount, newBalance));
    }

    @Override
    public void printStatement() {
        printer.print(repository.findAll());
    }

    private BigDecimal currentBalance() {
        return repository.findLast()
                .map(Operation::balance)
                .orElse(BigDecimal.ZERO);
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private static void requireStrictlyPositive(BigDecimal amount) {
        Objects.requireNonNull(amount, "amount is required");
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be strictly positive");
        }
    }
}
