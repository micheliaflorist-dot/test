package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.VantaraRepository
import com.example.ui.components.VantaraTopBar
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.VantaraViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    viewModel: VantaraViewModel,
    modifier: Modifier = Modifier
) {
    val program = viewModel.selectedProgram.collectAsState().value ?: return
    val context = LocalContext.current

    var selectedBank by remember { mutableStateOf("BCA") }
    var proofNote by remember { mutableStateOf("") }
    var hasSimulatedPhoto by remember { mutableStateOf(false) }

    val amount = program.minAmount
    val uniqueCode = (100..999).random()
    val totalTransfer = amount + uniqueCode

    val bankAccounts = mapOf(
        "BCA" to ("8830 1928 3721" to "PT. Vantara Medika Indonesia"),
        "Mandiri" to ("1370 0293 8472 1" to "PT. Vantara Medika Indonesia"),
        "BRI" to ("0412 0100 2938 502" to "PT. Vantara Medika Indonesia"),
        "BNI" to ("0281 9283 7461" to "PT. Vantara Medika Indonesia")
    )

    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            VantaraTopBar(
                title = "Pembayaran Membership",
                subtitle = program.name,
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
                            viewModel.checkoutProgram(
                                program = program,
                                amount = totalTransfer,
                                bank = selectedBank,
                                proofNote = if (hasSimulatedPhoto || proofNote.isNotBlank()) "Bukti: ${if (proofNote.isNotBlank()) proofNote else "Foto Transfer Valid"}" else null
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VantaraNavyPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("btn_confirm_payment_order")
                    ) {
                        Text(
                            text = "Konfirmasi & Lakukan Pembayaran",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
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
            // Program Order Summary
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
                        text = "Ringkasan Pemesanan",
                        color = VantaraNavyPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Program Dipilih", color = TextSecondaryLight, fontSize = 12.sp)
                        Text(program.name, fontWeight = FontWeight.Bold, color = VantaraNavyPrimary, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Periode Kontrak", color = TextSecondaryLight, fontSize = 12.sp)
                        Text("${program.periodWeeks} Minggu (119 Hari)", fontWeight = FontWeight.Bold, color = VantaraNavyPrimary, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Bagi Hasil Profit", color = TextSecondaryLight, fontSize = 12.sp)
                        Text("${program.profitPercent.toInt()}% / ${program.profitIntervalDays} Hari", fontWeight = FontWeight.Bold, color = StatusActive, fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Divider(color = Color(0xFFF1F5F9))
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Total Transfer Wajib", fontWeight = FontWeight.Bold, color = VantaraNavyPrimary, fontSize = 13.sp)
                        Text(
                            text = VantaraRepository.formatCurrency(totalTransfer),
                            fontWeight = FontWeight.ExtraBold,
                            color = VantaraGoldDark,
                            fontSize = 17.sp
                        )
                    }
                }
            }

            // Bank Selection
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
                        text = "Pilih Bank Tujuan Transfer",
                        color = VantaraNavyPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    val banks = listOf("BCA", "Mandiri", "BRI", "BNI")
                    banks.forEach { bank ->
                        val isSelected = selectedBank == bank
                        val accountInfo = bankAccounts[bank] ?: ("-" to "-")

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) Color(0xFFFEF3C7) else Color(0xFFF8FAFC),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) VantaraGold else Color(0xFFE2E8F0)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable { selectedBank = bank }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { selectedBank = bank },
                                        colors = RadioButtonDefaults.colors(selectedColor = VantaraGoldDark)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(
                                            text = "Bank $bank (Rekening Resmi)",
                                            fontWeight = FontWeight.Bold,
                                            color = VantaraNavyPrimary,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = "${accountInfo.first} a/n ${accountInfo.second}",
                                            color = TextSecondaryLight,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        val clip = ClipData.newPlainText("No Rekening", accountInfo.first.replace(" ", ""))
                                        clipboard.setPrimaryClip(clip)
                                        viewModel.showMessage("Nomor rekening Bank $bank disalin!")
                                    }
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Salin", tint = VantaraNavyPrimary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Payment Instructions
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = VantaraNavyPrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Petunjuk Pembayaran",
                            color = VantaraNavyPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "1. Transfer persis sampai digit terakhir untuk mempermudah verifikasi sistem.\n2. Simpan struk / tangkapan layar bukti transfer.\n3. Unggah bukti pembayaran atau masukkan referensi transfer di bawah.",
                        color = TextSecondaryLight,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            }

            // Upload Proof Section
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
                        text = "Unggah Bukti Transfer (Opsional / Bisa Menyusul)",
                        color = VantaraNavyPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (hasSimulatedPhoto) Color(0xFFECFDF5) else Color(0xFFF8FAFC),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (hasSimulatedPhoto) StatusActive else Color(0xFFCBD5E1)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                hasSimulatedPhoto = !hasSimulatedPhoto
                                if (hasSimulatedPhoto) {
                                    viewModel.showMessage("Foto bukti transfer berhasil dipilih.")
                                }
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
                                imageVector = if (hasSimulatedPhoto) Icons.Default.CheckCircle else Icons.Default.AddPhotoAlternate,
                                contentDescription = null,
                                tint = if (hasSimulatedPhoto) StatusActive else VantaraNavyPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (hasSimulatedPhoto) "Bukti Transfer Terlampir (bukti_transfer.jpg)" else "Pilih Foto / Screenshot Bukti Transfer",
                                color = if (hasSimulatedPhoto) StatusActive else VantaraNavyPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = proofNote,
                        onValueChange = { proofNote = it },
                        label = { Text("Catatan / Nomor Referensi Transfer") },
                        placeholder = { Text("contoh: Transfer m-Banking BCA #Ref123456") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }
        }
    }
}
