package com.tdtu.smartbank.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.tdtu.smartbank.data.local.entity.BankAccountEntity
import com.tdtu.smartbank.data.local.entity.TransactionEntity
import com.tdtu.smartbank.data.local.entity.UserEntity

/**
 * Optional Firebase Cloud Firestore synchronization adapter.
 * When `google-services.json` is added to `app/`, call sync methods from BankRepository
 * to persist customer accounts and transactions on Google Firebase alongside Room SQLite.
 */
class FirebaseSyncService {
    private fun firestoreOrNull(): FirebaseFirestore? = try {
        FirebaseFirestore.getInstance()
    } catch (_: Throwable) {
        null
    }

    fun syncUserProfile(user: UserEntity) {
        val db = firestoreOrNull() ?: return
        val payload = mapOf(
            "id" to user.id,
            "fullName" to user.fullName,
            "email" to user.email,
            "phone" to user.phone,
            "nationalId" to user.nationalId,
            "address" to user.address,
            "role" to user.role.name,
            "ekycVerified" to user.ekycVerified
        )
        db.collection("users").document(user.id.toString()).set(payload)
    }

    fun syncAccount(account: BankAccountEntity) {
        val db = firestoreOrNull() ?: return
        val payload = mapOf(
            "id" to account.id,
            "userId" to account.userId,
            "accountNumber" to account.accountNumber,
            "type" to account.type.name,
            "balanceVnd" to account.balanceVnd,
            "annualProfitRatePercent" to account.annualProfitRatePercent,
            "mortgageRemainingVnd" to account.mortgageRemainingVnd
        )
        db.collection("accounts").document(account.accountNumber).set(payload)
    }

    fun syncTransaction(tx: TransactionEntity) {
        val db = firestoreOrNull() ?: return
        val payload = mapOf(
            "referenceCode" to tx.referenceCode,
            "accountId" to tx.accountId,
            "type" to tx.type.name,
            "amountVnd" to tx.amountVnd,
            "counterpartyName" to tx.counterpartyName,
            "counterpartyBank" to tx.counterpartyBank,
            "gateway" to tx.gateway.name,
            "otpVerified" to tx.otpVerified,
            "ekycVerified" to tx.ekycVerified,
            "timestamp" to tx.timestamp
        )
        db.collection("transactions").document(tx.referenceCode).set(payload)
    }
}
