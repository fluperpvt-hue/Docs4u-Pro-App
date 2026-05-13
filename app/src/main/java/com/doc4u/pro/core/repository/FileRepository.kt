package com.doc4u.pro.core.repository

import com.doc4u.pro.core.model.FileItem
import com.doc4u.pro.core.model.FileType
import kotlinx.coroutines.flow.Flow

interface FileRepository {
    fun getAllFiles(fileType: FileType): Flow<List<FileItem>>
    fun getFilesByPath(path: String): Flow<List<FileItem>>
    fun getBookmarkedFiles(): Flow<List<FileItem>>
    suspend fun toggleBookmark(fileItem: FileItem)
    suspend fun renameFile(fileItem: FileItem, newName: String): Result<Boolean>
    suspend fun deleteFile(fileItem: FileItem): Result<Boolean>
    suspend fun copyFile(fileItem: FileItem, destinationPath: String): Result<Boolean>
    suspend fun moveFile(fileItem: FileItem, destinationPath: String): Result<Boolean>
    suspend fun createFolder(parentPath: String, folderName: String): Result<Boolean>
}
