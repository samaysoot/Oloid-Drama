package com.shortdrama.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.shortdrama.app.data.Drama
import com.shortdrama.app.ui.theme.BrandOnBackground
import com.shortdrama.app.ui.theme.BrandOnSurfaceVariant

private val ThumbnailGradients = listOf(
    Brush.linearGradient(listOf(Color(0xFF8B4A2B), Color(0xFFE53935))),
    Brush.linearGradient(listOf(Color(0xFF2B1A12), Color(0xFF8B4A2B))),
    Brush.linearGradient(listOf(Color(0xFFA63D2F), Color(0xFFF3DFD0))),
    Brush.linearGradient(listOf(Color(0xFFE53935), Color(0xFF8B4A2B))),
)

@Composable
fun DramaCard(
    drama: Drama,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val gradientIndex = drama.id.hashCode().let { if (it == Int.MIN_VALUE) 0 else Math.abs(it) } % ThumbnailGradients.size
    val gradient = ThumbnailGradients[gradientIndex]
    Column(
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(16.dp))
                .background(gradient),
        ) {
            AsyncImage(
                model = drama.thumbnailUrl,
                contentDescription = drama.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Text(
            text = drama.title,
            style = MaterialTheme.typography.titleMedium,
            color = BrandOnBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 8.dp),
        )
        Text(
            text = drama.description,
            style = MaterialTheme.typography.bodyMedium,
            color = BrandOnSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}
