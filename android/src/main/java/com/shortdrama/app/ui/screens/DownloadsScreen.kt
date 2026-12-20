package com.shortdrama.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shortdrama.app.R
import com.shortdrama.app.ui.components.SketchUnderline
import com.shortdrama.app.ui.components.sketchOutline
import com.shortdrama.app.ui.theme.ExtraColorsProvider

private enum class DownloadsTab(val label: String) {
    Downloads("Downloads"),
    LocalVideos("Local videos"),
}

@Composable
fun DownloadsScreen(modifier: Modifier = Modifier) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(horizontal = 16.dp),
    ) {
        TitleWithUnderline(text = "Your videos")

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DownloadsTab.entries.forEachIndexed { index, tab ->
                val selected = index == selectedTab
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) ExtraColorsProvider.current.accentRed else Color.Transparent)
                        .then(
                            if (selected) {
                                Modifier.sketchOutline(
                                    color = MaterialTheme.colorScheme.onBackground,
                                    strokeWidth = 1.8.dp,
                                    cornerRadius = 16.dp,
                                )
                            } else {
                                Modifier
                            },
                        )
                        .clickable { selectedTab = index }
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = tab.label,
                        fontSize = 15.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) Color.White else ExtraColorsProvider.current.mutedText,
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            when (DownloadsTab.entries[selectedTab]) {
                DownloadsTab.Downloads -> EmptyState(
                    title = "No downloads yet",
                    message = "Download any veggie drama from its Download button to watch it offline.",
                )

                DownloadsTab.LocalVideos -> EmptyState(
                    title = "No local videos found",
                    message = "Videos saved on your phone will show up here.",
                )
            }
        }
    }
}

@Composable
private fun TitleWithUnderline(text: String) {
    var titleWidth by rememberSaveable { mutableIntStateOf(0) }
    Column(modifier = Modifier.padding(top = 16.dp)) {
        Text(
            text = text,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.onSizeChanged { titleWidth = it.width },
        )
        SketchUnderline(
            modifier = Modifier.width(if (titleWidth > 0) titleWidth.dp else 160.dp),
        )
    }
}

@Composable
private fun EmptyState(
    title: String,
    message: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_clapper),
            contentDescription = null,
            tint = ExtraColorsProvider.current.mutedIcon,
            modifier = Modifier.size(56.dp),
        )
        Text(
            text = title,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 16.dp),
        )
        Text(
            text = message,
            fontSize = 16.sp,
            color = ExtraColorsProvider.current.mutedText,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}
