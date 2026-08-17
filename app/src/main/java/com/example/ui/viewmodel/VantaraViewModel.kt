package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.VantaraDatabase
import com.example.data.model.*
import com.example.data.repository.VantaraRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class AppScreen {
    LANDING,
    LOGIN,
    REGISTER,
    FORGOT_PASSWORD,
    MEMBER_DASHBOARD,
    PROGRAM_LIST,
    PROGRAM_DETAIL,
    PAYMENT_CHECKOUT,
    TRANSACTION_HISTORY,
    TRANSACTION_DETAIL,
    REFERRAL_PROGRAM,
    NOTIFICATIONS,
    PROFILE_SECURITY,
    KYC_SUBMIT,
    ADMIN_DASHBOARD,
    LEGAL_TERMS,
    LEGAL_PRIVACY,
    LEGAL_DISCLAIMER
}

data class UiMessage(
    val text: String,
    val isError: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

class VantaraViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: VantaraRepository

    init {
        val db = VantaraDatabase.getDatabase(application)
        repository = VantaraRepository(db)
    }

    // Navigation & View State
    private val _currentScreen = MutableStateFlow(AppScreen.LANDING)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _screenHistory = MutableStateFlow<List<AppScreen>>(listOf(AppScreen.LANDING))

    // Active User
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // Selected Program for Detail / Checkout
    private val _selectedProgram = MutableStateFlow<Program?>(null)
    val selectedProgram: StateFlow<Program?> = _selectedProgram.asStateFlow()

    // Selected Transaction for Detail
    private val _selectedTransaction = MutableStateFlow<Transaction?>(null)
    val selectedTransaction: StateFlow<Transaction?> = _selectedTransaction.asStateFlow()

    // Snackbars / Feedback Messages
    private val _uiMessage = MutableStateFlow<UiMessage?>(null)
    val uiMessage: StateFlow<UiMessage?> = _uiMessage.asStateFlow()

    // Database Flows
    val allPrograms = repository.allPrograms.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val availablePrograms = repository.availablePrograms.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allUsers = repository.allUsers.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allTransactions = repository.allTransactions.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allMemberships = repository.allMemberships.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allReferrals = repository.allReferrals.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allKycRequests = repository.allKycRequests.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allAuditLogs = repository.allAuditLogs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val totalVolume = repository.totalVolume.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)
    val totalUsersCount = repository.totalUsersCount.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // User-scoped flows
    val userTransactions = _currentUser.flatMapLatest { user ->
        if (user != null) repository.getUserTransactions(user.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userActiveMembership = _currentUser.flatMapLatest { user ->
        if (user != null) repository.getUserActiveMembership(user.id) else flowOf(null)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val userReferrals = _currentUser.flatMapLatest { user ->
        if (user != null) repository.getUserReferrals(user.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userNotifications = _currentUser.flatMapLatest { user ->
        if (user != null) repository.getUserNotifications(user.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadNotifCount = _currentUser.flatMapLatest { user ->
        if (user != null) repository.getUserUnreadNotifCount(user.id) else flowOf(0)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val userKyc = _currentUser.flatMapLatest { user ->
        if (user != null) repository.getUserKyc(user.id) else flowOf(null)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Navigation Controls
    fun navigateTo(screen: AppScreen) {
        if (_currentScreen.value != screen) {
            val list = _screenHistory.value.toMutableList()
            list.add(screen)
            _screenHistory.value = list
            _currentScreen.value = screen
        }
    }

    fun navigateBack(): Boolean {
        val list = _screenHistory.value.toMutableList()
        if (list.size > 1) {
            list.removeAt(list.size - 1)
            _screenHistory.value = list
            _currentScreen.value = list.last()
            return true
        }
        return false
    }

    fun showMessage(text: String, isError: Boolean = false) {
        _uiMessage.value = UiMessage(text, isError)
    }

    fun clearMessage() {
        _uiMessage.value = null
    }

    fun setSelectedProgram(program: Program) {
        _selectedProgram.value = program
    }

    fun setSelectedTransaction(transaction: Transaction) {
        _selectedTransaction.value = transaction
    }

    // Authentication Actions
    fun login(identifier: String, pass: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val result = repository.login(identifier, pass)
            result.onSuccess { user ->
                _currentUser.value = user
                showMessage("Selamat datang kembali, ${user.name}!")
                if (user.role == UserRole.ADMIN || user.role == UserRole.SUPER_ADMIN) {
                    navigateTo(AppScreen.ADMIN_DASHBOARD)
                } else {
                    navigateTo(AppScreen.MEMBER_DASHBOARD)
                }
                onSuccess()
            }.onFailure { err ->
                showMessage(err.message ?: "Login gagal", isError = true)
            }
        }
    }

    fun register(name: String, email: String, phone: String, pass: String, refCode: String?, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val result = repository.register(name, email, phone, pass, refCode)
            result.onSuccess { user ->
                _currentUser.value = user
                showMessage("Pendaftaran berhasil! Selamat datang di PT. Vantara Media Indonesia.")
                navigateTo(AppScreen.MEMBER_DASHBOARD)
                onSuccess()
            }.onFailure { err ->
                showMessage(err.message ?: "Registrasi gagal", isError = true)
            }
        }
    }

    fun quickDemoLogin(role: UserRole) {
        viewModelScope.launch {
            val email = when (role) {
                UserRole.MEMBER -> "member@vantara.id"
                UserRole.ADMIN -> "admin@vantaramedia.co.id"
                UserRole.SUPER_ADMIN -> "superadmin@vantaramedia.co.id"
            }
            val pass = when (role) {
                UserRole.MEMBER -> "member123"
                UserRole.ADMIN -> "admin123"
                UserRole.SUPER_ADMIN -> "super123"
            }
            login(email, pass) {}
        }
    }

    fun logout() {
        _currentUser.value = null
        _selectedProgram.value = null
        _selectedTransaction.value = null
        _screenHistory.value = listOf(AppScreen.LANDING)
        _currentScreen.value = AppScreen.LANDING
        showMessage("Anda telah berhasil logout.")
    }

    // Transaction & Checkout
    fun checkoutProgram(program: Program, amount: Double, bank: String, proofNote: String?) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val result = repository.createTransaction(
                userId = user.id,
                userName = user.name,
                programId = program.id,
                programName = program.name,
                amount = amount,
                type = TransactionType.MEMBERSHIP_DEPOSIT,
                paymentBank = bank,
                proofNote = proofNote
            )
            result.onSuccess { trx ->
                _selectedTransaction.value = trx
                showMessage("Pemesanan program ${program.name} berhasil dibuat. Silakan transfer pembayaran.")
                navigateTo(AppScreen.TRANSACTION_DETAIL)
            }.onFailure {
                showMessage("Gagal membuat transaksi: ${it.message}", isError = true)
            }
        }
    }

    fun submitProof(transactionId: Long, note: String) {
        viewModelScope.launch {
            repository.submitPaymentProof(transactionId, note)
            showMessage("Bukti transfer berhasil dikirim. Menunggu verifikasi admin.")
            val updated = allTransactions.value.find { it.id == transactionId }
            if (updated != null) {
                _selectedTransaction.value = updated.copy(status = TransactionStatus.PAYMENT_VERIFIED, proofNote = note)
            }
        }
    }

    // Admin Operations
    fun adminUpdateTransactionStatus(transactionId: Long, status: TransactionStatus, adminNote: String?) {
        val admin = _currentUser.value ?: return
        viewModelScope.launch {
            repository.updateTransactionStatus(transactionId, status, adminNote, admin.name)
            showMessage("Status transaksi #$transactionId diperbarui menjadi $status.")
            val updated = allTransactions.value.find { it.id == transactionId }
            if (updated != null) {
                _selectedTransaction.value = updated.copy(status = status, adminNote = adminNote)
            }
        }
    }

    fun saveProgram(program: Program) {
        viewModelScope.launch {
            repository.saveProgram(program)
            showMessage("Program ${program.name} berhasil disimpan.")
        }
    }

    fun deleteProgram(programId: Long) {
        viewModelScope.launch {
            repository.deleteProgram(programId)
            showMessage("Program berhasil dihapus.")
        }
    }

    fun submitKyc(nik: String, address: String, occupation: String, bankName: String, accountNo: String, accountHolder: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.submitKyc(
                userId = user.id,
                userName = user.name,
                userEmail = user.email,
                nik = nik,
                address = address,
                occupation = occupation,
                bankName = bankName,
                accountNo = accountNo,
                accountHolder = accountHolder
            )
            showMessage("Dokumen KYC berhasil diajukan untuk verifikasi.")
            navigateBack()
        }
    }

    fun reviewKyc(kycId: Long, status: KycStatus, note: String?) {
        val admin = _currentUser.value ?: return
        viewModelScope.launch {
            repository.reviewKyc(kycId, status, note, admin.name)
            showMessage("Status KYC ID #$kycId diperbarui menjadi $status.")
        }
    }

    fun markAllNotifsRead() {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.markAllNotificationsAsRead(user.id)
            showMessage("Semua notifikasi ditandai sudah dibaca.")
        }
    }

    fun logoutAllSessions() {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.logoutAllSessions(user.id)
            showMessage("Berhasil logout dari semua sesi perangkat lain.")
        }
    }

    fun toggleTwoFactor(enabled: Boolean) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.toggleTwoFactor(user.id, enabled)
            _currentUser.value = _currentUser.value?.copy(twoFactorEnabled = enabled)
            showMessage(if (enabled) "Autentikasi 2FA diaktifkan." else "Autentikasi 2FA dinonaktifkan.")
        }
    }
}
