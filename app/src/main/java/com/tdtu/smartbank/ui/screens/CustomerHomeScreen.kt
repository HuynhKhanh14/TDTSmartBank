package com.tdtu.smartbank.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tdtu.smartbank.data.local.entity.BankAccountEntity
import com.tdtu.smartbank.data.model.AccountType
import com.tdtu.smartbank.ui.components.SmartOutlinedTextField
import com.tdtu.smartbank.ui.navigation.Screen
import com.tdtu.smartbank.ui.theme.EmeraldAccent
import com.tdtu.smartbank.ui.theme.NavyPrimary
import com.tdtu.smartbank.ui.viewmodel.BankViewModel
import com.tdtu.smartbank.utils.LocalAppStrings

@Composable
fun CustomerHomeScreen(
    vm: BankViewModel,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {
    val strings = LocalAppStrings.current
    val language by vm.language.collectAsState()
    val user by vm.currentUser.collectAsState()
    val accounts by vm.accounts.collectAsState()
    val transactions by vm.transactions.collectAsState()

    var showEditProfile by remember { mutableStateOf(false) }
    var showEkycScanner by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.welcomeBack,
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            text = user?.fullName ?: "Customer",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = if (user?.ekycVerified == true) strings.ekycVerified else strings.ekycPending,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (user?.ekycVerified == true) EmeraldAccent else MaterialTheme.colorScheme.error
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { vm.toggleLanguage() },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(language.label, maxLines = 1, softWrap = false)
                        }
                        OutlinedButton(
                            onClick = onLogout,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = strings.signOut,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.signOut, maxLines = 1, softWrap = false)
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showEditProfile = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(strings.editData)
                    }
                    if (user?.ekycVerified != true) {
                        Button(
                            onClick = { showEkycScanner = true },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent)
                        ) {
                            Text(strings.ekycBtn)
                        }
                    }
                }
            }
        }

        items(accounts) { account ->
            AccountSummaryCard(
                account = account,
                onToggleMortgageSchedule = { vm.toggleMortgageSchedule(account.id) }
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onNavigate(Screen.Accounts.route) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                ) {
                    Text(strings.transferAndTopUp)
                }
                OutlinedButton(
                    onClick = { onNavigate(Screen.Utilities.route) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(strings.payBills)
                }
            }
        }

        item {
            Text(strings.recentTransactions, style = MaterialTheme.typography.titleMedium)
        }

        items(transactions.take(5)) { tx ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tx.counterpartyName, fontWeight = FontWeight.SemiBold)
                        Text(
                            "${strings.transactionTypeLabel(tx.type)} · ${strings.gatewayLabel(tx.gateway)}",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    Text(
                        text = "${"%,.0f".format(tx.amountVnd)} VND",
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary
                    )
                }
            }
        }
    }

    if (showEditProfile && user != null) {
        var name by remember { mutableStateOf(user!!.fullName) }
        var phone by remember { mutableStateOf(user!!.phone) }
        var address by remember { mutableStateOf(user!!.address) }

        AlertDialog(
            onDismissRequest = { showEditProfile = false },
            title = { Text(strings.updateProfileTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SmartOutlinedTextField(value = name, onValueChange = { name = it }, labelText = strings.fullNameLabel, modifier = Modifier.fillMaxWidth())
                    SmartOutlinedTextField(value = phone, onValueChange = { phone = it }, labelText = strings.phoneLabel, keyboardType = KeyboardType.Phone, modifier = Modifier.fillMaxWidth())
                    SmartOutlinedTextField(value = address, onValueChange = { address = it }, labelText = strings.addressLabel, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    vm.updateProfile(name, phone, address)
                    showEditProfile = false
                }) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfile = false }) { Text(strings.cancel) }
            }
        )
    }

    if (showEkycScanner && user != null) {
        EkycFaceCaptureDialog(
            onCaptured = { path ->
                vm.registerEkycFace(user!!.id, path)
                showEkycScanner = false
            },
            onDismiss = { showEkycScanner = false }
        )
    }
}

@Composable
fun AccountSummaryCard(
    account: BankAccountEntity,
    onToggleMortgageSchedule: () -> Unit
) {
    val strings = LocalAppStrings.current
    val bgColor = when (account.type) {
        AccountType.CHECKING -> NavyPrimary
        AccountType.SAVING -> EmeraldAccent
        AccountType.MORTGAGE -> Color(0xFF1E293B)
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(strings.accountTypeLabel(account.type), color = Color.White.copy(alpha = 0.85f))
                Text(account.accountNumber, color = Color.White.copy(alpha = 0.85f))
            }
            Spacer(modifier = Modifier.height(10.dp))

            when (account.type) {
                AccountType.CHECKING -> {
                    Text(
                        text = "${"%,.0f".format(account.balanceVnd)} VND",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Text(strings.availableBalance, color = Color.White.copy(alpha = 0.75f))
                }

                AccountType.SAVING -> {
                    Text(
                        text = "${"%,.0f".format(account.balanceVnd)} VND",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "${strings.profitRate}: ${account.annualProfitRatePercent}%",
                            color = Color.White
                        )
                        Text(
                            "${strings.monthlyProfit}: +${"%,.0f".format(account.monthlySavingProfit())} VND",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                AccountType.MORTGAGE -> {
                    Text(
                        text = "${"%,.0f".format(account.mortgageRemainingVnd)} VND",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Text(
                        "${strings.remainingLoan} (${account.mortgageTermMonths} ${strings.monthsShort} @ ${account.annualProfitRatePercent}%)",
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${strings.mortgageScheduleLabel(account.mortgageSchedule)}: ${"%,.0f".format(account.mortgageInstallmentAmount())} VND",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                        OutlinedButton(
                            onClick = onToggleMortgageSchedule,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                        ) {
                            Text(strings.switchSchedule)
                        }
                    }
                }
            }
        }
    }
}
