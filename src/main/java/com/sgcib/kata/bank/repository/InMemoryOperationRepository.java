package com.sgcib.kata.bank.repository;

import com.sgcib.kata.bank.domain.Operation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Implémentation in-memory : le kata demande explicitement
 * "no persistence". On reste donc sur une simple liste.
 */
public class InMemoryOperationRepository implements OperationRepository {

    private final List<Operation> operations = new ArrayList<>();

    @Override
    public void save(Operation operation) {
        operations.add(operation);
    }

    @Override
    public List<Operation> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(operations));
    }

    @Override
    public Optional<Operation> findLast() {
        if (operations.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(operations.get(operations.size() - 1));
    }
}
