package com.example.myapplication.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImagePainter
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent

/**
 * App Async Image
 *
 * Image component with built-in loading and error states.
 */
@Composable
fun AppAsyncImage(
    imageUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    placeholder: Painter? = null,
    error: Painter? = null,
    contentScale: ContentScale = ContentScale.Crop,
    shape: Shape = MaterialTheme.shapes.medium,
) {
    SubcomposeAsyncImage(
        model = imageUrl,
        contentDescription = contentDescription,
        modifier = modifier.clip(shape),
        contentScale = contentScale,
    ) {
        val state = painter.state

        when (state) {
            is AsyncImagePainter.State.Loading -> {
                Box(
                    modifier = Modifier.matchParentSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    AppCircularLoading(
                        size = 24.dp,
                        strokeWidth = 2.dp,
                    )
                }
            }
            is AsyncImagePainter.State.Error -> {
                if (error != null) {
                    androidx.compose.foundation.Image(
                        painter = error,
                        contentDescription = contentDescription,
                        contentScale = contentScale,
                    )
                } else {
                    Box(
                        modifier = Modifier.matchParentSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        // Placeholder for error state
                    }
                }
            }
            else -> {
                SubcomposeAsyncImageContent()
            }
        }
    }
}

/**
 * App Avatar Image
 *
 * Circular image component for user avatars.
 */
@Composable
fun AppAvatarImage(
    imageUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 48.dp,
) {
    AppAsyncImage(
        imageUrl = imageUrl,
        contentDescription = contentDescription,
        modifier = modifier.size(size),
        shape = MaterialTheme.shapes.extraLarge,
        contentScale = ContentScale.Crop,
    )
}
