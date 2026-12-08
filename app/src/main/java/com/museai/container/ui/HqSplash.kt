package com.museai.container.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Splash boot 8-bit: judul diketik, progress 16 kotak terisi, lalu memudar 120ms.
 * Total sekitar 760ms, tidak menahan startup lebih dari itu.
 */
@Composable
fun HqBootSplash(
    visible: Boolean,
    onFinished: () -> Unit
) {
    val title = "MUSE MULTI"
    var typed by remember { mutableIntStateOf(0) }
    var filled by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        launch {
            repeat(16) { index ->
                delay(37L)
                filled = index + 1
            }
        }
        launch {
            repeat(title.length) { index ->
                delay(38L)
                typed = index + 1
            }
        }
        delay(620L)
        onFinished()
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(0)),
        exit = fadeOut(animationSpec = tween(120))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HqColors.Bg),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.foundation.layout.Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title.take(typed),
                        color = HqColors.Text,
                        fontFamily = HqPixel,
                        fontSize = 20.sp,
                        lineHeight = 24.sp,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Clip
                    )
                    BlinkingCursor(width = 10.dp, height = 18.dp)
                }
                HqSegmentedProgress(
                    filled = filled,
                    modifier = Modifier.width(248.dp)
                )
                HqLabel(text = "memuat profil", color = HqColors.TextDim, size = 9)
            }
        }
    }
}

/**
 * Entrance tunggal: fade + naik 8dp, satu easing, jeda 40ms per kartu.
 */
@Composable
fun HqEnter(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(60L + index * 40L)
        shown = true
    }
    AnimatedVisibility(
        visible = shown,
        modifier = modifier,
        enter = fadeIn(tween(180, easing = LinearOutSlowInEasing)) +
            slideInVertically(tween(180, easing = LinearOutSlowInEasing)) { it / 6 }
    ) {
        content()
    }
}

/** Garis pemisah tipis untuk meredam chrome, bukan oranye. */
@Composable
fun HqDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(2.dp)
            .background(HqColors.Border)
    )
}
