# Bank Account Kata

Service API pour un compte bancaire simple : dépôt, retrait, relevé d'opérations.

## Stack

- Java 21, Maven
- JUnit 5, AssertJ, Mockito

## Lancer les tests

```
mvn clean test
```

## Choix de conception

- `BigDecimal` pour les montants (jamais `double` sur de la monnaie).
- `java.time.Clock` injectée dans le service pour rendre les dates testables.
- Le `StatementPrinter` reçoit un `Consumer<String>` : on n'écrit pas en dur sur
  `System.out`, ce qui simplifie les tests et permet de rediriger la sortie
  (logger, fichier, etc.).
- Découpage en quatre packages : `domain`, `repository`, `service`, `statement`.
  Le `OperationRepository` reste in-memory volontairement (le kata précise
  "no persistence").
- Le solde courant est calculé par le service à chaque opération et stocké
  dans l'`Operation`, comme sur un vrai relevé bancaire.

## Architecture

```
service.AccountService          -> API publique (deposit, withdraw, printStatement)
service.AccountServiceImpl      -> orchestration, validations, horodatage
repository.OperationRepository  -> stockage des opérations
domain.Operation                -> ligne de relevé (type, date, montant, solde)
statement.StatementPrinter      -> formatage et impression
```
