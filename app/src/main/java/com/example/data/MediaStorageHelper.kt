package com.example.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class CopiedMedia(
    val path: String,
    val displayName: String,
    val isVideo: Boolean
)

object MediaStorageHelper {
    private const val MEDIA_DIR = "media"
    private const val MUSIC_DIR = "assets/music"

    suspend fun copyMediaToAppStorage(context: Context, uri: Uri): CopiedMedia? =
        withContext(Dispatchers.IO) {
            try {
                val resolver = context.contentResolver
                val mimeType = resolver.getType(uri).orEmpty()
                val isVideo = mimeType.startsWith("video/")
                val ext = MimeTypeMap.getSingleton()
                    .getExtensionFromMimeType(mimeType)
                    ?: if (isVideo) "mp4" else "jpg"

                val originalName = queryDisplayName(context, uri)
                    ?: if (isVideo) "Video Memory" else "Photo Memory"

                val dir = File(context.filesDir, MEDIA_DIR).apply { mkdirs() }
                val dest = File(dir, "mem_${UUID.randomUUID()}.$ext")

                resolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(dest).use { output ->
                        input.copyTo(output)
                    }
                } ?: return@withContext null

                CopiedMedia(
                    path = dest.absolutePath,
                    displayName = originalName.substringBeforeLast('.').ifBlank { originalName },
                    isVideo = isVideo
                )
            } catch (_: Exception) {
                null
            }
        }

    suspend fun copyMusicToAssetsDir(context: Context, uri: Uri): Pair<String, String>? =
        withContext(Dispatchers.IO) {
            try {
                val resolver = context.contentResolver
                val mimeType = resolver.getType(uri).orEmpty()
                val ext = MimeTypeMap.getSingleton()
                    .getExtensionFromMimeType(mimeType)
                    ?.takeIf { it.isNotBlank() }
                    ?: "mp3"
                val displayName = queryDisplayName(context, uri) ?: "our_song.$ext"
                val safeFileName = "seenay_say_tum_mere.$ext"

                val dir = File(context.filesDir, MUSIC_DIR).apply { mkdirs() }
                // Clean older copies so storage stays light
                dir.listFiles()?.forEach { it.delete() }
                val dest = File(dir, safeFileName)

                resolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(dest).use { output ->
                        input.copyTo(output)
                    }
                } ?: return@withContext null

                dest.absolutePath to displayName
            } catch (_: Exception) {
                null
            }
        }

    fun deleteLocalFile(path: String?) {
        if (path.isNullOrBlank()) return
        try {
            val file = File(path)
            if (file.exists()) {
                file.delete()
            }
        } catch (_: Exception) {
        }
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else null
            }
        } catch (_: Exception) {
            null
        }
    }
}
