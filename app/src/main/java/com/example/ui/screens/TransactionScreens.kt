package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Transaction
import com.example.data.model.TransactionStatus
import com.example.data.repository.VantaraRepository
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.VantaraViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionHistoryScreen(
    viewModel: VantaraViewModel,
    modifier: Modifier = Modifier
) {
    val transactions by viewModel.userTransactions.collectAsState()
    var selectedStatus by remember { mutableStateOf<TransactionStatus?>(null) }

    val filteredTransactions = remember(transactions, selectedStatus) {
        if (selectedStatus == null) transactions else transactions.filter { it.status == selectedStatus }
    }

    Scaffold(
        topBar = {
            VantaraTopBar(
                title = "Riwayat Transaksi",
                subtitle = "Pencatatan Mutasi Pembayaran & Penempatan",
                showBackButton = true,
                onBackClick = { viewModel.navigateBack() }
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
            // Status Filter Chips
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedStatus == null,
                        onClick = { selectedStatus = null },
                        label = { Text("Semua (${transactions.size})", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VantaraNavyPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = selectedStatus == TransactionStatus.PENDING_PAYMENT,
                        onClick = { selectedStatus = TransactionStatus.PENDING_PAYMENT },
                        label = { Text("Menunggu", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StatusPending,
                            selectedLabelColor = Color.White
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = selectedStatus == TransactionStatus.PAYMENT_VERIFIED,
                        onClick = { selectedStatus = TransactionStatus.PAYMENT_VERIFIED },
                        label = { Text("Diverifikasi", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StatusVerified,
                            selectedLabelColor = Color.White
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = selectedStatus == TransactionStatus.ACTIVE,
                        onClick = { selectedStatus = TransactionStatus.ACTIVE },
                        label = { Text("Aktif", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StatusActive,
                            selectedLabelColor = Color.White
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = selectedStatus == TransactionStatus.COMPLETED,
                        onClick = { selectedStatus = TransactionStatus.COMPLETED },
                        label = { Text("Selesai", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StatusCompleted,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            if (filteredTransactions.isEmpty()) {
                EmptyStateView(
                    title = "Tidak Ada Transaksi",
                    description = "Tidak ditemukan transaksi dengan filter status yang dipilih.",
                    icon = Icons.Default.ReceiptLong
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredTransactions) { trx ->
                        TransactionItemCard(
                            transaction = trx,
                            onClick = {
                                viewModel.setSelectedTransaction(trx)
                                viewModel.navigateTo(AppScreen.TRANSACTION_DETAIL)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionDetailScreen(
    viewModel: VantaraViewModel,
    modifier: Modifier = Modifier
) {
    val transaction = viewModel.selectedTransaction.collectAsState().value ?: return
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var showUploadDialog by remember { mutableStateOf(false) }
    var uploadNote by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            VantaraTopBar(
                title = "Detail Transaksi",
                subtitle = transaction.transactionNumber,
                showBackButton = true,
                onBackClick = { viewModel.navigateBack() }
            )
        },
        containerColor = BackgroundLight,
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Main Summary Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TransactionStatusBadge(status = transaction.status)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = VantaraRepository.formatCurrency(transaction.amount),
                        color = VantaraNavyPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = transaction.programName ?: transaction.type.name.replace("_", " "),
                        color = TextSecondaryLight,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = Color(0xFFF1F5F9))
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Nomor Transaksi", fontSize = 12.sp, color = TextSecondaryLight)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(transaction.transactionNumber, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VantaraNavyPrimary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Salin",
                                tint = VantaraNavyPrimary,
                                modifier = Modifier
                                    .size(14.dp)
                                    .clickable {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        val clip = ClipData.newPlainText("Trx No", transaction.transactionNumber)
                                        clipboard.setPrimaryClip(clip)
                                        viewModel.showMessage("Nomor transaksi disalin!")
                                    }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Tanggal Dibuat", fontSize = 12.sp, color = TextSecondaryLight)
                        Text(VantaraRepository.formatDate(transaction.createdAt), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = VantaraNavyPrimary)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Metode / Bank", fontSize = 12.sp, color = TextSecondaryLight)
                        Text("Transfer Bank ${transaction.paymentBank}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = VantaraNavyPrimary)
                    }
                }
            }

            // Timeline Progress Tracking
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Status Alur Transaksi",
                        color = VantaraNavyPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    val isStep1Done = true
                    val isStep2Done = transaction.status != TransactionStatus.PENDING_PAYMENT
                    val isStep3Done = transaction.status == TransactionStatus.ACTIVE || transaction.status == TransactionStatus.COMPLETED

                    TimelineStep(
                        stepNumber = 1,
                        title = "Pesanan Dibuat",
                        desc = "Menunggu pembayaran transfer bank.",
                        isDone = isStep1Done,
                        isCurrent = transaction.status == TransactionStatus.PENDING_PAYMENT
                    )
                    TimelineStep(
                        stepNumber = 2,
                        title = "Verifikasi Pembayaran",
                        desc = "Tim operasional PT. Vantara memverifikasi bukti transfer.",
                        isDone = isStep2Done,
                        isCurrent = transaction.status == TransactionStatus.PAYMENT_VERIFIED
                    )
                    TimelineStep(
                        stepNumber = 3,
                        title = "Membership Aktif / Selesai",
                        desc = "Hak fasilitas dan imbal hasil program berjalan penuh.",
                        isDone = isStep3Done,
                        isCurrent = isStep3Done,
                        isLast = true
                    )
                }
            }

            // Bukti Pembayaran & Catatan Admin
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Informasi Tambahan",
                        color = VantaraNavyPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Text("Bukti Transfer:", fontSize = 11.sp, color = TextSecondaryLight)
                    Text(
                        text = transaction.proofNote ?: "Belum ada bukti pembayaran terlampir.",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = VantaraNavyPrimary
                    )

                    if (transaction.status == TransactionStatus.PENDING_PAYMENT) {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { showUploadDialog = true },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Unggah Bukti Transfer Sekarang", fontSize = 12.sp)
                        }
                    }

                    if (transaction.adminNote != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Divider(color = Color(0xFFF1F5F9))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Catatan Verifikator Admin:", fontSize = 11.sp, color = TextSecondaryLight)
                        Text(
                            text = transaction.adminNote,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = VantaraNavyPrimary
                        )
                    }
                }
            }
        }
    }

    if (showUploadDialog) {
        AlertDialog(
            onDismissRequest = { showUploadDialog = false },
            title = { Text("Unggah Bukti Transfer", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Masukkan catatan bukti pembayaran atau nomor referensi bank.", fontSize = 12.sp, color = TextSecondaryLight)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = uploadNote,
                        onValueChange = { uploadNote = it },
                        label = { Text("Catatan / Ref Bank") },
                        placeholder = { Text("Transfer BCA Ref #99281") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (uploadNote.isNotBlank()) {
                            viewModel.submitProof(transaction.id, uploadNote)
                            showUploadDialog = false
                        } else {
                            viewModel.showMessage("Harap isi catatan transfer.", isError = true)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VantaraNavyPrimary)
                ) {
                    Text("Kirim Bukti")
                }
            },
            dismissButton = {
                TextButton(onClick = { showUploadDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun TimelineStep(
    stepNumber: Int,
    title: String,
    desc: String,
    isDone: Boolean,
    isCurrent: Boolean,
    isLast: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isDone -> StatusActive
                            isCurrent -> VantaraGold
                            else -> Color(0xFFE2E8F0)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isDone) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                } else {
                    Text(stepNumber.toString(), color = if (isCurrent) VantaraNavyDark else TextSecondaryLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(36.dp)
                        .background(if (isDone) StatusActive else Color(0xFFE2E8F0))
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.padding(bottom = if (isLast) 0.dp else 12.dp)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDone || isCurrent) VantaraNavyPrimary else TextSecondaryLight
            )
            Text(
                text = desc,
                fontSize = 11.sp,
                color = TextSecondaryLight
            )
        }
    }
}
