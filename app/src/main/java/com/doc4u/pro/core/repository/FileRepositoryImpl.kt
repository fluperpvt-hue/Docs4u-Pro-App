package com.doc4u.pro.core.repository

import android.content.Context
import com.doc4u.pro.core.model.FileItem
import com.doc4u.pro.core.model.FileType
import com.doc4u.pro.core.utils.FileUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FileRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : FileRepository {

    private val _bookmarkedPaths = MutableStateFlow<Set<String>>(emptySet())
    private val sharedPrefs = context.getSharedPreferences("bookmarks", Context.MODE_PRIVATE)

    init {
        _bookmarkedPaths.value = sharedPrefs.getStringSet("paths", emptySet()) ?: emptySet()
    }

    override fun getAllFiles(fileType: FileType): Flow<List<FileItem>> = flow {
        emit(FileUtils.getAllFiles(context, fileType))
    }.flowOn(Dispatchers.IO)

    override fun getFilesByPath(path: String): Flow<List<FileItem>> = flow {
        emit(FileUtils.getFilesByPath(path))
    }.flowOn(Dispatchers.IO)

    override fun getBookmarkedFiles(): Flow<List<FileItem>> = combine(
        flow { emit(FileUtils.getAllFiles(context, FileType.ALL)) },
        _bookmarkedPaths
    ) { all, bookmarks ->
        all.filter { bookmarks.contains(it.path) }.map { it.copy(isBookmarked = true) }
    }.flowOn(Dispatchers.IO)

    override suspend fun toggleBookmark(fileItem: FileItem) {
        val current = _bookmarkedPaths.value.toMutableSet()
        if (current.contains(fileItem.path)) {
            current.remove(fileItem.path)
        } else {
            current.add(fileItem.path)
        }
        _bookmarkedPaths.value = current
        sharedPrefs.edit().putStringSet("paths", current).apply()
    }

    override suspend fun renameFile(fileItem: FileItem, newName: String): Result<Boolean> {
        return try {
            val oldFile = File(fileItem.path)
            val parent = oldFile.parentFile
            val newFile = File(parent, newName)
            if (oldFile.renameTo(newFile)) {
                Result.success(true)
            } else {
                Result.failure(Exception("Rename failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteFile(fileItem: FileItem): Result<Boolean> {
        return try {
            val file = File(fileItem.path)
            if (file.delete()) {
                Result.success(true)
            } else {
                Result.failure(Exception("Delete failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun copyFile(fileItem: FileItem, destinationPath: String): Result<Boolean> {
        return try {
            val source = File(fileItem.path)
            val dest = File(destinationPath, source.name)
            source.copyTo(dest, overwrite = true)
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun moveFile(fileItem: FileItem, destinationPath: String): Result<Boolean> {
        return try {
            val source = File(fileItem.path)
            val dest = File(destinationPath, source.name)
            if (source.renameTo(dest)) {
                Result.success(true)
            } else {
                // Fallback to copy and delete if rename fails (e.g. across volumes)
                source.copyTo(dest, overwrite = true)
                if (source.delete()) {
                    Result.success(true)
                } else {
                    Result.failure(Exception("Move failed during delete"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createFolder(parentPath: String, folderName: String): Result<Boolean> {
        return try {
            val folder = File(parentPath, folderName)
            if (folder.exists()) {
                Result.failure(Exception("Folder already exists"))
            } else if (folder.mkdirs()) {
                Result.success(true)
            } else {
                Result.failure(Exception("Failed to create folder"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
