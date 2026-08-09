/*
 * Copyright (C) 2025-2026 AxionOS
 * Copyright (C) 2026 Bianca Project
 * SPDX-License-Identifier: Apache-2.0
 */
package com.android.gamespace.settings

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.android.gamespace.R
import com.android.gamespace.data.AppSettings
import com.android.gamespace.widget.compose.theme.GameSpaceTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlin.math.roundToInt

private val CROSSHAIR_STYLES = listOf(
    1 to R.drawable.crosshair_style_1,
    2 to R.drawable.crosshair_style_2,
    3 to R.drawable.crosshair_style_3,
    4 to R.drawable.crosshair_style_4,
    5 to R.drawable.crosshair_style_5,
    6 to R.drawable.crosshair_style_6,
    7 to R.drawable.crosshair_style_7,
    8 to R.drawable.crosshair_style_8,
)

private val CROSSHAIR_COLORS = listOf(
    0xFF00FF00.toInt(),
    0xFFFF3B30.toInt(),
    0xFF00E5FF.toInt(),
    0xFFFFEA00.toInt(),
    0xFFFF00FF.toInt(),
    0xFFFFFFFF.toInt(),
)

@AndroidEntryPoint(ComponentActivity::class)
class CrosshairActivity : Hilt_CrosshairActivity() {

    @Inject
    lateinit var appSettings: AppSettings

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GameSpaceTheme {
                CrosshairScreen(appSettings = appSettings, onBack = { finish() })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CrosshairScreen(
    appSettings: AppSettings,
    onBack: () -> Unit,
) {
    var enabled by remember { mutableStateOf(appSettings.crosshairEnabled) }
    var style by remember { mutableIntStateOf(appSettings.crosshairStyle) }
    var color by remember { mutableIntStateOf(appSettings.crosshairColor) }
    var sizeDp by remember { mutableIntStateOf(appSettings.crosshairSize) }
    var opacity by remember { mutableFloatStateOf(appSettings.crosshairOpacity) }
    var offsetX by remember { mutableIntStateOf(appSettings.crosshairOffsetX) }
    var offsetY by remember { mutableIntStateOf(appSettings.crosshairOffsetY) }

    val styleRes = CROSSHAIR_STYLES.firstOrNull { it.first == style }?.second ?: R.drawable.crosshair_style_1

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.crosshair_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        style = 1; appSettings.crosshairStyle = 1
                        color = 0xFF00FF00.toInt(); appSettings.crosshairColor = 0xFF00FF00.toInt()
                        sizeDp = 32; appSettings.crosshairSize = 32
                        opacity = 1f; appSettings.crosshairOpacity = 1f
                        offsetX = 0; appSettings.crosshairOffsetX = 0
                        offsetY = 0; appSettings.crosshairOffsetY = 0
                    }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.crosshair_reset))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Live preview box
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier.fillMaxWidth().height(150.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(styleRes),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(Color(color)),
                        modifier = Modifier
                            .size(sizeDp.coerceIn(16, 80).dp)
                            .alpha(opacity.coerceIn(0.1f, 1f)),
                    )
                }
            }

            // Master switch
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            enabled = !enabled
                            appSettings.crosshairEnabled = enabled
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.crosshair_enable), style = MaterialTheme.typography.titleMedium)
                        Text(
                            stringResource(R.string.crosshair_summary),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = enabled,
                        onCheckedChange = {
                            enabled = it
                            appSettings.crosshairEnabled = it
                        },
                    )
                }
            }

            // Style grid (2 rows x 4)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.crosshair_style), style = MaterialTheme.typography.titleMedium)
                    CROSSHAIR_STYLES.chunked(4).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            row.forEach { (id, resId) ->
                                val selected = id == style
                                Surface(
                                    onClick = { style = id; appSettings.crosshairStyle = id },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                            else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier.weight(1f).height(56.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Image(
                                            painter = painterResource(resId),
                                            contentDescription = null,
                                            colorFilter = ColorFilter.tint(
                                                if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                                else MaterialTheme.colorScheme.onSurface
                                            ),
                                            modifier = Modifier.size(28.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Color swatches
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.crosshair_color), style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        CROSSHAIR_COLORS.forEach { swatch ->
                            val selected = swatch == color
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color(swatch))
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.outlineVariant,
                                        shape = CircleShape,
                                    )
                                    .clickable { color = swatch; appSettings.crosshairColor = swatch }
                            )
                        }
                    }
                }
            }

            // Sliders (Size, Opacity, X/Y offset)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CrosshairSlider(
                        label = stringResource(R.string.crosshair_size),
                        valueText = "${sizeDp}dp",
                        value = sizeDp.toFloat(),
                        range = 16f..72f,
                        onValueChange = { sizeDp = it.roundToInt(); appSettings.crosshairSize = sizeDp },
                    )
                    CrosshairSlider(
                        label = stringResource(R.string.crosshair_opacity),
                        valueText = "${(opacity * 100).roundToInt()}%",
                        value = opacity,
                        range = 0.2f..1.0f,
                        onValueChange = { opacity = it; appSettings.crosshairOpacity = opacity },
                    )
                    CrosshairSlider(
                        label = stringResource(R.string.crosshair_offset_x),
                        valueText = "${offsetX}dp",
                        value = offsetX.toFloat(),
                        range = -100f..100f,
                        onValueChange = { offsetX = it.roundToInt(); appSettings.crosshairOffsetX = offsetX },
                    )
                    CrosshairSlider(
                        label = stringResource(R.string.crosshair_offset_y),
                        valueText = "${offsetY}dp",
                        value = offsetY.toFloat(),
                        range = -100f..100f,
                        onValueChange = { offsetY = it.roundToInt(); appSettings.crosshairOffsetY = offsetY },
                    )
                }
            }
        }
    }
}

@Composable
private fun CrosshairSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(valueText, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
        Slider(value = value, onValueChange = onValueChange, valueRange = range)
    }
}
