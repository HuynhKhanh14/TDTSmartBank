package com.tdtu.smartbank.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tdtu.smartbank.ai.AiChatMessage
import com.tdtu.smartbank.ai.GeminiChatService
import com.tdtu.smartbank.data.local.AppDatabase
import com.tdtu.smartbank.data.local.entity.BankAccountEntity
import com.tdtu.smartbank.data.local.entity.BankBranchEntity
import com.tdtu.smartbank.data.local.entity.TransactionEntity
import com.tdtu.smartbank.data.local.entity.UserEntity
import com.tdtu.smartbank.data.local.entity.UtilityBillEntity
import com.tdtu.smartbank.data.model.AccountType
import com.tdtu.smartbank.data.model.PaymentGateway
import com.tdtu.smartbank.data.model.TransactionType
import com.tdtu.smartbank.data.repository.BankRepository
import com.tdtu.smartbank.utils.AppLanguage
import com.tdtu.smartbank.utils.SecurityUtils
import com.tdtu.smartbank.utils.WalkingRouteResult
import com.tdtu.smartbank.utils.WalkingRouter
import com.tdtu.smartbank.utils.stringsFor
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PendingTwoFactorAction(
    val title: String,
    val amountVnd: Double,
    val generatedOtp: String,
    val requiresEkyc: Boolean,
    val otpNonce: Long = System.currentTimeMillis(),
    val onConfirm: suspend (otpVerified: Boolean, ekycVerified: Boolean) -> Result<TransactionEntity>
)

@OptIn(ExperimentalCoroutinesApi::class)
class BankViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getInstance(application).bankDao()
    private val repository = BankRepository(dao)
    private val geminiService = GeminiChatService()

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _language = MutableStateFlow(AppLanguage.EN)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _isAuthenticating = MutableStateFlow(false)
    val isAuthenticating: StateFlow<Boolean> = _isAuthenticating.asStateFlow()

    private val _pending2fa = MutableStateFlow<PendingTwoFactorAction?>(null)
    val pending2fa: StateFlow<PendingTwoFactorAction?> = _pending2fa.asStateFlow()

    val accounts: StateFlow<List<BankAccountEntity>> = _currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else repository.observeAccountsForUser(user.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<TransactionEntity>> = _currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else repository.observeTransactionsForUser(user.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bills: StateFlow<List<UtilityBillEntity>> = _currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else repository.observeBillsForUser(user.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val branches: StateFlow<List<BankBranchEntity>> = repository.observeBranches()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCustomers: StateFlow<List<UserEntity>> = repository.observeCustomers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAccounts: StateFlow<List<BankAccountEntity>> = repository.observeAllAccounts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _userLat = MutableStateFlow(10.7318) // TDTU Campus default
    val userLat: StateFlow<Double> = _userLat.asStateFlow()

    private val _userLon = MutableStateFlow(106.6991)
    val userLon: StateFlow<Double> = _userLon.asStateFlow()

    private val _walkingRoute = MutableStateFlow<WalkingRouteResult?>(null)
    val walkingRoute: StateFlow<WalkingRouteResult?> = _walkingRoute.asStateFlow()

    private val _chatMessages = MutableStateFlow(
        listOf(
            AiChatMessage(
                id = "welcome",
                isUser = false,
                text = "Hello! I am your TDT SmartBank AI assistant. Ask me about monthly transactions, paying utility bills, phone top-ups, or finding our nearest branch."
            )
        )
    )
    val chatMessages: StateFlow<List<AiChatMessage>> = _chatMessages.asStateFlow()

    fun clearStatus() {
        _statusMessage.value = null
    }

    fun setLanguage(lang: AppLanguage) {
        _language.value = lang
        updateWelcomeMessage(lang)
    }

    fun toggleLanguage() {
        val next = if (_language.value == AppLanguage.EN) AppLanguage.VI else AppLanguage.EN
        _language.value = next
        updateWelcomeMessage(next)
    }

    private fun updateWelcomeMessage(lang: AppLanguage) {
        val welcomeText = stringsFor(lang).aiWelcomeMessage
        _chatMessages.value = _chatMessages.value.map { msg ->
            if (msg.id == "welcome") msg.copy(text = welcomeText) else msg
        }
    }

    fun clearLoginError() {
        _loginError.value = null
    }

    private fun isVi(): Boolean = _language.value == AppLanguage.VI

    fun login(email: String, password: String, onSuccess: (UserEntity) -> Unit) {
        viewModelScope.launch {
            _isAuthenticating.value = true
            _loginError.value = null
            repository.login(email, password).onSuccess { user ->
                _currentUser.value = user
                _statusMessage.value = if (isVi()) "Đã đăng nhập: ${user.fullName}" else "Signed in as ${user.fullName}"
                _isAuthenticating.value = false
                onSuccess(user)
            }.onFailure { err ->
                val msg = when {
                    err.message == "Account email not found" && isVi() -> "Không tìm thấy email tài khoản"
                    err.message == "Invalid password" && isVi() -> "Mật khẩu không chính xác"
                    else -> err.message ?: if (isVi()) "Đăng nhập thất bại" else "Authentication failed"
                }
                _loginError.value = msg
                _statusMessage.value = msg
                _isAuthenticating.value = false
            }
        }
    }

    fun registerAndLogin(
        fullName: String,
        email: String,
        phone: String,
        nationalId: String,
        address: String,
        password: String,
        onSuccess: (UserEntity) -> Unit
    ) {
        viewModelScope.launch {
            _isAuthenticating.value = true
            _loginError.value = null
            repository.registerCustomerAccount(
                fullName = fullName,
                email = email,
                phone = phone,
                nationalId = nationalId,
                address = address,
                password = password
            ).onSuccess { user ->
                _currentUser.value = user
                _statusMessage.value = if (isVi()) "Chào mừng ${user.fullName}" else "Welcome ${user.fullName}"
                _isAuthenticating.value = false
                onSuccess(user)
            }.onFailure { err ->
                val msg = when {
                    err.message?.contains("Email already") == true && isVi() -> "Email đã được đăng ký"
                    err.message?.contains("Please enter") == true && isVi() -> "Vui lòng nhập họ tên, email và mật khẩu (>= 4 ký tự)"
                    else -> err.message ?: if (isVi()) "Đăng ký thất bại" else "Registration failed"
                }
                _loginError.value = msg
                _statusMessage.value = msg
                _isAuthenticating.value = false
            }
        }
    }

    fun logout() {
        _pending2fa.value = null
        _walkingRoute.value = null
        _loginError.value = null
        _currentUser.value = null
    }

    fun updateProfile(fullName: String, phone: String, address: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val updated = user.copy(fullName = fullName, phone = phone, address = address)
            repository.updateUserProfile(updated)
            _currentUser.value = updated
            _statusMessage.value = if (isVi()) "Đã cập nhật hồ sơ cá nhân" else "Profile updated"
        }
    }

    fun registerEkycFace(userId: Long, facePath: String) {
        viewModelScope.launch {
            val updated = repository.saveEkycFace(userId, facePath)
            if (updated != null && _currentUser.value?.id == userId) {
                _currentUser.value = updated
            }
            _statusMessage.value = if (isVi()) "Đã xác thực khuôn mặt eKYC thành công" else "eKYC biometric face profile verified"
        }
    }

    fun toggleMortgageSchedule(accountId: Long) {
        viewModelScope.launch {
            repository.toggleMortgageSchedule(accountId)
            _statusMessage.value = if (isVi()) "Đã đổi kỳ hạn trả góp" else "Mortgage payment schedule updated"
        }
    }

    fun requestDepositOrWithdraw(
        accountId: Long,
        amountVnd: Double,
        isDeposit: Boolean,
        gateway: PaymentGateway
    ) {
        val title = if (isVi()) {
            if (isDeposit) "Nạp ${"%,.0f".format(amountVnd)} VND" else "Rút ${"%,.0f".format(amountVnd)} VND"
        } else {
            if (isDeposit) "Deposit ${"%,.0f".format(amountVnd)} VND" else "Withdraw ${"%,.0f".format(amountVnd)} VND"
        }
        _pending2fa.value = PendingTwoFactorAction(
            title = title,
            amountVnd = amountVnd,
            generatedOtp = SecurityUtils.generateOtp(),
            requiresEkyc = SecurityUtils.requiresEkyc(amountVnd),
            onConfirm = { otpOk, ekycOk ->
                repository.executeDepositOrWithdraw(accountId, amountVnd, isDeposit, gateway, otpOk, ekycOk)
            }
        )
    }

    fun requestTransfer(
        sourceAccountId: Long,
        targetBank: String,
        targetAccountNumber: String,
        recipientName: String,
        amountVnd: Double,
        description: String,
        gateway: PaymentGateway
    ) {
        val title = if (isVi()) {
            "Chuyển ${"%,.0f".format(amountVnd)} VND tới $recipientName"
        } else {
            "Transfer ${"%,.0f".format(amountVnd)} VND to $recipientName"
        }
        _pending2fa.value = PendingTwoFactorAction(
            title = title,
            amountVnd = amountVnd,
            generatedOtp = SecurityUtils.generateOtp(),
            requiresEkyc = SecurityUtils.requiresEkyc(amountVnd),
            onConfirm = { otpOk, ekycOk ->
                repository.executeTransfer(
                    sourceAccountId, targetBank, targetAccountNumber,
                    recipientName, amountVnd, description, gateway, otpOk, ekycOk
                )
            }
        )
    }

    fun requestUtilityPayment(
        sourceAccountId: Long,
        txType: TransactionType,
        title: String,
        provider: String,
        referenceNumber: String,
        amountVnd: Double,
        gateway: PaymentGateway,
        billId: Long? = null
    ) {
        _pending2fa.value = PendingTwoFactorAction(
            title = "$title (${"%,.0f".format(amountVnd)} VND)",
            amountVnd = amountVnd,
            generatedOtp = SecurityUtils.generateOtp(),
            requiresEkyc = SecurityUtils.requiresEkyc(amountVnd),
            onConfirm = { otpOk, ekycOk ->
                repository.payUtilityOrLifestyle(
                    sourceAccountId, txType, title, provider, referenceNumber,
                    amountVnd, gateway, billId, otpOk, ekycOk
                )
            }
        )
    }

    fun confirmPending2fa(enteredOtp: String, ekycPassed: Boolean) {
        val pending = _pending2fa.value ?: return
        if (enteredOtp.trim() != pending.generatedOtp) {
            _statusMessage.value = if (isVi()) "Mã OTP không đúng. Vui lòng thử lại." else "Invalid OTP code. Please try again."
            return
        }
        val userEkycOk = (_currentUser.value?.ekycVerified == true) || ekycPassed
        if (pending.requiresEkyc && !userEkycOk) {
            _statusMessage.value = if (isVi()) "Giao dịch giá trị cao cần quét khuôn mặt eKYC." else "High-value transaction requires eKYC facial scan."
            return
        }
        viewModelScope.launch {
            val current = _currentUser.value
            if (current != null && !current.ekycVerified && ekycPassed) {
                val updated = repository.saveEkycFace(current.id, "ekyc_2fa_${System.currentTimeMillis()}.jpg")
                if (updated != null) {
                    _currentUser.value = updated
                }
            }
            pending.onConfirm(true, userEkycOk).onSuccess { tx ->
                _pending2fa.value = null
                _statusMessage.value = if (isVi()) "Thành công! Mã tham chiếu: ${tx.referenceCode}" else "Success! Reference: ${tx.referenceCode}"
            }.onFailure { err ->
                _pending2fa.value = null
                _statusMessage.value = err.message ?: if (isVi()) "Giao dịch bị từ chối" else "Transaction rejected"
            }
        }
    }

    fun resendPending2faOtp() {
        val pending = _pending2fa.value ?: return
        _pending2fa.value = pending.copy(
            generatedOtp = SecurityUtils.generateOtp(),
            otpNonce = System.currentTimeMillis()
        )
    }

    fun cancelPending2fa() {
        _pending2fa.value = null
    }

    fun updateLocationAndRoute(lat: Double, lon: Double) {
        _userLat.value = lat
        _userLon.value = lon
        _walkingRoute.value = WalkingRouter.findShortestWalkingPath(lat, lon, branches.value)
    }

    fun computeNearestBranchRoute() {
        _walkingRoute.value = WalkingRouter.findShortestWalkingPath(_userLat.value, _userLon.value, branches.value)
    }

    fun officerCreateCustomer(
        fullName: String,
        email: String,
        phone: String,
        nationalId: String,
        address: String,
        checkingDeposit: Double,
        savingDeposit: Double,
        savingRate: Double
    ) {
        viewModelScope.launch {
            repository.createCustomerWithInitialAccounts(
                fullName, email, phone, nationalId, address,
                checkingDeposit, savingDeposit, savingRate
            ).onSuccess {
                _statusMessage.value = if (isVi()) {
                    "Đã tạo khách hàng ${it.fullName} kèm tài khoản Thanh toán & Tiết kiệm"
                } else {
                    "Customer ${it.fullName} created with Checking & Saving accounts"
                }
            }.onFailure {
                _statusMessage.value = it.message ?: if (isVi()) "Không thể tạo khách hàng" else "Failed to create customer"
            }
        }
    }

    fun officerModifyCustomer(user: UserEntity) {
        viewModelScope.launch {
            repository.updateUserProfile(user)
            if (_currentUser.value?.id == user.id) {
                _currentUser.value = user
            }
            _statusMessage.value = if (isVi()) "Đã cập nhật hồ sơ cho ${user.fullName}" else "Updated profile for ${user.fullName}"
        }
    }

    fun officerUpdateSavingRate(newRatePercent: Double) {
        viewModelScope.launch {
            repository.updateSavingProfitRate(newRatePercent)
            _statusMessage.value = if (isVi()) {
                "Đã cập nhật lãi suất tiết kiệm lên $newRatePercent%/năm"
            } else {
                "Bank saving profit rate updated to $newRatePercent% / year"
            }
        }
    }

    fun sendAiMessage(prompt: String) {
        if (prompt.isBlank()) return
        val userMsg = AiChatMessage(id = System.nanoTime().toString(), isUser = true, text = prompt.trim())
        _chatMessages.value = _chatMessages.value + userMsg

        val checkingBal = accounts.value.firstOrNull { it.type == AccountType.CHECKING }?.balanceVnd ?: 0.0
        val savingBal = accounts.value.firstOrNull { it.type == AccountType.SAVING }?.balanceVnd ?: 0.0

        viewModelScope.launch {
            val reply = geminiService.sendMessage(prompt, checkingBal, savingBal, _language.value)
            _chatMessages.value = _chatMessages.value + reply
        }
    }
}
