package com.doc4u.pro.viewmodel

import androidx.lifecycle.ViewModel
import com.doc4u.pro.model.FileItem
import com.doc4u.pro.model.FileType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class HomeViewModel : ViewModel() {
    private val _recentFiles = MutableStateFlow(
        listOf(
            FileItem("IMG-20260511-WA0008.jpg", "May 11, 2026", "2.4 MB", FileType.IMAGE),
            FileItem("Backup-codes-tausifali701.txt", "2 hours ago", "12 KB", FileType.TXT),
            FileItem("Demo PPT.pptx", "Yesterday", "15.8 MB", FileType.PPT),
            FileItem("october mumbai.xlsx", "Oct 14", "840 KB", FileType.EXCEL),
            FileItem("Zishan Resum.docx", "Oct 12", "1.2 MB", FileType.WORD)
        )
    )
    val recentFiles: StateFlow<List<FileItem>> = _recentFiles.asStateFlow()

    private val _searchHistory = MutableStateFlow(
        listOf("Project_Final_v2.pdf", "Tax returns 2023", "invoice_apple_store")
    )
    val searchHistory: StateFlow<List<String>> = _searchHistory.asStateFlow()

    private val _searchResults = MutableStateFlow(
        listOf(
            FileItem("Quarterly_Report_Q4.pdf", "OCT 12, 2023", "2.4 MB", FileType.PDF),
            FileItem("Meeting_Minutes_Draft.docx", "YESTERDAY", "456 KB", FileType.WORD),
            FileItem("Identity_Card_Scan.jpg", "2 HOURS AGO", "1.1 MB", FileType.IMAGE),
            FileItem("Budget_Planning_FY24.xlsx", "MAR 01, 2024", "890 KB", FileType.EXCEL)
        )
    )
    val searchResults: StateFlow<List<FileItem>> = _searchResults.asStateFlow()

    fun clearSearchHistory() {
        _searchHistory.value = emptyList()
    }

    fun getFilesByType(type: FileType): List<FileItem> {
        // In a real app, this would filter from a complete list or database
        return when (type) {
            FileType.PDF -> listOf(
                FileItem("Annual_Report_2023.pdf", "05/11/2026", "10.8 KB", FileType.PDF),
                FileItem("User guide.pdf", "05/11/2026", "2.5 MB", FileType.PDF),
                FileItem("CC Payment_3861.pdf", "05/11/2026", "229.6 KB", FileType.PDF),
                FileItem("HINDI.pdf", "05/08/2026", "146.6 MB", FileType.PDF),
                FileItem("MATH.pdf", "05/08/2026", "132.7 MB", FileType.PDF),
                FileItem("Civics.pdf", "05/08/2026", "130.4 MB", FileType.PDF),
                FileItem("HOME SCIENCE.pdf", "05/08/2026", "129.3 MB", FileType.PDF)
            )
            FileType.WORD -> listOf(
                FileItem("Zishan Resum.docx", "Oct 12", "1.2 MB", FileType.WORD),
                FileItem("Meeting_Minutes.docx", "Yesterday", "456 KB", FileType.WORD)
            )
            FileType.EXCEL -> listOf(
                FileItem("october mumbai.xlsx", "Oct 14", "840 KB", FileType.EXCEL),
                FileItem("Budget_Planning.xlsx", "Mar 01", "890 KB", FileType.EXCEL)
            )
            FileType.PPT -> listOf(
                FileItem("Demo PPT.pptx", "Yesterday", "15.8 MB", FileType.PPT)
            )
            FileType.IMAGE -> listOf(
                FileItem("IMG-20260511-WA0008.jpg", "May 11, 2026", "2.4 MB", FileType.IMAGE),
                FileItem("Identity_Card.jpg", "2 hours ago", "1.1 MB", FileType.IMAGE)
            )
            FileType.TXT -> listOf(
                FileItem("Backup-codes.txt", "2 hours ago", "12 KB", FileType.TXT)
            )
            FileType.FOLDER -> emptyList()
        }
    }
}
