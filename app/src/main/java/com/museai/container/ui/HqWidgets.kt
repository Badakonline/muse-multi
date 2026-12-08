package com.museai.container.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Komponen dasar HQ 8-bit. Semua kotak, border hitam, bayangan keras tanpa blur.
 */

@Composable
fun HqSectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = HqColors.Tan
) {
    Text(
        text = text.uppercase(),
        modifier = modifier,
        color = color,
        fontFamily = HqPixel,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        fontWeight = FontWeight.Normal,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
fun HqLabel(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = HqColors.TextDim,
    size: Int = 7
) {
    Text(
        text = text.uppercase(),
        modifier = modifier,
        color = color,
        fontFamily = HqPixel,
        fontSize = size.sp,
        lineHeight = (size + 5).sp,
        fontWeight = FontWeight.Normal,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
fun HqBody(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = HqColors.Text,
    size: Int = 17,
    maxLines: Int = Int.MAX_VALUE
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        fontFamily = HqMono,
        fontSize = size.sp,
        lineHeight = (size + 4).sp,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis
    )
}

/** Kursor blok tan, berkedip 1,06 detik (0,53 nyala / 0,53 mati). */
@Composable
fun BlinkingCursor(
    modifier: Modifier = Modifier,
    color: Color = HqColors.Tan,
    width: Dp = 9.dp,
    height: Dp = 16.dp
) {
    val transition = rememberInfiniteTransition(label = "cursor")
    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 530),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursorAlpha"
    )
    Box(
        modifier = modifier
            .size(width = width, height = height)
            .alpha(alpha)
            .background(color)
    )
}

/** Progress tersegmen: 16 kotak, tinggi 14dp, gap 3dp. */
@Composable
fun HqSegmentedProgress(
    filled: Int,
    modifier: Modifier = Modifier,
    total: Int = 16,
    segmentColor: Color = HqColors.Claude
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        repeat(total) { index ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(14.dp)
                    .background(if (index < filled) segmentColor else HqColors.Field)
                    .border(2.dp, HqColors.Border)
            )
        }
    }
}

@Composable
fun HqCheckbox(
    checked: Boolean,
    modifier: Modifier = Modifier,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    size: Dp = 24.dp
) {
    val toggle = if (onCheckedChange != null) {
        Modifier.toggleable(
            value = checked,
            role = Role.Checkbox,
            onValueChange = onCheckedChange
        )
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .size(size)
            .then(toggle)
            .background(if (checked) HqColors.Claude else HqColors.Field)
            .border(2.dp, HqColors.Border),
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = HqColors.OnAccent,
                modifier = Modifier.size(size * 0.72f)
            )
        }
    }
}

/**
 * Tombol HQ: border 3dp hitam, bayangan keras 4dp.
 * Saat ditekan bergeser 3dp dan bayangan menyusut jadi 1dp.
 */
@Composable
fun HqButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    variant: HqButtonVariant = HqButtonVariant.Primary,
    fillWidth: Boolean = false,
    leading: (@Composable () -> Unit)? = null
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val lift = if (pressed) 3.dp else 0.dp
    val shadow = if (pressed) 1.dp else 4.dp
    val bg = when (variant) {
        HqButtonVariant.Primary -> HqColors.Claude
        HqButtonVariant.Secondary -> HqColors.Card2
        HqButtonVariant.Ghost -> HqColors.Rail
    }
    val fg = when (variant) {
        HqButtonVariant.Primary -> HqColors.OnAccent
        HqButtonVariant.Secondary -> HqColors.Text
        HqButtonVariant.Ghost -> HqColors.TextDim
    }
    Box(modifier = modifier.padding(end = 4.dp, bottom = 4.dp)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadow, y = shadow)
                .background(HqColors.Border)
        )
        Box(
            modifier = Modifier
                .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
                .offset(x = lift, y = lift)
                .height(40.dp)
                .background(if (enabled) bg else HqColors.Field)
                .border(3.dp, HqColors.Border)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    enabled = enabled,
                    onClick = onClick
                )
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                leading?.invoke()
                Text(
                    text = text.uppercase(),
                    color = if (enabled) fg else HqColors.TextDim,
                    fontFamily = HqPixel,
                    fontSize = 8.sp,
                    maxLines = 1
                )
            }
        }
    }
}

enum class HqButtonVariant { Primary, Secondary, Ghost }

/** Chip status kecil: kotak, border 2dp, isi warna sesuai status. */
@Composable
fun HqChip(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = HqColors.Card2,
    contentColor: Color = HqColors.Text,
    borderColor: Color = HqColors.Border
) {
    Box(
        modifier = modifier
            .background(color)
            .border(2.dp, borderColor)
            .padding(horizontal = 6.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text.uppercase(),
            color = contentColor,
            fontFamily = HqPixel,
            fontSize = 7.sp,
            maxLines = 1
        )
    }
}

/** Header HQ: judul pixel + kursor kedip, baris subjudul, dan baris fokus. */
@Composable
fun HqHeader(
    title: String,
    subtitle: String,
    focusLine: String? = null,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title.uppercase(),
                color = HqColors.Text,
                fontFamily = HqPixel,
                fontSize = 20.sp,
                lineHeight = 24.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(Modifier.width(6.dp))
            BlinkingCursor(width = 10.dp, height = 18.dp)
            Spacer(Modifier.weight(1f))
            trailing?.invoke()
        }
        Spacer(Modifier.height(6.dp))
        HqBody(
            text = subtitle,
            color = HqColors.TextDim,
            size = 16
        )
        if (focusLine != null) {
            Spacer(Modifier.height(3.dp))
            HqBody(
                text = focusLine,
                color = HqColors.Tan,
                size = 16
            )
        }
    }
}
