package com.doc4u.pro.view.components

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.view.ViewGroup
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.barteksc.pdfviewer.PDFView
import java.io.File

@Composable
fun PdfViewer(
    file: File,
    modifier: Modifier = Modifier,
    onPageChanged: (Int, Int) -> Unit = { _, _ -> }
) {

    var currentPage by remember {
        mutableIntStateOf(0)
    }

    var pdfView by remember {
        mutableStateOf<PDFView?>(null)
    }

    val thumbnails by produceState<List<Bitmap>>(
        initialValue = emptyList(),
        key1 = file
    ) {

        value = generatePdfThumbnails(file)
    }

    Row(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {

        // Thumbnail Sidebar
        LazyColumn(
            modifier = Modifier
                .width(90.dp)
                .fillMaxHeight()
                .background(Color(0xFFF5F5F5))
                .padding(vertical = 8.dp),

            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            itemsIndexed(thumbnails) { index, bitmap ->

                Card(
                    modifier = Modifier
                        .padding(vertical = 4.dp, horizontal = 6.dp)
                        .fillMaxWidth()
                        .border(
                            width = if (currentPage == index) 2.dp else 0.dp,
                            color = if (currentPage == index)
                                Color(0xFFC62828)
                            else
                                Color.Transparent,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable {

                            currentPage = index

                            pdfView?.jumpTo(
                                index,
                                true
                            )
                        },

                    shape = RoundedCornerShape(10.dp),

                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp
                    )
                ) {

                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = null,

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                    )
                }
            }
        }

        // Main PDF Viewer
        AndroidView(

            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),

            factory = { context ->

                PDFView(context, null).apply {

                    pdfView = this

                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )

                    setBackgroundColor(
                        android.graphics.Color.WHITE
                    )

                    fromFile(file)

                        .enableSwipe(true)
                        .swipeHorizontal(false)

                        .enableDoubletap(true)

                        .enableAnnotationRendering(true)

                        .enableAntialiasing(true)

                        .autoSpacing(true)

                        .pageSnap(true)

                        .pageFling(true)

                        .spacing(4)

                        .nightMode(false)

                        .defaultPage(0)

                        .onPageChange { page, pageCount ->

                            currentPage = page

                            onPageChanged(
                                page,
                                pageCount
                            )
                        }

                        .load()
                }
            }
        )
    }
}

fun generatePdfThumbnails(
    file: File,
    thumbnailWidth: Int = 180
): List<Bitmap> {

    val thumbnails = mutableListOf<Bitmap>()

    try {

        val descriptor =
            ParcelFileDescriptor.open(
                file,
                ParcelFileDescriptor.MODE_READ_ONLY
            )

        val renderer = PdfRenderer(descriptor)

        for (i in 0 until renderer.pageCount) {

            val page = renderer.openPage(i)

            val ratio =
                page.height.toFloat() / page.width

            val height =
                (thumbnailWidth * ratio).toInt()

            val bitmap = Bitmap.createBitmap(
                thumbnailWidth,
                height,
                Bitmap.Config.ARGB_8888
            )

            page.render(
                bitmap,
                null,
                null,
                PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY
            )

            thumbnails.add(bitmap)

            page.close()
        }

        renderer.close()
        descriptor.close()

    } catch (_: Exception) {
    }

    return thumbnails
}