package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.BackgroundLight
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.VantaraGold
import com.example.ui.theme.VantaraNavyPrimary
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.VantaraViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: VantaraViewModel = viewModel()
                VantaraApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun VantaraApp(
    viewModel: VantaraViewModel,
    modifier: Modifier = Modifier
) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val uiMessage by viewModel.uiMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Display SnackBar whenever uiMessage is emitted
    LaunchedEffect(uiMessage) {
        uiMessage?.let { msg ->
            snackbarHostState.showSnackbar(
                message = msg.text,
                duration = SnackbarDuration.Short
            )
            viewModel.clearMessage()
        }
    }

    // Hardware/System back button handling
    BackHandler(enabled = currentScreen != AppScreen.LANDING) {
        viewModel.navigateBack()
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(16.dp)
            ) { data ->
                val isError = uiMessage?.isError == true
                Snackbar(
                    snackbarData = data,
                    containerColor = if (isError) Color(0xFFEF4444) else VantaraNavyPrimary,
                    contentColor = Color.White,
                    actionColor = VantaraGold
                )
            }
        },
        containerColor = BackgroundLight,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "ScreenTransition"
            ) { targetScreen ->
                when (targetScreen) {
                    AppScreen.LANDING -> LandingScreen(viewModel = viewModel)
                    AppScreen.LOGIN -> AuthScreen(viewModel = viewModel, initialTabIsRegister = false)
                    AppScreen.REGISTER -> AuthScreen(viewModel = viewModel, initialTabIsRegister = true)
                    AppScreen.FORGOT_PASSWORD -> AuthScreen(viewModel = viewModel, initialTabIsRegister = false)
                    AppScreen.MEMBER_DASHBOARD -> MemberDashboardScreen(viewModel = viewModel)
                    AppScreen.PROGRAM_LIST -> ProgramListScreen(viewModel = viewModel)
                    AppScreen.PROGRAM_DETAIL -> ProgramDetailScreen(viewModel = viewModel)
                    AppScreen.PAYMENT_CHECKOUT -> PaymentScreen(viewModel = viewModel)
                    AppScreen.TRANSACTION_HISTORY -> TransactionHistoryScreen(viewModel = viewModel)
                    AppScreen.TRANSACTION_DETAIL -> TransactionDetailScreen(viewModel = viewModel)
                    AppScreen.REFERRAL_PROGRAM -> ReferralScreen(viewModel = viewModel)
                    AppScreen.NOTIFICATIONS -> NotificationScreen(viewModel = viewModel)
                    AppScreen.PROFILE_SECURITY -> ProfileSecurityScreen(viewModel = viewModel)
                    AppScreen.KYC_SUBMIT -> KycSubmitScreen(viewModel = viewModel)
                    AppScreen.ADMIN_DASHBOARD -> AdminDashboardScreen(viewModel = viewModel)
                    AppScreen.LEGAL_TERMS -> LegalTermsScreen(viewModel = viewModel)
                    AppScreen.LEGAL_PRIVACY -> LegalPrivacyScreen(viewModel = viewModel)
                    AppScreen.LEGAL_DISCLAIMER -> LegalDisclaimerScreen(viewModel = viewModel)
                }
            }
        }
    }
}

