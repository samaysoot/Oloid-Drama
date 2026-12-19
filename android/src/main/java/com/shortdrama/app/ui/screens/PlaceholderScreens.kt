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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.shortdrama.app.R
import com.shortdrama.app.ui.components.sketchOutline
import com.shortdrama.app.ui.theme.BrandOnBackground
import com.shortdrama.app.ui.theme.BrandOnSurfaceVariant
import com.shortdrama.app.ui.theme.BrandOutline
import com.shortdrama.app.ui.theme.BrandPrimaryContainer

@Composable
fun PlaceholderScreen(
    title: String,
    message: String,
    iconRes: Int,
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
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = BrandOnBackground,
                modifier = Modifier.size(48.dp),
            )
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
        iconRes = R.drawable.ic_clapper,
        modifier = modifier,
    )
}

@Composable
fun DownloadsScreen(modifier: Modifier = Modifier) {
    PlaceholderScreen(
        title = "Downloads",
        message = "Offline episodes you save will show up here.",
        iconRes = R.drawable.ic_downloads,
        modifier = modifier,
    )
}

@Composable
fun YouScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 24.dp),
    ) {
        Text(
            text = "You",
            style = MaterialTheme.typography.headlineMedium,
            color = BrandOnBackground,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            YouRow(
                iconRes = R.drawable.ic_history,
                label = "Watch history",
                onClick = { },
            )
            YouRow(
                iconRes = R.drawable.ic_clear_history,
                label = "Clear history",
                onClick = { },
            )
            YouRow(
                iconRes = R.drawable.ic_moon,
                label = "Night mode",
                onClick = { },
            )
            YouRow(
                iconRes = R.drawable.ic_settings,
                label = "Settings",
                onClick = { },
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 28.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(BrandPrimaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_you),
                contentDescription = null,
                tint = BrandOnBackground,
                modifier = Modifier
                    .padding(24.dp)
                    .size(56.dp),
            )
        }
    }
}

@Composable
private fun YouRow(
    iconRes: Int,
    label: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .sketchOutline(color = BrandOutline, strokeWidth = 1.8.dp, cornerRadius = 16.dp)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = BrandOnBackground,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = BrandOnBackground,
            modifier = Modifier.padding(start = 14.dp),
        )
        Icon(
            painter = painterResource(R.drawable.ic_chevron),
            contentDescription = null,
            tint = BrandOnSurfaceVariant,
            modifier = Modifier
                .padding(start = 8.dp)
                .size(20.dp),
        )
    }
}
