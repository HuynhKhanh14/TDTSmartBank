package com.tdtu.smartbank

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.tdtu.smartbank.data.model.UserRole
import com.tdtu.smartbank.ui.navigation.Screen
import com.tdtu.smartbank.ui.screens.AccountsAndTransferScreen
import com.tdtu.smartbank.ui.screens.AiChatbotScreen
import com.tdtu.smartbank.ui.screens.BranchMapScreen
import com.tdtu.smartbank.ui.screens.CustomerHomeScreen
import com.tdtu.smartbank.ui.screens.LoginAndEkycScreen
import com.tdtu.smartbank.ui.screens.OfficerDashboardScreen
import com.tdtu.smartbank.ui.screens.TwoFactorOtpDialog
import com.tdtu.smartbank.ui.screens.UtilitiesScreen
import com.tdtu.smartbank.ui.theme.TDTSmartBankTheme
import com.tdtu.smartbank.ui.viewmodel.BankViewModel
import com.tdtu.smartbank.utils.LocalAppStrings
import com.tdtu.smartbank.utils.stringsFor

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TDTSmartBankTheme {
                TDTSmartBankRoot()
            }
        }
    }
}

@Composable
fun TDTSmartBankRoot(vm: BankViewModel = viewModel()) {
    val navController = rememberNavController()
    val currentUser by vm.currentUser.collectAsState()
    val language by vm.language.collectAsState()
    val statusMessage by vm.statusMessage.collectAsState()
    val pending2fa by vm.pending2fa.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val strings = stringsFor(language)

    LaunchedEffect(statusMessage) {
        statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearStatus()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showCustomerBottomBar = currentUser?.role == UserRole.CUSTOMER &&
        currentRoute != Screen.Login.route

    CompositionLocalProvider(LocalAppStrings provides strings) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showCustomerBottomBar) {
                    NavigationBar {
                        val items = listOf(
                            Triple(Screen.Home, strings.navHome, Icons.Default.Home),
                            Triple(Screen.Accounts, strings.navAccounts, Icons.Default.AccountBalance),
                            Triple(Screen.Utilities, strings.navUtilities, Icons.Default.Apps),
                            Triple(Screen.Map, strings.navBranches, Icons.Default.LocationOn),
                            Triple(Screen.AiChat, strings.navAiChat, Icons.Default.ChatBubbleOutline)
                        )
                        items.forEach { (screen, label, icon) ->
                            NavigationBarItem(
                                selected = currentRoute == screen.route,
                                onClick = {
                                    navController.navigate(screen.route) {
                                        launchSingleTop = true
                                    }
                                },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }
        ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            NavHost(navController = navController, startDestination = Screen.Login.route) {
                composable(Screen.Login.route) {
                    LoginAndEkycScreen(
                        vm = vm,
                        onLoggedIn = { user ->
                            val dest = if (user.role == UserRole.OFFICER) Screen.Officer.route else Screen.Home.route
                            navController.navigate(dest) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        }
                    )
                }
                composable(Screen.Home.route) {
                    CustomerHomeScreen(
                        vm = vm,
                        onNavigate = { navController.navigate(it) },
                        onLogout = {
                            vm.logout()
                            navController.navigate(Screen.Login.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }
                composable(Screen.Accounts.route) {
                    AccountsAndTransferScreen(vm = vm)
                }
                composable(Screen.Utilities.route) {
                    UtilitiesScreen(vm = vm)
                }
                composable(Screen.Map.route) {
                    BranchMapScreen(vm = vm)
                }
                composable(Screen.AiChat.route) {
                    AiChatbotScreen(
                        vm = vm,
                        onDeepLinkNavigate = { deepLink ->
                            when {
                                deepLink.startsWith("utilities") -> navController.navigate(Screen.Utilities.route)
                                deepLink.startsWith("accounts") -> navController.navigate(Screen.Accounts.route)
                                deepLink == "map" -> navController.navigate(Screen.Map.route)
                                else -> navController.navigate(Screen.Home.route)
                            }
                        }
                    )
                }
                composable(Screen.Officer.route) {
                    OfficerDashboardScreen(
                        vm = vm,
                        onLogout = {
                            vm.logout()
                            navController.navigate(Screen.Login.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }
            }
        }
        }

        pending2fa?.let { action ->
            TwoFactorOtpDialog(
                action = action,
                userEkycVerified = currentUser?.ekycVerified == true,
                onDismiss = { vm.cancelPending2fa() },
                onResendOtp = { vm.resendPending2faOtp() },
                onConfirm = { otp, ekycPassed -> vm.confirmPending2fa(otp, ekycPassed) }
            )
        }
    }
}
