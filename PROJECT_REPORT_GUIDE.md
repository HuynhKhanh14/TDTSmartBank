# Project Report Guide — Analysis, Design & Implementation

Use these architecture notes and Mermaid diagrams directly in your Final Project Report (Technical Requirement #4).

## 1. Software Architecture & Design Principles

- **MVVM (Model–View–ViewModel) + Repository Pattern:** Separates Jetpack Compose UI (`ui/screens`) from business logic (`BankViewModel.kt`) and data sources (`BankRepository.kt`, `AppDatabase.kt`, `FirebaseSyncService.kt`).
- **SOLID Principles:**
  - *Single Responsibility:* `WalkingRouter.kt` only computes Haversine & Dijkstra paths; `SecurityUtils.kt` only handles hashing, OTP, and eKYC thresholds.
  - *Dependency Inversion:* `BankViewModel` interacts with `BankRepository` rather than raw SQL queries.
- **Reactive Streams:** Kotlin `StateFlow` and Room `Flow` automatically update balances and transaction histories in real time.

## 2. Entity-Relationship Diagram (ERD)

```mermaid
erDiagram
    USERS ||--o{ ACCOUNTS : owns
    USERS ||--o{ UTILITY_BILLS : receives
    ACCOUNTS ||--o{ TRANSACTIONS : records

    USERS {
        long id PK
        string fullName
        string email
        string phone
        string nationalId
        string address
        string role
        string ekycFacePath
        boolean ekycVerified
    }
    ACCOUNTS {
        long id PK
        long userId FK
        string accountNumber
        string type
        double balanceVnd
        double annualProfitRatePercent
        double mortgagePrincipalVnd
        double mortgageRemainingVnd
        int mortgageTermMonths
        string mortgageSchedule
    }
    TRANSACTIONS {
        long id PK
        long accountId FK
        string referenceCode
        string type
        double amountVnd
        string counterpartyName
        string counterpartyBank
        string gateway
        boolean otpVerified
        boolean ekycVerified
        long timestamp
    }
    BANK_BRANCHES {
        long id PK
        string name
        string address
        double latitude
        double longitude
        string openHours
    }
```

## 3. Use Case Overview

- **Bank Customer:** Sign In -> Verify eKYC -> View Accounts (Checking/Saving/Mortgage) -> Deposit/Withdraw -> Internal/Interbank Transfer -> Pay Utilities/Lifestyle -> Find Shortest Walk to Branch -> Chat with AI Assistant.
- **Bank Officer:** Sign In -> Create Customer & Initial Accounts -> Modify Customer Info -> Assist Customer eKYC Scan -> Adjust Saving Profitable Rate.
