package com.doc4u.pro.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.doc4u.pro.model.FileItem
import com.doc4u.pro.model.FileType
import com.doc4u.pro.ui.theme.Doc4uProTheme
import com.doc4u.pro.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileListScreen(
    fileType: String,
    onBack: () -> Unit,
    onFileClick: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val type = try {
        FileType.valueOf(fileType.uppercase())
    } catch (e: Exception) {
        FileType.PDF
    }
    
    val files = viewModel.getFilesByType(type)
    val title = when(type) {
        FileType.PDF -> "PDF files"
        FileType.WORD -> "Word files"
        FileType.EXCEL -> "Excel files"
        FileType.PPT -> "PPT files"
        FileType.IMAGE -> "Image files"
        FileType.TXT -> "Text files"
        FileType.FOLDER -> "Folders"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        title,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.Checklist, contentDescription = "Select")
                    }
                    IconButton(onClick = { }) {
                        Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Sort")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color.White),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(files) { file ->
                FileListItemDetailed(file, onClick = onFileClick)
            }
        }
    }
}

@Composable
fun FileListItemDetailed(file: FileItem, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(file.type.color.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = file.type.name,
                color = file.type.color,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 10.sp
            )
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
        
        IconButton(onClick = { }) {
            Icon(
                imageVector = Icons.Outlined.BookmarkBorder,
                contentDescription = "Bookmark",
                tint = Color.Gray,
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

@Preview(showBackground = true)
@Composable
fun FileListScreenPreview() {
    Doc4uProTheme {
        FileListScreen(fileType = "PDF", onBack = {}, onFileClick = {})
    }
}
