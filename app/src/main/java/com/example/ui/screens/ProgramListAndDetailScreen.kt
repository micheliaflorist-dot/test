package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Program
import com.example.data.repository.VantaraRepository
import com.example.ui.components.ProgramCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.VantaraTopBar
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.VantaraViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgramListScreen(
    viewModel: VantaraViewModel,
    modifier: Modifier = Modifier
) {
    val programs by viewModel.allPrograms.collectAsState()

    Scaffold(
        topBar = {
            VantaraTopBar(
                title = "Program Kemitraan",
                subtitle = "Pilihan Program Kemitraan Kesehatan & Imbal Hasil Berkala",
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = VantaraNavyPrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Pilih Solusi Kemitraan Terbaik Anda",
                            color = VantaraGoldLight,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Program Kemitraan PT. Vantara Medika Indonesia",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "3 Pilihan program kemitraan periode 17 minggu dengan pembagian profit 7% berkala (3 - 7 hari) dan pengembalian modal pokok utuh di akhir periode.",
                            color = TextSecondaryDark,
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            items(programs) { program ->
                ProgramCard(
                    program = program,
                    onSelect = {
                        viewModel.setSelectedProgram(it)
                        viewModel.navigateTo(AppScreen.PROGRAM_DETAIL)
                    }
                )
            }
        }
    }
}

@Composable
fun ProgramDetailScreen(
    viewModel: VantaraViewModel,
    modifier: Modifier = Modifier
) {
    val program = viewModel.selectedProgram.collectAsState().value ?: return
    val currentUser by viewModel.currentUser.collectAsState()

    var customAmountText by remember { mutableStateOf(program.minAmount.toLong().toString()) }
    val enteredAmount = customAmountText.toDoubleOrNull() ?: program.minAmount

    val isPremier = program.code.contains("PREMIER", ignoreCase = true)
    val isMedical = program.code.contains("MEDICAL", ignoreCase = true)

    val imageRes = when {
        program.drawableName.contains("premier") || isPremier -> R.drawable.img_premier_care
        program.drawableName.contains("medical") || isMedical -> R.drawable.img_medical_care
        else -> R.drawable.img_vital_care
    }

    // Profit Calculator calculations for 17 weeks & 7% interval
    val totalCycles = program.getTotalPayoutCycles()
    val profitPerCycle = enteredAmount * (program.profitPercent / 100.0)
    val totalProfit = profitPerCycle * totalCycles
    val totalReturnWithPrincipal = enteredAmount + totalProfit

    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            VantaraTopBar(
                title = program.name,
                subtitle = "Detail & Syarat Program Kemitraan",
                showBackButton = true,
                onBackClick = { viewModel.navigateBack() }
            )
        },
        bottomBar = {
            Surface(
                color = Color.White,
                shadowElevation = 12.dp,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Modal Kemitraan", fontSize = 11.sp, color = TextSecondaryLight)
                        Text(
                            text = VantaraRepository.formatCurrency(enteredAmount),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = VantaraNavyPrimary
                        )
                    }

                    Button(
                        onClick = {
                            if (currentUser == null) {
                                viewModel.showMessage("Silakan login atau daftar akun terlebih dahulu untuk melanjutkan.")
                                viewModel.navigateTo(AppScreen.LOGIN)
                            } else {
                                viewModel.navigateTo(AppScreen.PAYMENT_CHECKOUT)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isPremier) VantaraGold else VantaraNavyPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("btn_checkout_program")
                    ) {
                        Text(
                            text = "Pilih Program Ini",
                            color = if (isPremier) VantaraNavyDark else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = if (isPremier) VantaraNavyDark else Color.White,
                            modifier = Modifier.size(16.dp)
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
        ) {
            // Hero Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = program.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, VantaraNavyDark.copy(alpha = 0.9f))
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Surface(
                        color = if (isPremier) VantaraGold else VantaraBlueAccent,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = program.code.replace("_", " "),
                            color = if (isPremier) VantaraNavyDark else Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = program.name,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = program.tagline,
                        color = VantaraGoldLight,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Key Summary Grid
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Rentang Modal", color = TextSecondaryLight, fontSize = 11.sp)
                            Text(
                                if (program.maxAmount != null) "${VantaraRepository.formatCurrency(program.minAmount)} -\n${VantaraRepository.formatCurrency(program.maxAmount!!)}"
                                else "Mulai ${VantaraRepository.formatCurrency(program.minAmount)}",
                                color = VantaraNavyPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column {
                            Text("Periode Kontrak", color = TextSecondaryLight, fontSize = 11.sp)
                            Text(
                                "${program.periodWeeks} Minggu\n(119 Hari)",
                                color = VantaraNavyPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Bagi Hasil Profit", color = TextSecondaryLight, fontSize = 11.sp)
                            Text(
                                "${program.profitPercent.toInt()}% / ${program.profitIntervalDays} Hari\n(${totalCycles}x Pencairan)",
                                color = StatusActive,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Description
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
                            text = "Tentang Program",
                            color = VantaraNavyPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = program.description,
                            color = TextSecondaryLight,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                }

                // Interactive Simulator / Profit Calculator
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    elevation = CardDefaults.cardElevation(2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Calculate, contentDescription = null, tint = VantaraGoldDark, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Kalkulator Bagi Hasil Kemitraan",
                                color = VantaraNavyPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = customAmountText,
                            onValueChange = { customAmountText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Nominal Modal Kemitraan (Rp)") },
                            supportingText = {
                                Text(
                                    text = if (program.maxAmount != null) "Min: ${VantaraRepository.formatCurrency(program.minAmount)} s/d ${VantaraRepository.formatCurrency(program.maxAmount!!)}"
                                    else "Min: ${VantaraRepository.formatCurrency(program.minAmount)}",
                                    fontSize = 11.sp,
                                    color = TextSecondaryLight
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Profit per ${program.profitIntervalDays} Hari (${program.profitPercent.toInt()}%)", fontSize = 11.sp, color = TextSecondaryLight)
                                Text(
                                    text = VantaraRepository.formatCurrency(profitPerCycle),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = StatusActive
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Jumlah Siklus Pencairan", fontSize = 11.sp, color = TextSecondaryLight)
                                Text(
                                    text = "${totalCycles} kali",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = VantaraNavyPrimary
                                )
                            }
                            Divider(color = Color(0xFFE2E8F0))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Total Bagi Hasil (${program.periodWeeks} Minggu)", fontSize = 12.sp, color = TextSecondaryLight, fontWeight = FontWeight.Medium)
                                Text(
                                    text = VantaraRepository.formatCurrency(totalProfit),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = StatusActive
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Total Pengembalian + Pokok", fontSize = 12.sp, color = VantaraNavyPrimary, fontWeight = FontWeight.Bold)
                                Text(
                                    text = VantaraRepository.formatCurrency(totalReturnWithPrincipal),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = VantaraNavyPrimary
                                )
                            }
                        }
                    }
                }

                // Full Benefits List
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
                            text = "Daftar Manfaat & Fasilitas Mitra",
                            color = VantaraNavyPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        program.getBenefitsList().forEach { benefit ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = if (isPremier) VantaraGold else StatusActive,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .padding(top = 2.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = benefit,
                                    color = TextPrimaryLight,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }
                }

                // Terms and Conditions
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
                            text = "Syarat & Ketentuan Khusus",
                            color = VantaraNavyPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        program.getTermsList().forEach { term ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(VantaraNavyPrimary)
                                        .align(Alignment.CenterVertically)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = term,
                                    color = TextSecondaryLight,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
