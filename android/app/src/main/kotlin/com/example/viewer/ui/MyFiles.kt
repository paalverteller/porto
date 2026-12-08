package com.example.viewer.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract

// porto-patch: 35

private const val STORAGE_AUTHORITY = "com.android.externalstorage.documents"

// Document id of Documents/Porto-files on the primary storage: the folder that PortoFiles writes to.
private const val FOLDER_DOCUMENT_ID = "primary:Documents/Porto-files"

internal fun portoFolderUri(): Uri = DocumentsContract.buildDocumentUri(STORAGE_AUTHORITY, FOLDER_DOCUMENT_ID)

/** Shows the Porto-files folder in the phone's file manager. Returns false when no app can show a folder. */
internal fun openPortoFolder(context: Context): Boolean {
    val intent = Intent(Intent.ACTION_VIEW).setDataAndType(portoFolderUri(), DocumentsContract.Document.MIME_TYPE_DIR)
    return try {
        context.startActivity(intent)
        true
    } catch (expected: ActivityNotFoundException) {
        false
    } catch (expected: SecurityException) {
        false
    }
}
