package com.doc4u.pro.model

import androidx.compose.ui.graphics.Color

data class FileItem(
    val name: String,
    val date: String,
    val size: String,
    val type: FileType
)

enum class FileType(val color: Color) {
    PDF(Color(0xFFE57373)),
    WORD(Color(0xFF64B5F6)),
    EXCEL(Color(0xFF81C784)),
    PPT(Color(0xFFFFB74D)),
    TXT(Color(0xFF90A4AE)),
    IMAGE(Color(0xFF4DB6AC)),
    FOLDER(Color(0xFFF06292))
}
