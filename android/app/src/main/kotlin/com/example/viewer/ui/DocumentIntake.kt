package com.example.viewer.ui

import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.OpenableColumns
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

@Singleton
class DocumentIntake @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val ownAuthorities: Set<String> by lazy {
        resolveAuthorities()
    }

fun accepts(uri: Uri): Boolean {
    if (uri.scheme != "content") return false
    val authority = uri.encodedAuthority ?: return false
    if (authority != uri.authority) return false
    return try {
        IncomingPolicy.accepts(uri.scheme, authority, ownAuthorities)
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (expected: Exception) {
        false
    }
}

fun name(uri: Uri): String {
    val value = try {
        val columns = arrayOf(OpenableColumns.DISPLAY_NAME)
        context.contentResolver.query(uri, columns, null, null, null)?.use { cursor ->
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index >= 0 && cursor.moveToFirst() && !cursor.isNull(index)) {
                cursor.getString(index)
            } else {
                null
            }
        }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (expected: RuntimeException) {
        null
    }
    return IncomingPolicy.displayName(value, uri.lastPathSegment)
}

fun mime(uri: Uri): String? =
    try {
        IncomingPolicy.mime(context.contentResolver.getType(uri))
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (expected: RuntimeException) {
        null
    }

@Suppress("DEPRECATION")
    private fun resolveAuthorities(): Set<String> {
    val info = context.packageManager.getPackageInfo(
        context.packageName,
        PackageManager.GET_PROVIDERS,
    )
    val providers = info.providers.orEmpty().mapNotNull { it.authority }
    val reports = context.packageName.lowercase(Locale.ROOT) + ".reports"
    return IncomingPolicy.authorities(providers + reports)
}

}
