package com.snaptube.clone.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snaptube.clone.ui.theme.BrandCyan
import com.snaptube.clone.ui.theme.BrandGradient
import com.snaptube.clone.ui.theme.BrandPink
import com.snaptube.clone.ui.theme.BrandViolet

/** Soft glowing aurora blobs behind the whole app. */
@Composable
fun AuroraBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val base = MaterialTheme.colorScheme.background
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(base)
            .drawBehind {
                drawRect(
                    Brush.radialGradient(
                        listOf(BrandViolet.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width * 0.9f, size.height * 0.02f),
                        radius = size.width * 0.9f
                    )
                )
                drawRect(
                    Brush.radialGradient(
                        listOf(BrandPink.copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(size.width * 0.0f, size.height * 0.35f),
                        radius = size.width * 0.8f
                    )
                )
                drawRect(
                    Brush.radialGradient(
                        listOf(BrandCyan.copy(alpha = 0.08f), Color.Transparent),
                        center = Offset(size.width * 0.8f, size.height * 0.95f),
                        radius = size.width * 0.8f
                    )
                )
            },
        content = content
    )
}

/** Glass-like rounded surface with hairline border. */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    elevation: Dp = 0.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    var m = modifier
    if (elevation > 0.dp) m = m.shadow(elevation, shape, ambientColor = BrandViolet, spotColor = BrandViolet)
    m = m
        .clip(shape)
        .background(scheme.surfaceVariant.copy(alpha = 0.72f))
        .border(1.dp, scheme.outline.copy(alpha = 0.55f), shape)
    if (onClick != null) m = m.clickable(onClick = onClick)
    Box(modifier = m, content = content)
}

/** Gradient pill button. */
@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: @Composable (() -> Unit)? = null
) {
    val shape = RoundedCornerShape(28.dp)
    Row(
        modifier = modifier
            .shadow(10.dp, shape, ambientColor = BrandViolet, spotColor = BrandPink)
            .clip(shape)
            .background(BrandGradient)
            .clickable(onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        leading?.invoke()
        Text(text, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

/** Pill segmented tabs, used instead of the old underlined TabRow. */
@Composable
fun PremiumTabs(
    labels: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(labels) { index, label ->
            val isSel = index == selected
            val textColor by animateColorAsState(
                if (isSel) Color.White else scheme.onSurfaceVariant, label = "tabText"
            )
            val shape = RoundedCornerShape(20.dp)
            Box(
                modifier = Modifier
                    .clip(shape)
                    .then(
                        if (isSel) Modifier.background(BrandGradient)
                        else Modifier
                            .background(scheme.surfaceVariant.copy(alpha = 0.7f))
                            .border(1.dp, scheme.outline.copy(alpha = 0.5f), shape)
                    )
                    .clickable { onSelect(index) }
                    .padding(horizontal = 18.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = textColor,
                    fontSize = 13.sp,
                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}
