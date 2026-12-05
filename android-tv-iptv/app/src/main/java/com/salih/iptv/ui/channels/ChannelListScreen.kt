package com.salih.iptv.ui.channels

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.salih.iptv.data.model.CatalogLoadState
import com.salih.iptv.data.model.CategoryWithChannels
import com.salih.iptv.data.model.LiveChannel
import com.salih.iptv.data.repository.XtreamRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun ChannelListScreen(
    repository: XtreamRepository,
    onChannelSelected: (LiveChannel) -> Unit,
    onLogout: () -> Unit,
) {
    var state by remember { mutableStateOf<CatalogLoadState>(CatalogLoadState.Loading) }
    var selectedCategoryIndex by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val channelFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        state = CatalogLoadState.Loading
        state = runCatching {
            CatalogLoadState.Ready(repository.fetchLiveCatalog())
        }.getOrElse {
            CatalogLoadState.Error(it.message ?: "Katalog yüklenemedi")
        }
    }

    when (val current = state) {
        CatalogLoadState.Idle, CatalogLoadState.Loading -> {
            CenterMessage("Kanallar yükleniyor…")
        }
        is CatalogLoadState.Error -> {
            CenterMessage(current.message)
        }
        is CatalogLoadState.Ready -> {
            val groups = current.groups
            if (groups.isEmpty()) {
                CenterMessage("Kanal bulunamadı.")
                return
            }
            val safeIndex = selectedCategoryIndex.coerceIn(0, groups.lastIndex)
            val selectedGroup = groups[safeIndex]

            Row(modifier = Modifier.fillMaxSize()) {
                CategoryRail(
                    groups = groups,
                    selectedIndex = safeIndex,
                    onSelect = { selectedCategoryIndex = it },
                    onLogout = {
                        scope.launch {
                            repository.clearCredentials()
                            onLogout()
                        }
                    },
                    modifier = Modifier
                        .width(280.dp)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)),
                )
                ChannelPane(
                    group = selectedGroup,
                    onChannelSelected = onChannelSelected,
                    channelFocus = channelFocus,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }

            LaunchedEffect(safeIndex) {
                channelFocus.requestFocus()
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun CategoryRail(
    groups: List<CategoryWithChannels>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(vertical = 32.dp, horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Kategoriler",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            itemsIndexed(groups) { index, group ->
                val selected = index == selectedIndex
                Surface(
                    onClick = { onSelect(index) },
                    scale = ClickableSurfaceDefaults.scale(focusedScale = 1.04f),
                    colors = ClickableSurfaceDefaults.colors(
                        containerColor = if (selected) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        focusedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "${group.category.name} (${group.channels.size})",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }
        Surface(
            onClick = onLogout,
            scale = ClickableSurfaceDefaults.scale(focusedScale = 1.04f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "Çıkış / bilgileri temizle",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            )
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun ChannelPane(
    group: CategoryWithChannels,
    onChannelSelected: (LiveChannel) -> Unit,
    channelFocus: FocusRequester,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 36.dp, vertical = 32.dp),
    ) {
        Text(
            text = group.category.name,
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = "DPAD ile gezinin, OK ile oynatın",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
            modifier = Modifier.padding(top = 6.dp, bottom = 20.dp),
        )
        LazyColumn(
            contentPadding = PaddingValues(bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            itemsIndexed(group.channels) { index, channel ->
                Surface(
                    onClick = { onChannelSelected(channel) },
                    scale = ClickableSurfaceDefaults.scale(focusedScale = 1.03f),
                    colors = ClickableSurfaceDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        focusedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (index == 0) Modifier.focusRequester(channelFocus) else Modifier,
                        ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = channel.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "#${channel.streamId}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun CenterMessage(message: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}
