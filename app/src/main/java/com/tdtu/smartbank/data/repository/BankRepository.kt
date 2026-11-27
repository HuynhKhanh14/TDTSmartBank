package com.tdtu.smartbank.data.repository

import com.tdtu.smartbank.data.local.AppDatabase
import com.tdtu.smartbank.data.local.dao.BankDao
import com.tdtu.smartbank.data.local.entity.BankAccountEntity
import com.tdtu.smartbank.data.local.entity.BankBranchEntity
import com.tdtu.smartbank.data.local.entity.TransactionEntity
import com.tdtu.smartbank.data.local.entity.UserEntity
import com.tdtu.smartbank.data.local.entity.UtilityBillEntity
import com.tdtu.smartbank.data.model.AccountType
import com.tdtu.smartbank.data.model.MortgageSchedule
import com.tdtu.smartbank.data.model.PaymentGateway
import com.tdtu.smartbank.data.model.TransactionType
import com.tdtu.smartbank.data.model.UserRole
import com.tdtu.smartbank.data.remote.FirebaseSyncService
import com.tdtu.smartbank.utils.SecurityUtils
import kotlinx.coroutines.flow.Flow
import kotlin.random.Random

class BankRepository(
    private val dao: BankDao,
    private val firebaseSync: FirebaseSyncService = FirebaseSyncService()
) {
    suspend fun login(email: String, password: String): Result<UserEntity> {
        AppDatabase.seedIfEmpty(dao)
        val cleanEmail = email.trim()
        val user = dao.getUserByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("Account email not found"))
        if (user.passwordHash != SecurityUtils.sha256(password)) {
            return Result.failure(IllegalArgumentException("Invalid password"))
        }
        return Result.success(user)
    }

    suspend fun registerCustomerAccount(
        fullName: String,
        email: String,
        phone: String,
        nationalId: String,
        address: String,
        password: String
    ): Result<UserEntity> {
        AppDatabase.seedIfEmpty(dao)
        val cleanEmail = email.trim().lowercase()
        if (fullName.isBlank() || cleanEmail.isBlank() || password.length < 4) {
            return Result.failure(IllegalArgumentException("Please enter name, email and password (>= 4 chars)"))
        }
        if (dao.getUserByEmail(cleanEmail) != null) {
            return Result.failure(IllegalArgumentException("Email already registered"))
        }
        val user = UserEntity(
            fullName = fullName.trim(),
            email = cleanEmail,
            phone = phone.trim().ifBlank { "0900000000" },
            nationalId = nationalId.trim().ifBlank { "079204000000" },
            address = address.trim().ifBlank { "District 7, HCMC" },
            passwordHash = SecurityUtils.sha256(password),
            role = UserRole.CUSTOMER,
            ekycVerified = false
        )
        val userId = dao.insertUser(user)
        val savedUser = user.copy(id = userId)
        val checking = BankAccountEntity(
            userId = userId,
            accountNumber = "10${Random.nextInt(10000000, 99999999)}",
            type = AccountType.CHECKING,
            balanceVnd = 5_000_000.0
        )
        dao.insertAccount(checking)
        val saving = BankAccountEntity(
            userId = userId,
            accountNumber = "20${Random.nextInt(10000000, 99999999)}",
            type = AccountType.SAVING,
            balanceVnd = 10_000_000.0,
            annualProfitRatePercent = 6.2
        )
        dao.insertAccount(saving)
        firebaseSync.syncUserProfile(savedUser)
        firebaseSync.syncAccount(checking)
        firebaseSync.syncAccount(saving)
        return Result.success(savedUser)
    }

    fun observeCustomers(): Flow<List<UserEntity>> = dao.observeUsersByRole(UserRole.CUSTOMER)

    fun observeAccountsForUser(userId: Long): Flow<List<BankAccountEntity>> =
        dao.observeAccountsForUser(userId)

    fun observeAllAccounts(): Flow<List<BankAccountEntity>> = dao.observeAllAccounts()

    fun observeTransactionsForUser(userId: Long): Flow<List<TransactionEntity>> =
        dao.observeTransactionsForUser(userId)

    fun observeBillsForUser(userId: Long): Flow<List<UtilityBillEntity>> =
        dao.observeBillsForUser(userId)

    fun observeBranches(): Flow<List<BankBranchEntity>> = dao.observeBranches()

    suspend fun updateUserProfile(user: UserEntity) {
        dao.updateUser(user)
        firebaseSync.syncUserProfile(user)
    }

    suspend fun saveEkycFace(userId: Long, faceFilePath: String): UserEntity? {
        val user = dao.getUserById(userId) ?: return null
        val updated = user.copy(ekycFacePath = faceFilePath, ekycVerified = true)
        dao.updateUser(updated)
        firebaseSync.syncUserProfile(updated)
        return updated
    }

    suspend fun createCustomerWithInitialAccounts(
        fullName: String,
        email: String,
        phone: String,
        nationalId: String,
        address: String,
        initialCheckingDeposit: Double,
        initialSavingDeposit: Double,
        savingRatePercent: Double
    ): Result<UserEntity> {
        if (dao.getUserByEmail(email.trim()) != null) {
            return Result.failure(IllegalArgumentException("Email already exists"))
        }
        val user = UserEntity(
            fullName = fullName.trim(),
            email = email.trim(),
            phone = phone.trim(),
            nationalId = nationalId.trim(),
            address = address.trim(),
            passwordHash = SecurityUtils.sha256("123456"),
            role = UserRole.CUSTOMER,
            ekycVerified = false
        )
        val userId = dao.insertUser(user)
        val savedUser = user.copy(id = userId)

        val checking = BankAccountEntity(
            userId = userId,
            accountNumber = "10${Random.nextInt(10000000, 99999999)}",
            type = AccountType.CHECKING,
            balanceVnd = initialCheckingDeposit
        )
        dao.insertAccount(checking)

        if (initialSavingDeposit > 0) {
            val saving = BankAccountEntity(
                userId = userId,
                accountNumber = "20${Random.nextInt(10000000, 99999999)}",
                type = AccountType.SAVING,
                balanceVnd = initialSavingDeposit,
                annualProfitRatePercent = savingRatePercent
            )
            dao.insertAccount(saving)
        }

        firebaseSync.syncUserProfile(savedUser)
        firebaseSync.syncAccount(checking)
        return Result.success(savedUser)
    }

    suspend fun updateSavingProfitRate(newRatePercent: Double) {
        dao.updateRateByAccountType(AccountType.SAVING, newRatePercent)
    }

    suspend fun toggleMortgageSchedule(accountId: Long) {
        val account = dao.getAccountById(accountId) ?: return
        val next = if (account.mortgageSchedule == MortgageSchedule.MONTHLY) {
            MortgageSchedule.BIWEEKLY
        } else {
            MortgageSchedule.MONTHLY
        }
        dao.updateAccount(account.copy(mortgageSchedule = next))
    }

    suspend fun executeDepositOrWithdraw(
        accountId: Long,
        amountVnd: Double,
        isDeposit: Boolean,
        gateway: PaymentGateway,
        otpVerified: Boolean,
        ekycVerified: Boolean
    ): Result<TransactionEntity> {
        if (amountVnd <= 0) return Result.failure(IllegalArgumentException("Amount must be positive"))
        if (!otpVerified) return Result.failure(SecurityException("2FA OTP verification required"))
        if (SecurityUtils.requiresEkyc(amountVnd) && !ekycVerified) {
            return Result.failure(SecurityException("High-value transaction requires eKYC facial scan"))
        }

        val account = dao.getAccountById(accountId)
            ?: return Result.failure(IllegalArgumentException("Account not found"))

        if (!isDeposit && account.balanceVnd < amountVnd) {
            return Result.failure(IllegalStateException("Insufficient balance"))
        }

        val updatedBalance = if (isDeposit) account.balanceVnd + amountVnd else account.balanceVnd - amountVnd
        val updatedAccount = account.copy(balanceVnd = updatedBalance)
        dao.updateAccount(updatedAccount)

        val tx = TransactionEntity(
            accountId = accountId,
            referenceCode = SecurityUtils.generateReferenceCode(),
            type = if (isDeposit) TransactionType.DEPOSIT else TransactionType.WITHDRAW,
            amountVnd = amountVnd,
            counterpartyName = if (isDeposit) "${gateway.label} Top-Up" else "Cash Withdrawal",
            counterpartyBank = "TDT SmartBank",
            counterpartyAccount = account.accountNumber,
            gateway = gateway,
            description = if (isDeposit) "Deposit via ${gateway.label}" else "Account withdrawal",
            otpVerified = otpVerified,
            ekycVerified = ekycVerified
        )
        dao.insertTransaction(tx)
        firebaseSync.syncAccount(updatedAccount)
        firebaseSync.syncTransaction(tx)
        return Result.success(tx)
    }

    suspend fun executeTransfer(
        sourceAccountId: Long,
        targetBank: String,
        targetAccountNumber: String,
        recipientName: String,
        amountVnd: Double,
        description: String,
        gateway: PaymentGateway,
        otpVerified: Boolean,
        ekycVerified: Boolean
    ): Result<TransactionEntity> {
        if (amountVnd <= 0) return Result.failure(IllegalArgumentException("Amount must be positive"))
        if (!otpVerified) return Result.failure(SecurityException("2FA OTP verification required"))
        if (SecurityUtils.requiresEkyc(amountVnd) && !ekycVerified) {
            return Result.failure(SecurityException("Transfers >= 10,000,000 VND require eKYC facial scan"))
        }

        val source = dao.getAccountById(sourceAccountId)
            ?: return Result.failure(IllegalArgumentException("Source account not found"))
        if (source.type == AccountType.MORTGAGE) {
            return Result.failure(IllegalStateException("Cannot transfer directly from a Mortgage account"))
        }
        if (source.balanceVnd < amountVnd) {
            return Result.failure(IllegalStateException("Insufficient balance"))
        }

        val isInternal = targetBank.equals("TDT SmartBank", ignoreCase = true)
        if (isInternal) {
            val dest = dao.getAccountByNumber(targetAccountNumber.trim())
            if (dest != null && dest.id != source.id) {
                dao.updateAccount(dest.copy(balanceVnd = dest.balanceVnd + amountVnd))
            }
        }

        val updatedSource = source.copy(balanceVnd = source.balanceVnd - amountVnd)
        dao.updateAccount(updatedSource)

        val tx = TransactionEntity(
            accountId = sourceAccountId,
            referenceCode = SecurityUtils.generateReferenceCode(),
            type = if (isInternal) TransactionType.INTERNAL_TRANSFER else TransactionType.INTERBANK_TRANSFER,
            amountVnd = amountVnd,
            counterpartyName = recipientName,
            counterpartyBank = targetBank,
            counterpartyAccount = targetAccountNumber,
            gateway = gateway,
            description = description.ifBlank { "Transfer to $recipientName" },
            otpVerified = otpVerified,
            ekycVerified = ekycVerified
        )
        dao.insertTransaction(tx)
        firebaseSync.syncAccount(updatedSource)
        firebaseSync.syncTransaction(tx)
        return Result.success(tx)
    }

    suspend fun payUtilityOrLifestyle(
        sourceAccountId: Long,
        txType: TransactionType,
        title: String,
        provider: String,
        referenceNumber: String,
        amountVnd: Double,
        gateway: PaymentGateway,
        billIdToMarkPaid: Long? = null,
        otpVerified: Boolean,
        ekycVerified: Boolean
    ): Result<TransactionEntity> {
        if (!otpVerified) return Result.failure(SecurityException("2FA OTP verification required"))
        if (SecurityUtils.requiresEkyc(amountVnd) && !ekycVerified) {
            return Result.failure(SecurityException("High-value payment requires eKYC facial scan"))
        }

        val source = dao.getAccountById(sourceAccountId)
            ?: return Result.failure(IllegalArgumentException("Account not found"))
        if (source.balanceVnd < amountVnd) {
            return Result.failure(IllegalStateException("Insufficient balance"))
        }

        val updatedSource = source.copy(balanceVnd = source.balanceVnd - amountVnd)
        dao.updateAccount(updatedSource)

        if (billIdToMarkPaid != null) {
            val bill = UtilityBillEntity(
                id = billIdToMarkPaid,
                userId = source.userId,
                provider = provider,
                customerCode = referenceNumber,
                category = txType.name,
                amountVnd = amountVnd,
                billingPeriod = "11/2026",
                isPaid = true
            )
            dao.updateBill(bill)
        }

        val tx = TransactionEntity(
            accountId = sourceAccountId,
            referenceCode = SecurityUtils.generateReferenceCode(),
            type = txType,
            amountVnd = amountVnd,
            counterpartyName = provider,
            counterpartyBank = gateway.label,
            counterpartyAccount = referenceNumber,
            gateway = gateway,
            description = title,
            otpVerified = otpVerified,
            ekycVerified = ekycVerified
        )
        dao.insertTransaction(tx)
        firebaseSync.syncAccount(updatedSource)
        firebaseSync.syncTransaction(tx)
        return Result.success(tx)
    }
}
