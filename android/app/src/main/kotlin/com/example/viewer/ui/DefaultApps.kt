package com.example.viewer.ui

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.example.viewer.R

private const val DOCX_MIME = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
private const val ODT_MIME = "application/vnd.oasis.opendocument.text"
private const val SYSTEM_PACKAGE = "android"

/** File types for which Porto can become the default app. [mime] is what other apps put into their VIEW intent. */
enum class DefaultKind(val mime: String, val pickerTypes: Array<String>, val label: Int) {
    Pdf("application/pdf", arrayOf("application/pdf"), R.string.default_kind_pdf),
    Docx(DOCX_MIME, arrayOf(DOCX_MIME), R.string.default_kind_docx),
    Odt(ODT_MIME, arrayOf(ODT_MIME), R.string.default_kind_odt),
    Text("text/plain", arrayOf("text/plain"), R.string.default_kind_text),
    Markdown("text/markdown", arrayOf("*/*"), R.string.default_kind_markdown),
}

/** Who opens a file of a given type when another app asks to view it. */
sealed interface DefaultStatus {
    data object Ours : DefaultStatus

    /** No default is stored: Android shows its own "open with" window. */
    data object NotSet : DefaultStatus

    data class Other(val packageName: String, val label: String) : DefaultStatus
}

/**
 * Android does not let an app make itself the default for file types. The only way is the system "open with" window
 * with its "Always" choice, which appears when the type has several handlers and no stored default. These helpers ask
 * the system what would happen and build the intents for the guided flow.
 */
object DefaultApps {
    fun viewIntent(uri: Uri, kind: DefaultKind): Intent =
        Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, kind.mime)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

    fun settingsIntent(packageName: String): Intent =
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))

    fun status(context: Context, kind: DefaultKind, uri: Uri): DefaultStatus {
        val pm = context.packageManager
        val info = resolve(pm, viewIntent(uri, kind))?.activityInfo ?: return DefaultStatus.NotSet
        return when {
            info.packageName == context.packageName -> DefaultStatus.Ours
            info.packageName == SYSTEM_PACKAGE || info.name.endsWith("ResolverActivity") -> DefaultStatus.NotSet
            else -> DefaultStatus.Other(info.packageName, labelOf(pm, info.applicationInfo, info.packageName))
        }
    }

    private fun labelOf(pm: PackageManager, app: android.content.pm.ApplicationInfo?, fallback: String): String =
        if (app == null) fallback else pm.getApplicationLabel(app).toString()

    private fun resolve(pm: PackageManager, intent: Intent): ResolveInfo? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.resolveActivity(intent, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()))
        } else {
            resolveLegacy(pm, intent)
        }

    @Suppress("DEPRECATION")
    private fun resolveLegacy(pm: PackageManager, intent: Intent): ResolveInfo? =
        pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
}
