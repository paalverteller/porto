package com.example.viewer.core.data.spool

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SpoolDirs @Inject constructor(
    @ApplicationContext context: Context,
) {
    val snapshots: File = File(context.filesDir, "spool/snapshots").apply { mkdirs() }
    val cache: File = File(context.cacheDir, "spool/cache").apply { mkdirs() }
    val reports: File = File(context.cacheDir, "reports").apply { mkdirs() }
}
