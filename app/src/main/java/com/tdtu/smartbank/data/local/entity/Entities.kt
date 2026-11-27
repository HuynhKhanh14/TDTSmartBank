package com.tdtu.smartbank.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.tdtu.smartbank.data.model.AccountType
import com.tdtu.smartbank.data.model.MortgageSchedule
import com.tdtu.smartbank.data.model.PaymentGateway
import com.tdtu.smartbank.data.model.TransactionType
import com.tdtu.smartbank.data.model.UserRole

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val email: String,
    val phone: String,
    val nationalId: String,
    val address: String,
    val passwordHash: String,
    val role: UserRole,
    val ekycFacePath: String? = null,
    val ekycVerified: Boolean = false
)

@Entity(
    tableName = "accounts",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId"), Index(value = ["accountNumber"], unique = true)]
)
data class BankAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val accountNumber: String,
    val type: AccountType,
    val balanceVnd: Double,
    val annualProfitRatePercent: Double = 0.0,
    val mortgagePrincipalVnd: Double = 0.0,
    val mortgageRemainingVnd: Double = 0.0,
    val mortgageTermMonths: Int = 0,
    val mortgageSchedule: MortgageSchedule = MortgageSchedule.MONTHLY,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun monthlySavingProfit(): Double =
        if (type == AccountType.SAVING) balanceVnd * (annualProfitRatePercent / 100.0) / 12.0 else 0.0

    fun mortgageInstallmentAmount(): Double {
        if (type != AccountType.MORTGAGE || mortgageRemainingVnd <= 0.0 || mortgageTermMonths <= 0) return 0.0
        val monthlyRate = (annualProfitRatePercent / 100.0) / 12.0
        val monthlyPayment = if (monthlyRate == 0.0) {
            mortgagePrincipalVnd / mortgageTermMonths
        } else {
            val factor = Math.pow(1 + monthlyRate, mortgageTermMonths.toDouble())
            mortgagePrincipalVnd * (monthlyRate * factor) / (factor - 1)
        }
        return if (mortgageSchedule == MortgageSchedule.MONTHLY) monthlyPayment else (monthlyPayment * 12.0) / 26.0
    }
}

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = BankAccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("accountId")]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accountId: Long,
    val referenceCode: String,
    val type: TransactionType,
    val amountVnd: Double,
    val counterpartyName: String,
    val counterpartyBank: String,
    val counterpartyAccount: String,
    val gateway: PaymentGateway,
    val description: String,
    val otpVerified: Boolean,
    val ekycVerified: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "bank_branches")
data class BankBranchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val openHours: String,
    val phone: String,
    val hasAtm247: Boolean = true
)

@Entity(tableName = "utility_bills")
data class UtilityBillEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val provider: String,
    val customerCode: String,
    val category: String,
    val amountVnd: Double,
    val billingPeriod: String,
    val isPaid: Boolean = false
)
