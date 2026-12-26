package com.salih.iptv.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme

private val OceanInk = Color(0xFF071018)
private val DeepSlate = Color(0xFF0E1A24)
private val SignalTeal = Color(0xFF2DD4BF)
private val SoftFog = Color(0xFFE8EEF2)
private val MutedFog = Color(0xFF9BB0BD)
private val FocusRing = Color(0xFF5EEAD4)

@OptIn(ExperimentalTvMaterial3Api::class)
private val IptvDarkScheme = darkColorScheme(
    primary = SignalTeal,
    onPrimary = OceanInk,
    secondary = FocusRing,
    onSecondary = OceanInk,
    background = OceanInk,
    onBackground = SoftFog,
    surface = DeepSlate,
    onSurface = SoftFog,
    border = MutedFog.copy(alpha = 0.35f),
)

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun IptvTvTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = IptvDarkScheme,
        content = content,
    )
}
