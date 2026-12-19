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
import kotlin.coroutines.cancellation.CancellationException

data class HistoryEntry(val uri: String, val name: String, val openedAt: Long)

@Singleton
class HistoryStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val prefs = context.getSharedPreferences(
        PREFS, Context.MODE_PRIVATE,
    )
    private val lock = Any()
    private val mutable = MutableStateFlow(decode(prefs.getString(KEY, null)))

    val entries: StateFlow<List<HistoryEntry>> = mutable.asStateFlow()

    fun record(
        uri: Uri,
        name: String,
        persistable: Boolean = false,
        current: () -> Boolean = { true },
    ) {
        synchronized(lock) {
            if (!current()) return
            val key = uri.toString()
            val entry = HistoryEntry(key, name, System.currentTimeMillis())
            val existing = mutable.value.associateBy { it.uri }
            val history = RecentDocuments(mutable.value.map { it.uri })
            val dropped = history.record(key)
            val updated = history.current.mapNotNull { address ->
                if (address == key) entry else existing[address]
            }
            if (!current()) return
            save(updated)
            if (persistable) keepAccess(uri)
            dropped.forEach { releaseAccess(Uri.parse(it)) }
        }
    }

    fun remove(uri: Uri, current: () -> Boolean = { true }) {
        synchronized(lock) {
            if (!current()) return
            val history = RecentDocuments(mutable.value.map { it.uri })
            if (!history.remove(uri.toString())) return
            save(mutable.value.filter { it.uri in history.current })
            releaseAccess(uri)
        }
    }

    fun clear() {
        synchronized(lock) {
            val history = RecentDocuments(mutable.value.map { it.uri })
            val removed = history.clear()
            save(emptyList())
            removed.forEach { releaseAccess(Uri.parse(it)) }
        }
    }

    private fun save(list: List<HistoryEntry>) {
        prefs.edit().putString(KEY, encode(list)).apply()
        mutable.value = list
    }

    private fun keepAccess(uri: Uri) {
        try {
            context.contentResolver.takePersistableUriPermission(
                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (expected: RuntimeException) {
            // Transient grants cannot always be persisted.
        }
    }

    private fun releaseAccess(uri: Uri) {
        try {
            context.contentResolver.releasePersistableUriPermission(
                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (expected: RuntimeException) {
            // No persisted grant remains.
        }
    }

    private companion object {
        const val PREFS = "porto_history"
        const val KEY = "entries"

        fun encode(list: List<HistoryEntry>): String {
            val array = JSONArray()
            list.forEach {
                array.put(
                    JSONObject()
                        .put("uri", it.uri)
                        .put("name", it.name)
                        .put("at", it.openedAt),
                )
            }
            return array.toString()
        }

        fun decode(text: String?): List<HistoryEntry> {
            if (text.isNullOrEmpty()) return emptyList()
            return try {
                val array = JSONArray(text)
                (0 until array.length()).map { index ->
                    val item = array.getJSONObject(index)
                    HistoryEntry(
                        item.getString("uri"),
                        item.getString("name"),
                        item.optLong("at"),
                    )
                }.distinctBy { it.uri }
            } catch (expected: JSONException) {
                emptyList()
            }
        }
    }
}
