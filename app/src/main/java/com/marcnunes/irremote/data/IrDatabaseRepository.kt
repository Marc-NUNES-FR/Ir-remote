package com.marcnunes.irremote.data

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class IrDatabaseRepository(context: Context) {

    private val cacheDir = File(context.filesDir, "db-cache").apply { mkdirs() }

    suspend fun loadCatalog(): List<BrandEntry> = withContext(Dispatchers.IO) {
        val root = JSONObject(fetch("index.json"))
        val entries = mutableListOf<BrandEntry>()
        val types = root.optJSONArray("device_types") ?: return@withContext entries
        for (t in 0 until types.length()) {
            val type = types.getJSONObject(t)
            val typeName = type.optString("name")
            val files = type.optJSONArray("files") ?: continue
            for (f in 0 until files.length()) {
                val file = files.optString(f)
                if (file.isEmpty()) continue
                val brand = file.substringAfterLast('/').removeSuffix(".json").replace('_', ' ')
                entries.add(BrandEntry(deviceType = typeName, brand = brand, file = file))
            }
        }
        entries
    }

    suspend fun loadBrand(deviceType: String, file: String): List<IrRemote> = withContext(Dispatchers.IO) {
        val cached = File(cacheDir, file.replace('/', '_'))
        val text = if (cached.isFile) cached.readText() else fetch(file).also { cached.writeText(it) }
        val root = JSONObject(text)
        val remotesJson = root.optJSONObject("remotes") ?: return@withContext emptyList()
        val out = mutableListOf<IrRemote>()
        for (key in remotesJson.keys()) {
            val remote = remotesJson.getJSONObject(key)
            val codesJson = remote.optJSONArray("codes") ?: continue
            val codes = mutableListOf<IrCode>()
            for (c in 0 until codesJson.length()) {
                val code = codesJson.getJSONObject(c)
                val dataArr = code.optJSONArray("data")
                codes.add(
                    IrCode(
                        name = code.optString("name"),
                        type = code.optString("type"),
                        protocol = code.optStringOrNull("protocol"),
                        address = code.optStringOrNull("address"),
                        command = code.optStringOrNull("command"),
                        frequency = code.optIntOrNull("frequency"),
                        dutyCycle = code.optDoubleOrNull("duty_cycle"),
                        data = dataArr?.let { arr -> List(arr.length()) { arr.optInt(it) } },
                    ),
                )
            }
            out.add(IrRemote(key = key, file = file, codes = codes))
        }
        out
    }

    private fun fetch(path: String): String {
        val connection = URL(BASE_URL + path).openConnection() as HttpURLConnection
        connection.connectTimeout = 10000
        connection.readTimeout = 15000
        try {
            if (connection.responseCode !in 200..299) {
                throw java.io.IOException("HTTP ${connection.responseCode} pour $path")
            }
            return connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private fun JSONObject.optStringOrNull(key: String): String? =
        if (isNull(key)) null else optString(key).ifEmpty { null }

    private fun JSONObject.optIntOrNull(key: String): Int? = if (isNull(key)) null else optInt(key)

    private fun JSONObject.optDoubleOrNull(key: String): Double? = if (isNull(key)) null else optDouble(key)

    companion object {
        private const val BASE_URL =
            "https://raw.githubusercontent.com/Marc-NUNES-FR/Ir-remote_database/main/database/"
    }
}
