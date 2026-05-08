package com.sgcib.kata.bank.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class OperationTest {

    @Test
    void should_reject_null_type() {
        assertThatNullPointerException()
                .isThrownBy(() -> new Operation(null, LocalDate.now(), BigDecimal.TEN, BigDecimal.TEN));
    }

    @Test
    void should_reject_null_date() {
        assertThatNullPointerException()
                .isThrownBy(() -> new Operation(OperationType.DEPOSIT, null, BigDecimal.TEN, BigDecimal.TEN));
    }

    @Test
    void should_reject_null_amount() {
        assertThatNullPointerException()
                .isThrownBy(() -> new Operation(OperationType.DEPOSIT, LocalDate.now(), null, BigDecimal.TEN));
    }

    @Test
    void should_reject_null_balance() {
        assertThatNullPointerException()
                .isThrownBy(() -> new Operation(OperationType.DEPOSIT, LocalDate.now(), BigDecimal.TEN, null));
    }
}
