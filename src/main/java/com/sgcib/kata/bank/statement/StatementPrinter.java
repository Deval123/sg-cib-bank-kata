package com.sgcib.kata.bank.statement;

import com.sgcib.kata.bank.domain.Operation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Formate et imprime un relevé d'opérations.
 *
 * <p>La sortie est passée via un {@link Consumer} : par défaut on branchera
 * {@code System.out::println}, mais c'est aussi ce qui rend le composant
 * trivial à tester (on capture les lignes dans une liste).</p>
 *
 * <p>Les opérations sont affichées de la plus récente à la plus ancienne,
 * comme sur un vrai relevé bancaire.</p>
 */
public class StatementPrinter {

    private static final String LINE_FORMAT = "%-10s | %-10s | %8s | %s";

    static final String HEADER = String.format(LINE_FORMAT, "DATE", "OPERATION", "AMOUNT", "BALANCE");

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final Consumer<String> output;

    public StatementPrinter(Consumer<String> output) {
        this.output = Objects.requireNonNull(output, "output is required");
    }

    public void print(List<Operation> operations) {
        Objects.requireNonNull(operations, "operations is required");
        output.accept(HEADER);
        for (int i = operations.size() - 1; i >= 0; i--) {
            output.accept(format(operations.get(i)));
        }
    }

    private static String format(Operation op) {
        return String.format(
                LINE_FORMAT,
                op.date().format(DATE_FORMAT),
                op.type().name(),
                formatAmount(op.amount()),
                formatAmount(op.balance())
        );
    }

    private static String formatAmount(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
