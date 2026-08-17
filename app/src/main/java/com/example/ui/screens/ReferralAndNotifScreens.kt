package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.NotificationType
import com.example.data.repository.VantaraRepository
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatCard
import com.example.ui.components.VantaraTopBar
import com.example.ui.theme.*
import com.example.ui.viewmodel.VantaraViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReferralScreen(
    viewModel: VantaraViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val referrals by viewModel.userReferrals.collectAsState()
    val context = LocalContext.current

    val user = currentUser ?: return

    val totalEarned = referrals.filter { it.status == "PAID" }.sumOf { it.commissionAmount }
    val totalPending = referrals.filter { it.status != "PAID" }.sumOf { it.commissionAmount }

    Scaffold(
        topBar = {
            VantaraTopBar(
                title = "Program Referral & Kemitraan",
                subtitle = "Undang Member & Dapatkan Komisi",
                showBackButton = true,
                onBackClick = { viewModel.navigateBack() }
            )
        },
        containerColor = BackgroundLight,
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Referral Code Hero Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = VantaraNavyDark),
                    elevation = CardDefaults.cardElevation(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            color = VantaraGold.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "KODE REFERRAL ANDA",
                                color = VantaraGoldLight,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        // Large Referral Code Box
                        Surface(
                            color = Color(0xFF1E293B),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, VantaraGold.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clip = ClipData.newPlainText("Referral Code", user.referralCode)
                                    clipboard.setPrimaryClip(clip)
                                    viewModel.showMessage("Kode referral ${user.referralCode} disalin!")
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = user.referralCode,
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 2.sp
                                )
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Salin Kode",
                                    tint = VantaraGold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Bagikan kode unik di atas kepada rekan atau keluarga Anda. Dapatkan komisi 5% dari setiap pendaftaran program yang berhasil.",
                            color = TextSecondaryDark,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val shareText = "Ayo bergabung dengan program membership PT. Vantara Media Indonesia! Gunakan kode referral saya: ${user.referralCode} untuk proteksi & imbal hasil optimal."
                                val clip = ClipData.newPlainText("Share Link", shareText)
                                clipboard.setPrimaryClip(clip)
                                viewModel.showMessage("Pesan referral disalin! Siap dibagikan ke WhatsApp.")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = VantaraGold),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("btn_share_referral")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, tint = VantaraNavyDark, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Bagikan Tautan Undangan", color = VantaraNavyDark, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }

            // Stats Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        title = "Member Diundang",
                        value = "${referrals.size} Orang",
                        subtitle = "Total jaringan",
                        icon = Icons.Default.Group,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Komisi Dicairkan",
                        value = VantaraRepository.formatCurrency(totalEarned),
                        subtitle = "Masuk saldo",
                        icon = Icons.Default.Paid,
                        iconColor = StatusActive,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Commission Scheme Info
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Ketentuan Skema Komisi",
                            color = VantaraNavyPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "• Komisi sebesar 5% dari nilai penempatan program member baru.\n• Komisi otomatis tercatat setelah pembayaran diverifikasi admin.\n• Komisi dapat langsung ditarik ke rekening bank terdaftar.",
                            color = TextSecondaryLight,
                            fontSize = 11.sp,
                            lineHeight = 17.sp
                        )
                    }
                }
            }

            // Invited Member List
            item {
                SectionHeader(
                    title = "Daftar Member Terundang",
                    subtitle = "Riwayat teman yang bergabung menggunakan kode Anda"
                )
            }

            if (referrals.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "Belum Ada Member Terundang",
                        description = "Bagikan kode referral Anda sekarang untuk mulai mengumpulkan komisi bonus!",
                        icon = Icons.Default.PersonAdd
                    )
                }
            } else {
                items(referrals) { ref ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(VantaraNavyPrimary.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = ref.referredUserName.take(1).uppercase(),
                                        color = VantaraNavyPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = ref.referredUserName,
                                        color = VantaraNavyPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${ref.programName ?: "Menunggu Pembayaran"} • ${VantaraRepository.formatDateOnly(ref.createdAt)}",
                                        color = TextSecondaryLight,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = VantaraRepository.formatCurrency(ref.commissionAmount),
                                    color = StatusActive,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                val isPaid = ref.status == "PAID"
                                Surface(
                                    color = if (isPaid) StatusCompleted else StatusPending,
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = if (isPaid) "Dibayarkan" else "Tertunda",
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    viewModel: VantaraViewModel,
    modifier: Modifier = Modifier
) {
    val notifications by viewModel.userNotifications.collectAsState()

    Scaffold(
        topBar = {
            VantaraTopBar(
                title = "Notifikasi",
                subtitle = "Pemberitahuan Akun & Transaksi",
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
            if (notifications.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { viewModel.markAllNotifsRead() }) {
                        Icon(Icons.Default.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp), tint = VantaraGoldDark)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tandai Semua Dibaca", fontSize = 12.sp, color = VantaraGoldDark, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (notifications.isEmpty()) {
                EmptyStateView(
                    title = "Tidak Ada Notifikasi",
                    description = "Semua info penting dan update transaksi akan muncul di sini.",
                    icon = Icons.Default.NotificationsNone
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(notifications) { notif ->
                        val icon = when (notif.type) {
                            NotificationType.PAYMENT_RECEIVED -> Icons.Default.CheckCircle
                            NotificationType.STATUS_CHANGE -> Icons.Default.Verified
                            NotificationType.REFERRAL_BONUS -> Icons.Default.CardGiftcard
                            NotificationType.PROGRAM_EXPIRY -> Icons.Default.Timer
                            NotificationType.REGISTRATION -> Icons.Default.Badge
                            NotificationType.ADMIN_ANNOUNCEMENT -> Icons.Default.Campaign
                            NotificationType.SECURITY_ALERT -> Icons.Default.Security
                        }

                        val iconColor = when (notif.type) {
                            NotificationType.PAYMENT_RECEIVED, NotificationType.STATUS_CHANGE -> StatusActive
                            NotificationType.REFERRAL_BONUS -> VantaraGoldDark
                            NotificationType.SECURITY_ALERT -> StatusRejected
                            else -> VantaraNavyPrimary
                        }

                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (notif.isRead) Color.White else Color(0xFFFEF3C7).copy(alpha = 0.4f)
                            ),
                            elevation = CardDefaults.cardElevation(1.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (!notif.isRead) Modifier.border(1.dp, VantaraGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    else Modifier
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(iconColor.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = iconColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = notif.title,
                                            color = VantaraNavyPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (!notif.isRead) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(StatusRejected)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = notif.message,
                                        color = TextSecondaryLight,
                                        fontSize = 11.sp,
                                        lineHeight = 16.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = VantaraRepository.formatDate(notif.createdAt),
                                        color = Color(0xFF94A3B8),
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
