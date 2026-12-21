package com.shortdrama.app.ui.screens

import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shortdrama.app.R
import com.shortdrama.app.data.Drama
import com.shortdrama.app.data.SearchUiState
import com.shortdrama.app.data.SearchViewModel
import com.shortdrama.app.ui.components.DramaCard
import com.shortdrama.app.ui.components.SkeletonDramaCard
import com.shortdrama.app.ui.components.SketchUnderline
import com.shortdrama.app.ui.theme.ExtraColorsProvider

private val SearchFieldFill = Color(0xFFFFFDF8)
private val SearchFieldBorder = Color(0xFFA63D2F)
private val SearchPlaceholder = Color(0xFF8A7A70)
private val SearchCursor = Color(0xFFA63D2F)

private val PopularSearches = listOf(
    "Badla",
    "Billionaire",
    "Pyaar",
    "Comedy",
    "Mystery",
    "Romance",
)

@Composable
fun SearchScreen(
    onBack: () -> Unit,
    onDramaClick: (Drama) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val extraColors = ExtraColorsProvider.current
    val viewModel: SearchViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val recentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()
    var fieldFocused by remember { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val spoken = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
        if (!spoken.isNullOrBlank()) {
            query = spoken
            viewModel.search(spoken, immediate = true)
        }
    }

    fun runSearch(text: String) {
        query = text
        viewModel.search(text, immediate = true)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(extraColors.searchSurfaceTop, extraColors.searchSurface),
                ),
            )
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
                    .height(46.dp)
                    .clickable {
                        // The back arrow first dismisses the keyboard, then navigates back.
                        if (fieldFocused) {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                            fieldFocused = false
                        } else {
                            onBack()
                        }
                    }
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.cd_back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(26.dp),
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
                    .height(46.dp)
                    .background(SearchFieldFill, RoundedCornerShape(50))
                    .border(2.dp, SearchFieldBorder, RoundedCornerShape(50))
                    .padding(horizontal = 18.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                BasicTextField(
                    value = query,
                    onValueChange = { newValue ->
                        query = newValue
                        viewModel.search(newValue)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .onFocusChanged { fieldFocused = it.isFocused },
                    textStyle = TextStyle(
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 16.sp,
                    ),
                    singleLine = true,
                    cursorBrush = SolidColor(SearchCursor),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            viewModel.saveRecentSearch(query)
                            keyboardController?.hide()
                            focusManager.clearFocus()
                            fieldFocused = false
                        },
                    ),
                    decorationBox = { innerTextField ->
                        if (query.isEmpty()) {
                            Text(
                                text = "Search short dramas",
                                style = MaterialTheme.typography.bodyLarge,
                                color = SearchPlaceholder,
                            )
                        }
                        innerTextField()
                    },
                )
            }

            Box(
                modifier = Modifier
                    .height(46.dp)
                    .clickable {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(
                                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
                            )
                            putExtra(RecognizerIntent.EXTRA_PROMPT, "Search short dramas")
                        }
                        speechLauncher.launch(intent)
                    }
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_mic),
                    contentDescription = stringResource(R.string.cd_voice_search),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(26.dp),
                )
            }
        }

        when (val state = uiState) {
            is SearchUiState.Idle -> SearchIdleContent(
                recentSearches = recentSearches,
                onRecentClick = { text -> runSearch(text) },
                onClearRecent = { viewModel.clearRecentSearches() },
                onPopularClick = { text -> runSearch(text) },
            )

            is SearchUiState.Loading -> SearchLoadingContent()

            is SearchUiState.Empty -> SearchNoResultsContent()

            is SearchUiState.Success -> SearchResultsContent(
                dramas = state.dramas,
                onDramaClick = onDramaClick,
            )
        }
    }
}

@Composable
private fun SearchIdleContent(
    recentSearches: List<String>,
    onRecentClick: (String) -> Unit,
    onClearRecent: () -> Unit,
    onPopularClick: (String) -> Unit,
) {
    val extraColors = ExtraColorsProvider.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Recent searches",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                if (recentSearches.isNotEmpty()) {
                    Text(
                        text = "Clear all",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = extraColors.accentRed,
                        modifier = Modifier.clickable { onClearRecent() },
                    )
                }
            }
            SketchUnderline(modifier = Modifier.fillMaxWidth(0.3f))
        }

        if (recentSearches.isEmpty()) {
            item {
                Text(
                    text = "No recent searches yet",
                    fontSize = 14.sp,
                    color = extraColors.mutedText,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
        } else {
            items(recentSearches, key = { it }) { recent ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onRecentClick(recent) }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_history),
                        contentDescription = stringResource(R.string.cd_recent_search),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = recent,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(start = 12.dp),
                    )
                }
            }
        }

        item {
            Column(modifier = Modifier.padding(top = 18.dp)) {
                Text(
                    text = "Popular",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                SketchUnderline(modifier = Modifier.fillMaxWidth(0.2f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PopularSearches.forEach { term ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.Transparent)
                                .border(1.8.dp, SearchFieldBorder, RoundedCornerShape(50))
                                .clickable { onPopularClick(term) }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = term,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchLoadingContent() {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(6) {
            SkeletonDramaCard()
        }
    }
}

@Composable
private fun SearchResultsContent(
    dramas: List<Drama>,
    onDramaClick: (Drama) -> Unit,
) {
    val extraColors = ExtraColorsProvider.current

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(2) }) {
            Text(
                text = "${dramas.size} results",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = extraColors.mutedText,
                modifier = Modifier.padding(bottom = 4.dp),
            )
        }
        items(dramas) { drama ->
            DramaCard(
                drama = drama,
                onClick = { onDramaClick(drama) },
            )
        }
    }
}

@Composable
private fun SearchNoResultsContent() {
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
            text = "Kuch nahi mila",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 14.dp),
        )
        Text(
            text = "Try another name or category",
            fontSize = 14.sp,
            color = extraColors.mutedText,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}
