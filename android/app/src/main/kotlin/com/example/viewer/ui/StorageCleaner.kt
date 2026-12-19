package com.example.viewer.ui

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StorageCleaner @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun clean(): Long = ReaderWorkspace.clean(context.cacheDir)
}
