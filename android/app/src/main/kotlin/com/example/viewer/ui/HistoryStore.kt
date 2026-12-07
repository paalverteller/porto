package com.example.viewer.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

/** One remembered file: the content address, its display name and when it was last opened. */
data class HistoryEntry(val uri: String, val name: String, val openedAt: Long)

/**
 * The last [MAX_ENTRIES] files that were opened, newest first, kept in the app-private SharedPreferences (no network,
 * no database). Only the address is stored, never the file. The methods block on disk: call them off the main thread.
 *
 * Every opened file is first copied into the Porto-files folder ([PortoFiles]) and the entry points at that private copy,
 * so it opens again after a restart whatever permission the original address came with. If a file cannot be copied
 * (too big, no space) the original address is kept; that entry needs a persisted read permission, which only files chosen
 * with "Open file" can have. An entry that fails to open is removed by the caller, together with its copy.
 */
@Singleton
class HistoryStore @Inject constructor(
    @ApplicationContext private val context: Context,
    private val portoFiles: PortoFiles,
) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val lock = Any()
    private val mutable = MutableStateFlow(decode(prefs.getString(KEY, null)))
    val entries: StateFlow<List<HistoryEntry>> = mutable.asStateFlow()

    fun record(uri: Uri, name: String) {
        synchronized(lock) {
            val key = uri.toString()
            val entry = HistoryEntry(key, name, System.currentTimeMillis())
            val all = listOf(entry) + mutable.value.filter { it.uri != key }
            keepAccess(uri)
            all.drop(MAX_ENTRIES).forEach { discard(Uri.parse(it.uri)) }
            val kept = all.take(MAX_ENTRIES)
            save(kept)
            portoFiles.prune(kept.map { it.uri })
        }
    }

    fun remove(uri: Uri) {
        synchronized(lock) {
            val key = uri.toString()
            if (mutable.value.none { it.uri == key }) return
            discard(uri)
            save(mutable.value.filter { it.uri != key })
        }
    }

    fun clear() {
        synchronized(lock) {
            mutable.value.forEach { releaseAccess(Uri.parse(it.uri)) }
            portoFiles.deleteAll()
            save(emptyList())
        }
    }

    private fun save(list: List<HistoryEntry>) {
        prefs.edit().putString(KEY, encode(list)).apply()
        mutable.value = list
    }

    private fun discard(uri: Uri) {
        releaseAccess(uri)
        portoFiles.delete(uri)
    }

    private fun keepAccess(uri: Uri) {
        try {
            context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } catch (expected: SecurityException) {
            // Not a persistable grant (opened from another app): the entry may stop working after a restart.
        }
    }

    private fun releaseAccess(uri: Uri) {
        try {
            context.contentResolver.releasePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } catch (expected: SecurityException) {
            // Nothing was persisted for this address.
        }
    }

    private companion object {
        const val PREFS = "porto_history"
        const val KEY = "entries"
        const val MAX_ENTRIES = 10

        fun encode(list: List<HistoryEntry>): String {
            val array = JSONArray()
            list.forEach { array.put(JSONObject().put("uri", it.uri).put("name", it.name).put("at", it.openedAt)) }
            return array.toString()
        }

        fun decode(text: String?): List<HistoryEntry> {
            if (text.isNullOrEmpty()) return emptyList()
            return try {
                val array = JSONArray(text)
                (0 until array.length()).map { index ->
                    val item = array.getJSONObject(index)
                    HistoryEntry(item.getString("uri"), item.getString("name"), item.optLong("at"))
                }
            } catch (expected: JSONException) {
                emptyList()
            }
        }
    }
}
