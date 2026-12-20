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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.shortdrama.app.R
import com.shortdrama.app.data.DramaRepositoryProvider
import com.shortdrama.app.data.Episode
import com.shortdrama.app.ui.theme.ExtraColorsProvider

@Composable
fun PlayerScreen(
    dramaId: String,
    episodeId: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var episode by remember(dramaId, episodeId) { mutableStateOf<Episode?>(null) }

    LaunchedEffect(dramaId, episodeId) {
        val drama = DramaRepositoryProvider.instance.getDrama(dramaId)
        episode = drama?.episodes?.firstOrNull { it.id == episodeId }
            ?: drama?.episodes?.firstOrNull()
    }

    val current = episode
    val extraColors = ExtraColorsProvider.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF140F0C)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f),
        ) {
            AsyncImage(
                model = current?.thumbnailUrl,
                contentDescription = current?.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x99000000)),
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
            Icon(
                painter = painterResource(R.drawable.ic_play_circle),
                contentDescription = stringResource(R.string.cd_play),
                tint = Color.White,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(64.dp),
            )
        }

        if (current != null) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Ep ${current.number} - ${current.title}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Text(
                    text = current.videoUrl,
                    fontSize = 12.sp,
                    color = Color(0xFFBFA896),
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PlayerControl(
                iconRes = R.drawable.ic_pause,
                description = stringResource(R.string.cd_pause),
                onClick = { },
            )
            PlayerControl(
                iconRes = R.drawable.ic_skip_next,
                description = stringResource(R.string.cd_skip_next),
                onClick = { },
            )
            PlayerControl(
                iconRes = R.drawable.ic_volume_on,
                description = stringResource(R.string.cd_volume_on),
                onClick = { },
            )
            PlayerControl(
                iconRes = R.drawable.ic_heart,
                description = stringResource(R.string.cd_like),
                onClick = { },
            )
            PlayerControl(
                iconRes = R.drawable.ic_fullscreen,
                description = stringResource(R.string.cd_fullscreen),
                onClick = { },
            )
        }

        Box(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun PlayerControl(
    iconRes: Int,
    description: String,
    onClick: () -> Unit,
) {
    val extraColors = ExtraColorsProvider.current
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(extraColors.iconBox)
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = description,
            tint = Color.White,
            modifier = Modifier.size(22.dp),
        )
    }
}
