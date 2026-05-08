package com.sgcib.kata.bank.service;

import com.sgcib.kata.bank.domain.Operation;
import com.sgcib.kata.bank.domain.OperationType;
import com.sgcib.kata.bank.repository.InMemoryOperationRepository;
import com.sgcib.kata.bank.repository.OperationRepository;
import com.sgcib.kata.bank.statement.StatementPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class AccountServiceImplTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 5, 8);

    private OperationRepository repository;
    private List<String> printed;
    private StatementPrinter printer;
    private AccountService service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryOperationRepository();
        printed = new ArrayList<>();
        printer = new StatementPrinter(printed::add);
        Clock fixedClock = Clock.fixed(TODAY.atStartOfDay(ZoneId.systemDefault()).toInstant(),
                ZoneId.systemDefault());
        service = new AccountServiceImpl(repository, printer, fixedClock);
    }

    // -------- US 1 : deposit --------

    @Test
    void deposit_should_record_a_deposit_operation_with_the_new_balance() {
        service.deposit(new BigDecimal("100.00"));

        assertThat(repository.findAll()).hasSize(1);
        Operation recorded = repository.findAll().get(0);
        assertThat(recorded.type()).isEqualTo(OperationType.DEPOSIT);
        assertThat(recorded.date()).isEqualTo(TODAY);
        assertThat(recorded.amount()).isEqualByComparingTo("100.00");
        assertThat(recorded.balance()).isEqualByComparingTo("100.00");
    }

    @Test
    void deposit_should_accumulate_on_top_of_previous_balance() {
        service.deposit(new BigDecimal("100"));
        service.deposit(new BigDecimal("50"));

        Operation last = repository.findLast().orElseThrow();
        assertThat(last.balance()).isEqualByComparingTo("150");
    }

    @Test
    void deposit_should_reject_a_zero_amount() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> service.deposit(BigDecimal.ZERO))
                .withMessageContaining("strictly positive");
        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    void deposit_should_reject_a_negative_amount() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> service.deposit(new BigDecimal("-1")));
        assertThat(repository.findAll()).isEmpty();
    }

    // -------- US 2 : withdraw --------

    @Test
    void withdraw_should_record_a_withdrawal_operation_with_the_new_balance() {
        service.deposit(new BigDecimal("100"));
        service.withdraw(new BigDecimal("30"));

        Operation last = repository.findLast().orElseThrow();
        assertThat(last.type()).isEqualTo(OperationType.WITHDRAWAL);
        assertThat(last.amount()).isEqualByComparingTo("30");
        assertThat(last.balance()).isEqualByComparingTo("70");
    }

    @Test
    void withdraw_should_be_rejected_when_funds_are_insufficient() {
        service.deposit(new BigDecimal("50"));

        assertThatThrownBy(() -> service.withdraw(new BigDecimal("100")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Insufficient funds");

        // still only the initial deposit
        assertThat(repository.findAll()).hasSize(1);
    }

    @Test
    void withdraw_should_be_rejected_on_an_empty_account() {
        assertThatThrownBy(() -> service.withdraw(new BigDecimal("1")))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void withdraw_should_reject_a_zero_or_negative_amount() {
        service.deposit(new BigDecimal("100"));

        assertThatIllegalArgumentException().isThrownBy(() -> service.withdraw(BigDecimal.ZERO));
        assertThatIllegalArgumentException().isThrownBy(() -> service.withdraw(new BigDecimal("-1")));
    }

    @Test
    void withdraw_should_be_allowed_to_drain_the_account() {
        service.deposit(new BigDecimal("100"));
        service.withdraw(new BigDecimal("100"));

        Operation last = repository.findLast().orElseThrow();
        assertThat(last.balance()).isEqualByComparingTo("0");
    }

    // -------- US 3 : printStatement --------

    @Test
    void printStatement_should_delegate_the_full_history_to_the_printer() {
        StatementPrinter mockPrinter = mock(StatementPrinter.class);
        AccountService s = new AccountServiceImpl(repository, mockPrinter,
                Clock.fixed(TODAY.atStartOfDay(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault()));

        s.deposit(new BigDecimal("100"));
        s.withdraw(new BigDecimal("40"));
        s.printStatement();

        verify(mockPrinter).print(repository.findAll());
    }

    @Test
    void printStatement_should_print_at_least_the_header_when_no_operation_yet() {
        service.printStatement();
        assertThat(printed).containsExactly("DATE       | OPERATION  |   AMOUNT | BALANCE");
    }
}
