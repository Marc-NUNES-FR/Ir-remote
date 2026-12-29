package com.marcnunes.irremote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.marcnunes.irremote.data.IrDatabaseRepository
import com.marcnunes.irremote.data.RemotesStore
import com.marcnunes.irremote.data.SettingsStore
import com.marcnunes.irremote.ir.IrSender
import com.marcnunes.irremote.ui.AppRoot
import com.marcnunes.irremote.ui.theme.IrRemoteTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = IrDatabaseRepository(this)
        val store = RemotesStore(this)
        val settings = SettingsStore(this)
        val sender = IrSender(this)
        setContent {
            IrRemoteTheme {
                AppRoot(repository = repository, store = store, settings = settings, sender = sender)
            }
        }
    }
}
