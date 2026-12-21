package com.shortdrama.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shortdrama.app.R
import com.shortdrama.app.data.Drama
import com.shortdrama.app.data.HomeUiState
import com.shortdrama.app.data.HomeViewModel
import com.shortdrama.app.ui.components.DramaCard
import com.shortdrama.app.ui.components.HomeTopBar
import com.shortdrama.app.ui.components.MiniPlayerBar
import com.shortdrama.app.ui.components.SkeletonDramaCard
import com.shortdrama.app.ui.components.SketchUnderline

@Composable
fun HomeScreen(
    onSearchClick: () -> Unit,
    onDramaClick: (Drama) -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: HomeViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(2) }) {
            HomeTopBar(onSearchClick = onSearchClick)
        }
        item(span = { GridItemSpan(2) }) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Trending now",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Icon(
                        painter = painterResource(R.drawable.ic_more),
                        contentDescription = stringResource(R.string.cd_more_options),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(end = 4.dp),
                    )
                }
                SketchUnderline()
            }
        }
        when (val state = uiState) {
            is HomeUiState.Loading -> {
                items(6) {
                    SkeletonDramaCard()
                }
            }

            is HomeUiState.Success -> {
                items(state.dramas) { drama ->
                    DramaCard(
                        drama = drama,
                        onClick = { onDramaClick(drama) },
                    )
                }
                item(span = { GridItemSpan(2) }) {
                    val drama = state.dramas.firstOrNull()
                    val episode = drama?.episodes?.firstOrNull()
                    MiniPlayerBar(
                        title = drama?.title ?: "Vegu Short",
                        subtitle = episode?.let { "Episode ${it.number} • ${it.title}" }
                            ?: "Abhi start karein",
                        onPlayClick = { drama?.let { onDramaClick(it) } },
                    )
                }
            }
        }
    }
}
