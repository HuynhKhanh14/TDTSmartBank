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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.tdtu.smartbank.ui.components.SmartOutlinedTextField
import com.tdtu.smartbank.ui.theme.EmeraldAccent
import com.tdtu.smartbank.ui.theme.NavyPrimary
import com.tdtu.smartbank.ui.viewmodel.BankViewModel
import com.tdtu.smartbank.utils.AppLanguage
import com.tdtu.smartbank.utils.LocalAppStrings

@Composable
fun AiChatbotScreen(
    vm: BankViewModel,
    onDeepLinkNavigate: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val language by vm.language.collectAsState()
    val messages by vm.chatMessages.collectAsState()
    var input by remember { mutableStateOf("") }

    val quickPrompts = if (language == AppLanguage.VI) {
        listOf("Nạp điện thoại", "Hóa đơn tháng", "Giao dịch")
    } else {
        listOf("Pay phone", "Monthly bills", "Transactions")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(strings.aiAssistantTitle, style = MaterialTheme.typography.titleLarge)
        Text(
            strings.aiAssistantSubtitle,
            style = MaterialTheme.typography.labelMedium
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            quickPrompts.forEach { prompt ->
                OutlinedButton(onClick = { vm.sendAiMessage(prompt) }) {
                    Text(prompt)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages) { msg ->
                val container = if (msg.isUser) NavyPrimary else MaterialTheme.colorScheme.surface
                val textColor = if (msg.isUser) Color.White else MaterialTheme.colorScheme.onSurface
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = container),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(msg.text, color = textColor)
                        if (msg.actionLinks.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                msg.actionLinks.forEach { link ->
                                    Button(
                                        onClick = { onDeepLinkNavigate(link.route) },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent)
                                    ) {
                                        Text(link.label(language))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SmartOutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholderText = strings.askAiPlaceholder,
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            Button(
                onClick = {
                    vm.sendAiMessage(input)
                    input = ""
                },
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
            ) {
                Text(strings.send)
            }
        }
    }
}
