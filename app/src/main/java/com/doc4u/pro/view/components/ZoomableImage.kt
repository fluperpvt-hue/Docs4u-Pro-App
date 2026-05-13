package com.doc4u.pro.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import java.io.File

@Composable
fun ZoomableImage(
    file: File
) {

    var scale by remember {
        mutableFloatStateOf(1f)
    }

    var offset by remember {
        mutableStateOf(Offset.Zero)
    }

    val transformableState = rememberTransformableState {

            zoomChange,
            panChange,
            _ ->

        scale = (scale * zoomChange)
            .coerceIn(1f, 5f)

        if (scale > 1f) {
            offset += panChange
        } else {
            offset = Offset.Zero
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)

            .pointerInput(Unit) {

                detectTapGestures(

                    onDoubleTap = {

                        if (scale > 1f) {

                            scale = 1f
                            offset = Offset.Zero

                        } else {

                            scale = 2.5f
                        }
                    }
                )
            }

            .then(

                if (scale > 1f) {

                    Modifier.transformable(
                        state = transformableState
                    )

                } else {

                    Modifier
                }
            ),

        contentAlignment = Alignment.Center
    ) {

        AsyncImage(
            model = ImageRequest.Builder(
                LocalContext.current
            )
                .data(file)
                .crossfade(true)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .diskCachePolicy(CachePolicy.ENABLED)
                .build(),

            contentDescription = null,

            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {

                    scaleX = scale
                    scaleY = scale

                    translationX = offset.x
                    translationY = offset.y
                }
        )
    }
}