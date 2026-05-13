package com.doc4u.pro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.doc4u.pro.core.model.FileItem
import com.doc4u.pro.core.model.FileType
import com.doc4u.pro.core.repository.FileRepository
import com.doc4u.pro.core.utils.FileUtils
import android.content.Context
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: FileRepository
) : ViewModel() {

    private val _allFiles = MutableStateFlow<List<FileItem>>(emptyList())
    private val _bookmarkedPaths = MutableStateFlow<Set<String>>(emptySet())
    private val _currentDirectoryFiles = MutableStateFlow<List<FileItem>>(emptyList())
    private val _searchResults = MutableStateFlow<List<FileItem>>(emptyList())
    private val _sortBy = MutableStateFlow("date") // "name", "date", "size"
    val sortBy: StateFlow<String> = _sortBy.asStateFlow()

    // Derived state for the UI - Always synced with bookmarks
    val recentFiles: StateFlow<List<FileItem>> = combine(_allFiles, _bookmarkedPaths) { all, bookmarks ->
        all.map { it.copy(isBookmarked = bookmarks.contains(it.path)) }.take(20)
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val bookmarkedFiles: StateFlow<List<FileItem>> = combine(_allFiles, _bookmarkedPaths) { all, bookmarks ->
        all.filter { bookmarks.contains(it.path) }.map { it.copy(isBookmarked = true) }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val filesByType: StateFlow<Map<FileType, List<FileItem>>> = combine(_allFiles, _bookmarkedPaths) { all, bookmarks ->
        all.map { it.copy(isBookmarked = bookmarks.contains(it.path)) }.groupBy { it.type }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyMap())

    val currentDirectoryFilesUI: StateFlow<List<FileItem>> = combine(_currentDirectoryFiles, _bookmarkedPaths, _sortBy) { files, bookmarks, sort ->
        val updated = files.map { it.copy(isBookmarked = bookmarks.contains(it.path)) }
        when (sort) {
            "name" -> updated.sortedBy { it.name.lowercase() }
            "size" -> updated.sortedByDescending { it.size }
            else -> updated.sortedByDescending { it.lastModified }
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val searchResultsUI: StateFlow<List<FileItem>> = combine(_searchResults, _bookmarkedPaths, _sortBy) { results, bookmarks, sort ->
        val updated = results.map { it.copy(isBookmarked = bookmarks.contains(it.path)) }
        when (sort) {
            "name" -> updated.sortedBy { it.name.lowercase() }
            "size" -> updated.sortedByDescending { it.size }
            else -> updated.sortedByDescending { it.lastModified }
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _currentPath = MutableStateFlow(FileUtils.getRootPath())
    val currentPath: StateFlow<String> = _currentPath.asStateFlow()

    private val _searchHistory = MutableStateFlow(
        listOf("Project_Final_v2.pdf", "Tax returns 2023", "invoice_apple_store")
    )
    val searchHistory: StateFlow<List<String>> = _searchHistory.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _selectedFile = MutableStateFlow<FileItem?>(null)
    val selectedFile: StateFlow<FileItem?> = combine(_selectedFile, _bookmarkedPaths) { file, bookmarks ->
        file?.copy(isBookmarked = bookmarks.contains(file.path))
    }.stateIn(viewModelScope, SharingStarted.Lazily, null)

    private val _currentFileList = MutableStateFlow<List<FileItem>>(emptyList())
    val currentFileList: StateFlow<List<FileItem>> = combine(_currentFileList, _bookmarkedPaths) { list, bookmarks ->
        list.map { it.copy(isBookmarked = bookmarks.contains(it.path)) }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _selectedFiles = MutableStateFlow<Set<String>>(emptySet())
    val selectedFiles: StateFlow<Set<String>> = _selectedFiles.asStateFlow()

    private val _isMultiSelectMode = MutableStateFlow(false)
    val isMultiSelectMode: StateFlow<Boolean> = _isMultiSelectMode.asStateFlow()

    init {
        refreshFiles()
        navigateToDirectory(FileUtils.getRootPath())
        observeBookmarks()
    }

    private fun observeBookmarks() {
        repository.getBookmarkedFiles()
            .onEach { bookmarks ->
                _bookmarkedPaths.value = bookmarks.map { it.path }.toSet()
            }.launchIn(viewModelScope)
    }

    fun refreshFiles() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getAllFiles(FileType.ALL).collect { allFiles ->
                _allFiles.value = allFiles
                _isLoading.value = false
            }
        }
    }

    fun navigateToDirectory(path: String) {
        _currentPath.value = path
        viewModelScope.launch {
            repository.getFilesByPath(path).collect { files ->
                _currentDirectoryFiles.value = files
            }
        }
    }

    fun navigateBack(): Boolean {
        val current = File(_currentPath.value)
        val parent = current.parentFile
        val rootPath = FileUtils.getRootPath()
        return if (parent != null && (current.absolutePath != rootPath)) {
            navigateToDirectory(parent.absolutePath)
            true
        } else {
            false
        }
    }

    fun toggleBookmark(fileItem: FileItem) {
        viewModelScope.launch {
            repository.toggleBookmark(fileItem)
        }
    }

    fun clearSearchHistory() {
        _searchHistory.value = emptyList()
    }

    fun getFilesByType(type: FileType): List<FileItem> {
        val files = if (type == FileType.ALL) {
            _allFiles.value
        } else {
            _allFiles.value.filter { it.type == type }
        }
        
        val bookmarks = _bookmarkedPaths.value
        val updated = files.map { it.copy(isBookmarked = bookmarks.contains(it.path)) }

        return when (_sortBy.value) {
            "name" -> updated.sortedBy { it.name.lowercase() }
            "size" -> updated.sortedByDescending { it.size }
            else -> updated.sortedByDescending { it.lastModified }
        }
    }

    fun setSortBy(sort: String) {
        _sortBy.value = sort
    }

    fun searchFiles(query: String) {
        viewModelScope.launch {
            _searchResults.value = _allFiles.value.filter { it.name.contains(query, ignoreCase = true) }
        }
    }

    fun setSelectedFile(file: FileItem, list: List<FileItem> = emptyList()) {
        _selectedFile.value = file
        if (list.isNotEmpty()) {
            _currentFileList.value = list
        }
    }

    fun handleFileOpen(context: Context, fileItem: FileItem, navigateToViewer: () -> Unit) {
        when (fileItem.type) {
            FileType.PDF, FileType.IMAGE, FileType.TXT -> {
                // These types are handled by our internal DocumentViewerScreen
                navigateToViewer()
            }
            FileType.WORD, FileType.EXCEL, FileType.PPT -> {
                // Office files are opened externally
                FileUtils.openFileExternally(context, fileItem)
            }
            else -> {
                // Default to external chooser for unknown types
                FileUtils.openFileExternally(context, fileItem)
            }
        }
    }

    fun renameFile(file: FileItem, newName: String) {
        viewModelScope.launch {
            repository.renameFile(file, newName).onSuccess {
                refreshFiles()
                navigateToDirectory(_currentPath.value)
                if (_selectedFile.value?.path == file.path) {
                    val newPath = File(File(file.path).parent, newName).absolutePath
                    _selectedFile.value = file.copy(name = newName, path = newPath)
                }
            }
        }
    }

    fun deleteFile(file: FileItem) {
        viewModelScope.launch {
            repository.deleteFile(file).onSuccess {
                refreshFiles()
                navigateToDirectory(_currentPath.value)
            }
        }
    }

    fun toggleFileSelection(path: String) {
        val current = _selectedFiles.value.toMutableSet()
        if (current.contains(path)) {
            current.remove(path)
        } else {
            current.add(path)
        }
        _selectedFiles.value = current
        _isMultiSelectMode.value = current.isNotEmpty()
    }

    fun clearSelection() {
        _selectedFiles.value = emptySet()
        _isMultiSelectMode.value = false
    }

    fun deleteSelectedFiles() {
        viewModelScope.launch {
            _selectedFiles.value.forEach { path ->
                repository.deleteFile(FileItem(path = path, name = "", date = "", size = "", type = FileType.ALL))
            }
            clearSelection()
            refreshFiles()
            navigateToDirectory(_currentPath.value)
        }
    }

    fun createFolder(folderName: String) {
        viewModelScope.launch {
            repository.createFolder(_currentPath.value, folderName).onSuccess {
                refreshFiles()
                navigateToDirectory(_currentPath.value)
            }
        }
    }
}
