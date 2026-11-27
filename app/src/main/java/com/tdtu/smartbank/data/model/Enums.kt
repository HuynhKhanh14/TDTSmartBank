package com.tdtu.smartbank.data.model

enum class UserRole {
    CUSTOMER,
    OFFICER
}

enum class AccountType(val label: String) {
    CHECKING("Checking Account"),
    SAVING("Saving Account"),
    MORTGAGE("Mortgage Account")
}

enum class MortgageSchedule(val label: String, val periodsPerYear: Int) {
    MONTHLY("Monthly", 12),
    BIWEEKLY("Every 2 Weeks", 26)
}

enum class TransactionType(val label: String) {
    DEPOSIT("Deposit"),
    WITHDRAW("Withdraw"),
    INTERNAL_TRANSFER("Internal Transfer"),
    INTERBANK_TRANSFER("Interbank Transfer"),
    UTILITY_BILL("Utility Bill"),
    PHONE_TOPUP("Phone Top-Up"),
    LIFESTYLE_PAYMENT("Ticket & E-Commerce"),
    MORTGAGE_PAYMENT("Mortgage Payment")
}

enum class PaymentGateway(val label: String) {
    INTERNAL_LEDGER("TDT SmartBank Core"),
    VNPAY("VNPay QR Gateway"),
    STRIPE("Stripe Card Gateway")
}

enum class UtilityCategory(val label: String) {
    ELECTRICITY("Electricity Bill (EVN)"),
    WATER("Water Bill (SAWACO)"),
    PHONE_TOPUP("Mobile Phone Top-Up"),
    FLIGHT("Flight Tickets"),
    MOVIE("Movie Tickets"),
    HOTEL("Hotel Booking"),
    ECOMMERCE("E-Commerce Checkout")
}
