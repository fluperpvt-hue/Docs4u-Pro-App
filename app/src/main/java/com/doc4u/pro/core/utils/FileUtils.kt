package com.doc4u.pro.core.utils

import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import android.provider.OpenableColumns
import java.io.FileOutputStream
import com.doc4u.pro.core.model.FileItem
import com.doc4u.pro.core.model.FileType
import org.apache.poi.ss.usermodel.DataFormatter
import org.apache.poi.ss.usermodel.WorkbookFactory
import org.apache.poi.sl.usermodel.SlideShowFactory
import org.apache.poi.sl.usermodel.TextShape
import org.apache.poi.xwpf.usermodel.XWPFDocument
import java.io.File
import java.io.FileInputStream
import java.lang.StringBuilder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.log10
import kotlin.math.pow

object FileUtils {

    fun extractTextFromDocx(path: String): String {
        return try {
            val fis = FileInputStream(path)
            val document = XWPFDocument(fis)
            val paragraphs = document.paragraphs
            val text = paragraphs.joinToString("\n") { it.text }
            document.close()
            fis.close()
            text
        } catch (e: Exception) {
            e.printStackTrace()
            "Error extracting text from DOCX"
        }
    }

    fun extractTextFromXlsx(path: String): String {
        return try {
            val fis = FileInputStream(path)
            val workbook = WorkbookFactory.create(fis)
            val sb = StringBuilder()
            val formatter = DataFormatter()
            for (i in 0 until workbook.numberOfSheets) {
                val sheet = workbook.getSheetAt(i)
                sb.append("Sheet: ${sheet.sheetName}\n")
                for (row in sheet) {
                    for (cell in row) {
                        sb.append(formatter.formatCellValue(cell)).append("\t")
                    }
                    sb.append("\n")
                }
                sb.append("\n")
            }
            workbook.close()
            fis.close()
            sb.toString()
        } catch (e: Exception) {
            e.printStackTrace()
            "Error extracting text from Excel"
        }
    }

    fun extractTextFromPptx(path: String): String {
        return try {
            val fis = FileInputStream(path)
            val ppt = SlideShowFactory.create(fis)
            val sb = StringBuilder()
            for (slide in ppt.slides) {
                for (shape in slide.shapes) {
                    if (shape is TextShape<*, *>) {
                        sb.append(shape.text).append("\n")
                    }
                }
                sb.append("\n--- Slide ${slide.slideNumber} ---\n\n")
            }
            ppt.close()
            fis.close()
            sb.toString()
        } catch (e: Exception) {
            e.printStackTrace()
            "Error extracting text from PowerPoint"
        }
    }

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
            mimeType.startsWith("image/") -> FileType.IMAGE
            File(path).isDirectory -> FileType.FOLDER
            else -> FileType.ALL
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
