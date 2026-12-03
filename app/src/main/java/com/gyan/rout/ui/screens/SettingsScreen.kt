package com.gyan.rout.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyan.rout.BuildConfig
import com.gyan.rout.data.ROUT_MODELS
import com.gyan.rout.ui.RoutUiState
import com.gyan.rout.ui.components.GlassCard
import com.gyan.rout.ui.theme.AuroraCyan
import com.gyan.rout.ui.theme.Danger
import com.gyan.rout.ui.theme.TextPrimary
import com.gyan.rout.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    state: RoutUiState,
    onUserNameChange: (String) -> Unit,
    onDefaultModelChange: (String) -> Unit,
    onClearAllChats: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showClearConfirm by remember { mutableStateOf(false) }
    var nameDraft by remember(state.userName) { mutableStateOf(state.userName) }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AuroraCyan,
        unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        cursorColor = AuroraCyan,
        focusedLabelColor = AuroraCyan,
        unfocusedLabelColor = TextSecondary
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(56.dp))
            Text(
                text = "Settings",
                color = TextPrimary,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(20.dp))
        }

        // Your name.
        item {
            GlassCard(
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Your name",
                        color = TextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Rout greets you with this name.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = {
                            nameDraft = it
                            onUserNameChange(it)
                        },
                        label = { Text("Name") },
                        placeholder = { Text("e.g. Gyan") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Default model.
        item {
            GlassCard(
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Default model",
                        color = TextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Used for every new chat.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    ROUT_MODELS.forEach { model ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onDefaultModelChange(model.id) }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (model.id == state.defaultModelId) "●" else "○",
                                color = if (model.id == state.defaultModelId) {
                                    AuroraCyan
                                } else {
                                    TextSecondary
                                },
                                fontSize = 16.sp
                            )
                            Spacer(Modifier.size(10.dp))
                            Column {
                                Text(
                                    text = model.name,
                                    color = TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = model.tagline,
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Clear all chats.
        item {
            GlassCard(
                shape = RoundedCornerShape(22.dp),
                onClick = { showClearConfirm = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Clear all chats",
                        color = Danger,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Deletes every saved chat on this device. This cannot be undone.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // About.
        item {
            GlassCard(
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "About Rout",
                        color = TextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Rout ${BuildConfig.VERSION_NAME} · com.gyan.rout\n\n" +
                            "Chat runs through the free Pollinations text API " +
                            "(demo provider, no API key needed). Your chats are " +
                            "stored only on this device — no account, no cloud sync.\n\n" +
                            "Powered by Gyan.",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                }
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Delete all chats?", color = TextPrimary) },
            text = {
                Text(
                    text = "All ${state.chats.size} chat(s) will be permanently deleted from this device.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearAllChats()
                        showClearConfirm = false
                    }
                ) {
                    Text("Delete", color = Danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}
