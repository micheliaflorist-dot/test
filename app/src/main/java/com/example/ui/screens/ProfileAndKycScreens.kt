package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.KycStatus
import com.example.data.model.UserRole
import com.example.data.repository.VantaraRepository
import com.example.ui.components.KycStatusBadge
import com.example.ui.components.VantaraTopBar
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.VantaraViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSecurityScreen(
    viewModel: VantaraViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val userKyc by viewModel.userKyc.collectAsState()
    val scrollState = rememberScrollState()

    val user = currentUser ?: return

    var showLogoutDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            VantaraTopBar(
                title = "Profil & Keamanan Akun",
                subtitle = "PT. Vantara Media Indonesia",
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
            // Profile Card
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
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .clip(CircleShape)
                            .background(VantaraNavyPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = user.name.take(1).uppercase(),
                            color = VantaraGold,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = user.name,
                        color = VantaraNavyPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = user.email,
                        color = TextSecondaryLight,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "No. HP: ${user.phone}",
                        color = TextSecondaryLight,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    KycStatusBadge(status = user.kycStatus)
                }
            }

            // KYC Verification Action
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = VantaraNavyPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Verifikasi Identitas (KYC)",
                                color = VantaraNavyPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        KycStatusBadge(status = user.kycStatus)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = when (user.kycStatus) {
                            KycStatus.NOT_SUBMITTED -> "Verifikasi data identitas (KTP) dan rekening bank Anda untuk membuka limit penuh penarikan dana."
                            KycStatus.PENDING -> "Dokumen KYC Anda sedang dalam peninjauan oleh tim kepatuhan hukum PT. Vantara Media Indonesia."
                            KycStatus.VERIFIED -> "Akun Anda telah terverifikasi secara penuh sesuai regulasi kepatuhan finansial."
                            KycStatus.REJECTED -> "Pengajuan KYC ditolak. Silakan ajukan ulang dengan foto identitas yang lebih jelas."
                        },
                        color = TextSecondaryLight,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )

                    if (user.kycStatus == KycStatus.NOT_SUBMITTED || user.kycStatus == KycStatus.REJECTED) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.navigateTo(AppScreen.KYC_SUBMIT) },
                            colors = ButtonDefaults.buttonColors(containerColor = VantaraNavyPrimary),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Ajukan Verifikasi KYC", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Security Controls (2FA, Sessions)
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
                        text = "Pengaturan Keamanan",
                        color = VantaraNavyPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // 2FA Switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Autentikasi 2 Faktor (2FA)",
                                fontWeight = FontWeight.SemiBold,
                                color = VantaraNavyPrimary,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "Minta kode OTP verifikasi setiap login dari perangkat baru.",
                                color = TextSecondaryLight,
                                fontSize = 11.sp
                            )
                        }
                        Switch(
                            checked = user.twoFactorEnabled,
                            onCheckedChange = { viewModel.toggleTwoFactor(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = VantaraNavyPrimary
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Divider(color = Color(0xFFF1F5F9))
                    Spacer(modifier = Modifier.height(10.dp))

                    // Active Sessions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Manajemen Sesi Login",
                                fontWeight = FontWeight.SemiBold,
                                color = VantaraNavyPrimary,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "Sesi aktif: Android App (Perangkat Ini)",
                                color = TextSecondaryLight,
                                fontSize = 11.sp
                            )
                        }

                        OutlinedButton(
                            onClick = { viewModel.logoutAllSessions() },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Logout Sesi Lain", fontSize = 11.sp)
                        }
                    }
                }
            }

            // Legal and Compliance Links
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
                        text = "Dokumen Legal & Kebijakan",
                        color = VantaraNavyPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    ListItem(
                        headlineContent = { Text("Syarat & Ketentuan Layanan", fontSize = 12.sp) },
                        trailingContent = { Icon(Icons.Default.ChevronRight, contentDescription = null) },
                        modifier = Modifier.clickable { viewModel.navigateTo(AppScreen.LEGAL_TERMS) }
                    )
                    Divider(color = Color(0xFFF8FAFC))
                    ListItem(
                        headlineContent = { Text("Kebijakan Privasi Data", fontSize = 12.sp) },
                        trailingContent = { Icon(Icons.Default.ChevronRight, contentDescription = null) },
                        modifier = Modifier.clickable { viewModel.navigateTo(AppScreen.LEGAL_PRIVACY) }
                    )
                    Divider(color = Color(0xFFF8FAFC))
                    ListItem(
                        headlineContent = { Text("Disclaimer & Legalitas Perusahaan", fontSize = 12.sp) },
                        trailingContent = { Icon(Icons.Default.ChevronRight, contentDescription = null) },
                        modifier = Modifier.clickable { viewModel.navigateTo(AppScreen.LEGAL_DISCLAIMER) }
                    )
                }
            }

            // Logout Button
            Button(
                onClick = { showLogoutDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_logout")
            ) {
                Icon(Icons.Default.Logout, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Keluar dari Akun", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Konfirmasi Logout", fontWeight = FontWeight.Bold) },
            text = { Text("Apakah Anda yakin ingin keluar dari akun PT. Vantara Media Indonesia?", fontSize = 13.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.logout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text("Keluar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KycSubmitScreen(
    viewModel: VantaraViewModel,
    modifier: Modifier = Modifier
) {
    var nik by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var occupation by remember { mutableStateOf("") }
    var bankName by remember { mutableStateOf("BCA") }
    var accountNo by remember { mutableStateOf("") }
    var accountHolder by remember { mutableStateOf("") }
    var ktpUploaded by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            VantaraTopBar(
                title = "Pengajuan Verifikasi KYC",
                subtitle = "Standar Kepatuhan KTP & Rekening",
                showBackButton = true,
                onBackClick = { viewModel.navigateBack() }
            )
        },
        bottomBar = {
            Surface(
                color = Color.White,
                shadowElevation = 12.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Button(
                        onClick = {
                            if (nik.isBlank() || address.isBlank() || accountNo.isBlank() || accountHolder.isBlank()) {
                                viewModel.showMessage("Harap lengkapi semua kolom formulir KYC.", isError = true)
                            } else {
                                viewModel.submitKyc(
                                    nik = nik,
                                    address = address,
                                    occupation = occupation.ifBlank { "Wiraswasta / Karyawan" },
                                    bankName = bankName,
                                    accountNo = accountNo,
                                    accountHolder = accountHolder
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VantaraNavyPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_submit_kyc_form")
                    ) {
                        Text("Kirim Dokumen Verifikasi", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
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
                        text = "Data Identitas KTP",
                        color = VantaraNavyPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = nik,
                        onValueChange = { nik = it },
                        label = { Text("Nomor Induk Kependudukan (NIK 16 Digit)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Alamat Lengkap Sesuai KTP") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = occupation,
                        onValueChange = { occupation = it },
                        label = { Text("Pekerjaan") },
                        placeholder = { Text("contoh: Wiraswasta / Profesional") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }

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
                        text = "Rekening Bank Pencairan",
                        color = VantaraNavyPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = bankName,
                        onValueChange = { bankName = it },
                        label = { Text("Nama Bank") },
                        placeholder = { Text("BCA / Mandiri / BRI / BNI") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = accountNo,
                        onValueChange = { accountNo = it },
                        label = { Text("Nomor Rekening") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = accountHolder,
                        onValueChange = { accountHolder = it },
                        label = { Text("Nama Pemilik Rekening (Sesuai KTP)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }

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
                        text = "Foto E-KTP",
                        color = VantaraNavyPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (ktpUploaded) Color(0xFFECFDF5) else Color(0xFFF8FAFC),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (ktpUploaded) StatusActive else Color(0xFFCBD5E1)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                ktpUploaded = !ktpUploaded
                                if (ktpUploaded) viewModel.showMessage("Foto KTP berhasil dipilih.")
                            }
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (ktpUploaded) Icons.Default.CheckCircle else Icons.Default.CameraAlt,
                                contentDescription = null,
                                tint = if (ktpUploaded) StatusActive else VantaraNavyPrimary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (ktpUploaded) "Dokumen KTP Terlampir (ktp_valid.jpg)" else "Pilih Foto KTP Asli",
                                color = if (ktpUploaded) StatusActive else VantaraNavyPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}
