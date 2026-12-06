package com.marcnunes.irremote.ui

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
import com.marcnunes.irremote.ir.IrSender
import kotlinx.coroutines.launch

sealed interface Screen {
    data object Home : Screen
    data object Brands : Screen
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
    sender: IrSender,
) {
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    var saved by remember { mutableStateOf(store.load()) }
    var leanMode by remember { mutableStateOf(true) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun showMessage(text: String) {
        scope.launch { snackbar.showSnackbar(text) }
    }

    var catalogState by remember { mutableStateOf<Result<List<BrandEntry>>?>(null) }

    LaunchedEffect(Unit) {
        catalogState = runCatching { repository.loadCatalog() }
    }

    fun reloadCatalog() {
        scope.launch {
            catalogState = runCatching { repository.loadCatalog() }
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
                )
                Screen.Brands -> {
                    val state = catalogState
                    BrandsScreen(
                        catalog = state?.getOrNull(),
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

private fun typeOf(file: String): String = file.substringBefore('/')
