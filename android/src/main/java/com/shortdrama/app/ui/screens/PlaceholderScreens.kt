package com.shortdrama.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.shortdrama.app.ui.components.DoodleIcon
import com.shortdrama.app.ui.components.DoodleIconImage
import com.shortdrama.app.ui.theme.BrandOnBackground
import com.shortdrama.app.ui.theme.BrandOnSurfaceVariant
import com.shortdrama.app.ui.theme.BrandPrimaryContainer

@Composable
fun PlaceholderScreen(
    title: String,
    message: String,
    icon: DoodleIcon,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(BrandPrimaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            DoodleIconImage(icon = icon, tint = BrandOnBackground, size = 48.dp)
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = BrandOnBackground,
            modifier = Modifier.padding(top = 20.dp),
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = BrandOnSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        )
    }
}

@Composable
fun ClipsScreen(modifier: Modifier = Modifier) {
    PlaceholderScreen(
        title = "Clips",
        message = "Short highlight reels will land here soon.",
        icon = DoodleIcon.Clips,
        modifier = modifier,
    )
}

@Composable
fun DownloadsScreen(modifier: Modifier = Modifier) {
    PlaceholderScreen(
        title = "Downloads",
        message = "Offline episodes you save will show up here.",
        icon = DoodleIcon.Downloads,
        modifier = modifier,
    )
}

@Composable
fun YouScreen(modifier: Modifier = Modifier) {
    PlaceholderScreen(
        title = "You",
        message = "Your profile, watch history and settings are on the way.",
        icon = DoodleIcon.You,
        modifier = modifier,
    )
}
