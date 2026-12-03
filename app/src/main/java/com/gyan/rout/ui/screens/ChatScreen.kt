package com.gyan.rout.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyan.rout.data.ChatMessage
import com.gyan.rout.data.ChatSession
import com.gyan.rout.data.ROUT_MODELS
import com.gyan.rout.data.palById
import com.gyan.rout.data.routModelById
import com.gyan.rout.ui.RoutUiState
import com.gyan.rout.ui.components.GlassCard
import com.gyan.rout.ui.components.GlassFill
import com.gyan.rout.ui.components.GlassFillUser
import com.gyan.rout.ui.components.GlassPill
import com.gyan.rout.ui.components.TypingDots
import com.gyan.rout.ui.theme.AuroraCyan
import com.gyan.rout.ui.theme.AuroraViolet
import com.gyan.rout.ui.theme.Danger
import com.gyan.rout.ui.theme.GlassBorder
import com.gyan.rout.ui.theme.TextMuted
import com.gyan.rout.ui.theme.TextPrimary
import com.gyan.rout.ui.theme.TextSecondary

@Composable
fun ChatScreen(
    session: ChatSession,
    state: RoutUiState,
    onBack: () -> Unit,
    onSend: (String) -> Unit,
    onRegenerate: () -> Unit,
    onModelChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var input by remember { mutableStateOf("") }
    var showModelPicker by remember { mutableStateOf(false) }
    var copiedId by remember { mutableStateOf<String?>(null) }
    val clipboard = LocalClipboardManager.current
    val listState = rememberLazyListState()
    val isGenerating = state.generatingSessionId == session.id
    val model = routModelById(session.modelId)
    val pal = palById(session.palId, state.customPals)

    // Auto-scroll to the newest message.
    LaunchedEffect(session.messages.size, isGenerating) {
        if (session.messages.isNotEmpty()) {
            listState.animateScrollToItem(session.messages.lastIndex)
        }
    }
    // Clear the "Copied" label after a moment.
    LaunchedEffect(copiedId) {
        if (copiedId != null) {
            kotlinx.coroutines.delay(1500)
            copiedId = null
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
    ) {
        Spacer(Modifier.height(48.dp))

        // Top bar: back + glass model pill (like the approved concept).
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Spacer(Modifier.width(4.dp))
            GlassPill(
                text = model.name,
                onClick = { showModelPicker = true },
                leading = {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = Color(model.accent),
                        modifier = Modifier.size(18.dp)
                    )
                }
            )
            Spacer(Modifier.weight(1f))
            if (pal != null) {
                Text(
                    text = pal.emoji + " " + pal.name,
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }

        // Messages.
        if (session.messages.isEmpty() && !isGenerating) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "✦",
                        color = Color.White,
                        fontSize = 40.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = if (state.userName.isNotBlank()) {
                            "Hi ${state.userName} — I'm Rout."
                        } else {
                            "Hi — I'm Rout."
                        },
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "How can I help you today?",
                        color = TextSecondary,
                        fontSize = 15.sp
                    )
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(session.messages, key = { it.id }) { message ->
                    val isLastAssistant = message.role == "assistant" &&
                        message.id == session.messages.lastOrNull { it.role == "assistant" }?.id
                    MessageBubble(
                        message = message,
                        showActions = isLastAssistant && !message.isError && !isGenerating,
                        copied = copiedId == message.id,
                        onCopy = {
                            clipboard.setText(AnnotatedString(message.text))
                            copiedId = message.id
                        },
                        onRegenerate = onRegenerate
                    )
                }
                if (isGenerating) {
                    item {
                        GlassCard(
                            shape = RoundedCornerShape(20.dp, 20.dp, 20.dp, 6.dp),
                            modifier = Modifier.fillMaxWidth(0.6f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TypingDots()
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "Rout is thinking…",
                                    color = TextSecondary,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Input bar — floating glass, like the concept.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(28.dp))
                    .background(GlassFill, RoundedCornerShape(28.dp))
                    .border(1.dp, GlassBorder, RoundedCornerShape(28.dp))
                    .padding(horizontal = 18.dp, vertical = 13.dp)
            ) {
                BasicTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = androidx.compose.ui.text.TextStyle(
                        color = TextPrimary,
                        fontSize = 16.sp
                    ),
                    cursorBrush = Brush.verticalGradient(listOf(AuroraCyan, AuroraViolet)),
                    decorationBox = { innerTextField ->
                        if (input.isEmpty()) {
                            Text(
                                text = "Ask Rout anything…",
                                color = TextMuted,
                                fontSize = 16.sp
                            )
                        }
                        innerTextField()
                    }
                )
            }
            Spacer(Modifier.width(10.dp))
            val canSend = input.isNotBlank() && !isGenerating
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(AuroraCyan, AuroraViolet, Color(0xFFEC4899))
                        )
                    )
                    .clickable(enabled = canSend) {
                        onSend(input)
                        input = ""
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Send,
                    contentDescription = "Send",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
    }

    // Model picker dialog.
    if (showModelPicker) {
        AlertDialog(
            onDismissRequest = { showModelPicker = false },
            title = { Text("Choose model", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ROUT_MODELS.forEach { m ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onModelChange(m.id)
                                    showModelPicker = false
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(Color(m.accent))
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = m.name,
                                    color = TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = m.tagline,
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                            Spacer(Modifier.weight(1f))
                            if (m.id == session.modelId) {
                                Text(text = "✓", color = AuroraCyan, fontSize = 16.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showModelPicker = false }) {
                    Text("Close", color = AuroraCyan)
                }
            }
        )
    }
}

@Composable
private fun MessageBubble(
    message: ChatMessage,
    showActions: Boolean,
    copied: Boolean,
    onCopy: () -> Unit,
    onRegenerate: () -> Unit
) {
    val isUser = message.role == "user"
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        if (!isUser) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "✦", color = AuroraCyan, fontSize = 14.sp)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Rout • AI",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(Modifier.height(4.dp))
        }
        Box(
            modifier = Modifier
                .fillMaxWidth(if (isUser) 0.85f else 0.92f)
                .clip(
                    if (isUser) RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp)
                    else RoundedCornerShape(20.dp, 20.dp, 20.dp, 6.dp)
                )
                .background(
                    if (isUser) GlassFillUser
                    else if (message.isError) Danger.copy(alpha = 0.16f)
                    else GlassFill
                )
                .border(
                    1.dp,
                    if (message.isError) Danger.copy(alpha = 0.5f) else GlassBorder,
                    if (isUser) RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp)
                    else RoundedCornerShape(20.dp, 20.dp, 20.dp, 6.dp)
                )
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = message.text,
                color = if (message.isError) Color(0xFFFDA4AF) else TextPrimary,
                fontSize = 15.sp,
                lineHeight = 21.sp
            )
        }
        // Copy + regenerate under the latest assistant reply.
        AnimatedVisibility(
            visible = showActions,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 }
        ) {
            Row(
                modifier = Modifier.padding(top = 6.dp, start = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.clickable(onClick = onCopy),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (copied) "Copied" else "Copy",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                }
                Row(
                    modifier = Modifier.clickable(onClick = onRegenerate),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(text = "Regenerate", color = TextMuted, fontSize = 12.sp)
                }
            }
        }
    }
}
