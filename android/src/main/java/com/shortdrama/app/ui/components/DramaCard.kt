package com.shortdrama.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.shortdrama.app.R
import com.shortdrama.app.data.Drama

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
        modifier = modifier
            .clickable(onClick = onClick)
            .sketchOutline(strokeWidth = 1.8.dp, cornerRadius = 18.dp)
            .padding(6.dp),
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
            Icon(
                painter = painterResource(R.drawable.ic_play_circle),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(30.dp),
            )
        }
        Text(
            text = drama.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 8.dp),
        )
        Text(
            text = drama.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

@Composable
fun MiniPlayerBar(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onPlayClick: () -> Unit = {},
    onMoreClick: () -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .sketchOutline(strokeWidth = 2.dp, cornerRadius = 18.dp)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_miniplayer),
                contentDescription = stringResource(R.string.cd_mini_player),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            painter = painterResource(R.drawable.ic_play_circle),
            contentDescription = stringResource(R.string.cd_play),
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .size(26.dp)
                .clickable(onClick = onPlayClick),
        )
        Icon(
            painter = painterResource(R.drawable.ic_more),
            contentDescription = stringResource(R.string.cd_more_options),
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .padding(start = 14.dp)
                .size(20.dp)
                .clickable(onClick = onMoreClick),
        )
    }
}
