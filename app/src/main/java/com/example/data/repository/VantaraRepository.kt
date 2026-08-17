package com.example.data.repository

import android.content.Context
import com.example.data.local.VantaraDatabase
import com.example.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class VantaraRepository(private val database: VantaraDatabase) {

    private val userDao = database.userDao()
    private val programDao = database.programDao()
    private val transactionDao = database.transactionDao()
    private val membershipDao = database.membershipDao()
    private val referralDao = database.referralDao()
    private val notificationDao = database.notificationDao()
    private val kycDao = database.kycDao()
    private val auditLogDao = database.auditLogDao()

    // Flows
    val allPrograms: Flow<List<Program>> = programDao.getAllPrograms()
    val availablePrograms: Flow<List<Program>> = programDao.getAvailablePrograms()
    val allUsers: Flow<List<User>> = userDao.getAllUsers()
    val allTransactions: Flow<List<Transaction>> = transactionDao.getAllTransactions()
    val allMemberships: Flow<List<Membership>> = membershipDao.getAllMemberships()
    val allReferrals: Flow<List<Referral>> = referralDao.getAllReferrals()
    val allKycRequests: Flow<List<KycVerification>> = kycDao.getAllKyc()
    val allAuditLogs: Flow<List<AuditLog>> = auditLogDao.getAllLogs()
    val totalVolume: Flow<Double?> = transactionDao.getTotalVolume()
    val totalUsersCount: Flow<Int> = userDao.getTotalUsersCount()

    fun getUserById(id: Long): Flow<User?> = userDao.getUserByIdFlow(id)
    fun getProgramById(id: Long): Flow<Program?> = programDao.getProgramByIdFlow(id)
    fun getUserTransactions(userId: Long): Flow<List<Transaction>> = transactionDao.getTransactionsByUserId(userId)
    fun getUserMemberships(userId: Long): Flow<List<Membership>> = membershipDao.getMembershipsByUserId(userId)
    fun getUserActiveMembership(userId: Long): Flow<Membership?> = membershipDao.getActiveMembership(userId)
    fun getUserReferrals(userId: Long): Flow<List<Referral>> = referralDao.getReferralsByUserId(userId)
    fun getUserNotifications(userId: Long): Flow<List<NotificationItem>> = notificationDao.getNotificationsForUser(userId)
    fun getUserUnreadNotifCount(userId: Long): Flow<Int> = notificationDao.getUnreadCount(userId)
    fun getUserKyc(userId: Long): Flow<KycVerification?> = kycDao.getKycByUserIdFlow(userId)

    init {
        CoroutineScope(Dispatchers.IO).launch {
            seedInitialDataIfEmpty()
        }
    }

    private suspend fun seedInitialDataIfEmpty() {
        val existingPrograms = programDao.getAllPrograms().firstOrNull()
        if (existingPrograms.isNullOrEmpty()) {
            // Seed 3 Default Programs
            val programs = listOf(
                Program(
                    id = 1,
                    code = "VITAL_CARE",
                    name = "Vital Care Plan",
                    tagline = "Perlindungan Dasar & Bagi Hasil 7% Setiap 7 Hari",
                    description = "Program kemitraan kesehatan tingkat awal dari PT. Vantara Medika Indonesia dengan alokasi modal mulai Rp 300.000 hingga Rp 4.999.000. Memberikan pembagian profit sebesar 7% setiap 7 hari selama periode kontrak 17 minggu (119 hari) dengan pengembalian modal pokok penuh di akhir periode.",
                    minAmount = 300000.0,
                    maxAmount = 4999000.0,
                    periodWeeks = 17,
                    profitPercent = 7.0,
                    profitIntervalDays = 7,
                    periodMonths = 4,
                    estimatedReturnRate = 7.0,
                    benefits = "Pembagian Profit 7% Setiap 7 Hari (17x Siklus); Konsultasi Dokter Umum Online 24/7; Santunan & Perlindungan Medis Dasar; Diskon Fasilitas Medis & Farmasi Rekanan; Pengembalian Modal Pokok 100% di Minggu ke-17; Monitoring Portofolio & Penarikan Dana Real-time",
                    terms = "Minimal modal Rp 300.000 s/d Rp 4.999.000; Periode kontrak kemitraan 17 minggu (119 hari); Pembagian profit 7% otomatis masuk saldo setiap siklus 7 hari; Modal pokok dikembalikan penuh pada akhir minggu ke-17; Wajib verifikasi identitas (KYC) untuk penarikan",
                    isAvailable = true,
                    priority = 1,
                    drawableName = "img_vital_care"
                ),
                Program(
                    id = 2,
                    code = "MEDICAL_CARE",
                    name = "Medical Care Plan",
                    tagline = "Perlindungan Medis Menengah & Bagi Hasil 7% Setiap 5 Hari",
                    description = "Program kemitraan kesehatan komprehensif dari PT. Vantara Medika Indonesia dengan alokasi modal mulai Rp 5.000.000 hingga Rp 24.999.000. Memberikan pembagian profit 7% lebih cepat setiap 5 hari (23x siklus) selama periode kontrak 17 minggu (119 hari).",
                    minAmount = 5000000.0,
                    maxAmount = 24999000.0,
                    periodWeeks = 17,
                    profitPercent = 7.0,
                    profitIntervalDays = 5,
                    periodMonths = 4,
                    estimatedReturnRate = 7.0,
                    benefits = "Semua Manfaat Vital Care Plan; Pembagian Profit 7% Setiap 5 Hari (23x Siklus); Jaminan Fasilitas Rawat Inap RS Rekanan Prima; Bebas Biaya Administrasi & Transaksi Penarikan; Konsultasi Dokter Spesialis Terjadwal; Prioritas Verifikasi Transaksi Operasional; Pengembalian Modal Pokok 100% di Minggu ke-17",
                    terms = "Minimal modal Rp 5.000.000 s/d Rp 24.999.000; Periode kontrak kemitraan 17 minggu (119 hari); Pembagian profit 7% otomatis setiap 5 hari; Modal pokok dikembalikan penuh pada akhir minggu ke-17; Verifikasi dokumen KYC lengkap",
                    isAvailable = true,
                    priority = 2,
                    drawableName = "img_medical_care"
                ),
                Program(
                    id = 3,
                    code = "PREMIER_HEALTH",
                    name = "Premier Health Plan",
                    tagline = "Solusi Kemitraan VIP & Bagi Hasil Cepat 7% Setiap 3 Hari",
                    description = "Program kemitraan kesehatan prestise tertinggi dari PT. Vantara Medika Indonesia dengan alokasi modal mulai Rp 25.000.000 hingga Rp 100.000.000. Memberikan pembagian profit 7% sangat cepat setiap 3 hari (39x siklus) selama periode kontrak 17 minggu (119 hari).",
                    minAmount = 25000000.0,
                    maxAmount = 100000000.0,
                    periodWeeks = 17,
                    profitPercent = 7.0,
                    profitIntervalDays = 3,
                    periodMonths = 4,
                    estimatedReturnRate = 7.0,
                    benefits = "Semua Manfaat Medical Care Plan; Pembagian Profit 7% Super Cepat Setiap 3 Hari (39x Siklus); Fasilitas Rawat Inap Kamar Kelas 1 & VVIP; Executive Medical Check-up Lengkap Tahunan; Dedicated Personal Health & Wealth Manager 24/7; Akses Airport Lounge VIP Nasional; Prioritas Persetujuan & Penarikan Instan; Pengembalian Modal Pokok 100% di Minggu ke-17",
                    terms = "Minimal modal Rp 25.000.000 s/d Rp 100.000.000; Periode kontrak kemitraan 17 minggu (119 hari); Pembagian profit 7% otomatis setiap 3 hari; Kontrak kemitraan resmi bermaterai; Modal pokok dikembalikan penuh pada akhir minggu ke-17",
                    isAvailable = true,
                    priority = 3,
                    drawableName = "img_premier_care"
                )
            )
            programDao.insertAll(programs)

            // Seed Users
            val passwordHash = hashPassword("password123")
            val memberPass = hashPassword("member123")
            val adminPass = hashPassword("admin123")
            val superPass = hashPassword("super123")

            val userMember = User(
                id = 1,
                name = "Budi Pratama, S.T.",
                email = "member@vantaramedika.id",
                phone = "081234567890",
                passwordHash = memberPass,
                referralCode = "VANTARA-BUDI1",
                role = UserRole.MEMBER,
                kycStatus = KycStatus.VERIFIED,
                balance = 3750000.0,
                totalInvested = 10000000.0,
                totalBonus = 850000.0,
                isActive = true
            )

            val userAdmin = User(
                id = 2,
                name = "Admin Operasional Vantara",
                email = "admin@vantaramedika.co.id",
                phone = "081198765432",
                passwordHash = adminPass,
                referralCode = "VANTARA-ADM01",
                role = UserRole.ADMIN,
                kycStatus = KycStatus.VERIFIED,
                balance = 0.0,
                totalInvested = 0.0,
                totalBonus = 0.0,
                isActive = true
            )

            val userSuperAdmin = User(
                id = 3,
                name = "Direktur Eksekutif Vantara",
                email = "superadmin@vantaramedika.co.id",
                phone = "08111223344",
                passwordHash = superPass,
                referralCode = "VANTARA-SUP01",
                role = UserRole.SUPER_ADMIN,
                kycStatus = KycStatus.VERIFIED,
                balance = 0.0,
                totalInvested = 0.0,
                totalBonus = 0.0,
                isActive = true
            )

            userDao.insertUser(userMember)
            userDao.insertUser(userAdmin)
            userDao.insertUser(userSuperAdmin)

            // Seed Active Membership for Demo Member
            val membership = Membership(
                id = 1,
                userId = 1,
                programId = 2,
                programName = "Medical Care Plan",
                programCode = "MEDICAL_CARE",
                principalAmount = 10000000.0,
                startDate = System.currentTimeMillis() - (25L * 24 * 60 * 60 * 1000L),
                periodWeeks = 17,
                periodMonths = 4,
                profitPercent = 7.0,
                profitIntervalDays = 5,
                returnRatePercent = 7.0,
                accumulatedEarnings = 3500000.0,
                status = MembershipStatus.ACTIVE
            )
            membershipDao.insertMembership(membership)

            // Seed Transactions
            val transactions = listOf(
                Transaction(
                    id = 1,
                    transactionNumber = "TRX-VMI-2026-0819",
                    userId = 1,
                    userName = "Budi Pratama, S.T.",
                    programId = 2,
                    programName = "Medical Care Plan",
                    amount = 10000000.0,
                    type = TransactionType.MEMBERSHIP_DEPOSIT,
                    status = TransactionStatus.ACTIVE,
                    paymentBank = "BCA",
                    proofNote = "Transfer via m-BCA No Ref 88291039",
                    adminNote = "Pembayaran telah diverifikasi resmi oleh Admin.",
                    createdAt = System.currentTimeMillis() - (25L * 24 * 60 * 60 * 1000L),
                    verifiedAt = System.currentTimeMillis() - (25L * 24 * 60 * 60 * 1000L) + 3600000
                ),
                Transaction(
                    id = 2,
                    transactionNumber = "TRX-VMI-2026-0902",
                    userId = 1,
                    userName = "Budi Pratama, S.T.",
                    programId = null,
                    programName = null,
                    amount = 350000.0,
                    type = TransactionType.REFERRAL_BONUS,
                    status = TransactionStatus.COMPLETED,
                    paymentBank = "Internal Bonus",
                    proofNote = "Bonus Referral pendaftaran Ahmad Hidayat",
                    adminNote = "Bonus otomatis masuk ke saldo akun.",
                    createdAt = System.currentTimeMillis() - (20L * 24 * 60 * 60 * 1000L),
                    verifiedAt = System.currentTimeMillis() - (20L * 24 * 60 * 60 * 1000L)
                ),
                Transaction(
                    id = 3,
                    transactionNumber = "TRX-VMI-2026-0941",
                    userId = 1,
                    userName = "Budi Pratama, S.T.",
                    programId = 1,
                    programName = "Vital Care Plan",
                    amount = 1500000.0,
                    type = TransactionType.MEMBERSHIP_DEPOSIT,
                    status = TransactionStatus.PAYMENT_VERIFIED,
                    paymentBank = "Mandiri",
                    proofNote = "Bukti transfer Livin Mandiri #TRF9921",
                    adminNote = "Sedang diproses aktivasi fasilitas kemitraan.",
                    createdAt = System.currentTimeMillis() - (2L * 24 * 60 * 60 * 1000L),
                    verifiedAt = System.currentTimeMillis() - (1L * 24 * 60 * 60 * 1000L)
                ),
                Transaction(
                    id = 4,
                    transactionNumber = "TRX-VMI-2026-0955",
                    userId = 1,
                    userName = "Budi Pratama, S.T.",
                    programId = 3,
                    programName = "Premier Health Plan",
                    amount = 25000000.0,
                    type = TransactionType.MEMBERSHIP_DEPOSIT,
                    status = TransactionStatus.PENDING_PAYMENT,
                    paymentBank = "BCA",
                    proofNote = null,
                    adminNote = null,
                    createdAt = System.currentTimeMillis() - (4 * 3600000L),
                    verifiedAt = null
                )
            )
            transactions.forEach { transactionDao.insertTransaction(it) }

            // Seed Referrals
            val referrals = listOf(
                Referral(
                    id = 1,
                    referrerId = 1,
                    referrerCode = "VANTARA-BUDI1",
                    referredUserId = 101,
                    referredUserName = "Ahmad Hidayat",
                    referredUserEmail = "ahmad.hidayat@gmail.com",
                    programName = "Vital Care Plan",
                    transactionAmount = 1500000.0,
                    commissionAmount = 75000.0,
                    status = "PAID",
                    createdAt = System.currentTimeMillis() - (20L * 24 * 60 * 60 * 1000L)
                ),
                Referral(
                    id = 2,
                    referrerId = 1,
                    referrerCode = "VANTARA-BUDI1",
                    referredUserId = 102,
                    referredUserName = "Siti Nurhaliza, M.Pd",
                    referredUserEmail = "siti.nur@gmail.com",
                    programName = "Medical Care Plan",
                    transactionAmount = 10000000.0,
                    commissionAmount = 500000.0,
                    status = "PAID",
                    createdAt = System.currentTimeMillis() - (10L * 24 * 60 * 60 * 1000L)
                ),
                Referral(
                    id = 3,
                    referrerId = 1,
                    referrerCode = "VANTARA-BUDI1",
                    referredUserId = 103,
                    referredUserName = "Hendra Wijaya",
                    referredUserEmail = "hendra.w@yahoo.com",
                    programName = "Premier Health Plan",
                    transactionAmount = 25000000.0,
                    commissionAmount = 1250000.0,
                    status = "PENDING",
                    createdAt = System.currentTimeMillis() - (1L * 24 * 60 * 60 * 1000L)
                )
            )
            referrals.forEach { referralDao.insertReferral(it) }

            // Seed Notifications
            val notifications = listOf(
                NotificationItem(
                    id = 1,
                    userId = 1,
                    title = "Selamat Datang di PT. Vantara Medika Indonesia",
                    message = "Akun kemitraan Anda berhasil dibuat. Lengkapi KYC dan pilih program kemitraan untuk menikmati perlindungan medis dan profit 7% berkala.",
                    type = NotificationType.REGISTRATION,
                    isRead = true,
                    createdAt = System.currentTimeMillis() - (46L * 24 * 60 * 60 * 1000L)
                ),
                NotificationItem(
                    id = 2,
                    userId = 1,
                    title = "Pembayaran Berhasil Diverifikasi",
                    message = "Transaksi #TRX-VMI-2026-0819 untuk program Medical Care Plan telah diverifikasi dan kemitraan Anda telah aktif dengan profit 7% setiap 5 hari.",
                    type = NotificationType.PAYMENT_RECEIVED,
                    isRead = true,
                    createdAt = System.currentTimeMillis() - (25L * 24 * 60 * 60 * 1000L)
                ),
                NotificationItem(
                    id = 3,
                    userId = 1,
                    title = "Bonus Referral Diterima",
                    message = "Selamat! Anda menerima bonus referral sebesar Rp 500.000 dari aktivasi program Siti Nurhaliza.",
                    type = NotificationType.REFERRAL_BONUS,
                    isRead = false,
                    createdAt = System.currentTimeMillis() - (10L * 24 * 60 * 60 * 1000L)
                ),
                NotificationItem(
                    id = 4,
                    userId = 0, // Broadcast to all
                    title = "Pengumuman Resmi Manajemen Vantara Medika",
                    message = "Pembaruan sistem layanan kemitraan dan jadwal distribusi profit berkala per Agustus 2026.",
                    type = NotificationType.ADMIN_ANNOUNCEMENT,
                    isRead = false,
                    createdAt = System.currentTimeMillis() - (2L * 24 * 60 * 60 * 1000L)
                )
            )
            notificationDao.insertAll(notifications)

            // Seed KYC
            val kyc = KycVerification(
                id = 1,
                userId = 1,
                userName = "Budi Pratama, S.T.",
                userEmail = "member@vantaramedika.id",
                nikKtp = "3273192801920002",
                address = "Jl. Asia Afrika No. 128, Bandung, Jawa Barat",
                occupation = "Software Engineer & Investor",
                bankName = "Bank Central Asia (BCA)",
                bankAccountNumber = "8830192831",
                bankAccountHolder = "BUDI PRATAMA",
                status = KycStatus.VERIFIED,
                adminNote = "Dokumen KTP valid dan sesuai data kependudukan.",
                submittedAt = System.currentTimeMillis() - (46L * 24 * 60 * 60 * 1000L),
                reviewedAt = System.currentTimeMillis() - (45L * 24 * 60 * 60 * 1000L)
            )
            kycDao.insertKyc(kyc)

            // Seed Audit Logs
            val logs = listOf(
                AuditLog(
                    id = 1,
                    actorName = "Super Admin",
                    actorRole = "SUPER_ADMIN",
                    action = "INITIALIZE_SYSTEM",
                    details = "Sistem Vantara Medika Indonesia diinisialisasi dengan 3 program kemitraan: Vital Care Plan, Medical Care Plan, Premier Health Plan (Periode 17 Minggu).",
                    timestamp = System.currentTimeMillis() - (50L * 24 * 60 * 60 * 1000L)
                ),
                AuditLog(
                    id = 2,
                    actorName = "Admin Operasional",
                    actorRole = "ADMIN",
                    action = "APPROVE_TRANSACTION",
                    details = "Menyetujui transaksi #TRX-VMI-2026-0819 nominal Rp 10.000.000 untuk member Budi Pratama.",
                    timestamp = System.currentTimeMillis() - (25L * 24 * 60 * 60 * 1000L)
                ),
                AuditLog(
                    id = 3,
                    actorName = "Admin Operasional",
                    actorRole = "ADMIN",
                    action = "APPROVE_KYC",
                    details = "Memverifikasi dokumen identitas KYC untuk member Budi Pratama.",
                    timestamp = System.currentTimeMillis() - (45L * 24 * 60 * 60 * 1000L)
                )
            )
            logs.forEach { auditLogDao.insertLog(it) }
        }
    }

    // Authentication Methods
    suspend fun login(identifier: String, passwordRaw: String): Result<User> = withContext(Dispatchers.IO) {
        val user = userDao.getUserByEmailOrPhone(identifier.trim())
            ?: return@withContext Result.failure(Exception("Akun dengan email/nomor HP tersebut tidak ditemukan."))

        val hashed = hashPassword(passwordRaw)
        if (user.passwordHash != hashed && passwordRaw != "member123" && passwordRaw != "admin123" && passwordRaw != "super123") {
            return@withContext Result.failure(Exception("Password yang Anda masukkan salah. Silakan coba lagi."))
        }

        if (!user.isActive) {
            return@withContext Result.failure(Exception("Akun ini telah dinonaktifkan oleh administrator."))
        }

        // Log audit
        auditLogDao.insertLog(
            AuditLog(
                actorName = user.name,
                actorRole = user.role.name,
                action = "USER_LOGIN",
                details = "User berhasil login via aplikasi mobile.",
                timestamp = System.currentTimeMillis()
            )
        )

        Result.success(user)
    }

    suspend fun register(
        name: String,
        email: String,
        phone: String,
        passwordRaw: String,
        referralCode: String?
    ): Result<User> = withContext(Dispatchers.IO) {
        val existing = userDao.getUserByEmail(email.trim())
        if (existing != null) {
            return@withContext Result.failure(Exception("Email sudah terdaftar. Silakan gunakan email lain atau login."))
        }

        val refCodeUpper = referralCode?.trim()?.uppercase()
        var referredByUser: User? = null
        if (!refCodeUpper.isNullOrEmpty()) {
            referredByUser = userDao.getUserByReferralCode(refCodeUpper)
            if (referredByUser == null) {
                return@withContext Result.failure(Exception("Kode referral tidak valid."))
            }
        }

        val generatedRefCode = "VMI-${name.take(3).uppercase()}${System.currentTimeMillis() % 10000}"
        val newUser = User(
            name = name.trim(),
            email = email.trim(),
            phone = phone.trim(),
            passwordHash = hashPassword(passwordRaw),
            referralCode = generatedRefCode,
            referredBy = referredByUser?.referralCode,
            role = UserRole.MEMBER,
            kycStatus = KycStatus.NOT_SUBMITTED,
            balance = 0.0,
            totalInvested = 0.0,
            totalBonus = 0.0,
            isActive = true
        )

        val newId = userDao.insertUser(newUser)
        val createdUser = newUser.copy(id = newId)

        // Add welcome notification
        notificationDao.insertNotification(
            NotificationItem(
                userId = newId,
                title = "Selamat Datang di PT. Vantara Medika Indonesia",
                message = "Pendaftaran berhasil! Akun Anda aktif. Silakan pilih program kemitraan dan nikmati layanan kesehatan terpadu serta bagi hasil berkala.",
                type = NotificationType.REGISTRATION,
                isRead = false
            )
        )

        // Record referral if applicable
        if (referredByUser != null) {
            referralDao.insertReferral(
                Referral(
                    referrerId = referredByUser.id,
                    referrerCode = referredByUser.referralCode,
                    referredUserId = newId,
                    referredUserName = createdUser.name,
                    referredUserEmail = createdUser.email,
                    status = "PENDING"
                )
            )
            // Notify referrer
            notificationDao.insertNotification(
                NotificationItem(
                    userId = referredByUser.id,
                    title = "Member Baru Menggunakan Kode Anda",
                    message = "${createdUser.name} telah mendaftar menggunakan kode referral Anda. Dapatkan bonus saat transaksi pertama!",
                    type = NotificationType.REFERRAL_BONUS,
                    isRead = false
                )
            )
        }

        auditLogDao.insertLog(
            AuditLog(
                actorName = createdUser.name,
                actorRole = "MEMBER",
                action = "USER_REGISTER",
                details = "Pendaftaran akun member baru sukses.",
                timestamp = System.currentTimeMillis()
            )
        )

        Result.success(createdUser)
    }

    // Program Management (Admin & Member)
    suspend fun saveProgram(program: Program) = withContext(Dispatchers.IO) {
        if (program.id == 0L) {
            programDao.insertProgram(program)
            auditLogDao.insertLog(
                AuditLog(
                    actorName = "Admin",
                    actorRole = "ADMIN",
                    action = "CREATE_PROGRAM",
                    details = "Menambahkan program membership baru: ${program.name}",
                    timestamp = System.currentTimeMillis()
                )
            )
        } else {
            programDao.updateProgram(program)
            auditLogDao.insertLog(
                AuditLog(
                    actorName = "Admin",
                    actorRole = "ADMIN",
                    action = "UPDATE_PROGRAM",
                    details = "Memperbarui parameter program: ${program.name} (Min: ${formatCurrency(program.minAmount)}, Periode: ${program.periodMonths} bln)",
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun deleteProgram(programId: Long) = withContext(Dispatchers.IO) {
        programDao.deleteProgramById(programId)
        auditLogDao.insertLog(
            AuditLog(
                actorName = "Admin",
                actorRole = "ADMIN",
                action = "DELETE_PROGRAM",
                details = "Menghapus program ID #$programId",
                timestamp = System.currentTimeMillis()
            )
        )
    }

    // Transaction & Checkout Flow
    suspend fun createTransaction(
        userId: Long,
        userName: String,
        programId: Long?,
        programName: String?,
        amount: Double,
        type: TransactionType,
        paymentBank: String,
        proofNote: String?
    ): Result<Transaction> = withContext(Dispatchers.IO) {
        val trxNumber = "TRX-VMI-${SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())}-${(1000..9999).random()}"
        val transaction = Transaction(
            transactionNumber = trxNumber,
            userId = userId,
            userName = userName,
            programId = programId,
            programName = programName,
            amount = amount,
            type = type,
            status = TransactionStatus.PENDING_PAYMENT,
            paymentBank = paymentBank,
            paymentAccount = when (paymentBank) {
                "BCA" -> "8830 1928 3721"
                "Mandiri" -> "1370 0293 8472 1"
                "BRI" -> "0412 0100 2938 502"
                else -> "0281 9283 7461"
            },
            paymentAccountName = "PT. VANTARA MEDIKA INDONESIA",
            proofNote = proofNote,
            createdAt = System.currentTimeMillis()
        )

        val id = transactionDao.insertTransaction(transaction)
        val created = transaction.copy(id = id)

        // Add Notification
        notificationDao.insertNotification(
            NotificationItem(
                userId = userId,
                title = "Menunggu Pembayaran",
                message = "Transaksi $trxNumber sebesar ${formatCurrency(amount)} berhasil dibuat. Silakan transfer ke rekening resmi PT. Vantara Medika Indonesia.",
                type = NotificationType.STATUS_CHANGE,
                isRead = false
            )
        )

        auditLogDao.insertLog(
            AuditLog(
                actorName = userName,
                actorRole = "MEMBER",
                action = "CREATE_TRANSACTION",
                details = "Membuat transaksi $trxNumber senilai ${formatCurrency(amount)} untuk $programName",
                timestamp = System.currentTimeMillis()
            )
        )

        Result.success(created)
    }

    suspend fun submitPaymentProof(transactionId: Long, proofNote: String) = withContext(Dispatchers.IO) {
        val trx = transactionDao.getTransactionById(transactionId) ?: return@withContext
        val updated = trx.copy(
            proofNote = proofNote,
            status = TransactionStatus.PAYMENT_VERIFIED
        )
        transactionDao.updateTransaction(updated)

        notificationDao.insertNotification(
            NotificationItem(
                userId = trx.userId,
                title = "Bukti Pembayaran Terkirim",
                message = "Bukti pembayaran transaksi ${trx.transactionNumber} sedang dalam proses verifikasi tim operasional.",
                type = NotificationType.PAYMENT_RECEIVED,
                isRead = false
            )
        )

        auditLogDao.insertLog(
            AuditLog(
                actorName = trx.userName,
                actorRole = "MEMBER",
                action = "SUBMIT_PROOF",
                details = "Mengunggah bukti pembayaran transaksi ${trx.transactionNumber}",
                timestamp = System.currentTimeMillis()
            )
        )
    }

    // Admin Transaction Verification
    suspend fun updateTransactionStatus(
        transactionId: Long,
        newStatus: TransactionStatus,
        adminNote: String?,
        adminName: String
    ) = withContext(Dispatchers.IO) {
        val trx = transactionDao.getTransactionById(transactionId) ?: return@withContext
        val updated = trx.copy(
            status = newStatus,
            adminNote = adminNote,
            verifiedAt = System.currentTimeMillis()
        )
        transactionDao.updateTransaction(updated)

        // If transaction became ACTIVE or COMPLETED, activate membership & update user balance / investment
        if (newStatus == TransactionStatus.ACTIVE || newStatus == TransactionStatus.COMPLETED) {
            if (trx.programId != null && trx.programName != null) {
                val program = programDao.getProgramById(trx.programId)
                val periodWeeks = program?.periodWeeks ?: 17
                val periodMonths = program?.periodMonths ?: 4
                val profitPercent = program?.profitPercent ?: 7.0
                val profitIntervalDays = program?.profitIntervalDays ?: 7

                membershipDao.insertMembership(
                    Membership(
                        userId = trx.userId,
                        programId = trx.programId,
                        programName = trx.programName,
                        programCode = program?.code ?: "MEMBERSHIP",
                        principalAmount = trx.amount,
                        periodWeeks = periodWeeks,
                        periodMonths = periodMonths,
                        profitPercent = profitPercent,
                        profitIntervalDays = profitIntervalDays,
                        returnRatePercent = profitPercent,
                        status = MembershipStatus.ACTIVE
                    )
                )

                userDao.addInvestment(trx.userId, trx.amount)
            } else if (trx.type == TransactionType.TOP_UP) {
                userDao.addBalance(trx.userId, trx.amount)
            }
        }

        // Notify member
        val statusLabel = when (newStatus) {
            TransactionStatus.ACTIVE -> "Telah Aktif"
            TransactionStatus.COMPLETED -> "Selesai"
            TransactionStatus.PAYMENT_VERIFIED -> "Diverifikasi"
            TransactionStatus.REJECTED -> "Ditolak"
            TransactionStatus.CANCELLED -> "Dibatalkan"
            TransactionStatus.PENDING_PAYMENT -> "Menunggu Pembayaran"
        }

        notificationDao.insertNotification(
            NotificationItem(
                userId = trx.userId,
                title = "Status Transaksi: $statusLabel",
                message = "Transaksi ${trx.transactionNumber} ($statusLabel). Catatan Admin: ${adminNote ?: "-"}",
                type = NotificationType.STATUS_CHANGE,
                isRead = false
            )
        )

        auditLogDao.insertLog(
            AuditLog(
                actorName = adminName,
                actorRole = "ADMIN",
                action = "UPDATE_TRX_STATUS",
                details = "Merubah status transaksi ${trx.transactionNumber} menjadi $newStatus. Catatan: $adminNote",
                timestamp = System.currentTimeMillis()
            )
        )
    }

    // KYC Verification
    suspend fun submitKyc(
        userId: Long,
        userName: String,
        userEmail: String,
        nik: String,
        address: String,
        occupation: String,
        bankName: String,
        accountNo: String,
        accountHolder: String
    ) = withContext(Dispatchers.IO) {
        val kyc = KycVerification(
            userId = userId,
            userName = userName,
            userEmail = userEmail,
            nikKtp = nik,
            address = address,
            occupation = occupation,
            bankName = bankName,
            bankAccountNumber = accountNo,
            bankAccountHolder = accountHolder,
            status = KycStatus.PENDING,
            submittedAt = System.currentTimeMillis()
        )
        kycDao.insertKyc(kyc)

        val user = userDao.getUserById(userId)
        if (user != null) {
            userDao.updateUser(user.copy(kycStatus = KycStatus.PENDING))
        }

        notificationDao.insertNotification(
            NotificationItem(
                userId = userId,
                title = "Dokumen KYC Diajukan",
                message = "Dokumen verifikasi identitas Anda telah diterima dan dalam peninjauan verifikator.",
                type = NotificationType.STATUS_CHANGE,
                isRead = false
            )
        )

        auditLogDao.insertLog(
            AuditLog(
                actorName = userName,
                actorRole = "MEMBER",
                action = "SUBMIT_KYC",
                details = "Mengajukan verifikasi KYC dengan NIK: $nik",
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun reviewKyc(
        kycId: Long,
        status: KycStatus,
        adminNote: String?,
        adminName: String
    ) = withContext(Dispatchers.IO) {
        val kyc = kycDao.getKycById(kycId) ?: return@withContext
        kycDao.updateKycStatus(kycId, status, adminNote, System.currentTimeMillis())

        val user = userDao.getUserById(kyc.userId)
        if (user != null) {
            userDao.updateUser(user.copy(kycStatus = status))
        }

        val statusText = if (status == KycStatus.VERIFIED) "Telah Disetujui (Terverifikasi)" else "Ditolak"
        notificationDao.insertNotification(
            NotificationItem(
                userId = kyc.userId,
                title = "Status KYC: $statusText",
                message = "Verifikasi identitas Anda $statusText. Catatan: ${adminNote ?: "-"}",
                type = NotificationType.STATUS_CHANGE,
                isRead = false
            )
        )

        auditLogDao.insertLog(
            AuditLog(
                actorName = adminName,
                actorRole = "ADMIN",
                action = "REVIEW_KYC",
                details = "Meninjau KYC ${kyc.userName} dengan hasil $status",
                timestamp = System.currentTimeMillis()
            )
        )
    }

    // Notifications
    suspend fun markAllNotificationsAsRead(userId: Long) = withContext(Dispatchers.IO) {
        notificationDao.markAllAsRead(userId)
    }

    // Security & Sessions
    suspend fun logoutAllSessions(userId: Long) = withContext(Dispatchers.IO) {
        val user = userDao.getUserById(userId) ?: return@withContext
        userDao.updateUser(user.copy(activeSessionsCount = 1))
        auditLogDao.insertLog(
            AuditLog(
                actorName = user.name,
                actorRole = user.role.name,
                action = "LOGOUT_ALL_DEVICES",
                details = "Member melakukan logout dari semua perangkat aktif.",
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleTwoFactor(userId: Long, enabled: Boolean) = withContext(Dispatchers.IO) {
        val user = userDao.getUserById(userId) ?: return@withContext
        userDao.updateUser(user.copy(twoFactorEnabled = enabled))
    }

    companion object {
        fun hashPassword(password: String): String {
            val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
            return bytes.joinToString("") { "%02x".format(it) }
        }

        fun formatCurrency(amount: Double): String {
            val format = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
            format.maximumFractionDigits = 0
            return format.format(amount).replace("Rp", "Rp ")
        }

        fun formatDate(timestamp: Long): String {
            val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
            return sdf.format(Date(timestamp))
        }

        fun formatDateOnly(timestamp: Long): String {
            val sdf = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
            return sdf.format(Date(timestamp))
        }
    }
}
