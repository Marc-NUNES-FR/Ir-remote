package com.marcnunes.irremote.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SettingsRemote
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar
import com.marcnunes.irremote.ui.theme.CardShape

@Composable
fun HomeScreen(
    hasEmitter: Boolean,
    savedCount: Int,
    lastUsed: String?,
    leanMode: Boolean,
    onLeanChange: (Boolean) -> Unit,
    onOpenIr: () -> Unit,
    onOpenSmart: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
    ) {
        Spacer(Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = greeting(),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Remote.",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.clickable { onOpenSettings() },
            ) {
                Text(
                    text = "\u2699",
                    fontSize = 18.sp,
                    modifier = Modifier.padding(10.dp),
                )
            }
        }
        Spacer(Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BigActionCard(
                modifier = Modifier.weight(1f),
                title = "IR Remote",
                subtitle = "TVs, AC, Soundbars & legacy gear.",
                icon = { Icon(Icons.Filled.SettingsRemote, null, tint = Color.White, modifier = Modifier.size(34.dp)) },
                container = MaterialTheme.colorScheme.primary,
                content = Color.White,
                onClick = onOpenIr,
            )
            BigActionCard(
                modifier = Modifier.weight(1f),
                title = "WiFi / Smart",
                subtitle = "Smart TVs, Apple TV, Roku, Cast.",
                icon = { Icon(Icons.Filled.Wifi, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp)) },
                container = MaterialTheme.colorScheme.primaryContainer,
                content = MaterialTheme.colorScheme.onPrimaryContainer,
                onClick = onOpenSmart,
            )
        }

        Spacer(Modifier.height(20.dp))
        Text(
            text = "Quick Connect",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickCard(
                modifier = Modifier.weight(1f),
                title = "IR Saved",
                value = savedCount.toString(),
                subtitle = lastUsed ?: "No remote yet",
                onClick = onOpenIr,
            )
            QuickCard(
                modifier = Modifier.weight(1f),
                title = "Last Smart",
                value = "—",
                subtitle = "No smart remote yet",
                onClick = onOpenSmart,
            )
        }

        Spacer(Modifier.height(20.dp))
        Text(
            text = "Smart devices nearby",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(12.dp))
        Surface(
            shape = CardShape,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(16.dp)) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenSmart() },
                ) {
                    Text(
                        text = "Find devices on WiFi",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .padding(vertical = 12.dp)
                            .wrapContentSize(),
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Connect to WiFi first.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        Surface(
            shape = CardShape,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Lean Remote Mode", fontWeight = FontWeight.SemiBold)
                    Text(
                        "Streamlined one-thumb control",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = leanMode, onCheckedChange = onLeanChange)
            }
        }

        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(10.dp)
                    .background(
                        if (hasEmitter) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                        CircleShape,
                    ),
            )
            Spacer(Modifier.height(0.dp))
            Text(
                text = if (hasEmitter) "Émetteur IR détecté" else "Aucun émetteur IR sur cet appareil",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        Spacer(Modifier.height(32.dp))
    }
}

private fun greeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..11 -> "Good morning"
        in 12..17 -> "Good afternoon"
        else -> "Good evening"
    }
}

@Composable
private fun BigActionCard(
    modifier: Modifier,
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    container: Color,
    content: Color,
    onClick: () -> Unit,
) {
    Surface(
        shape = CardShape,
        color = container,
        modifier = modifier
            .height(170.dp)
            .clickable { onClick() },
    ) {
        Column(Modifier.padding(18.dp)) {
            Box(
                Modifier
                    .size(52.dp)
                    .background(Color.White.copy(alpha = 0.25f), CircleShape),
                contentAlignment = Alignment.Center,
            ) { icon() }
            Spacer(Modifier.weight(1f))
            Text(title, color = content, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(
                subtitle,
                color = content.copy(alpha = 0.8f),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun QuickCard(
    modifier: Modifier,
    title: String,
    value: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = CardShape,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = modifier.clickable { onClick() },
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = MaterialTheme.colorScheme.primary)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}
