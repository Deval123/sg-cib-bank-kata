package com.sgcib.kata.bank.service;

import java.math.BigDecimal;

/**
 * API du compte bancaire telle que perçue par un client de la banque.
 *
 * <ul>
 *   <li>{@link #deposit(BigDecimal)} : dépôt d'argent (US 1)</li>
 *   <li>{@link #withdraw(BigDecimal)} : retrait d'argent (US 2)</li>
 *   <li>{@link #printStatement()} : impression de l'historique (US 3)</li>
 * </ul>
 */
public interface AccountService {

    void deposit(BigDecimal amount);

    void withdraw(BigDecimal amount);

    void printStatement();
}
