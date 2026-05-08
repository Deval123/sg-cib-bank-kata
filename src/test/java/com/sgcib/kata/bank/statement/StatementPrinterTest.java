package com.sgcib.kata.bank.statement;

import com.sgcib.kata.bank.domain.Operation;
import com.sgcib.kata.bank.domain.OperationType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class StatementPrinterTest {

    private List<String> lines;
    private StatementPrinter printer;

    @BeforeEach
    void setUp() {
        lines = new ArrayList<>();
        printer = new StatementPrinter(lines::add);
    }

    @Test
    void should_print_only_the_header_when_no_operations() {
        printer.print(List.of());

        assertThat(lines).containsExactly("DATE       | OPERATION  |   AMOUNT | BALANCE");
    }

    @Test
    void should_print_operations_from_most_recent_to_oldest() {
        Operation deposit = new Operation(
                OperationType.DEPOSIT,
                LocalDate.of(2026, 5, 1),
                new BigDecimal("1000.00"),
                new BigDecimal("1000.00"));
        Operation withdrawal = new Operation(
                OperationType.WITHDRAWAL,
                LocalDate.of(2026, 5, 2),
                new BigDecimal("250.00"),
                new BigDecimal("750.00"));

        printer.print(List.of(deposit, withdrawal));

        assertThat(lines).containsExactly(
                "DATE       | OPERATION  |   AMOUNT | BALANCE",
                "2026-05-02 | WITHDRAWAL |   250.00 | 750.00",
                "2026-05-01 | DEPOSIT    |  1000.00 | 1000.00"
        );
    }

    @Test
    void should_format_amounts_with_two_decimals() {
        Operation deposit = new Operation(
                OperationType.DEPOSIT,
                LocalDate.of(2026, 5, 1),
                new BigDecimal("42"),
                new BigDecimal("42"));

        printer.print(List.of(deposit));

        // header + 1 line, with amount and balance forced to two decimals
        assertThat(lines).hasSize(2);
        assertThat(lines.get(1)).contains("42.00");
    }
}
