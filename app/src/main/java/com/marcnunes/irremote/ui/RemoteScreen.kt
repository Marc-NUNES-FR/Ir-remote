package com.marcnunes.irremote.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeMute
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marcnunes.irremote.data.IrRemote
import com.marcnunes.irremote.data.SavedRemote
import com.marcnunes.irremote.ir.IrSender
import com.marcnunes.irremote.ui.theme.IrBlue
import com.marcnunes.irremote.ui.theme.PillShape
import com.marcnunes.irremote.ui.theme.RemoteShape

private data class TabEntry(
    val label: String,
    val deviceType: String,
    val file: String,
    val remoteKey: String,
    val saved: Boolean,
)

@Composable
fun RemoteScreen(
    deviceType: String,
    brand: String,
    file: String,
    remotes: List<IrRemote>,
    saved: List<SavedRemote>,
    sender: IrSender,
    onLoadFile: (String, (Result<List<IrRemote>>) -> Unit) -> Unit,
    onBack: () -> Unit,
    onSave: (SavedRemote) -> Unit,
    showMessage: (String) -> Unit,
) {
    val defaultKey = remember(remotes) {
        remotes.maxByOrNull { it.codes.size }?.key ?: remotes.firstOrNull()?.key.orEmpty()
    }
    val tabs = remember(saved, brand, deviceType, file, defaultKey) {
        saved.map { TabEntry(it.label, it.deviceType, it.file, it.remoteKey, saved = true) } +
            TabEntry(candidateLabel(brand, deviceType), deviceType, file, defaultKey, saved = false)
    }
    var selectedTab by remember(tabs) { mutableStateOf(tabs.last()) }
    var remotesCache by remember { mutableStateOf(mapOf(file to remotes)) }
    var showNumpad by remember { mutableStateOf(false) }

    LaunchedEffect(selectedTab) {
        if (selectedTab.file !in remotesCache) {
            onLoadFile(selectedTab.file) { result ->
                result.fold(
                    onSuccess = { loaded -> remotesCache = remotesCache + (selectedTab.file to loaded) },
                    onFailure = { showMessage(it.message ?: "Erreur de chargement") },
                )
            }
        }
    }

    val activeRemote = remotesCache[selectedTab.file]?.firstOrNull { it.key == selectedTab.remoteKey }

    fun send(vararg candidates: String, action: String) {
        val code = activeRemote?.findCode(*candidates)
        when {
            !sender.hasEmitter -> showMessage("Aucun émetteur IR sur cet appareil")
            code == null -> showMessage("Code manquant : $action")
            else -> runCatching { sender.send(code) }
                .onSuccess { showMessage("Envoyé : $action") }
                .onFailure { showMessage(it.message ?: "Erreur d'émission") }
        }
    }

    fun sendDigit(digit: Char) {
        val code = activeRemote?.findDigit(digit)
        when {
            !sender.hasEmitter -> showMessage("Aucun émetteur IR sur cet appareil")
            code == null -> showMessage("Code manquant : $digit")
            else -> runCatching { sender.send(code) }
                .onSuccess { showMessage("Envoyé : $digit") }
                .onFailure { showMessage(it.message ?: "Erreur d'émission") }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
            Text(
                "‹",
                fontSize = 28.sp,
                modifier = Modifier
                    .clickable { onBack() }
                    .padding(horizontal = 8.dp),
            )
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items(tabs) { tab ->
                    Column(
                        Modifier.clickable { selectedTab = tab },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            tab.label,
                            fontWeight = if (tab == selectedTab) FontWeight.Bold else FontWeight.Normal,
                            color = if (tab == selectedTab) IrBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Box(
                            Modifier
                                .padding(top = 2.dp)
                                .width(if (tab == selectedTab) 40.dp else 0.dp)
                                .height(2.dp)
                                .background(IrBlue),
                        )
                    }
                }
            }
            Surface(
                shape = PillShape,
                color = if (selectedTab.saved) MaterialTheme.colorScheme.surfaceVariant else Color(0xFF1B1B1B),
                modifier = Modifier.clickable {
                    if (!selectedTab.saved) {
                        onSave(
                            SavedRemote(
                                label = selectedTab.label,
                                deviceType = selectedTab.deviceType,
                                file = selectedTab.file,
                                remoteKey = selectedTab.remoteKey,
                            ),
                        )
                        showMessage("Télécommande enregistrée")
                    }
                },
            ) {
                Text(
                    "Save",
                    color = if (selectedTab.saved) MaterialTheme.colorScheme.onSurfaceVariant else Color.White,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
            Spacer(Modifier.width(8.dp))
            Surface(
                shape = PillShape,
                color = IrBlue,
                modifier = Modifier.clickable {
                    val index = tabs.indexOf(selectedTab)
                    selectedTab = tabs[(index + 1) % tabs.size]
                },
            ) {
                Text(
                    "Next",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Filled.PowerSettingsNew,
                contentDescription = "Power",
                tint = IrBlue,
                modifier = Modifier
                    .size(34.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { send("Power", "Power_on", "On", action = "Power") },
            )
            Text(
                "SYSTEM ACTIVE",
                color = IrBlue,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(start = 8.dp),
            )
            Spacer(Modifier.weight(1f))
            Icon(
                Icons.AutoMirrored.Filled.VolumeMute,
                contentDescription = "Mute",
                modifier = Modifier.clickable { send("Mute", action = "Mute") },
            )
            Spacer(Modifier.width(12.dp))
            Text(
                "TV/AV",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.clickable { send("Tv_av", "Source", "Input", "Tv", action = "TV/AV") },
            )
            Spacer(Modifier.width(12.dp))
            Text(
                "Pre/CH",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.clickable { send("Pre_ch", "Prev_channel", action = "Pre/CH") },
            )
        }

        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            OvalButton("BACK") { send("Back", "Return", action = "Back") }
            OvalButton("HOME") { send("Home", action = "Home") }
        }

        Spacer(Modifier.height(8.dp))
        DPad(
            onUp = { send("Up", "Arrow_up", "Dpad_up", action = "Up") },
            onDown = { send("Down", "Arrow_down", "Dpad_down", action = "Down") },
            onLeft = { send("Left", "Arrow_left", "Dpad_left", action = "Left") },
            onRight = { send("Right", "Arrow_right", "Dpad_right", action = "Right") },
            onOk = { send("Ok", "OK", "Enter", "Select", "Ok_select", action = "OK") },
        )

        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            OvalButton("MENU") { send("Menu", action = "Menu") }
            OvalButton("EXIT") { send("Exit", action = "Exit") }
        }

        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
            ControlBlock(
                modifier = Modifier.weight(1f),
                label = "VOL",
                topIcon = Icons.Filled.Add,
                topLabel = "+",
                bottomIcon = Icons.AutoMirrored.Filled.VolumeUp,
                bottomLabel = "-",
                onTop = { send("Vol_up", "Volume_up", action = "Volume +") },
                onBottom = { send("Vol_dn", "Volume_down", action = "Volume -") },
            )
            ControlBlock(
                modifier = Modifier.weight(1f),
                label = "CH",
                topIcon = Icons.Filled.KeyboardArrowUp,
                topLabel = null,
                bottomIcon = Icons.Filled.KeyboardArrowDown,
                bottomLabel = null,
                onTop = { send("Ch_next", "Channel_up", "CH_up", action = "CH +") },
                onBottom = { send("Ch_prev", "Channel_dn", "Channel_down", "CH_dn", action = "CH -") },
            )
        }

        Spacer(Modifier.height(16.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            Icon(Icons.Filled.FastRewind, "Rewind", modifier = Modifier
                .size(30.dp)
                .clickable { send("Rewind", "Rew", "Prev", action = "Rewind") })
            Icon(Icons.Filled.PlayArrow, "Play", tint = IrBlue, modifier = Modifier
                .size(30.dp)
                .clickable { send("Play", "Play_pause", action = "Play") })
            Icon(Icons.Filled.Pause, "Pause", modifier = Modifier
                .size(30.dp)
                .clickable { send("Pause", "Play_pause", action = "Pause") })
            Icon(Icons.Filled.FastForward, "Forward", modifier = Modifier
                .size(30.dp)
                .clickable { send("Fast_forward", "Ff", "Next", action = "Forward") })
        }

        AnimatedVisibility(visible = showNumpad) {
            Column(Modifier.padding(top = 16.dp)) {
                val rows = listOf(
                    listOf('1', '2', '3'),
                    listOf('4', '5', '6'),
                    listOf('7', '8', '9'),
                    listOf('*', '0', '#'),
                )
                rows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { digit ->
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1.6f)
                                    .clickable {
                                        when (digit) {
                                            '*' -> send("Tv_av", "Source", "Input", action = "AV")
                                            '#' -> send("Info", "Display", action = "Info")
                                            else -> sendDigit(digit)
                                        }
                                    },
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(digit.toString(), fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Filled.Apps,
                "Pavé numérique",
                modifier = Modifier.clickable { showNumpad = !showNumpad },
            )
            Surface(
                shape = PillShape,
                color = IrBlue,
                modifier = Modifier.clickable { send("Ok", "Enter", "Select", action = "OK") },
            ) {
                Icon(
                    Icons.Filled.ChevronRight,
                    "OK",
                    tint = Color.White,
                    modifier = Modifier.padding(10.dp),
                )
            }
            Text(
                if (showNumpad) "CLOSE" else "MORE",
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.clickable { showNumpad = !showNumpad },
            )
        }
    }
}

private fun candidateLabel(brand: String, deviceType: String): String {
    val prefix = brand.filter { it.isLetterOrDigit() }.take(3).uppercase()
    val typeTag = when {
        deviceType.startsWith("TV", ignoreCase = true) -> "TV"
        deviceType.startsWith("AC", ignoreCase = true) -> "AC"
        deviceType.contains("SOUND", ignoreCase = true) -> "SB"
        else -> deviceType.filter { it.isLetterOrDigit() }.take(2).uppercase()
    }
    return prefix + typeTag + "1"
}

@Composable
private fun OvalButton(label: String, onClick: () -> Unit) {
    Surface(
        shape = PillShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.clickable { onClick() },
    ) {
        Text(
            label,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 28.dp, vertical = 10.dp),
        )
    }
}

@Composable
private fun DPad(
    onUp: () -> Unit,
    onDown: () -> Unit,
    onLeft: () -> Unit,
    onRight: () -> Unit,
    onOk: () -> Unit,
) {
    val arrowTint = MaterialTheme.colorScheme.onSurfaceVariant
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(1.5f),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .fillMaxSize(0.72f)
                .aspectRatio(1f)
                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
        )
        ChevronIcon(Icons.Filled.KeyboardArrowUp, arrowTint, Alignment.TopCenter, onUp)
        ChevronIcon(Icons.Filled.KeyboardArrowDown, arrowTint, Alignment.BottomCenter, onDown)
        ChevronIcon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, arrowTint, Alignment.CenterStart, onLeft)
        ChevronIcon(Icons.AutoMirrored.Filled.KeyboardArrowRight, arrowTint, Alignment.CenterEnd, onRight)
        Surface(
            shape = CircleShape,
            color = IrBlue,
            modifier = Modifier
                .size(110.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { onOk() },
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    "OK SELECT",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.BoxScope.ChevronIcon(
    icon: ImageVector,
    tint: Color,
    alignment: Alignment,
    onClick: () -> Unit,
) {
    Icon(
        icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier
            .align(alignment)
            .size(46.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onClick() },
    )
}

@Composable
private fun ControlBlock(
    modifier: Modifier,
    label: String,
    topIcon: ImageVector,
    topLabel: String?,
    bottomIcon: ImageVector,
    bottomLabel: String?,
    onTop: () -> Unit,
    onBottom: () -> Unit,
) {
    Surface(shape = RemoteShape, color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, modifier = modifier) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 12.dp),
        ) {
            Text(label, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Icon(
                topIcon,
                topLabel,
                tint = IrBlue,
                modifier = Modifier
                    .size(34.dp)
                    .clickable { onTop() },
            )
            Spacer(Modifier.height(6.dp))
            Icon(
                bottomIcon,
                bottomLabel,
                tint = IrBlue,
                modifier = Modifier
                    .size(34.dp)
                    .clickable { onBottom() },
            )
        }
    }
}
