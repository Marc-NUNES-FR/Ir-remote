package com.marcnunes.irremote.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.marcnunes.irremote.data.BrandEntry
import com.marcnunes.irremote.data.IrDatabaseRepository
import com.marcnunes.irremote.data.IrRemote
import com.marcnunes.irremote.data.RemotesStore
import com.marcnunes.irremote.data.SavedRemote
import com.marcnunes.irremote.data.SettingsStore
import com.marcnunes.irremote.ir.IrSender
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

sealed interface Screen {
    data object Home : Screen
    data object Brands : Screen
    data object Settings : Screen
    data class Remote(
        val deviceType: String,
        val brand: String,
        val file: String,
        val remotes: List<IrRemote>,
    ) : Screen
}

@Composable
fun AppRoot(
    repository: IrDatabaseRepository,
    store: RemotesStore,
    settings: SettingsStore,
    sender: IrSender,
) {
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    var saved by remember { mutableStateOf(store.load()) }
    var leanMode by remember { mutableStateOf(true) }
    var enabledTypes by remember { mutableStateOf(settings.enabledTypes()) }
    var cacheLabel by remember { mutableStateOf("0 Ko") }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun showMessage(text: String) {
        scope.launch { snackbar.showSnackbar(text) }
    }

    var catalogState by remember { mutableStateOf<Result<List<BrandEntry>>?>(null) }

    LaunchedEffect(Unit) {
        catalogState = runCatching { repository.loadCatalog() }
        cacheLabel = formatBytes(repository.cacheSizeBytes())
    }

    fun reloadCatalog() {
        scope.launch {
            catalogState = runCatching { repository.loadCatalog() }
            cacheLabel = formatBytes(repository.cacheSizeBytes())
        }
    }

    fun updateEnabledTypes(types: Set<String>?) {
        enabledTypes = types
        settings.setEnabledTypes(types)
    }

    fun clearCacheAndReload() {
        scope.launch {
            withContext(Dispatchers.IO) { repository.clearCache() }
            catalogState = runCatching { repository.loadCatalog() }
            cacheLabel = formatBytes(repository.cacheSizeBytes())
            showMessage("Cache vidé")
        }
    }

    BackHandler(enabled = screen != Screen.Home) {
        screen = when (screen) {
            is Screen.Remote -> Screen.Brands
            else -> Screen.Home
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when (val current = screen) {
                Screen.Home -> HomeScreen(
                    hasEmitter = sender.hasEmitter,
                    savedCount = saved.size,
                    lastUsed = saved.firstOrNull()?.label,
                    leanMode = leanMode,
                    onLeanChange = { leanMode = it },
                    onOpenIr = { screen = Screen.Brands },
                    onOpenSmart = { showMessage("WiFi / Smart arrive bientôt") },
                    onOpenSettings = { screen = Screen.Settings },
                )
                Screen.Brands -> {
                    val state = catalogState
                    BrandsScreen(
                        catalog = state?.getOrNull(),
                        enabledTypes = enabledTypes,
                        loading = state == null,
                        error = state?.exceptionOrNull()?.message,
                        onRetry = { reloadCatalog() },
                        onBack = { screen = Screen.Home },
                        onOpenBrand = { deviceType, brand, file, remotes ->
                            screen = Screen.Remote(deviceType, brand, file, remotes)
                        },
                        onLoadBrand = { _, file, onResult ->
                            scope.launch {
                                onResult(runCatching { repository.loadBrand(typeOf(file), file) })
                            }
                        },
                        showMessage = { showMessage(it) },
                    )
                }
                Screen.Settings -> {
                    val state = catalogState
                    SettingsScreen(
                        catalog = state?.getOrNull(),
                        enabledTypes = enabledTypes,
                        onEnabledTypesChange = { updateEnabledTypes(it) },
                        cacheLabel = cacheLabel,
                        sourceName = repository.activeSourceName,
                        onClearCache = { clearCacheAndReload() },
                        onBack = { screen = Screen.Home },
                    )
                }
                is Screen.Remote -> RemoteScreen(
                    deviceType = current.deviceType,
                    brand = current.brand,
                    file = current.file,
                    remotes = current.remotes,
                    saved = saved,
                    sender = sender,
                    onLoadFile = { file, onResult ->
                        scope.launch {
                            onResult(runCatching { repository.loadBrand(typeOf(file), file) })
                        }
                    },
                    onBack = { screen = Screen.Brands },
                    onSave = { remote ->
                        val withoutDuplicates = saved.filterNot {
                            it.file == remote.file && it.remoteKey == remote.remoteKey
                        }
                        saved = withoutDuplicates + remote
                        store.save(saved)
                    },
                    showMessage = { showMessage(it) },
                )
            }
        }
    }
}

private fun formatBytes(bytes: Long): String = when {
    bytes >= 1_000_000 -> String.format(Locale.FRANCE, "%.1f Mo", bytes / 1_000_000.0)
    bytes >= 1_000 -> String.format(Locale.FRANCE, "%.0f Ko", bytes / 1_000.0)
    else -> "$bytes o"
}

private fun typeOf(file: String): String = file.substringBefore('/')
