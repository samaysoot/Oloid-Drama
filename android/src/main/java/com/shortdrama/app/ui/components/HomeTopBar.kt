package com.shortdrama.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.shortdrama.app.ui.theme.BrandOnBackground

@Composable
fun HomeTopBar(
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DoodleLogo(size = 34.dp)
            Text(
                text = "ShortDrama",
                style = MaterialTheme.typography.titleLarge,
                color = BrandOnBackground,
                modifier = Modifier.padding(start = 10.dp),
            )
        }
        IconButton(onClick = onSearchClick) {
            DoodleIconImage(
                icon = DoodleIcon.Search,
                tint = BrandOnBackground,
                size = 26.dp,
            )
        }
    }
}
