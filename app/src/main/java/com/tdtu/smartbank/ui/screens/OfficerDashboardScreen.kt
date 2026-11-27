package com.tdtu.smartbank.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tdtu.smartbank.data.local.entity.UserEntity
import com.tdtu.smartbank.data.model.AccountType
import com.tdtu.smartbank.ui.components.SmartOutlinedTextField
import com.tdtu.smartbank.ui.theme.EmeraldAccent
import com.tdtu.smartbank.ui.theme.NavyPrimary
import com.tdtu.smartbank.ui.viewmodel.BankViewModel
import com.tdtu.smartbank.utils.LocalAppStrings

@Composable
fun OfficerDashboardScreen(
    vm: BankViewModel,
    onLogout: () -> Unit
) {
    val strings = LocalAppStrings.current
    val language by vm.language.collectAsState()
    val officer by vm.currentUser.collectAsState()
    val customers by vm.allCustomers.collectAsState()
    val allAccounts by vm.allAccounts.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    var newName by remember { mutableStateOf("") }
    var newEmail by remember { mutableStateOf("") }
    var newPhone by remember { mutableStateOf("") }
    var newIdNumber by remember { mutableStateOf("") }
    var newAddress by remember { mutableStateOf("") }
    var initialChecking by remember { mutableStateOf("10000000") }
    var initialSaving by remember { mutableStateOf("50000000") }
    var savingRateText by remember { mutableStateOf("6.5") }

    var editingCustomer by remember { mutableStateOf<UserEntity?>(null) }
    var ekycTargetCustomer by remember { mutableStateOf<UserEntity?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(strings.officerPortalTitle, style = MaterialTheme.typography.titleLarge)
                        Text(
                            "${officer?.fullName ?: "Staff"}",
                            style = MaterialTheme.typography.labelMedium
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
                            Text(strings.signOut, maxLines = 1, softWrap = false)
                        }
                    }
                }
                officer?.let { currentOfficer ->
                    OutlinedButton(
                        onClick = { editingCustomer = currentOfficer },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("${strings.editData} (${currentOfficer.fullName})")
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    label = { Text("${strings.officerTabCustomers} (${customers.size})", maxLines = 1, softWrap = false) }
                )
                FilterChip(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    label = { Text(strings.officerTabCreate, maxLines = 1, softWrap = false) }
                )
                FilterChip(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    label = { Text(strings.officerTabPolicy, maxLines = 1, softWrap = false) }
                )
            }
        }

        if (selectedTab == 0) {
            item {
                Text("${strings.registeredCustomers} (${customers.size})", style = MaterialTheme.typography.titleMedium)
            }

            items(customers) { customer ->
                val custAccounts = allAccounts.filter { it.userId == customer.id }
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(customer.fullName, fontWeight = FontWeight.Bold)
                        Text("${customer.email} · ${customer.phone}", style = MaterialTheme.typography.labelMedium)
                        Text(
                            "CCCD: ${customer.nationalId} · ${if (customer.ekycVerified) strings.ekycVerified else strings.ekycPending}",
                            style = MaterialTheme.typography.labelMedium
                        )
                        if (custAccounts.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            custAccounts.forEach { acc ->
                                val amountText = if (acc.type == AccountType.MORTGAGE) {
                                    "${"%,.0f".format(acc.mortgageRemainingVnd)} VND"
                                } else {
                                    "${"%,.0f".format(acc.balanceVnd)} VND"
                                }
                                Text(
                                    "${strings.accountTypeLabel(acc.type)} (${acc.accountNumber}): $amountText",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { editingCustomer = customer }) {
                                Text(strings.editData)
                            }
                            Button(
                                onClick = { ekycTargetCustomer = customer },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent)
                            ) {
                                Text(strings.assistEkyc)
                            }
                        }
                    }
                }
            }
        }

        if (selectedTab == 1) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(strings.createCustomerTitle, style = MaterialTheme.typography.titleMedium)
                        SmartOutlinedTextField(value = newName, onValueChange = { newName = it }, labelText = strings.customerFullNameLabel, modifier = Modifier.fillMaxWidth())
                        SmartOutlinedTextField(value = newEmail, onValueChange = { newEmail = it }, labelText = strings.emailLabel, keyboardType = KeyboardType.Email, modifier = Modifier.fillMaxWidth())
                        SmartOutlinedTextField(value = newPhone, onValueChange = { newPhone = it }, labelText = strings.phoneLabel, keyboardType = KeyboardType.Phone, modifier = Modifier.fillMaxWidth())
                        SmartOutlinedTextField(value = newIdNumber, onValueChange = { newIdNumber = it }, labelText = strings.nationalIdLabel, keyboardType = KeyboardType.Number, modifier = Modifier.fillMaxWidth())
                        SmartOutlinedTextField(value = newAddress, onValueChange = { newAddress = it }, labelText = strings.addressLabel, modifier = Modifier.fillMaxWidth())
                        SmartOutlinedTextField(value = initialChecking, onValueChange = { initialChecking = it }, labelText = strings.initialCheckingLabel, keyboardType = KeyboardType.Number, modifier = Modifier.fillMaxWidth())
                        SmartOutlinedTextField(value = initialSaving, onValueChange = { initialSaving = it }, labelText = strings.initialSavingLabel, keyboardType = KeyboardType.Number, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = {
                                if (newName.isNotBlank() && newEmail.isNotBlank()) {
                                    vm.officerCreateCustomer(
                                        fullName = newName,
                                        email = newEmail,
                                        phone = newPhone,
                                        nationalId = newIdNumber,
                                        address = newAddress,
                                        checkingDeposit = initialChecking.toDoubleOrNull() ?: 0.0,
                                        savingDeposit = initialSaving.toDoubleOrNull() ?: 0.0,
                                        savingRate = savingRateText.toDoubleOrNull() ?: 6.2
                                    )
                                    newName = ""
                                    newEmail = ""
                                    newPhone = ""
                                    newIdNumber = ""
                                    newAddress = ""
                                    selectedTab = 0
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                        ) {
                            Text(strings.createCustomerBtn)
                        }
                    }
                }
            }
        }

        if (selectedTab == 2) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(strings.savingRatePolicy, style = MaterialTheme.typography.titleMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SmartOutlinedTextField(
                                value = savingRateText,
                                onValueChange = { savingRateText = it },
                                labelText = "${strings.profitRate} (%)",
                                keyboardType = KeyboardType.Decimal,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    val rate = savingRateText.toDoubleOrNull() ?: 6.2
                                    vm.officerUpdateSavingRate(rate)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent)
                            ) {
                                Text(strings.applyRate)
                            }
                        }
                    }
                }
            }
        }
    }

    editingCustomer?.let { target ->
        var editName by remember(target.id) { mutableStateOf(target.fullName) }
        var editPhone by remember(target.id) { mutableStateOf(target.phone) }
        var editAddress by remember(target.id) { mutableStateOf(target.address) }

        AlertDialog(
            onDismissRequest = { editingCustomer = null },
            title = { Text(strings.modifyCustomerTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SmartOutlinedTextField(value = editName, onValueChange = { editName = it }, labelText = strings.fullNameLabel, modifier = Modifier.fillMaxWidth())
                    SmartOutlinedTextField(value = editPhone, onValueChange = { editPhone = it }, labelText = strings.phoneLabel, keyboardType = KeyboardType.Phone, modifier = Modifier.fillMaxWidth())
                    SmartOutlinedTextField(value = editAddress, onValueChange = { editAddress = it }, labelText = strings.addressLabel, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    vm.officerModifyCustomer(
                        target.copy(fullName = editName, phone = editPhone, address = editAddress)
                    )
                    editingCustomer = null
                }) {
                    Text(strings.saveChanges)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingCustomer = null }) { Text(strings.cancel) }
            }
        )
    }

    ekycTargetCustomer?.let { target ->
        EkycFaceCaptureDialog(
            onCaptured = { path ->
                vm.registerEkycFace(target.id, path)
                ekycTargetCustomer = null
            },
            onDismiss = { ekycTargetCustomer = null }
        )
    }
}
