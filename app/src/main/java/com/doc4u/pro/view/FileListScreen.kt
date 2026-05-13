package com.doc4u.pro.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.doc4u.pro.core.model.FileItem
import com.doc4u.pro.core.model.FileType
import com.doc4u.pro.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileListScreen(
    fileType: String,
    onBack: () -> Unit,
    onFileClick: (FileItem) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val type = try {
        FileType.valueOf(fileType.uppercase())
    } catch (e: Exception) {
        e.printStackTrace()
        FileType.PDF
    }

    val files by if (type == FileType.FOLDER) {
        viewModel.currentDirectoryFilesUI.collectAsState()
    } else {
        remember(
            viewModel.sortBy.collectAsState().value,
            viewModel.bookmarkedFiles.collectAsState().value
        ) {
            mutableStateOf(viewModel.getFilesByType(type))
        }
    }

    val currentPath by viewModel.currentPath.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var showSortSheet by remember { mutableStateOf(false) }
    val sortBy by viewModel.sortBy.collectAsState()

    val isMultiSelectMode by viewModel.isMultiSelectMode.collectAsState()
    val selectedFiles by viewModel.selectedFiles.collectAsState()
    var showCreateFolderDialog by remember { mutableStateOf(false) }

    if (showCreateFolderDialog) {
        var folderName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateFolderDialog = false },
            title = { Text("Create New Folder") },
            text = {
                OutlinedTextField(
                    value = folderName,
                    onValueChange = { folderName = it },
                    label = { Text("Folder Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (folderName.isNotEmpty()) {
                        viewModel.createFolder(folderName)
                        showCreateFolderDialog = false
                    }
                }) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateFolderDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    val title = when (type) {
        FileType.ALL -> "All Files"
        FileType.PDF -> "PDF files"
        FileType.WORD -> "Word files"
        FileType.EXCEL -> "Excel files"
        FileType.PPT -> "PPT files"
        FileType.IMAGE -> "Image files"
        FileType.TXT -> "Text files"
        FileType.FOLDER -> "Folders"
    }

    if (showSortSheet) {
        ModalBottomSheet(onDismissRequest = { showSortSheet = false }) {
            Column(modifier = Modifier
                .padding(16.dp)
                .padding(bottom = 32.dp)) {
                Text(
                    "Sort by",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(16.dp))
                SortOption("Name", sortBy == "name") {
                    viewModel.setSortBy("name"); showSortSheet = false
                }
                SortOption(
                    "Date Modified",
                    sortBy == "date"
                ) { viewModel.setSortBy("date"); showSortSheet = false }
                SortOption("Size", sortBy == "size") {
                    viewModel.setSortBy("size"); showSortSheet = false
                }
            }
        }
    }

    Scaffold(
        topBar = {
            Column {
                if (isMultiSelectMode) {
                    TopAppBar(
                        title = { Text("${selectedFiles.size} selected") },
                        navigationIcon = {
                            IconButton(onClick = { viewModel.clearSelection() }) {
                                Icon(Icons.Default.Close, contentDescription = "Close")
                            }
                        },
                        actions = {
                            IconButton(onClick = { viewModel.deleteSelectedFiles() }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFFFEBEE))
                    )
                } else {
                    TopAppBar(
                        title = {
                            Column {
                                Text(
                                    title,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleLarge
                                )
                                if (type == FileType.FOLDER) {
                                    Breadcrumbs(path = currentPath) { path ->
                                        viewModel.navigateToDirectory(path)
                                    }
                                }
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = {
                                if (type == FileType.FOLDER) {
                                    if (!viewModel.navigateBack()) {
                                        onBack()
                                    }
                                } else {
                                    onBack()
                                }
                            }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                        },
                        actions = {
                            IconButton(onClick = { /* Search logic */ }) {
                                Icon(Icons.Default.Search, contentDescription = "Search")
                            }
                            IconButton(onClick = { showSortSheet = true }) {
                                Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Sort")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                    )
                }
                if (isLoading) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFFC62828),
                        trackColor = Color(0xFFFFEBEE)
                    )
                }
            }
        },
        floatingActionButton = {
            if (type == FileType.FOLDER && !isMultiSelectMode) {
                FloatingActionButton(
                    onClick = { showCreateFolderDialog = true },
                    containerColor = Color(0xFFC62828),
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.CreateNewFolder, contentDescription = "New Folder")
                }
            }
        }
    ) { innerPadding ->
        if (files.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("No files found", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(Color.White),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(files) { file ->
                    val isSelected = selectedFiles.contains(file.path)
                    FileListItemDetailed(
                        file = file,
                        isSelected = isSelected,
                        isMultiSelectMode = isMultiSelectMode,
                        onClick = {
                            if (isMultiSelectMode) {
                                viewModel.toggleFileSelection(file.path)
                            } else {
                                if (file.isFolder) {
                                    viewModel.navigateToDirectory(file.path)
                                } else {
                                    viewModel.setSelectedFile(file, files)
                                    onFileClick(file)
                                }
                            }
                        },
                        onLongClick = {
                            viewModel.toggleFileSelection(file.path)
                        },
                        onBookmarkClick = { viewModel.toggleBookmark(file) }
                    )
                }
            }
        }
    }
}

@Composable
fun Breadcrumbs(path: String, onPathClick: (String) -> Unit) {
    val parts = path.split("/").filter { it.isNotEmpty() }
    val rootPath = "/storage/emulated/0"
    
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(end = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        item {
            Text(
                "Internal Storage",
                modifier = Modifier.clickable { onPathClick(rootPath) },
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
        
        itemsIndexed(parts) { index, part ->
            if (part != "storage" && part != "emulated" && part != "0") {
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(12.dp))
                Text(
                    part,
                    modifier = Modifier.clickable { 
                        val targetPath = "/" + parts.take(index + 1).joinToString("/")
                        onPathClick(targetPath)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun FileListItemDetailed(
    file: FileItem,
    isSelected: Boolean,
    isMultiSelectMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onBookmarkClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .background(if (isSelected) Color(0xFFFFEBEE) else Color.Transparent)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isMultiSelectMode) {
            Icon(
                imageVector = if (isSelected) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                contentDescription = null,
                tint = if (isSelected) Color(0xFFC62828) else Color.Gray,
                modifier = Modifier.padding(end = 12.dp).size(24.dp)
            )
        }

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(file.type.color.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            if (file.type == FileType.IMAGE) {
                AsyncImage(
                    model = file.path,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = when (file.type) {
                        FileType.PDF -> Icons.Default.PictureAsPdf
                        FileType.WORD -> Icons.Default.Description
                        FileType.EXCEL -> Icons.Default.TableChart
                        FileType.PPT -> Icons.Default.Slideshow
                        FileType.IMAGE -> Icons.Default.Image
                        FileType.TXT -> Icons.Default.Article
                        FileType.FOLDER -> Icons.Default.Folder
                        FileType.ALL -> Icons.Default.InsertDriveFile
                    },
                    contentDescription = null,
                    tint = file.type.color,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = file.name,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                maxLines = 1
            )
            Text(
                text = "${file.date} \u2022 ${file.size}",
                color = Color.Gray,
                fontSize = 12.sp
            )
        }

        if (!isMultiSelectMode) {
            IconButton(onClick = onBookmarkClick) {
                Icon(
                    imageVector = if (file.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = "Bookmark",
                    tint = if (file.isBookmarked) Color(0xFFC62828) else Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(onClick = { }) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "More",
                    tint = Color.Gray
                )
            }
        }
    }
}

@Composable
fun SortOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(selectedColor = Color(0xFFC62828))
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, fontSize = 16.sp)
    }
}
