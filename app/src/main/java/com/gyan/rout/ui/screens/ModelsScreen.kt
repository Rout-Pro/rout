package com.gyan.rout.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gyan.rout.data.ROUT_MODELS
import com.gyan.rout.data.RoutModel
import com.gyan.rout.ui.RoutUiState
import com.gyan.rout.ui.components.GlassCard
import com.gyan.rout.ui.components.GlassChip
import com.gyan.rout.ui.theme.TextPrimary
import com.gyan.rout.ui.theme.TextSecondary

@Composable
fun ModelsScreen(
    state: RoutUiState,
    onSelectDefault: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(56.dp))
        Text(
            text = "Models",
            color = TextPrimary,
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Pick the brain for your next chat. Each R-Series model has its own style.",
            color = TextSecondary,
            fontSize = 15.sp,
            lineHeight = 21.sp
        )
        Spacer(Modifier.height(20.dp))
        LazyColumn(
            contentPadding = PaddingValues(bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(ROUT_MODELS, key = { it.id }) { model ->
                ModelCard(
                    model = model,
                    isDefault = model.id == state.defaultModelId,
                    onClick = { onSelectDefault(model.id) }
                )
            }
        }
    }
}

@Composable
private fun ModelCard(
    model: RoutModel,
    isDefault: Boolean,
    onClick: () -> Unit
) {
    val accent = Color(model.accent)
    GlassCard(
        shape = RoundedCornerShape(22.dp),
        brightEdge = isDefault,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "✦", color = accent, fontSize = 20.sp)
            }
            Spacer(Modifier.size(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = model.name,
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.size(8.dp))
                    GlassChip(text = model.tagline, accent = accent)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = model.description,
                    color = TextSecondary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
                if (isDefault) {
                    Spacer(Modifier.height(10.dp))
                    GlassChip(text = "✓  Default model", accent = accent)
                }
            }
        }
    }
}
