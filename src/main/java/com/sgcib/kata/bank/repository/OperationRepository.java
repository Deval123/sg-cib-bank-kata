package com.sgcib.kata.bank.repository;

import com.sgcib.kata.bank.domain.Operation;

import java.util.List;
import java.util.Optional;

public interface OperationRepository {

    void save(Operation operation);

    List<Operation> findAll();

    Optional<Operation> findLast();
}
