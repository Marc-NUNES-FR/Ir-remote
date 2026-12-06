package com.marcnunes.irremote.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class RemotesStore(context: Context) {

    private val prefs = context.getSharedPreferences("saved_remotes", Context.MODE_PRIVATE)

    fun load(): List<SavedRemote> {
        val text = prefs.getString(KEY, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(text)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                SavedRemote(
                    label = o.getString("label"),
                    deviceType = o.getString("deviceType"),
                    file = o.getString("file"),
                    remoteKey = o.getString("remoteKey"),
                )
            }
        }.getOrDefault(emptyList())
    }

    fun save(remotes: List<SavedRemote>) {
        val arr = JSONArray()
        remotes.forEach { r ->
            arr.put(
                JSONObject()
                    .put("label", r.label)
                    .put("deviceType", r.deviceType)
                    .put("file", r.file)
                    .put("remoteKey", r.remoteKey),
            )
        }
        prefs.edit().putString(KEY, arr.toString()).apply()
    }

    companion object {
        private const val KEY = "remotes"
    }
}
