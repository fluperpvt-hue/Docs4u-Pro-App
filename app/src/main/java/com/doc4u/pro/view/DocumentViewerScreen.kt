package com.doc4u.pro.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.doc4u.pro.core.model.FileType
import com.doc4u.pro.core.utils.FileUtils
import com.doc4u.pro.view.components.PdfViewer
import com.doc4u.pro.view.components.ZoomableImage
import com.doc4u.pro.viewmodel.HomeViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentViewerScreen(
    onBack: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {

    val fileItem by viewModel.selectedFile.collectAsStateWithLifecycle()
    val currentFileList by viewModel.currentFileList.collectAsStateWithLifecycle()

    val imageFiles = remember(currentFileList) {
        currentFileList.filter { it.type == FileType.IMAGE }
    }

    val initialImageIndex = remember(fileItem, imageFiles) {
        imageFiles.indexOfFirst { it.path == fileItem?.path }
            .takeIf { it >= 0 } ?: 0
    }

    var currentPage by remember { mutableIntStateOf(1) }
    var totalPages by remember { mutableIntStateOf(1) }

    Scaffold(
        topBar = {

            TopAppBar(
                title = {

                    Column {

                        Text(
                            text = fileItem?.name ?: "Unknown File",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )

                        Text(
                            text = when (fileItem?.type) {

                                FileType.PDF ->
                                    "Page $currentPage of $totalPages"

                                FileType.IMAGE ->
                                    "Image ${initialImageIndex + 1} of ${imageFiles.size}"

                                else ->
                                    fileItem?.type?.name ?: "Document"
                            },
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                },

                navigationIcon = {

                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null
                        )
                    }
                },

                actions = {

                    IconButton(onClick = { }) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null
                        )
                    }

                    IconButton(onClick = { }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = null
                        )
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF5F5F5))
        ) {

            fileItem?.let { item ->

                when (item.type) {

                    FileType.PDF -> {

                        PdfViewer(
                            file = File(item.path),
                            modifier = Modifier.fillMaxSize(),
                            onPageChanged = { page, pageCount ->
                                currentPage = page + 1
                                totalPages = pageCount
                            }
                        )
                    }

                    FileType.IMAGE -> {

                        val pagerState = rememberPagerState(
                            initialPage = initialImageIndex,
                            pageCount = { imageFiles.size }
                        )

                        LaunchedEffect(pagerState.currentPage) {

                            imageFiles.getOrNull(
                                pagerState.currentPage
                            )?.let {

                                viewModel.setSelectedFile(it)
                            }
                        }

                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize(),
                            beyondViewportPageCount = 1
                        ) { index ->

                            ZoomableImage(
                                file = File(imageFiles[index].path)
                            )
                        }
                    }

                    FileType.TXT -> {

                        val text by produceState(
                            initialValue = "Loading...",
                            key1 = item.path
                        ) {

                            value = try {
                                File(item.path).readText()
                            } catch (e: Exception) {
                                "Unable to read file"
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp)
                        ) {

                            Text(
                                text = text,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    FileType.WORD -> {

                        val text by produceState(
                            initialValue = "Loading document...",
                            key1 = item.path
                        ) {

                            value = try {
                                FileUtils.extractTextFromDocx(item.path)
                            } catch (e: Exception) {
                                e.printStackTrace()
                                "Unable to read document"
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp)
                        ) {

                            Text(
                                text = text,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    FileType.EXCEL -> {

                        val text by produceState(
                            initialValue = "Loading spreadsheet...",
                            key1 = item.path
                        ) {

                            value = try {
                                FileUtils.extractTextFromXlsx(item.path)
                            } catch (e: Exception) {
                                e.printStackTrace()
                                "Unable to read spreadsheet"
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp)
                        ) {

                            Text(
                                text = text,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    FileType.PPT -> {

                        val text by produceState(
                            initialValue = "Loading presentation...",
                            key1 = item.path
                        ) {

                            value = try {
                                FileUtils.extractTextFromPptx(item.path)
                            } catch (e: Exception) {
                                e.printStackTrace()
                                "Unable to read presentation"
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp)
                        ) {

                            Text(
                                text = text,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    else -> {

                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {

                                Icon(
                                    imageVector = Icons.Default.InsertDriveFile,
                                    contentDescription = null,
                                    modifier = Modifier.size(72.dp),
                                    tint = Color.Gray
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = "Preview not available",
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }

            if (
                fileItem?.type != FileType.FOLDER &&
                fileItem?.type != FileType.ALL
            ) {

                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(
                            horizontal = 20.dp,
                            vertical = 20.dp
                        )
                        .height(64.dp)
                        .fillMaxWidth(0.82f),

                    shape = RoundedCornerShape(32.dp),

                    color = Color.White,

                    shadowElevation = 12.dp
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp),

                        horizontalArrangement = Arrangement.SpaceEvenly,

                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        IconButton(
                            onClick = {
                                // Share
                            }
                        ) {

                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                tint = Color.Gray
                            )
                        }

                        IconButton(
                            onClick = {
                                fileItem?.let {
                                    viewModel.toggleBookmark(it)
                                }
                            }
                        ) {

                            Icon(
                                imageVector = if (
                                    fileItem?.isBookmarked == true
                                ) {
                                    Icons.Default.Bookmark
                                } else {
                                    Icons.Default.BookmarkBorder
                                },

                                contentDescription = null,

                                tint = if (fileItem?.isBookmarked == true) {
                                    Color(0xFFC62828)
                                } else {
                                    Color.Gray
                                }
                            )
                        }

                        IconButton(
                            onClick = {
                                // Print
                            }
                        ) {

                            Icon(
                                imageVector = Icons.Default.Print,
                                contentDescription = null,
                                tint = Color.Gray
                            )
                        }
                    }
                }
            }
        }
    }
}


/*
@Composable
fun ZoomableImage(
    file: File
) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),

        contentAlignment = Alignment.Center
    ) {

        AsyncImage(
            model = ImageRequest.Builder(
                androidx.compose.ui.platform.LocalContext.current
            )
                .data(file)
                .crossfade(true)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .diskCachePolicy(CachePolicy.ENABLED)
                .build(),

            contentDescription = null,

            modifier = Modifier.fillMaxSize()
        )
    }
}*/
