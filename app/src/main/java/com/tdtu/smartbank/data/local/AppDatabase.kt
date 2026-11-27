package com.tdtu.smartbank.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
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
import com.tdtu.smartbank.utils.SecurityUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class Converters {
    @TypeConverter fun fromUserRole(v: UserRole): String = v.name
    @TypeConverter fun toUserRole(v: String): UserRole = UserRole.valueOf(v)

    @TypeConverter fun fromAccountType(v: AccountType): String = v.name
    @TypeConverter fun toAccountType(v: String): AccountType = AccountType.valueOf(v)

    @TypeConverter fun fromMortgageSchedule(v: MortgageSchedule): String = v.name
    @TypeConverter fun toMortgageSchedule(v: String): MortgageSchedule = MortgageSchedule.valueOf(v)

    @TypeConverter fun fromTransactionType(v: TransactionType): String = v.name
    @TypeConverter fun toTransactionType(v: String): TransactionType = TransactionType.valueOf(v)

    @TypeConverter fun fromPaymentGateway(v: PaymentGateway): String = v.name
    @TypeConverter fun toPaymentGateway(v: String): PaymentGateway = PaymentGateway.valueOf(v)
}

@Database(
    entities = [
        UserEntity::class,
        BankAccountEntity::class,
        TransactionEntity::class,
        BankBranchEntity::class,
        UtilityBillEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bankDao(): BankDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        private val seedMutex = Mutex()

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tdt_smartbank.db"
                ).build()
                INSTANCE = instance
                CoroutineScope(Dispatchers.IO).launch {
                    seedIfEmpty(instance.bankDao())
                }
                instance
            }
        }

        suspend fun seedIfEmpty(dao: BankDao) = seedMutex.withLock {
            val khanhOfficerEmail = "khanh.officer@tdtu.edu.vn"
            if (dao.getUserByEmail(khanhOfficerEmail) == null) {
                dao.insertUser(
                    UserEntity(
                        fullName = "Huỳnh Duy Khánh",
                        email = khanhOfficerEmail,
                        phone = "0908260519",
                        nationalId = "079204002605",
                        address = "TDT SmartBank HQ, District 7, HCMC",
                        passwordHash = SecurityUtils.sha256("officer123"),
                        role = UserRole.OFFICER,
                        ekycVerified = true
                    )
                )
            }

            if (dao.getUserByEmail("customer@tdtu.edu.vn") != null) return@withLock

            val customerId = dao.insertUser(
                UserEntity(
                    fullName = "Nguyen Minh Khanh",
                    email = "customer@tdtu.edu.vn",
                    phone = "0909123456",
                    nationalId = "079204008812",
                    address = "19 Nguyen Huu Tho, Tan Phong, District 7, HCMC",
                    passwordHash = SecurityUtils.sha256("123456"),
                    role = UserRole.CUSTOMER,
                    ekycVerified = true
                )
            )

            val secondCustomerId = dao.insertUser(
                UserEntity(
                    fullName = "Tran Hoang Nam",
                    email = "nam.tran@tdtu.edu.vn",
                    phone = "0918765432",
                    nationalId = "079203009945",
                    address = "420 Nguyen Van Linh, District 7, HCMC",
                    passwordHash = SecurityUtils.sha256("123456"),
                    role = UserRole.CUSTOMER,
                    ekycVerified = false
                )
            )

            dao.insertUser(
                UserEntity(
                    fullName = "Le Thi Thu Ha",
                    email = "officer@tdtu.edu.vn",
                    phone = "0903888999",
                    nationalId = "079195001122",
                    address = "TDT SmartBank HQ, District 7, HCMC",
                    passwordHash = SecurityUtils.sha256("officer123"),
                    role = UserRole.OFFICER,
                    ekycVerified = true
                )
            )

            val checkingId = dao.insertAccount(
                BankAccountEntity(
                    userId = customerId,
                    accountNumber = "1029384756",
                    type = AccountType.CHECKING,
                    balanceVnd = 48_500_000.0
                )
            )

            val savingId = dao.insertAccount(
                BankAccountEntity(
                    userId = customerId,
                    accountNumber = "2029384756",
                    type = AccountType.SAVING,
                    balanceVnd = 180_000_000.0,
                    annualProfitRatePercent = 6.2
                )
            )

            dao.insertAccount(
                BankAccountEntity(
                    userId = customerId,
                    accountNumber = "3029384756",
                    type = AccountType.MORTGAGE,
                    balanceVnd = 0.0,
                    annualProfitRatePercent = 7.8,
                    mortgagePrincipalVnd = 1_200_000_000.0,
                    mortgageRemainingVnd = 945_000_000.0,
                    mortgageTermMonths = 180,
                    mortgageSchedule = MortgageSchedule.MONTHLY
                )
            )

            dao.insertAccount(
                BankAccountEntity(
                    userId = secondCustomerId,
                    accountNumber = "1099887766",
                    type = AccountType.CHECKING,
                    balanceVnd = 22_300_000.0
                )
            )

            val now = System.currentTimeMillis()
            dao.insertTransaction(
                TransactionEntity(
                    accountId = checkingId,
                    referenceCode = "TDT-884012",
                    type = TransactionType.DEPOSIT,
                    amountVnd = 25_000_000.0,
                    counterpartyName = "Monthly Payroll",
                    counterpartyBank = "TDT SmartBank",
                    counterpartyAccount = "PAYROLL-01",
                    gateway = PaymentGateway.INTERNAL_LEDGER,
                    description = "Salary credit for November",
                    otpVerified = true,
                    ekycVerified = true,
                    timestamp = now - 86_400_000L * 4
                )
            )
            dao.insertTransaction(
                TransactionEntity(
                    accountId = checkingId,
                    referenceCode = "TDT-884049",
                    type = TransactionType.INTERBANK_TRANSFER,
                    amountVnd = 1_850_000.0,
                    counterpartyName = "Pham Quoc Bao",
                    counterpartyBank = "Vietcombank",
                    counterpartyAccount = "0071001122334",
                    gateway = PaymentGateway.INTERNAL_LEDGER,
                    description = "Group project dinner split",
                    otpVerified = true,
                    ekycVerified = false,
                    timestamp = now - 86_400_000L * 2
                )
            )
            dao.insertTransaction(
                TransactionEntity(
                    accountId = savingId,
                    referenceCode = "TDT-884088",
                    type = TransactionType.DEPOSIT,
                    amountVnd = 30_000_000.0,
                    counterpartyName = "Saving Top-up",
                    counterpartyBank = "TDT SmartBank",
                    counterpartyAccount = "1029384756",
                    gateway = PaymentGateway.VNPAY,
                    description = "VNPay Saving Vault deposit",
                    otpVerified = true,
                    ekycVerified = true,
                    timestamp = now - 86_400_000L
                )
            )

            dao.insertBill(
                UtilityBillEntity(
                    userId = customerId,
                    provider = "EVN HCMC",
                    customerCode = "PE0700019283",
                    category = "ELECTRICITY",
                    amountVnd = 642_000.0,
                    billingPeriod = "11/2026"
                )
            )
            dao.insertBill(
                UtilityBillEntity(
                    userId = customerId,
                    provider = "SAWACO Nha Be",
                    customerCode = "WB07991234",
                    category = "WATER",
                    amountVnd = 185_000.0,
                    billingPeriod = "11/2026"
                )
            )

            dao.insertBranches(
                listOf(
                    BankBranchEntity(
                        name = "TDT SmartBank - Tan Phong Campus",
                        address = "19 Nguyen Huu Tho, Tan Phong, District 7",
                        latitude = 10.7326,
                        longitude = 106.6997,
                        openHours = "08:00 - 17:00",
                        phone = "028-3775-5001"
                    ),
                    BankBranchEntity(
                        name = "TDT SmartBank - Lotte Mart D7",
                        address = "469 Nguyen Huu Tho, Tan Hung, District 7",
                        latitude = 10.7412,
                        longitude = 106.7018,
                        openHours = "08:30 - 19:00",
                        phone = "028-3775-5022"
                    ),
                    BankBranchEntity(
                        name = "TDT SmartBank - Phu My Hung",
                        address = "801 Nguyen Van Linh, Tan Phu, District 7",
                        latitude = 10.7294,
                        longitude = 106.7215,
                        openHours = "08:00 - 17:30",
                        phone = "028-3775-5088"
                    ),
                    BankBranchEntity(
                        name = "TDT SmartBank - Him Lam Riverside",
                        address = "24 Nguyen Thi Thap, Tan Hung, District 7",
                        latitude = 10.7445,
                        longitude = 106.6955,
                        openHours = "08:00 - 17:00",
                        phone = "028-3775-5099"
                    )
                )
            )
        }
    }
}
