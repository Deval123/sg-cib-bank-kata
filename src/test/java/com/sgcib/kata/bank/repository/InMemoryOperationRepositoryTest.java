package com.sgcib.kata.bank.repository;

import com.sgcib.kata.bank.domain.Operation;
import com.sgcib.kata.bank.domain.OperationType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InMemoryOperationRepositoryTest {

    private OperationRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryOperationRepository();
    }

    @Test
    void findAll_should_be_empty_on_a_new_repository() {
        assertThat(repository.findAll()).isEmpty();
        assertThat(repository.findLast()).isEmpty();
    }

    @Test
    void should_save_and_return_operations_in_insertion_order() {
        Operation first = op(OperationType.DEPOSIT, "2026-05-01", "100");
        Operation second = op(OperationType.WITHDRAWAL, "2026-05-02", "30");

        repository.save(first);
        repository.save(second);

        assertThat(repository.findAll()).containsExactly(first, second);
    }

    @Test
    void findLast_should_return_the_most_recently_saved_operation() {
        repository.save(op(OperationType.DEPOSIT, "2026-05-01", "100"));
        Operation last = op(OperationType.WITHDRAWAL, "2026-05-02", "30");
        repository.save(last);

        assertThat(repository.findLast()).contains(last);
    }

    @Test
    void findAll_should_return_an_unmodifiable_snapshot() {
        repository.save(op(OperationType.DEPOSIT, "2026-05-01", "100"));

        assertThatThrownBy(() -> repository.findAll().clear())
                .isInstanceOf(UnsupportedOperationException.class);
    }

    private static Operation op(OperationType type, String date, String amount) {
        BigDecimal a = new BigDecimal(amount);
        return new Operation(type, LocalDate.parse(date), a, a);
    }
}
