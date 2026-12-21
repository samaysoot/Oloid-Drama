package com.shortdrama.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.shortdrama.app.R
import com.shortdrama.app.data.Drama
import com.shortdrama.app.data.DramaDetailUiState
import com.shortdrama.app.data.DramaDetailViewModel
import com.shortdrama.app.data.Episode
import com.shortdrama.app.ui.components.SketchUnderline
import com.shortdrama.app.ui.components.sketchOutline
import com.shortdrama.app.ui.theme.ExtraColorsProvider

private val HeroGradients = listOf(
    Brush.linearGradient(listOf(Color(0xFF8B4A2B), Color(0xFFE53935))),
    Brush.linearGradient(listOf(Color(0xFF2B1A12), Color(0xFF8B4A2B))),
    Brush.linearGradient(listOf(Color(0xFFA63D2F), Color(0xFFF3DFD0))),
    Brush.linearGradient(listOf(Color(0xFFE53935), Color(0xFF8B4A2B))),
    Brush.linearGradient(listOf(Color(0xFF3E6B5B), Color(0xFF7FA98C))),
    Brush.linearGradient(listOf(Color(0xFF6B4423), Color(0xFFC98B4B))),
)

private fun heroGradient(dramaId: String): Brush {
    val index = dramaId.hashCode().let { if (it == Int.MIN_VALUE) 0 else Math.abs(it) } % HeroGradients.size
    return HeroGradients[index]
}

private fun formatDuration(seconds: Int): String {
    val minutes = seconds / 60
    val remaining = seconds % 60
    return "%d:%02d".format(minutes, remaining)
}

@Composable
fun DramaDetailScreen(
    dramaId: String,
    onBack: () -> Unit,
    onPlayClick: (dramaId: String, episode: Episode) -> Unit,
    onDownloadAllClick: (drama: Drama) -> Unit,
    onEpisodeDownloadClick: (episode: Episode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: DramaDetailViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    androidx.compose.runtime.LaunchedEffect(dramaId) {
        viewModel.load(dramaId)
    }

    when (val state = uiState) {
        is DramaDetailUiState.Loading -> DramaDetailSkeleton(modifier = modifier)
        is DramaDetailUiState.NotFound -> DramaNotFound(onBack = onBack, modifier = modifier)
        is DramaDetailUiState.Success -> DramaDetailContent(
            drama = state.drama,
            onBack = onBack,
            onPlayClick = onPlayClick,
            onDownloadAllClick = onDownloadAllClick,
            onEpisodeDownloadClick = onEpisodeDownloadClick,
            modifier = modifier,
        )
    }
}

@Composable
private fun DramaDetailContent(
    drama: Drama,
    onBack: () -> Unit,
    onPlayClick: (String, Episode) -> Unit,
    onDownloadAllClick: (Drama) -> Unit,
    onEpisodeDownloadClick: (Episode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extraColors = ExtraColorsProvider.current
    var descriptionExpanded by rememberSaveable(drama.id) { mutableStateOf(false) }
    val firstEpisode = drama.episodes.firstOrNull()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(heroGradient(drama.id)),
            )
            AsyncImage(
                model = drama.thumbnailUrl,
                contentDescription = drama.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0x33000000), Color(0xCC000000)),
                        ),
                    ),
            )
            Box(
                modifier = Modifier
                    .padding(12.dp)
                    .size(40.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0x66000000))
                    .clickable { onBack() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.cd_back),
                    tint = Color.White,
                    modifier = Modifier.size(24.dp),
                )
            }
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = drama.title,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 16.dp),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                drama.categories.forEach { category ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .sketchOutline(strokeWidth = 1.8.dp, cornerRadius = 12.dp)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = category,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }
            }

            Text(
                text = drama.description,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = if (descriptionExpanded) Int.MAX_VALUE else 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 12.dp),
            )
            Text(
                text = if (descriptionExpanded) "less" else "more",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = extraColors.accentRed,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .clickable { descriptionExpanded = !descriptionExpanded },
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(extraColors.accentRed)
                        .clickable(enabled = firstEpisode != null) {
                            firstEpisode?.let { onPlayClick(drama.id, it) }
                        }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Play",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .sketchOutline(strokeWidth = 1.8.dp, cornerRadius = 16.dp)
                        .clickable { onDownloadAllClick(drama) }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(R.drawable.ic_downloads),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Download all",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(start = 6.dp),
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(top = 20.dp)) {
                Text(
                    text = "Episodes",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                SketchUnderline(modifier = Modifier.fillMaxWidth(0.3f))
            }

            drama.episodes.forEach { episode ->
                EpisodeRow(
                    episode = episode,
                    onPlayClick = { onPlayClick(drama.id, episode) },
                    onDownloadClick = { onEpisodeDownloadClick(episode) },
                )
            }

            Box(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun EpisodeRow(
    episode: Episode,
    onPlayClick: () -> Unit,
    onDownloadClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .clickable { onPlayClick() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
            Box(
                modifier = Modifier
                    .width(112.dp)
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(heroGradient(episode.dramaId)),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = episode.thumbnailUrl,
                    contentDescription = episode.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x40000000)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_play_circle),
                        contentDescription = stringResource(R.string.cd_play),
                        tint = Color.White,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp),
        ) {
            Text(
                text = "Ep ${episode.number} - ${episode.title}",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = formatDuration(episode.durationSec),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { onDownloadClick() },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_downloads),
                contentDescription = stringResource(R.string.cd_download_episode),
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun DramaNotFound(onBack: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "Drama not found",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = "This drama may have been removed.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 6.dp),
        )
        Box(
            modifier = Modifier
                .padding(top = 16.dp)
                .clip(RoundedCornerShape(16.dp))
                .sketchOutline(strokeWidth = 1.8.dp, cornerRadius = 16.dp)
                .clickable { onBack() }
                .padding(horizontal = 20.dp, vertical = 10.dp),
        ) {
            Text(
                text = "Go back",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

@Composable
private fun DramaDetailSkeleton(modifier: Modifier = Modifier) {
    val extraColors = ExtraColorsProvider.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(MaterialTheme.colorScheme.surfaceVariant),
        )
        Box(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(0.6f)
                .clip(RoundedCornerShape(6.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Box(modifier = Modifier.height(22.dp))
        }
        Box(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth(0.9f)
                .clip(RoundedCornerShape(6.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Box(modifier = Modifier.height(14.dp))
        }
        Box(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 16.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(extraColors.cardFill),
        ) {
            Box(modifier = Modifier.height(44.dp))
        }
    }
}
