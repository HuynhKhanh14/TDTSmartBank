package com.tdtu.smartbank.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tdtu.smartbank.data.local.entity.BankAccountEntity
import com.tdtu.smartbank.data.local.entity.BankBranchEntity
import com.tdtu.smartbank.data.local.entity.TransactionEntity
import com.tdtu.smartbank.data.local.entity.UserEntity
import com.tdtu.smartbank.data.local.entity.UtilityBillEntity
import com.tdtu.smartbank.data.model.AccountType
import com.tdtu.smartbank.data.model.UserRole
import kotlinx.coroutines.flow.Flow

@Dao
interface BankDao {
    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: Long): UserEntity?

    @Query("SELECT * FROM users WHERE role = :role ORDER BY fullName ASC")
    fun observeUsersByRole(role: UserRole): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("SELECT * FROM accounts WHERE userId = :userId ORDER BY type ASC")
    fun observeAccountsForUser(userId: Long): Flow<List<BankAccountEntity>>

    @Query("SELECT * FROM accounts WHERE id = :accountId LIMIT 1")
    suspend fun getAccountById(accountId: Long): BankAccountEntity?

    @Query("SELECT * FROM accounts WHERE accountNumber = :accountNumber LIMIT 1")
    suspend fun getAccountByNumber(accountNumber: String): BankAccountEntity?

    @Query("SELECT * FROM accounts")
    fun observeAllAccounts(): Flow<List<BankAccountEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAccount(account: BankAccountEntity): Long

    @Update
    suspend fun updateAccount(account: BankAccountEntity)

    @Query("UPDATE accounts SET annualProfitRatePercent = :newRate WHERE type = :type")
    suspend fun updateRateByAccountType(type: AccountType, newRate: Double)

    @Query(
        "SELECT t.* FROM transactions t " +
            "INNER JOIN accounts a ON t.accountId = a.id " +
            "WHERE a.userId = :userId ORDER BY t.timestamp DESC"
    )
    fun observeTransactionsForUser(userId: Long): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE accountId = :accountId ORDER BY timestamp DESC")
    fun observeTransactionsForAccount(accountId: Long): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity): Long

    @Query("SELECT * FROM bank_branches ORDER BY id ASC")
    fun observeBranches(): Flow<List<BankBranchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBranches(branches: List<BankBranchEntity>)

    @Query("SELECT * FROM utility_bills WHERE userId = :userId ORDER BY isPaid ASC, id DESC")
    fun observeBillsForUser(userId: Long): Flow<List<UtilityBillEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBill(bill: UtilityBillEntity): Long

    @Update
    suspend fun updateBill(bill: UtilityBillEntity)

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int
}
