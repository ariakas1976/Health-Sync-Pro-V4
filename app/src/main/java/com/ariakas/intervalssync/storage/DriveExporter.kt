package com.ariakas.intervalssync.storage

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile

class DriveExporter(
    private val context: Context
) {

    fun saveFit(
        folderUri: String,
        fileName: String,
        data: ByteArray
    ) {

        val tree =
            DocumentFile.fromTreeUri(
                context,
                Uri.parse(folderUri)
            ) ?: return

        val file =
            tree.createFile(
                "application/octet-stream",
                fileName
            ) ?: return

        context.contentResolver
            .openOutputStream(file.uri)
            ?.use {
                it.write(data)
            }
    }
}
