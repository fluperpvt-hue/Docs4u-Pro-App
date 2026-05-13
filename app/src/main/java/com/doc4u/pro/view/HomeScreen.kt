package com.doc4u.pro.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onFileClick: (FileItem) -> Unit,
    onSearchClick: () -> Unit,
    onCategoryClick: (String) -> Unit
) {
    val recentFiles by viewModel.recentFiles.collectAsState()
    val bookmarkedFiles by viewModel.bookmarkedFiles.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Recent", "Bookmark")

    val displayedFiles = if (selectedTab == 0) recentFiles else bookmarkedFiles

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFFF9F9))
        ) {
            // Search Bar Area
            Surface(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
                    .height(56.dp)
                    .clickable { onSearchClick() },
                shape = RoundedCornerShape(28.dp),
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Search files, folders...", color = Color.Gray)
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                // Category Grid
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // All Files Card
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clickable { onCategoryClick("ALL") },
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFFC62828)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Folder,
                                        contentDescription = null,
                                        tint = Color.White
                                    )
                                }
                                Column {
                                    Text(
                                        "All Files",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        "View all documents",
                                        color = Color.Gray,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }

                        // Right Grid
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                CategoryItem(
                                    Modifier.weight(1f).clickable { onCategoryClick("PDF") },
                                    "PDF",
                                    Icons.Default.PictureAsPdf,
                                    Color(0xFFC62828),
                                    Color(0xFFFFEBEE)
                                )
                                CategoryItem(
                                    Modifier.weight(1f).clickable { onCategoryClick("WORD") },
                                    "Word",
                                    Icons.Default.Description,
                                    Color(0xFF1976D2),
                                    Color(0xFFE3F2FD)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                CategoryItem(
                                    Modifier.weight(1f).clickable { onCategoryClick("EXCEL") },
                                    "Excel",
                                    Icons.Default.TableChart,
                                    Color(0xFF388E3C),
                                    Color(0xFFE8F5E9)
                                )
                                CategoryItem(
                                    Modifier.weight(1f).clickable { onCategoryClick("PPT") },
                                    "PPT",
                                    Icons.Default.Slideshow,
                                    Color(0xFFF57C00),
                                    Color(0xFFFFF3E0)
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(12.dp)) }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CategoryRowItem(
                            Modifier.weight(1f).clickable { onCategoryClick("TXT") },
                            "TXT",
                            Icons.Default.Article,
                            Color(0xFF616161),
                            Color(0xFFF5F5F5)
                        )
                        CategoryRowItem(
                            Modifier.weight(1f).clickable { onCategoryClick("IMAGE") },
                            "Images",
                            Icons.Default.Image,
                            Color(0xFF7B1FA2),
                            Color(0xFFF3E5F5)
                        )
                        CategoryRowItem(
                            Modifier.weight(1f).clickable { onCategoryClick("FOLDER") },
                            "Folders",
                            Icons.Default.Folder,
                            Color(0xFFC2185B),
                            Color(0xFFFCE4EC)
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }

                // Tabs
                item {
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Color.Transparent,
                        contentColor = Color(0xFFC62828),
                        divider = { HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray) },
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                color = Color(0xFFC62828)
                            )
                        }
                    ) {
                        tabs.forEachIndexed { index, title ->
                            Tab(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                text = {
                                    Text(
                                        title,
                                        fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                        color = if (selectedTab == index) Color(0xFFC62828) else Color.Gray
                                    )
                                }
                            )
                        }
                    }
                }

                // File List
                items(displayedFiles) { file ->
                    FileListItem(
                        file = file, 
                        onClick = { viewModel.setSelectedFile(file, displayedFiles); onFileClick(file) },
                        onBookmarkToggle = { viewModel.toggleBookmark(file) }
                    )
                }
                
                if (displayedFiles.isEmpty() && !isLoading) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text("No files found", color = Color.Gray)
                        }
                    }
                }
            }
        }

        if (isLoading) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
                color = Color(0xFFC62828),
                trackColor = Color(0xFFFFEBEE)
            )
        }
    }
}

@Composable
fun CategoryItem(
    modifier: Modifier,
    title: String,
    icon: ImageVector,
    iconColor: Color,
    bgColor: Color
) {
    Card(
        modifier = modifier.aspectRatio(1f),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(title, fontWeight = FontWeight.Bold, color = iconColor, fontSize = 14.sp)
        }
    }
}

@Composable
fun CategoryRowItem(
    modifier: Modifier,
    title: String,
    icon: ImageVector,
    iconColor: Color,
    bgColor: Color
) {
    Card(
        modifier = modifier.height(80.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = Color.DarkGray,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(title, color = Color.DarkGray, fontSize = 14.sp)
        }
    }
}

@Composable
fun FileListItem(
    file: FileItem, 
    onClick: () -> Unit,
    onBookmarkToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable{ onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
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
            Text(file.name, fontWeight = FontWeight.Medium, maxLines = 1)
            Text(
                "${file.date} \u2022 ${file.size}",
                color = Color.Gray,
                style = MaterialTheme.typography.bodySmall
            )
        }
        IconButton(onClick = onBookmarkToggle) {
            Icon(
                imageVector = if (file.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                contentDescription = "Bookmark",
                tint = if (file.isBookmarked) Color(0xFFC62828) else Color.LightGray,
                modifier = Modifier.size(20.dp)
            )
        }
        IconButton(onClick = { }) {
            Icon(Icons.Default.MoreVert, contentDescription = "More", tint = Color.LightGray)
        }
    }
}
