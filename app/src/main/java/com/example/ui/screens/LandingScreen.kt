package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Help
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Program
import com.example.data.model.UserRole
import com.example.data.repository.VantaraRepository
import com.example.ui.components.ProgramCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.VantaraTopBar
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.VantaraViewModel

@Composable
fun LandingScreen(
    viewModel: VantaraViewModel,
    modifier: Modifier = Modifier
) {
    val programs by viewModel.allPrograms.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    var selectedFaqIndex by remember { mutableStateOf<Int?>(null) }

    Scaffold(
        topBar = {
            VantaraTopBar(
                title = "PT. Vantara Medika Indonesia",
                subtitle = "Program Kemitraan Kesehatan & Imbal Hasil Berkala",
                showBackButton = false,
                currentRole = currentUser?.role,
                onProfileClick = {
                    if (currentUser != null) {
                        viewModel.navigateTo(if (currentUser?.role == UserRole.MEMBER) AppScreen.MEMBER_DASHBOARD else AppScreen.ADMIN_DASHBOARD)
                    } else {
                        viewModel.navigateTo(AppScreen.LOGIN)
                    }
                }
            )
        },
        containerColor = BackgroundLight,
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // Quick Navigation Bar
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(VantaraNavyPrimary)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = true,
                            onClick = {},
                            label = { Text("Home", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VantaraGold,
                                selectedLabelColor = VantaraNavyDark
                            )
                        )
                        FilterChip(
                            selected = false,
                            onClick = { viewModel.navigateTo(AppScreen.PROGRAM_LIST) },
                            label = { Text("Program", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                labelColor = Color.White
                            )
                        )
                        FilterChip(
                            selected = false,
                            onClick = { viewModel.navigateTo(AppScreen.LEGAL_DISCLAIMER) },
                            label = { Text("Legalitas", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                labelColor = Color.White
                            )
                        )
                    }

                    if (currentUser == null) {
                        Button(
                            onClick = { viewModel.navigateTo(AppScreen.LOGIN) },
                            colors = ButtonDefaults.buttonColors(containerColor = VantaraGold),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("btn_landing_login")
                        ) {
                            Text("Masuk", color = VantaraNavyDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = {
                                viewModel.navigateTo(if (currentUser?.role == UserRole.MEMBER) AppScreen.MEMBER_DASHBOARD else AppScreen.ADMIN_DASHBOARD)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = VantaraGold),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("btn_landing_dashboard")
                        ) {
                            Text("Dashboard", color = VantaraNavyDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Hero Section
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                ) {
                    androidx.compose.foundation.Image(
                        painter = painterResource(id = R.drawable.img_hero_banner),
                        contentDescription = "PT. Vantara Medika Indonesia",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        VantaraNavyDark.copy(alpha = 0.5f),
                                        VantaraNavyDark.copy(alpha = 0.95f)
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Surface(
                            color = VantaraGold.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(6.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, VantaraGold.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = "PT. VANTARA MEDIKA INDONESIA",
                                color = VantaraGoldLight,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Program Kemitraan Kesehatan & Imbal Hasil Berkala",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 26.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Dapatkan profit 7% berkala (3-7 hari) dan perlindungan medis terencana selama periode 17 minggu.",
                            color = TextSecondaryDark,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { viewModel.navigateTo(AppScreen.PROGRAM_LIST) },
                                colors = ButtonDefaults.buttonColors(containerColor = VantaraGold),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_hero_programs")
                            ) {
                                Text(
                                    text = "Lihat Program",
                                    color = VantaraNavyDark,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    if (currentUser == null) viewModel.navigateTo(AppScreen.REGISTER)
                                    else viewModel.navigateTo(AppScreen.MEMBER_DASHBOARD)
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_hero_register")
                            ) {
                                Text(
                                    text = if (currentUser == null) "Daftar Sekarang" else "Buka Akun",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Keunggulan / Value Proposition
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 20.dp)
                ) {
                    SectionHeader(
                        title = "Keunggulan Kemitraan",
                        subtitle = "Komitmen integritas, keamanan dana, dan fasilitas medis prima"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    val features = listOf(
                        Triple(Icons.Default.VerifiedUser, "Kemitraan Medis Terpercaya", "Dikelola PT. Vantara Medika Indonesia dengan tata kelola profesional dan terdaftar resmi."),
                        Triple(Icons.Default.Timer, "Bagi Hasil Profit 7% Berkala", "Distribusi profit 7% otomatis setiap 7 hari (Vital), 5 hari (Medical), atau 3 hari (Premier Health)."),
                        Triple(Icons.Default.AccountBalanceWallet, "Periode Jelas & Modal Utuh", "Periode kontrak kemitraan 17 minggu (119 hari) dengan pengembalian modal pokok utuh di akhir periode."),
                        Triple(Icons.Default.Dashboard, "Dashboard Monitoring Real-time", "Pantau mutasi pembagian profit, siklus pencairan, dan saldo kemitraan kapan saja."),
                        Triple(Icons.Default.Lock, "Sistem Keamanan Akun Terenkripsi", "Proteksi data berlapis dengan password hashing SHA-256 dan opsi 2FA.")
                    )

                    features.forEach { (icon, title, desc) ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(1.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(VantaraNavyPrimary.copy(alpha = 0.08f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = VantaraNavyPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = title,
                                        color = VantaraNavyPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = desc,
                                        color = TextSecondaryLight,
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3 Program Showcase
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    SectionHeader(
                        title = "Pilihan Program Kemitraan",
                        subtitle = "3 Pilihan paket kemitraan kesehatan periode 17 minggu",
                        actionText = "Lihat Semua",
                        onActionClick = { viewModel.navigateTo(AppScreen.PROGRAM_LIST) }
                    )
                }
            }

            items(programs) { program ->
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    ProgramCard(
                        program = program,
                        onSelect = {
                            viewModel.setSelectedProgram(it)
                            viewModel.navigateTo(AppScreen.PROGRAM_DETAIL)
                        }
                    )
                }
            }

            // Cara Kerja (4 Langkah Mudah)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 20.dp)
                ) {
                    SectionHeader(
                        title = "Cara Kerja Kemitraan",
                        subtitle = "4 langkah mudah untuk bergabung & menikmati profit berkala"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    val steps = listOf(
                        Pair("1", "Daftar Akun" to "Registrasi cepat menggunakan nama, email, dan nomor HP aktif Anda."),
                        Pair("2", "Pilih Paket Kemitraan" to "Pilih antara Vital Care Plan, Medical Care Plan, atau Premier Health Plan."),
                        Pair("3", "Setor Modal Kemitraan" to "Transfer dana ke rekening resmi PT. Vantara Medika Indonesia & unggah bukti."),
                        Pair("4", "Nikmati Profit Berkala" to "Terima profit 7% berkala (3-7 hari) selama 17 minggu dan pengembalian modal pokok di akhir periode.")
                    )

                    steps.forEach { (number, stepData) ->
                        val (stepTitle, stepDesc) = stepData
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(VantaraGold),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = number,
                                    color = VantaraNavyDark,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = stepTitle,
                                    color = VantaraNavyPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stepDesc,
                                    color = TextSecondaryLight,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                }
            }

            // FAQ Accordion Section
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    SectionHeader(
                        title = "Pertanyaan Umum (FAQ)",
                        subtitle = "Jawaban atas hal-hal yang sering ditanyakan mitra"
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    val faqs = listOf(
                        "Apa itu PT. Vantara Medika Indonesia?" to "PT. Vantara Medika Indonesia adalah perseroan pengelola program kemitraan kesehatan terpadu dan investasi terkelola berizin resmi di Indonesia.",
                        "Berapa minimal modal kemitraan?" to "Mulai dari Rp 300.000 (Vital Care Plan), Rp 5.000.000 (Medical Care Plan), dan Rp 25.000.000 (Premier Health Plan).",
                        "Bagaimana skema pembagian profit 7%?" to "Vital Care Plan membagikan profit 7% setiap 7 hari, Medical Care Plan setiap 5 hari, dan Premier Health Plan setiap 3 hari.",
                        "Berapa lama periode program kemitraan?" to "Seluruh program kemitraan berjalan selama periode 17 minggu (119 hari), dengan pengembalian modal pokok 100% di akhir periode kontrak.",
                        "Ke mana pembayaran disetorkan?" to "Pembayaran disetorkan hanya ke rekening resmi terdaftar atas nama PT. Vantara Medika Indonesia (BCA, Mandiri, BRI, BNI)."
                    )

                    faqs.forEachIndexed { index, (q, a) ->
                        val isExpanded = selectedFaqIndex == index
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(1.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    selectedFaqIndex = if (isExpanded) null else index
                                }
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = q,
                                        color = VantaraNavyPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = null,
                                        tint = VantaraGoldDark
                                    )
                                }
                                AnimatedVisibility(visible = isExpanded) {
                                    Column {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Divider(color = Color(0xFFF1F5F9))
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = a,
                                            color = TextSecondaryLight,
                                            fontSize = 12.sp,
                                            lineHeight = 17.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Footer
            item {
                Surface(
                    color = VantaraNavyDark,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(VantaraGold),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("V", color = VantaraNavyDark, fontWeight = FontWeight.Black, fontSize = 18.sp)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "PT. VANTARA MEDIKA INDONESIA",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Platform kemitraan kesehatan dan investasi terpercaya untuk masa depan finansial dan perlindungan medis yang lebih aman.",
                            color = TextSecondaryDark,
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                        Divider(color = Color(0xFF1E293B))
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Syarat & Ketentuan",
                                color = VantaraGoldLight,
                                fontSize = 11.sp,
                                modifier = Modifier.clickable { viewModel.navigateTo(AppScreen.LEGAL_TERMS) }
                            )
                            Text(
                                text = "Kebijakan Privasi",
                                color = VantaraGoldLight,
                                fontSize = 11.sp,
                                modifier = Modifier.clickable { viewModel.navigateTo(AppScreen.LEGAL_PRIVACY) }
                            )
                            Text(
                                text = "Disclaimer",
                                color = VantaraGoldLight,
                                fontSize = 11.sp,
                                modifier = Modifier.clickable { viewModel.navigateTo(AppScreen.LEGAL_DISCLAIMER) }
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "© 2026 PT. Vantara Medika Indonesia. Seluruh hak cipta dilindungi undang-undang.",
                            color = Color(0xFF64748B),
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
