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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TransactionStatus
import com.example.data.model.UserRole
import com.example.data.repository.VantaraRepository
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.VantaraViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberDashboardScreen(
    viewModel: VantaraViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val activeMembership by viewModel.userActiveMembership.collectAsState()
    val transactions by viewModel.userTransactions.collectAsState()
    val unreadNotifs by viewModel.unreadNotifCount.collectAsState()
    val context = LocalContext.current

    val user = currentUser ?: return

    var selectedFilter by remember { mutableStateOf<TransactionStatus?>(null) }

    Scaffold(
        topBar = {
            VantaraTopBar(
                title = "PT. Vantara Medika Indonesia",
                subtitle = "Dashboard Mitra",
                showBackButton = false,
                unreadNotifs = unreadNotifs,
                onNotifClick = { viewModel.navigateTo(AppScreen.NOTIFICATIONS) },
                onProfileClick = { viewModel.navigateTo(AppScreen.PROFILE_SECURITY) },
                currentRole = user.role
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = VantaraNavyDark,
                contentColor = Color.White,
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavigationBarItem(
                    selected = true,
                    onClick = { /* already here */ },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                    label = { Text("Dashboard", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = VantaraNavyDark,
                        selectedTextColor = VantaraGold,
                        indicatorColor = VantaraGold,
                        unselectedIconColor = Color(0xFF94A3B8),
                        unselectedTextColor = Color(0xFF94A3B8)
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { viewModel.navigateTo(AppScreen.PROGRAM_LIST) },
                    icon = { Icon(Icons.Default.CardMembership, contentDescription = "Program") },
                    label = { Text("Program", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        unselectedIconColor = Color(0xFF94A3B8),
                        unselectedTextColor = Color(0xFF94A3B8)
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { viewModel.navigateTo(AppScreen.TRANSACTION_HISTORY) },
                    icon = { Icon(Icons.Default.ReceiptLong, contentDescription = "Transaksi") },
                    label = { Text("Transaksi", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        unselectedIconColor = Color(0xFF94A3B8),
                        unselectedTextColor = Color(0xFF94A3B8)
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { viewModel.navigateTo(AppScreen.REFERRAL_PROGRAM) },
                    icon = { Icon(Icons.Default.People, contentDescription = "Referral") },
                    label = { Text("Referral", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        unselectedIconColor = Color(0xFF94A3B8),
                        unselectedTextColor = Color(0xFF94A3B8)
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { viewModel.navigateTo(AppScreen.PROFILE_SECURITY) },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profil") },
                    label = { Text("Profil", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        unselectedIconColor = Color(0xFF94A3B8),
                        unselectedTextColor = Color(0xFF94A3B8)
                    )
                )
            }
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
            // Welcome Header & KYC Status
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = VantaraNavyPrimary),
                    elevation = CardDefaults.cardElevation(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Selamat datang,",
                                    color = TextSecondaryDark,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = user.name,
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            KycStatusBadge(status = user.kycStatus)
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Divider(color = Color(0xFF2C3E67))
                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Total Saldo Akun",
                                    color = TextSecondaryDark,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = VantaraRepository.formatCurrency(user.balance),
                                    color = VantaraGoldLight,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Total Dana Tercatat",
                                    color = TextSecondaryDark,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = VantaraRepository.formatCurrency(user.totalInvested),
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Active Membership Banner
            item {
                if (activeMembership != null) {
                    val membership = activeMembership!!
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        elevation = CardDefaults.cardElevation(2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, VantaraGold.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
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
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                Brush.linearGradient(listOf(VantaraGold, VantaraGoldDark))
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.WorkspacePremium,
                                            contentDescription = null,
                                            tint = VantaraNavyDark,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Status Membership Aktif",
                                            color = TextSecondaryLight,
                                            fontSize = 11.sp
                                        )
                                        Text(
                                            text = membership.programName,
                                            color = VantaraNavyPrimary,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Surface(
                                    color = StatusActive,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "AKTIF",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Divider(color = Color(0xFFF1F5F9))
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Modal Kemitraan", color = TextSecondaryLight, fontSize = 11.sp)
                                    Text(
                                        VantaraRepository.formatCurrency(membership.principalAmount),
                                        color = VantaraNavyPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Column {
                                    Text("Bagi Hasil", color = TextSecondaryLight, fontSize = 11.sp)
                                    Text(
                                        "${membership.profitPercent.toInt()}% / ${membership.profitIntervalDays} Hari",
                                        color = StatusActive,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Kontrak (${membership.periodWeeks} Mgg)", color = TextSecondaryLight, fontSize = 11.sp)
                                    Text(
                                        VantaraRepository.formatDateOnly(membership.endDate),
                                        color = VantaraNavyPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Belum Ada Program Kemitraan Aktif",
                                    color = Color(0xFF78350F),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Pilih Vital Care Plan, Medical Care Plan, atau Premier Health Plan untuk mulai menikmati bagi hasil 7% berkala.",
                                    color = Color(0xFF92400E),
                                    fontSize = 11.sp
                                )
                            }
                            Button(
                                onClick = { viewModel.navigateTo(AppScreen.PROGRAM_LIST) },
                                colors = ButtonDefaults.buttonColors(containerColor = VantaraNavyPrimary),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Pilih", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // Quick Actions
            item {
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
                            text = "Aksi Cepat",
                            color = VantaraNavyPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            QuickActionItem(
                                icon = Icons.Default.AddCard,
                                label = "Pilih Program",
                                onClick = { viewModel.navigateTo(AppScreen.PROGRAM_LIST) }
                            )
                            QuickActionItem(
                                icon = Icons.Default.ReceiptLong,
                                label = "Riwayat",
                                onClick = { viewModel.navigateTo(AppScreen.TRANSACTION_HISTORY) }
                            )
                            QuickActionItem(
                                icon = Icons.Default.Share,
                                label = "Referral",
                                onClick = { viewModel.navigateTo(AppScreen.REFERRAL_PROGRAM) }
                            )
                            QuickActionItem(
                                icon = Icons.Default.VerifiedUser,
                                label = "KYC Identitas",
                                onClick = { viewModel.navigateTo(AppScreen.KYC_SUBMIT) }
                            )
                        }
                    }
                }
            }

            // Financial Summary Stats Grid
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        title = "Bonus Referral",
                        value = VantaraRepository.formatCurrency(user.totalBonus),
                        subtitle = "Komisi aktif",
                        icon = Icons.Default.CardGiftcard,
                        iconColor = VantaraGoldDark,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateTo(AppScreen.REFERRAL_PROGRAM) }
                    )
                    StatCard(
                        title = "Total Transaksi",
                        value = "${transactions.size} Mutasi",
                        subtitle = "${transactions.count { it.status == TransactionStatus.ACTIVE }} Aktif",
                        icon = Icons.Default.ReceiptLong,
                        iconColor = VantaraBlueAccent,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateTo(AppScreen.TRANSACTION_HISTORY) }
                    )
                }
            }

            // Growth Chart
            item {
                SimpleGrowthChart()
            }

            // Referral Promo Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = VantaraNavyPrimary),
                    elevation = CardDefaults.cardElevation(2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.People, contentDescription = null, tint = VantaraGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Program Referral Member", color = VantaraGoldLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Kode Anda: ${user.referralCode}",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Dapatkan komisi bonus 5% setiap rekan Anda mendaftar.",
                                color = TextSecondaryDark,
                                fontSize = 10.sp
                            )
                        }

                        Button(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Referral Code", user.referralCode)
                                clipboard.setPrimaryClip(clip)
                                viewModel.showMessage("Kode referral ${user.referralCode} disalin ke clipboard!")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = VantaraGold),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Salin Kode", color = VantaraNavyDark, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Recent Transactions
            item {
                SectionHeader(
                    title = "Transaksi Terbaru",
                    subtitle = "Aktivitas pembayaran dan penempatan dana Anda",
                    actionText = "Lihat Semua",
                    onActionClick = { viewModel.navigateTo(AppScreen.TRANSACTION_HISTORY) }
                )
            }

            if (transactions.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "Belum Ada Transaksi",
                        description = "Mulai dengan memilih program membership pertama Anda.",
                        actionText = "Pilih Program",
                        onActionClick = { viewModel.navigateTo(AppScreen.PROGRAM_LIST) }
                    )
                }
            } else {
                items(transactions.take(4)) { trx ->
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

@Composable
fun QuickActionItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(VantaraNavyPrimary.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = VantaraNavyPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            color = VantaraNavyPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
    }
}
