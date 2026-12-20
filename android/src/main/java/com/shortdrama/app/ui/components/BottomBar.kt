package com.shortdrama.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.shortdrama.app.R

enum class BottomTab(
    val route: String,
    val label: String,
    val iconRes: Int,
    val iconRotation: Float,
    val contentDescriptionRes: Int,
) {
    Home("home", "Home", R.drawable.ic_home, -4f, R.string.cd_tab_home),
    Clips("clips", "Clips", R.drawable.ic_clips, 3f, R.string.cd_tab_clips),
    Downloads("downloads", "Downloads", R.drawable.ic_downloads, -3f, R.string.cd_tab_downloads),
    You("you", "You", R.drawable.ic_you, 4f, R.string.cd_tab_you),
}

@Composable
fun ShortDramaBottomBar(
    currentRoute: String?,
    onTabSelected: (BottomTab) -> Unit,
    modifier: Modifier = Modifier,
    activeContainerColor: Color? = null,
    activeContentColor: Color? = null,
    activeLabelColor: Color? = null,
    overContent: Boolean = false,
) {
    val resolvedActiveContainer = activeContainerColor ?: MaterialTheme.colorScheme.primaryContainer
    val resolvedActiveContent = activeContentColor ?: MaterialTheme.colorScheme.primary
    val resolvedActiveLabel = activeLabelColor ?: MaterialTheme.colorScheme.primary
    val inactiveContent = if (overContent) Color.White else MaterialTheme.colorScheme.onBackground
    val inactiveLabel = if (overContent) Color(0xFFD9D2CC) else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BottomTab.entries.forEach { tab ->
            val selected = currentRoute == tab.route
            val containerColor by animateColorAsState(
                targetValue = if (selected) resolvedActiveContainer else Color.Transparent,
                label = "tabContainer",
            )
            val contentColor by animateColorAsState(
                targetValue = if (selected) resolvedActiveContent else inactiveContent,
                label = "tabContent",
            )
            val labelColor by animateColorAsState(
                targetValue = if (selected) resolvedActiveLabel else inactiveLabel,
                label = "tabLabel",
            )
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(role = Role.Tab) { onTabSelected(tab) }
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 46.dp, height = 32.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(containerColor),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(tab.iconRes),
                        contentDescription = stringResource(tab.contentDescriptionRes),
                        tint = contentColor,
                        modifier = Modifier
                            .size(28.dp)
                            .rotate(tab.iconRotation),
                    )
                }
                Text(
                    text = tab.label,
                    style = if (selected) {
                        MaterialTheme.typography.labelLarge
                    } else {
                        MaterialTheme.typography.labelMedium
                    },
                    color = labelColor,
                )
            }
        }
    }
}
