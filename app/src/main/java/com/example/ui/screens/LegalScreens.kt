package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.VantaraTopBar
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.VantaraViewModel

@Composable
fun LegalTermsScreen(
    viewModel: VantaraViewModel,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            VantaraTopBar(
                title = "Syarat & Ketentuan",
                subtitle = "PT. Vantara Medika Indonesia",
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
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "SYARAT DAN KETENTUAN KEANGGOTAAN",
                        color = VantaraNavyPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Terakhir diperbarui: 1 Januari 2026",
                        color = TextSecondaryLight,
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Divider(color = Color(0xFFF1F5F9))
                    Spacer(modifier = Modifier.height(14.dp))

                    LegalSectionItem(
                        number = "1. Definisi & Ketentuan Umum",
                        content = "PT. Vantara Medika Indonesia (\"Perusahaan\") mengoperasikan platform digital kemitraan program proteksi kesehatan dan investasi terkelola. Dengan mendaftar, Mitra menyetujui seluruh ketentuan yang tercantum dalam perjanjian ini."
                    )

                    LegalSectionItem(
                        number = "2. Kelayakan Anggota",
                        content = "Setiap Mitra wajib berusia minimal 18 tahun, memiliki KTP Indonesia atau paspor resmi, serta melengkapi verifikasi identitas (KYC) sebelum dapat melakukan penarikan imbal hasil."
                    )

                    LegalSectionItem(
                        number = "3. Mekanisme Program & Dana",
                        content = "Dana kemitraan disetorkan melalui rekening resmi Perusahaan. Imbal hasil berupa bagi hasil profit 7% didistribusikan berkala setiap 3-7 hari sesuai program (Vital Care Plan, Medical Care Plan, atau Premier Health Plan) dengan periode kontrak 17 minggu dan pengembalian modal pokok utuh di akhir periode."
                    )

                    LegalSectionItem(
                        number = "4. Hak dan Kewajiban",
                        content = "Mitra berhak atas transparansi laporan saldo, akses dashboard 24/7, serta penerimaan manfaat program kemitraan. Mitra wajib menjaga kerahasiaan kredensial akun dan dilarang menyalahgunakan program referral."
                    )

                    LegalSectionItem(
                        number = "5. Pengakhiran Kemitraan",
                        content = "Kemitraan berakhir pada saat berakhirnya periode kontrak 17 minggu atau atas kesepakatan tertulis dengan pengembalian dana pokok kemitraan utuh."
                    )
                }
            }
        }
    }
}

@Composable
fun LegalPrivacyScreen(
    viewModel: VantaraViewModel,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            VantaraTopBar(
                title = "Kebijakan Privasi",
                subtitle = "PT. Vantara Medika Indonesia",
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
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "KEBIJAKAN PRIVASI DAN PERLINDUNGAN DATA",
                        color = VantaraNavyPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Komitmen perlindungan data pribadi sesuai UU PDP No. 27 Tahun 2022",
                        color = TextSecondaryLight,
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Divider(color = Color(0xFFF1F5F9))
                    Spacer(modifier = Modifier.height(14.dp))

                    LegalSectionItem(
                        number = "1. Pengumpulan Data Pribadi",
                        content = "Kami mengumpulkan data yang Anda berikan saat pendaftaran dan verifikasi KYC, mencakup nama lengkap, NIK, alamat email, nomor telepon WhatsApp, dan nomor rekening bank."
                    )

                    LegalSectionItem(
                        number = "2. Penggunaan & Pemrosesan Data",
                        content = "Data pribadi hanya digunakan untuk verifikasi kemitraan, pemrosesan transaksi pembayaran, pengiriman notifikasi berkala, dan pelaporan keuangan resmi."
                    )

                    LegalSectionItem(
                        number = "3. Keamanan & Enkripsi",
                        content = "Seluruh data sensitif dan kata sandi dienkripsi menggunakan standar keamanan industri (SHA-256 dan TLS). Kami tidak pernah menjual atau membagikan data kepada pihak ketiga tanpa persetujuan Anda."
                    )

                    LegalSectionItem(
                        number = "4. Hak Akses Data",
                        content = "Anda berhak memperbarui, memperbaiki, atau meminta penghapusan data pribadi Anda dengan menghubungi Layanan Pelanggan kami."
                    )
                }
            }
        }
    }
}

@Composable
fun LegalDisclaimerScreen(
    viewModel: VantaraViewModel,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            VantaraTopBar(
                title = "Legalitas & Disclaimer",
                subtitle = "PT. Vantara Medika Indonesia",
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
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // Corporate Legal Info Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = VantaraNavyPrimary),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = VantaraGold, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "PT. VANTARA MEDIKA INDONESIA",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("NIB: 9120003418291 | SK Kemenkumham: AHU-0019283.AH.01.01.TAHUN 2024", color = VantaraGoldLight, fontSize = 11.sp)
                    Text("Bidang Usaha: Layanan Kesehatan, Aktivitas Keagenan & Kemitraan Medika", color = TextSecondaryDark, fontSize = 11.sp)
                    Text("Kantor Pusat: Gedung Vantara Medika Tower Lt. 18, Jl. Jend. Sudirman Kav. 52-53, Jakarta Selatan 12190", color = TextSecondaryDark, fontSize = 11.sp)
                    Text("Email: legal@vantaramedika.co.id | Kontak: (021) 5892-1000", color = TextSecondaryDark, fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Disclaimer Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "DISCLAIMER KEMITRAAN & INVESTASI",
                        color = StatusRejected,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "1. Kinerja dan imbal hasil historis tidak menjamin kinerja masa depan secara mutlak.",
                        color = TextPrimaryLight,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "2. Seluruh keputusan keikutsertaan program kemitraan merupakan pertimbangan mandiri oleh Mitra.",
                        color = TextPrimaryLight,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "3. Pastikan untuk selalu melakukan transfer dana hanya ke rekening resmi tertera atas nama PT. Vantara Medika Indonesia.",
                        color = TextPrimaryLight,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun LegalSectionItem(number: String, content: String) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            text = number,
            color = VantaraNavyPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = content,
            color = TextPrimaryLight,
            fontSize = 12.sp,
            lineHeight = 18.sp
        )
    }
}
