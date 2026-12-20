package com.shortdrama.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shortdrama.app.R
import com.shortdrama.app.data.HistoryEntry
import com.shortdrama.app.data.HistoryGroup
import com.shortdrama.app.data.WatchHistoryUiState
import com.shortdrama.app.data.WatchHistoryViewModel
import com.shortdrama.app.ui.components.SketchUnderline
import com.shortdrama.app.ui.theme.ExtraColorsProvider

private val HistoryGradients = listOf(
    Brush.linearGradient(listOf(Color(0xFFB36A3A), Color(0xFFE2A05B))),
    Brush.linearGradient(listOf(Color(0xFF3E6B5B), Color(0xFF7FA98C))),
    Brush.linearGradient(listOf(Color(0xFF8B4A2B), Color(0xFFE53935))),
    Brush.linearGradient(listOf(Color(0xFF2B1A12), Color(0xFF8B4A2B))),
    Brush.linearGradient(listOf(Color(0xFFA63D2F), Color(0xFFF3DFD0))),
    Brush.linearGradient(listOf(Color(0xFF6B4423), Color(0xFFC98B4B))),
)

private fun historyGradient(id: String): Brush {
    val index = id.hashCode().let { if (it == Int.MIN_VALUE) 0 else Math.abs(it) } % HistoryGradients.size
    return HistoryGradients[index]
}

@Composable
fun WatchHistoryScreen(
    onBack: () -> Unit,
    onPlayClick: (dramaId: String, episodeId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: WatchHistoryViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val extraColors = ExtraColorsProvider.current
    var showClearDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onBack() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.cd_back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(26.dp),
                )
            }
            Text(
                text = "Watch History",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
            )
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { showClearDialog = true },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_clear_history),
                    contentDescription = stringResource(R.string.cd_clear_history),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(26.dp),
                )
            }
        }

        when (val state = uiState) {
            is WatchHistoryUiState.Loading -> Unit
            is WatchHistoryUiState.Empty -> EmptyHistoryState()
            is WatchHistoryUiState.Success -> {
                val grouped = state.entries.groupBy { it.group }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 24.dp,
                    ),
                ) {
                    HistoryGroup.entries.forEach { group ->
                        val groupEntries = grouped[group].orEmpty()
                        if (groupEntries.isNotEmpty()) {
                            item(key = "header-${group.name}") {
                                HistoryHeader(title = group.title)
                            }
                            items(groupEntries, key = { it.progress.episodeId }) { entry ->
                                HistoryRow(
                                    entry = entry,
                                    onPlayClick = {
                                        onPlayClick(entry.progress.dramaId, entry.progress.episodeId)
                                    },
                                    onRemove = { viewModel.remove(entry.progress.episodeId) },
                                )
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f),
                                )
                            }
                        }
                    }

                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 24.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "No more content",
                                fontSize = 14.sp,
                                color = extraColors.mutedText,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(text = "Clear all history?") },
            text = { Text(text = "This removes every drama from your watch history.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearAll()
                        showClearDialog = false
                    },
                ) {
                    Text(text = "Clear", color = extraColors.accentRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(text = "Cancel")
                }
            },
        )
    }
}

@Composable
private fun HistoryHeader(title: String) {
    Column(modifier = Modifier.padding(top = 12.dp)) {
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        SketchUnderline(modifier = Modifier.fillMaxWidth(0.25f))
    }
}

@Composable
private fun EmptyHistoryState() {
    val extraColors = ExtraColorsProvider.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_clapper),
            contentDescription = null,
            tint = extraColors.mutedIcon,
            modifier = Modifier.size(56.dp),
        )
        Text(
            text = "Nothing watched yet",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 14.dp),
        )
        Text(
            text = "Dramas you watch will show up here.",
            fontSize = 14.sp,
            color = extraColors.mutedText,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

@Composable
private fun HistoryRow(
    entry: HistoryEntry,
    onPlayClick: () -> Unit,
    onRemove: () -> Unit,
) {
    val extraColors = ExtraColorsProvider.current
    var menuOpen by rememberSaveable { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .width(112.dp)
                .height(63.dp)
                .clip(RoundedCornerShape(12.dp)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(historyGradient(entry.progress.episodeId)),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xCC000000))
                    .padding(horizontal = 5.dp, vertical = 2.dp),
            ) {
                Text(
                    text = entry.durationLabel,
                    fontSize = 10.sp,
                    color = Color.White,
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(Color(0x33FFFFFF)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(entry.percentWatched / 100f)
                        .height(3.dp)
                        .background(extraColors.accentRed),
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp),
        ) {
            Text(
                text = entry.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = entry.episodeTitle,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp),
            )
            Text(
                text = "${entry.percentWatched}% watched",
                fontSize = 12.sp,
                color = extraColors.mutedText,
                modifier = Modifier.padding(top = 2.dp),
            )
            Row(
                modifier = Modifier.padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box {
                    Icon(
                        painter = painterResource(R.drawable.ic_more),
                        contentDescription = stringResource(R.string.cd_more_options),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { menuOpen = true },
                    )
                    DropdownMenu(
                        expanded = menuOpen,
                        onDismissRequest = { menuOpen = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text(text = "Remove from history") },
                            onClick = {
                                menuOpen = false
                                onRemove()
                            },
                        )
                    }
                }
                Icon(
                    painter = painterResource(R.drawable.ic_play_circle),
                    contentDescription = stringResource(R.string.cd_play),
                    tint = extraColors.accentRed,
                    modifier = Modifier
                        .size(36.dp)
                        .clickable { onPlayClick() },
                )
            }
        }
    }
}
