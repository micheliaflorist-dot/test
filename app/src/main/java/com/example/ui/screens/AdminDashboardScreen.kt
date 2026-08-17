package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.data.repository.VantaraRepository
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.VantaraViewModel

enum class AdminTab {
    TRANSACTIONS,
    KYC_REQUESTS,
    PROGRAMS,
    MEMBERS,
    AUDIT_LOGS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: VantaraViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val allTransactions by viewModel.allTransactions.collectAsState()
    val allKycRequests by viewModel.allKycRequests.collectAsState()
    val allPrograms by viewModel.allPrograms.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()
    val allAuditLogs by viewModel.allAuditLogs.collectAsState()
    val totalVolume by viewModel.totalVolume.collectAsState()
    val totalUsersCount by viewModel.totalUsersCount.collectAsState()

    var selectedTab by remember { mutableStateOf(AdminTab.TRANSACTIONS) }

    // Dialog state for reviewing Transaction
    var selectedTransactionToReview by remember { mutableStateOf<Transaction?>(null) }
    var adminActionNote by remember { mutableStateOf("") }

    // Dialog state for reviewing KYC
    var selectedKycToReview by remember { mutableStateOf<KycVerification?>(null) }
    var kycActionNote by remember { mutableStateOf("") }

    // Dialog state for Editing/Adding Program
    var showProgramDialog by remember { mutableStateOf(false) }
    var editingProgram by remember { mutableStateOf<Program?>(null) }
    var progName by remember { mutableStateOf("") }
    var progCode by remember { mutableStateOf("") }
    var progTagline by remember { mutableStateOf("") }
    var progDesc by remember { mutableStateOf("") }
    var progMinAmount by remember { mutableStateOf("300000") }
    var progMaxAmount by remember { mutableStateOf("4999000") }
    var progIntervalDays by remember { mutableStateOf("7") }
    var progPeriodWeeks by remember { mutableStateOf("17") }
    var progPeriod by remember { mutableStateOf("4") }
    var progReturnRate by remember { mutableStateOf("7.0") }
    var progBenefits by remember { mutableStateOf("Konsultasi dokter, Perlindungan kesehatan, Bagi hasil 7% berkala") }
    var progIsAvailable by remember { mutableStateOf(true) }

    val pendingTrxCount = allTransactions.count { it.status == TransactionStatus.PENDING_PAYMENT || it.status == TransactionStatus.PAYMENT_VERIFIED }
    val pendingKycCount = allKycRequests.count { it.status == KycStatus.PENDING }

    Scaffold(
        topBar = {
            VantaraTopBar(
                title = "Admin Panel Vantara",
                subtitle = "PT. Vantara Medika Indonesia",
                showBackButton = true,
                onBackClick = { viewModel.navigateTo(AppScreen.LANDING) },
                currentRole = currentUser?.role,
                onProfileClick = { viewModel.navigateTo(AppScreen.PROFILE_SECURITY) }
            )
        },
        containerColor = BackgroundLight,
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Admin Banner & Quick Stats
            Surface(
                color = VantaraNavyDark,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Panel Manajemen Operasional",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Kelola program, transaksi pembayaran & verifikasi KYC",
                                color = TextSecondaryDark,
                                fontSize = 11.sp
                            )
                        }

                        Button(
                            onClick = { viewModel.logout() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("btn_admin_logout")
                        ) {
                            Icon(Icons.Default.ExitToApp, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Keluar", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 4 Metric Badges
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Total Dana", color = TextSecondaryDark, fontSize = 10.sp)
                                Text(
                                    text = VantaraRepository.formatCurrency(totalVolume ?: 0.0),
                                    color = VantaraGold,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Total Member", color = TextSecondaryDark, fontSize = 10.sp)
                                Text(
                                    text = "$totalUsersCount Pengguna",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = if (pendingTrxCount > 0) Color(0xFF7C2D12) else Color(0xFF1E293B)),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Pending Trx", color = TextSecondaryDark, fontSize = 10.sp)
                                Text(
                                    text = "$pendingTrxCount Transaksi",
                                    color = if (pendingTrxCount > 0) StatusPending else Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = if (pendingKycCount > 0) Color(0xFF1E3A8A) else Color(0xFF1E293B)),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Pending KYC", color = TextSecondaryDark, fontSize = 10.sp)
                                Text(
                                    text = "$pendingKycCount Verifikasi",
                                    color = if (pendingKycCount > 0) VantaraBlueAccent else Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Tab Selector
            ScrollableTabRow(
                selectedTabIndex = selectedTab.ordinal,
                containerColor = Color.White,
                contentColor = VantaraNavyPrimary,
                edgePadding = 12.dp
            ) {
                Tab(
                    selected = selectedTab == AdminTab.TRANSACTIONS,
                    onClick = { selectedTab = AdminTab.TRANSACTIONS },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Transaksi")
                            if (pendingTrxCount > 0) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Badge(containerColor = StatusPending) { Text("$pendingTrxCount") }
                            }
                        }
                    }
                )
                Tab(
                    selected = selectedTab == AdminTab.KYC_REQUESTS,
                    onClick = { selectedTab = AdminTab.KYC_REQUESTS },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("KYC Member")
                            if (pendingKycCount > 0) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Badge(containerColor = VantaraBlueAccent) { Text("$pendingKycCount") }
                            }
                        }
                    }
                )
                Tab(
                    selected = selectedTab == AdminTab.PROGRAMS,
                    onClick = { selectedTab = AdminTab.PROGRAMS },
                    text = { Text("Program (${allPrograms.size})") }
                )
                Tab(
                    selected = selectedTab == AdminTab.MEMBERS,
                    onClick = { selectedTab = AdminTab.MEMBERS },
                    text = { Text("Member (${allUsers.size})") }
                )
                Tab(
                    selected = selectedTab == AdminTab.AUDIT_LOGS,
                    onClick = { selectedTab = AdminTab.AUDIT_LOGS },
                    text = { Text("Audit Log") }
                )
            }

            // Tab Content
            when (selectedTab) {
                AdminTab.TRANSACTIONS -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            SectionHeader(
                                title = "Daftar Seluruh Transaksi",
                                subtitle = "Kelola pembayaran masuk dan status verifikasi deposit"
                            )
                        }

                        if (allTransactions.isEmpty()) {
                            item {
                                EmptyStateView(
                                    title = "Belum Ada Transaksi",
                                    description = "Transaksi yang dibuat oleh member akan muncul di sini."
                                )
                            }
                        } else {
                            items(allTransactions) { trx ->
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    elevation = CardDefaults.cardElevation(2.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = trx.transactionNumber,
                                                    color = VantaraNavyPrimary,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "Member: ${trx.userName} (ID: ${trx.userId})",
                                                    color = TextSecondaryLight,
                                                    fontSize = 11.sp
                                                )
                                            }
                                            TransactionStatusBadge(status = trx.status)
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))
                                        Divider(color = Color(0xFFF1F5F9))
                                        Spacer(modifier = Modifier.height(8.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text("Program", fontSize = 10.sp, color = TextSecondaryLight)
                                                Text(trx.programName ?: "-", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = VantaraNavyPrimary)
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text("Nominal", fontSize = 10.sp, color = TextSecondaryLight)
                                                Text(VantaraRepository.formatCurrency(trx.amount), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = StatusActive)
                                            }
                                        }

                                        if (!trx.proofNote.isNullOrBlank()) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Surface(
                                                color = Color(0xFFF8FAFC),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(modifier = Modifier.padding(8.dp)) {
                                                    Text("Bukti Pembayaran / Catatan Member:", fontSize = 10.sp, color = TextSecondaryLight, fontWeight = FontWeight.Bold)
                                                    Text(trx.proofNote, fontSize = 11.sp, color = TextPrimaryLight)
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    selectedTransactionToReview = trx
                                                    adminActionNote = trx.adminNote ?: ""
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.testTag("btn_review_trx_${trx.id}")
                                            ) {
                                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Update Status", fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                AdminTab.KYC_REQUESTS -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            SectionHeader(
                                title = "Verifikasi Dokumen KYC",
                                subtitle = "Verifikasi identitas KTP dan rekening bank member"
                            )
                        }

                        if (allKycRequests.isEmpty()) {
                            item {
                                EmptyStateView(
                                    title = "Tidak Ada Pengajuan KYC",
                                    description = "Pengajuan identitas member akan muncul di sini."
                                )
                            }
                        } else {
                            items(allKycRequests) { kyc ->
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    elevation = CardDefaults.cardElevation(2.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = kyc.userName,
                                                    color = VantaraNavyPrimary,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "Email: ${kyc.userEmail}",
                                                    color = TextSecondaryLight,
                                                    fontSize = 11.sp
                                                )
                                            }
                                            KycStatusBadge(status = kyc.status)
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))
                                        Divider(color = Color(0xFFF1F5F9))
                                        Spacer(modifier = Modifier.height(8.dp))

                                        Text("NIK KTP: ${kyc.nikKtp}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimaryLight)
                                        Text("Alamat: ${kyc.address}", fontSize = 11.sp, color = TextSecondaryLight)
                                        Text("Pekerjaan: ${kyc.occupation}", fontSize = 11.sp, color = TextSecondaryLight)
                                        Text("Rekening: ${kyc.bankName} - ${kyc.bankAccountNumber} a/n ${kyc.bankAccountHolder}", fontSize = 11.sp, color = VantaraNavyPrimary, fontWeight = FontWeight.Medium)

                                        Spacer(modifier = Modifier.height(10.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Button(
                                                onClick = {
                                                    viewModel.reviewKyc(kyc.id, KycStatus.VERIFIED, "Dokumen identitas valid.")
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = StatusActive),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("Approve KYC", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }

                                            OutlinedButton(
                                                onClick = {
                                                    selectedKycToReview = kyc
                                                    kycActionNote = ""
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("Tolak / Catatan", fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                AdminTab.PROGRAMS -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Katalog Program Investasi",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = VantaraNavyPrimary
                                    )
                                    Text(
                                        text = "Tambah, ubah imbal hasil & status ketersediaan",
                                        fontSize = 12.sp,
                                        color = TextSecondaryLight
                                    )
                                }

                                Button(
                                    onClick = {
                                        editingProgram = null
                                        progName = ""
                                        progCode = ""
                                        progTagline = ""
                                        progDesc = ""
                                        progMinAmount = "10000000"
                                        progPeriod = "12"
                                        progReturnRate = "12.0"
                                        progBenefits = "Layanan Proteksi, Konsultasi Berkala, Imbal Hasil Bulanan"
                                        progIsAvailable = true
                                        showProgramDialog = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = VantaraNavyPrimary),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.testTag("btn_add_program")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Tambah", fontSize = 12.sp)
                                }
                            }
                        }

                        items(allPrograms) { program ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = program.name,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = VantaraNavyPrimary
                                            )
                                            Text(
                                                text = "Kode: ${program.code} • Periode: ${program.periodMonths} Bln",
                                                fontSize = 11.sp,
                                                color = TextSecondaryLight
                                            )
                                        }
                                        Surface(
                                            color = if (program.isAvailable) StatusActive else Color(0xFF94A3B8),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = if (program.isAvailable) "AKTIF" else "NON-AKTIF",
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Modal: ${VantaraRepository.formatCurrency(program.minAmount)} s/d ${if (program.maxAmount != null) VantaraRepository.formatCurrency(program.maxAmount!!) else "Maks"} | Profit: ${program.profitPercent.toInt()}% / ${program.profitIntervalDays} Hari | ${program.periodWeeks} Minggu",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = VantaraGoldDark
                                    )
                                    Text(
                                        text = program.description,
                                        fontSize = 11.sp,
                                        color = TextSecondaryLight,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                editingProgram = program
                                                progName = program.name
                                                progCode = program.code
                                                progTagline = program.tagline
                                                progDesc = program.description
                                                progMinAmount = program.minAmount.toLong().toString()
                                                progMaxAmount = program.maxAmount?.toLong()?.toString() ?: ""
                                                progIntervalDays = program.profitIntervalDays.toString()
                                                progPeriodWeeks = program.periodWeeks.toString()
                                                progPeriod = program.periodMonths.toString()
                                                progReturnRate = program.profitPercent.toString()
                                                progBenefits = program.benefits
                                                progIsAvailable = program.isAvailable
                                                showProgramDialog = true
                                            },
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Edit", fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                AdminTab.MEMBERS -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            SectionHeader(
                                title = "Daftar Member & Pengguna",
                                subtitle = "Total $totalUsersCount akun terdaftar dalam sistem"
                            )
                        }

                        items(allUsers) { user ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(1.5.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(VantaraNavyPrimary.copy(alpha = 0.1f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = user.name.take(1).uppercase(),
                                                color = VantaraNavyPrimary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 16.sp
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = user.name,
                                                color = VantaraNavyPrimary,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${user.email} • ${user.phone}",
                                                color = TextSecondaryLight,
                                                fontSize = 11.sp
                                            )
                                            Text(
                                                text = "Ref Code: ${user.referralCode} | Saldo: ${VantaraRepository.formatCurrency(user.balance)}",
                                                color = VantaraGoldDark,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        KycStatusBadge(status = user.kycStatus)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = user.role.name,
                                            color = TextSecondaryLight,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                AdminTab.AUDIT_LOGS -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            SectionHeader(
                                title = "Catatan Audit Log Sistem",
                                subtitle = "Rekam jejak seluruh aktivitas keamanan dan operasional"
                            )
                        }

                        if (allAuditLogs.isEmpty()) {
                            item {
                                EmptyStateView(
                                    title = "Audit Log Bersih",
                                    description = "Aktivitas baru akan dicatat secara otomatis oleh sistem."
                                )
                            }
                        } else {
                            items(allAuditLogs) { log ->
                                Card(
                                    shape = RoundedCornerShape(10.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(VantaraGold)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${log.action} - ${log.details}",
                                                color = TextPrimaryLight,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(
                                                text = "Aktor: ${log.actorName} • IP: ${log.ipAddress} • ${VantaraRepository.formatDate(log.timestamp)}",
                                                color = TextSecondaryLight,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // REVIEW TRANSACTION DIALOG
    if (selectedTransactionToReview != null) {
        val trx = selectedTransactionToReview!!
        AlertDialog(
            onDismissRequest = { selectedTransactionToReview = null },
            title = { Text("Update Status Transaksi #${trx.transactionNumber}", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text("Member: ${trx.userName}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Program: ${trx.programName}", fontSize = 12.sp)
                    Text("Nominal: ${VantaraRepository.formatCurrency(trx.amount)}", fontWeight = FontWeight.Bold, color = StatusActive, fontSize = 13.sp)
                    Text("Bank: ${trx.paymentBank ?: "-"}", fontSize = 12.sp)
                    if (!trx.proofNote.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Bukti Member: ${trx.proofNote}", fontSize = 11.sp, color = TextSecondaryLight)
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = adminActionNote,
                        onValueChange = { adminActionNote = it },
                        label = { Text("Catatan Admin") },
                        placeholder = { Text("contoh: Pembayaran terverifikasi di rekening BCA") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Pilih Aksi:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.adminUpdateTransactionStatus(trx.id, TransactionStatus.ACTIVE, adminActionNote)
                                selectedTransactionToReview = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StatusActive),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Setujui (Aktif)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                viewModel.adminUpdateTransactionStatus(trx.id, TransactionStatus.REJECTED, adminActionNote)
                                selectedTransactionToReview = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StatusRejected),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Tolak", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { selectedTransactionToReview = null }) {
                    Text("Tutup")
                }
            }
        )
    }

    // REVIEW KYC REJECTION NOTE DIALOG
    if (selectedKycToReview != null) {
        val kyc = selectedKycToReview!!
        AlertDialog(
            onDismissRequest = { selectedKycToReview = null },
            title = { Text("Tolak Verifikasi KYC", fontWeight = FontWeight.Bold, fontSize = 15.sp) },
            text = {
                Column {
                    Text("Member: ${kyc.userName}", fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = kycActionNote,
                        onValueChange = { kycActionNote = it },
                        label = { Text("Alasan Penolakan") },
                        placeholder = { Text("contoh: Foto KTP buram, nama tidak sesuai") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.reviewKyc(kyc.id, KycStatus.REJECTED, kycActionNote)
                        selectedKycToReview = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusRejected)
                ) {
                    Text("Konfirmasi Penolakan")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedKycToReview = null }) {
                    Text("Batal")
                }
            }
        )
    }

    // ADD / EDIT PROGRAM DIALOG
    if (showProgramDialog) {
        AlertDialog(
            onDismissRequest = { showProgramDialog = false },
            title = {
                Text(
                    text = if (editingProgram == null) "Tambah Program Baru" else "Edit Program",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = progName,
                        onValueChange = { progName = it },
                        label = { Text("Nama Program") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = progCode,
                        onValueChange = { progCode = it },
                        label = { Text("Kode Program (e.g. VITAL_CARE)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = progTagline,
                        onValueChange = { progTagline = it },
                        label = { Text("Tagline Ringkas") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = progDesc,
                        onValueChange = { progDesc = it },
                        label = { Text("Deskripsi Lengkap") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = progMinAmount,
                            onValueChange = { progMinAmount = it },
                            label = { Text("Min Modal (Rp)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = progMaxAmount,
                            onValueChange = { progMaxAmount = it },
                            label = { Text("Maks Modal (Rp)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = progIntervalDays,
                            onValueChange = { progIntervalDays = it },
                            label = { Text("Interval (Hari)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = progPeriodWeeks,
                            onValueChange = { progPeriodWeeks = it },
                            label = { Text("Periode (Minggu)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = progBenefits,
                        onValueChange = { progBenefits = it },
                        label = { Text("Daftar Manfaat (pisahkan dengan koma)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = progIsAvailable,
                            onCheckedChange = { progIsAvailable = it }
                        )
                        Text("Status Program Tersedia / Aktif", fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val minAmt = progMinAmount.toDoubleOrNull() ?: 300000.0
                        val maxAmt = progMaxAmount.toDoubleOrNull() ?: (minAmt * 10)
                        val intervalDays = progIntervalDays.toIntOrNull() ?: 7
                        val periodWeeks = progPeriodWeeks.toIntOrNull() ?: 17

                        val programToSave = Program(
                            id = editingProgram?.id ?: 0,
                            code = progCode.ifBlank { "PROGRAM_${System.currentTimeMillis()}" },
                            name = progName.ifBlank { "Program Baru" },
                            tagline = progTagline.ifBlank { "Investasi & Kemitraan Medika" },
                            description = progDesc.ifBlank { "Program kemitraan PT. Vantara Medika Indonesia" },
                            minAmount = minAmt,
                            maxAmount = maxAmt,
                            profitPercent = 7.0,
                            profitIntervalDays = intervalDays,
                            periodWeeks = periodWeeks,
                            periodMonths = 4,
                            estimatedReturnRate = 7.0,
                            benefits = progBenefits,
                            terms = editingProgram?.terms ?: "1. Terikat kontrak program 17 minggu; 2. Pembagian profit 7% berkala; 3. Modal pokok kembali utuh.",
                            drawableName = editingProgram?.drawableName ?: "img_vital_care",
                            isAvailable = progIsAvailable
                        )
                        viewModel.saveProgram(programToSave)
                        showProgramDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VantaraNavyPrimary)
                ) {
                    Text("Simpan Program")
                }
            },
            dismissButton = {
                TextButton(onClick = { showProgramDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}
