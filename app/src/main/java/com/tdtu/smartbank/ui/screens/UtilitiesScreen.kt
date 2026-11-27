package com.tdtu.smartbank.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tdtu.smartbank.data.model.AccountType
import com.tdtu.smartbank.data.model.PaymentGateway
import com.tdtu.smartbank.data.model.TransactionType
import com.tdtu.smartbank.ui.components.SmartOutlinedTextField
import com.tdtu.smartbank.ui.theme.EmeraldAccent
import com.tdtu.smartbank.ui.theme.NavyPrimary
import com.tdtu.smartbank.ui.viewmodel.BankViewModel
import com.tdtu.smartbank.utils.LocalAppStrings

@Composable
fun UtilitiesScreen(vm: BankViewModel) {
    val strings = LocalAppStrings.current
    val accounts by vm.accounts.collectAsState()
    val bills by vm.bills.collectAsState()
    val checkingId = accounts.firstOrNull { it.type == AccountType.CHECKING }?.id ?: 0L

    var phoneNumber by remember { mutableStateOf("0909123456") }
    var topUpAmount by remember { mutableStateOf("100000") }
    var selectedCarrier by remember { mutableStateOf("Viettel") }
    var selectedGateway by remember { mutableStateOf(PaymentGateway.VNPAY) }

    val lifestyleServices = listOf(
        Triple(strings.flightTitle, "Vietnam Airlines", 2_450_000.0),
        Triple(strings.movieTitle, "CGV VivoCity D7", 360_000.0),
        Triple(strings.hotelTitle, "Oakwood Residence Saigon", 1_950_000.0),
        Triple(strings.ecommerceTitle, "ShopeePay / Tiki Mall", 890_000.0)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(strings.utilitiesAndLifestyle, style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PaymentGateway.entries.forEach { gw ->
                    FilterChip(
                        selected = selectedGateway == gw,
                        onClick = { selectedGateway = gw },
                        label = { Text(strings.gatewayLabel(gw)) }
                    )
                }
            }
        }

        item {
            Text(strings.monthlyUtilityBills, style = MaterialTheme.typography.titleMedium)
        }

        items(bills) { bill ->
            Card(
                shape = RoundedCornerShape(14.dp),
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
                        Text("${bill.provider} (${bill.billingPeriod})", fontWeight = FontWeight.SemiBold)
                        Text("${strings.customerCodePrefix}: ${bill.customerCode}", style = MaterialTheme.typography.labelMedium)
                        Text("${"%,.0f".format(bill.amountVnd)} VND", fontWeight = FontWeight.Bold, color = NavyPrimary)
                    }
                    Button(
                        enabled = !bill.isPaid && checkingId != 0L,
                        onClick = {
                            vm.requestUtilityPayment(
                                sourceAccountId = checkingId,
                                txType = TransactionType.UTILITY_BILL,
                                title = "Pay ${bill.provider} Bill",
                                provider = bill.provider,
                                referenceNumber = bill.customerCode,
                                amountVnd = bill.amountVnd,
                                gateway = selectedGateway,
                                billId = bill.id
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent)
                    ) {
                        Text(if (bill.isPaid) strings.paid else strings.payBill)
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
                    Text(strings.mobilePhoneTopUp, style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Viettel", "Mobifone", "Vinaphone").forEach { carrier ->
                            FilterChip(
                                selected = selectedCarrier == carrier,
                                onClick = { selectedCarrier = carrier },
                                label = { Text(carrier) }
                            )
                        }
                    }
                    SmartOutlinedTextField(
                        value = phoneNumber,
                        onValueChange = { phoneNumber = it },
                        labelText = strings.phoneNumber,
                        keyboardType = KeyboardType.Phone,
                        modifier = Modifier.fillMaxWidth()
                    )
                    SmartOutlinedTextField(
                        value = topUpAmount,
                        onValueChange = { topUpAmount = it },
                        labelText = strings.amountVnd,
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        enabled = checkingId != 0L,
                        onClick = {
                            val amt = topUpAmount.toDoubleOrNull() ?: 100_000.0
                            vm.requestUtilityPayment(
                                sourceAccountId = checkingId,
                                txType = TransactionType.PHONE_TOPUP,
                                title = "$selectedCarrier Top-Up",
                                provider = selectedCarrier,
                                referenceNumber = phoneNumber,
                                amountVnd = amt,
                                gateway = selectedGateway
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                    ) {
                        Text(strings.topUpPhone)
                    }
                }
            }
        }

        item {
            Text(strings.lifestyleTitle, style = MaterialTheme.typography.titleMedium)
        }

        items(lifestyleServices) { (title, provider, price) ->
            Card(
                shape = RoundedCornerShape(14.dp),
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
                        Text(title, fontWeight = FontWeight.SemiBold)
                        Text(provider, style = MaterialTheme.typography.labelMedium)
                        Text("${"%,.0f".format(price)} VND", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        enabled = checkingId != 0L,
                        onClick = {
                            vm.requestUtilityPayment(
                                sourceAccountId = checkingId,
                                txType = TransactionType.LIFESTYLE_PAYMENT,
                                title = title,
                                provider = provider,
                                referenceNumber = "BOOK-${System.currentTimeMillis() % 10000}",
                                amountVnd = price,
                                gateway = selectedGateway
                            )
                        }
                    ) {
                        Text(strings.bookPay)
                    }
                }
            }
        }
    }
}
