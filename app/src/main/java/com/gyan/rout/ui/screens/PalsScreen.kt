package com.gyan.rout.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.gyan.rout.data.allPals
import com.gyan.rout.ui.RoutUiState
import com.gyan.rout.ui.components.GlassCard
import com.gyan.rout.ui.components.GlassChip
import com.gyan.rout.ui.theme.AuroraCyan
import com.gyan.rout.ui.theme.TextPrimary
import com.gyan.rout.ui.theme.TextSecondary

@Composable
fun PalsScreen(
    state: RoutUiState,
    onSelectPal: (String?) -> Unit,
    onCreatePal: (String, String) -> Unit,
    onDeleteCustomPal: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreate by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(56.dp))
        Text(
            text = "Pals",
            color = TextPrimary,
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Personas that give Rout a personality. Pick one for new chats — or make your own.",
            color = TextSecondary,
            fontSize = 15.sp,
            lineHeight = 21.sp
        )
        Spacer(Modifier.height(20.dp))

        LazyColumn(
            contentPadding = PaddingValues(bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PalCard(
                    title = "No Pal — plain Rout",
                    description = "Just Rout, no extra personality.",
                    emoji = "✦",
                    isActive = state.activePalId == null,
                    isCustom = false,
                    onClick = { onSelectPal(null) },
                    onDelete = null
                )
            }
            items(allPals(state.customPals), key = { it.id }) { pal ->
                PalCard(
                    title = pal.name,
                    description = pal.description,
                    emoji = pal.emoji,
                    isActive = state.activePalId == pal.id,
                    isCustom = pal.isCustom,
                    onClick = { onSelectPal(pal.id) },
                    onDelete = if (pal.isCustom) {
                        { onDeleteCustomPal(pal.id) }
                    } else {
                        null
                    }
                )
            }
            item {
                GlassCard(
                    shape = RoundedCornerShape(22.dp),
                    brightEdge = true,
                    onClick = { showCreate = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.size(10.dp))
                        Text(
                            text = "Create a Pal",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }

    if (showCreate) {
        CreatePalDialog(
            onDismiss = { showCreate = false },
            onSave = { name, personality ->
                onCreatePal(name, personality)
                showCreate = false
            }
        )
    }
}

@Composable
private fun PalCard(
    title: String,
    description: String,
    emoji: String,
    isActive: Boolean,
    isCustom: Boolean,
    onClick: () -> Unit,
    onDelete: (() -> Unit)?
) {
    GlassCard(
        shape = RoundedCornerShape(22.dp),
        brightEdge = isActive,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = emoji, fontSize = 26.sp)
            Spacer(Modifier.size(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        color = TextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (isCustom) {
                        Spacer(Modifier.size(8.dp))
                        GlassChip(text = "Custom")
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = description,
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
                if (isActive) {
                    Spacer(Modifier.height(8.dp))
                    GlassChip(text = "✓  Active Pal", accent = AuroraCyan)
                }
            }
            if (onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Delete Pal",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CreatePalDialog(
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var personality by remember { mutableStateOf("") }
    val canSave = name.isNotBlank() && personality.isNotBlank()
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AuroraCyan,
        unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        cursorColor = AuroraCyan,
        focusedLabelColor = AuroraCyan,
        unfocusedLabelColor = TextSecondary
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create a Pal", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Pal name") },
                    placeholder = { Text("e.g. Gym Coach") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = personality,
                    onValueChange = { personality = it },
                    label = { Text("Personality") },
                    placeholder = {
                        Text("e.g. A strict but friendly gym coach who replies in short Hinglish lines.")
                    },
                    minLines = 3,
                    maxLines = 6,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = canSave,
                onClick = { onSave(name, personality) }
            ) {
                Text("Save Pal", color = if (canSave) AuroraCyan else TextSecondary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
