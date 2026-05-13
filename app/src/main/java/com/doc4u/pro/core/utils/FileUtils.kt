package com.doc4u.pro.core.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.Log
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.core.content.FileProvider
import com.doc4u.pro.core.model.FileItem
import com.doc4u.pro.core.model.FileType
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.log10
import kotlin.math.pow

object FileUtils {

    fun getFileItemFromUri(context: Context, uri: Uri): FileItem? {
        return try {
            if (uri.scheme == "file") {
                val file = File(uri.path ?: return null)
                return FileItem(
                    name = file.name,
                    path = file.absolutePath,
                    date = formatDate(file.lastModified()),
                    size = formatSize(file.length()),
                    type = getFileTypeFromMime("", file.path)
                )
            }

            var name = "Unknown"
            var size = 0L
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (cursor.moveToFirst()) {
                    if (nameIndex != -1) name = cursor.getString(nameIndex)
                    if (sizeIndex != -1) size = cursor.getLong(sizeIndex)
                }
            }

            var path = ""
            // Try to get path from MediaStore
            val projection = arrayOf(MediaStore.MediaColumns.DATA)
            try {
                context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val columnIndex = cursor.getColumnIndex(MediaStore.MediaColumns.DATA)
                        if (columnIndex != -1) {
                            path = cursor.getString(columnIndex) ?: ""
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            if (path.isEmpty() || !File(path).exists()) {
                // Copy to cache if path is not available or not accessible
                val cacheFile = File(context.cacheDir, name)
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(cacheFile).use { output ->
                        input.copyTo(output)
                    }
                }
                path = cacheFile.absolutePath
            }

            FileItem(
                name = name,
                path = path,
                date = formatDate(System.currentTimeMillis()),
                size = formatSize(size),
                type = getFileTypeFromMime(context.contentResolver.getType(uri) ?: "", name)
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun getAllFiles(context: Context, fileType: FileType = FileType.ALL): List<FileItem> {
        val fileList = mutableListOf<FileItem>()
        val contentResolver = context.contentResolver

        val uri = MediaStore.Files.getContentUri("external")
        
        val projection = arrayOf(
            MediaStore.Files.FileColumns.DISPLAY_NAME,
            MediaStore.Files.FileColumns.DATA,
            MediaStore.Files.FileColumns.SIZE,
            MediaStore.Files.FileColumns.DATE_MODIFIED,
            MediaStore.Files.FileColumns.MIME_TYPE,
        )

        val selection = when (fileType) {
            FileType.PDF -> "${MediaStore.Files.FileColumns.MIME_TYPE} = ?"
            FileType.WORD -> "${MediaStore.Files.FileColumns.MIME_TYPE} IN (?, ?, ?)"
            FileType.EXCEL -> "${MediaStore.Files.FileColumns.MIME_TYPE} IN (?, ?, ?)"
            FileType.PPT -> "${MediaStore.Files.FileColumns.MIME_TYPE} IN (?, ?, ?)"
            FileType.IMAGE -> "${MediaStore.Files.FileColumns.MIME_TYPE} LIKE ?"
            FileType.TXT -> "${MediaStore.Files.FileColumns.MIME_TYPE} = ?"
            FileType.ALL -> "(${MediaStore.Files.FileColumns.MIME_TYPE} IS NOT NULL)"
            FileType.FOLDER -> null
        }

        val selectionArgs = when (fileType) {
            FileType.PDF -> arrayOf("application/pdf")
            FileType.WORD -> arrayOf("application/msword", "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "application/vnd.openxmlformats-officedocument.wordprocessingml.template")
            FileType.EXCEL -> arrayOf("application/vnd.ms-excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "application/vnd.openxmlformats-officedocument.spreadsheetml.template")
            FileType.PPT -> arrayOf("application/vnd.ms-powerpoint", "application/vnd.openxmlformats-officedocument.presentationml.presentation", "application/vnd.openxmlformats-officedocument.presentationml.template")
            FileType.IMAGE -> arrayOf("image/%")
            FileType.TXT -> arrayOf("text/plain")
            FileType.ALL -> null
            FileType.FOLDER -> null
        }

        val sortOrder = "${MediaStore.Files.FileColumns.DATE_MODIFIED} DESC"

        try {
            contentResolver.query(uri, projection, selection, selectionArgs, sortOrder)?.use { cursor ->
                val nameIndex = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DISPLAY_NAME)
                val pathIndex = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATA)
                val sizeIndex = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.SIZE)
                val dateIndex = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATE_MODIFIED)
                val mimeIndex = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.MIME_TYPE)

                while (cursor.moveToNext()) {
                    val name = cursor.getString(nameIndex) ?: "Unknown"
                    val path = cursor.getString(pathIndex) ?: ""
                    val sizeBytes = cursor.getLong(sizeIndex)
                    val dateSeconds = cursor.getLong(dateIndex)
                    val mimeType = cursor.getString(mimeIndex) ?: ""

                    val type = getFileTypeFromMime(mimeType, path)
                    
                    if (fileType != FileType.ALL && type != fileType) continue
                    if (fileType == FileType.ALL && type == FileType.ALL) continue

                    fileList.add(
                        FileItem(
                            name = name,
                            path = path,
                            date = formatDate(dateSeconds * 1000),
                            size = formatSize(sizeBytes),
                            type = type,
                            lastModified = dateSeconds * 1000
                        )
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return fileList
    }

    fun getFilesByPath(path: String): List<FileItem> {
        val directory = File(path)
        val files = directory.listFiles() ?: return emptyList()
        
        return files.map { file ->
            val type = if (file.isDirectory) FileType.FOLDER else getFileTypeFromMime("", file.path)
            FileItem(
                name = file.name,
                path = file.path,
                date = formatDate(file.lastModified()),
                size = if (file.isDirectory) "${file.listFiles()?.size ?: 0} items" else formatSize(file.length()),
                type = type,
                isFolder = file.isDirectory,
                lastModified = file.lastModified()
            )
        }.sortedWith(compareByDescending<FileItem> { it.isFolder }.thenBy { it.name.lowercase() })
    }

    fun getRootPath(): String {
        return android.os.Environment.getExternalStorageDirectory().absolutePath
    }

    private fun getFileTypeFromMime(mimeType: String, path: String): FileType {
        return when {
            mimeType == "application/pdf" || path.endsWith(".pdf", true) -> FileType.PDF
            mimeType.contains("word") || path.endsWith(".doc", true) || path.endsWith(".docx", true) -> FileType.WORD
            mimeType.contains("excel") || mimeType.contains("spreadsheet") || path.endsWith(".xls", true) || path.endsWith(".xlsx", true) -> FileType.EXCEL
            mimeType.contains("powerpoint") || mimeType.contains("presentation") || path.endsWith(".ppt", true) || path.endsWith(".pptx", true) -> FileType.PPT
            mimeType == "text/plain" || path.endsWith(".txt", true) -> FileType.TXT
            mimeType.startsWith("image/") || path.endsWith(".jpg", true) || path.endsWith(".jpeg", true) || 
                    path.endsWith(".png", true) || path.endsWith(".webp", true) || 
                    path.endsWith(".gif", true) || path.endsWith(".bmp", true) -> FileType.IMAGE
            File(path).isDirectory -> FileType.FOLDER
            else -> FileType.ALL
        }
    }

    fun getMimeType(path: String): String {
        val extension = path.substringAfterLast(".").lowercase()
        val mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension)
        if (mime != null) return mime

        return when (extension) {
            "pdf" -> "application/pdf"
            "doc" -> "application/msword"
            "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            "xls" -> "application/vnd.ms-excel"
            "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            "ppt" -> "application/vnd.ms-powerpoint"
            "pptx" -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"
            "txt" -> "text/plain"
            "jpg", "jpeg", "png", "webp" -> "image/*"
            else -> "application/*"
        }
    }

    fun openFileExternally(context: Context, fileItem: FileItem) {
        val file = File(fileItem.path)
        if (!file.exists()) {
            Toast.makeText(context, "File does not exist: ${fileItem.path}", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                file
            )

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, getMimeType(fileItem.path))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            val chooser = Intent.createChooser(intent, "Open with")
            context.startActivity(chooser)
        } catch (e: ActivityNotFoundException) {
            Log.e("FileUtils", "No app found to open file: ${fileItem.path}", e)
            Toast.makeText(context, "No app found to open this file", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Log.e("FileUtils", "Error opening file: ${fileItem.path}", e)
            Toast.makeText(context, "Error: ${e.javaClass.simpleName} - ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    fun formatSize(size: Long): String {
        if (size <= 0) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        val digitGroups = (log10(size.toDouble()) / log10(1024.0)).toInt()
        return String.format(Locale.getDefault(), "%.1f %s", size / 1024.0.pow(digitGroups.toDouble()), units[digitGroups])
    }

    fun getStorageInfo(): Pair<Long, Long> {
        return try {
            val path = android.os.Environment.getExternalStorageDirectory()
            val stat = android.os.StatFs(path.path)
            val blockSize = stat.blockSizeLong
            val totalBlocks = stat.blockCountLong
            val availableBlocks = stat.availableBlocksLong
            Pair(totalBlocks * blockSize, (totalBlocks - availableBlocks) * blockSize)
        } catch (e: Exception) {
            Pair(0L, 0L)
        }
    }
}
