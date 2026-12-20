package com.shortdrama.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shortdrama.app.R
import com.shortdrama.app.data.SettingsViewModel
import com.shortdrama.app.ui.components.sketchOutline
import com.shortdrama.app.ui.theme.ExtraColorsProvider
import com.shortdrama.app.ui.theme.SwitchOffTrack

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    settingsViewModel: SettingsViewModel,
    modifier: Modifier = Modifier,
) {
    val state by settingsViewModel.uiState.collectAsStateWithLifecycle()
    val extraColors = ExtraColorsProvider.current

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
                text = "Settings",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
            )
            Box(modifier = Modifier.size(40.dp))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 8.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(extraColors.cardFill)
                .sketchOutline(strokeWidth = 2.dp, cornerRadius = 20.dp),
        ) {
            SettingsToggleRow(
                iconRes = R.drawable.ic_moon,
                contentDescription = stringResource(R.string.cd_dark_mode),
                title = "Dark mode",
                enabled = state.darkMode,
                onToggle = { settingsViewModel.setDarkMode(it) },
            )
            SettingsToggleRow(
                iconRes = R.drawable.ic_miniplayer,
                contentDescription = stringResource(R.string.cd_mini_player),
                title = "Mini player",
                subtitle = "Keep playback visible above the tabs",
                enabled = state.miniPlayer,
                onToggle = { settingsViewModel.setMiniPlayer(it) },
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 28.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Vegu Short v1.0",
                fontSize = 13.sp,
                color = extraColors.mutedText,
            )
        }
    }
}

@Composable
private fun SettingsToggleRow(
    iconRes: Int,
    contentDescription: String,
    title: String,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
    subtitle: String? = null,
) {
    val extraColors = ExtraColorsProvider.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle(!enabled) }
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(extraColors.iconBox),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(22.dp),
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 14.dp),
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = extraColors.mutedText,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
        Text(
            text = if (enabled) "On" else "Off",
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = if (enabled) extraColors.accentRed else extraColors.mutedText,
            modifier = Modifier.padding(end = 8.dp),
        )
        Switch(
            checked = enabled,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = extraColors.accentRed,
                uncheckedThumbColor = MaterialTheme.colorScheme.onBackground,
                uncheckedTrackColor = SwitchOffTrack,
                uncheckedBorderColor = MaterialTheme.colorScheme.onBackground,
            ),
        )
    }
}
