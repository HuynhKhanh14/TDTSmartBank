package com.tdtu.smartbank.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tdtu.smartbank.data.model.AccountType
import com.tdtu.smartbank.data.model.PaymentGateway
import com.tdtu.smartbank.ui.components.SmartOutlinedTextField
import com.tdtu.smartbank.ui.theme.EmeraldAccent
import com.tdtu.smartbank.ui.theme.NavyPrimary
import com.tdtu.smartbank.ui.viewmodel.BankViewModel
import com.tdtu.smartbank.utils.LocalAppStrings

@Composable
fun AccountsAndTransferScreen(vm: BankViewModel) {
    val strings = LocalAppStrings.current
    val accounts by vm.accounts.collectAsState()
    val transactions by vm.transactions.collectAsState()

    val checkingAccount = accounts.firstOrNull { it.type == AccountType.CHECKING }
    val savingAccount = accounts.firstOrNull { it.type == AccountType.SAVING }
    var selectedAccountId by remember(accounts) {
        mutableStateOf(checkingAccount?.id ?: accounts.firstOrNull()?.id ?: 0L)
    }

    var targetBank by remember { mutableStateOf("Vietcombank") }
    var targetAccount by remember { mutableStateOf("0071001122334") }
    var recipientName by remember { mutableStateOf("Pham Quoc Bao") }
    var amountText by remember { mutableStateOf("2500000") }
    var note by remember(strings.language) { mutableStateOf(strings.defaultTransferNote) }
    var selectedGateway by remember { mutableStateOf(PaymentGateway.INTERNAL_LEDGER) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(strings.depositWithdrawTransfer, style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOfNotNull(checkingAccount, savingAccount).forEach { acc ->
                    FilterChip(
                        selected = selectedAccountId == acc.id,
                        onClick = { selectedAccountId = acc.id },
                        label = { Text("${strings.accountTypeLabel(acc.type)} (${"%,.0f".format(acc.balanceVnd)})") }
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(strings.paymentGateway, style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PaymentGateway.entries.forEach { gw ->
                            FilterChip(
                                selected = selectedGateway == gw,
                                onClick = { selectedGateway = gw },
                                label = { Text(strings.gatewayLabel(gw)) }
                            )
                        }
                    }

                    SmartOutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        labelText = strings.amountVnd,
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                val amt = amountText.toDoubleOrNull() ?: 0.0
                                vm.requestDepositOrWithdraw(selectedAccountId, amt, true, selectedGateway)
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent)
                        ) {
                            Text(strings.deposit)
                        }
                        OutlinedButton(
                            onClick = {
                                val amt = amountText.toDoubleOrNull() ?: 0.0
                                vm.requestDepositOrWithdraw(selectedAccountId, amt, false, selectedGateway)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(strings.withdraw)
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(strings.internalInterbankTransfer, style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("TDT SmartBank", "Vietcombank", "BIDV", "OCB").forEach { bank ->
                            FilterChip(
                                selected = targetBank == bank,
                                onClick = { targetBank = bank },
                                label = { Text(bank) }
                            )
                        }
                    }
                    SmartOutlinedTextField(
                        value = targetAccount,
                        onValueChange = { targetAccount = it },
                        labelText = strings.recipientAccount,
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.fillMaxWidth()
                    )
                    SmartOutlinedTextField(
                        value = recipientName,
                        onValueChange = { recipientName = it },
                        labelText = strings.recipientName,
                        modifier = Modifier.fillMaxWidth()
                    )
                    SmartOutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        labelText = strings.transferMessage,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            val amt = amountText.toDoubleOrNull() ?: 0.0
                            vm.requestTransfer(
                                sourceAccountId = selectedAccountId,
                                targetBank = targetBank,
                                targetAccountNumber = targetAccount,
                                recipientName = recipientName,
                                amountVnd = amt,
                                description = note,
                                gateway = selectedGateway
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                    ) {
                        Text(strings.sendMoneyProtected)
                    }
                }
            }
        }

        item {
            Text(strings.accountTransactionHistory, style = MaterialTheme.typography.titleMedium)
        }

        items(transactions) { tx ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(tx.counterpartyName, fontWeight = FontWeight.SemiBold)
                        Text("${"%,.0f".format(tx.amountVnd)} VND", fontWeight = FontWeight.Bold)
                    }
                    Text(
                        "${tx.referenceCode} · ${strings.transactionTypeLabel(tx.type)} · ${tx.counterpartyBank} (${strings.gatewayLabel(tx.gateway)})",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}
