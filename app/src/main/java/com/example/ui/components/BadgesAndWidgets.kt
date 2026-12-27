package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.AssignmentReturn
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Usb
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.MovementType
import com.example.data.PartCategory
import com.example.data.PartGrade
import com.example.data.StockStatus
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.WuleleTheme

@Composable
fun StatusBadge(
    status: StockStatus,
    modifier: Modifier = Modifier,
) {
    val semantic = WuleleTheme.semantic
    val (bg, fg, dot) = when (status) {
        StockStatus.AMAN -> Triple(semantic.safeContainer, semantic.onSafeContainer, semantic.safe)
        StockStatus.MENIPIS -> Triple(semantic.warningContainer, semantic.onWarningContainer, semantic.warning)
        StockStatus.HABIS -> Triple(semantic.dangerContainer, semantic.onDangerContainer, semantic.danger)
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(6.dp),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dot)
            )
            Text(
                text = status.label,
                style = MaterialTheme.typography.labelMedium,
                color = fg,
            )
        }
    }
}

@Composable
fun RackBadge(
    rackLocation: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.LocationOn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = rackLocation,
                style = MonoCodeStyle,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
fun GradeBadge(
    grade: String,
    modifier: Modifier = Modifier,
) {
    val semantic = WuleleTheme.semantic
    val (bg, fg) = when (PartGrade.fromLabel(grade)) {
        PartGrade.ORIGINAL -> semantic.infoContainer to semantic.onInfoContainer
        PartGrade.OEM -> semantic.violetContainer to semantic.onVioletContainer
        PartGrade.KW -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(6.dp),
        modifier = modifier,
    ) {
        Text(
            text = grade,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = fg,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
        )
    }
}

@Composable
fun SkuChip(
    sku: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = sku,
        style = MonoCodeStyle,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier,
    )
}

@Composable
fun MovementTypeBadge(
    type: MovementType,
    modifier: Modifier = Modifier,
) {
    val semantic = WuleleTheme.semantic
    val (bg, fg, icon) = when (type) {
        MovementType.MASUK -> Triple(semantic.safeContainer, semantic.onSafeContainer, Icons.Filled.ArrowDownward)
        MovementType.KELUAR -> Triple(semantic.infoContainer, semantic.onInfoContainer, Icons.Filled.ArrowUpward)
        MovementType.RETUR -> Triple(semantic.violetContainer, semantic.onVioletContainer, Icons.AutoMirrored.Filled.AssignmentReturn)
        MovementType.RUSAK -> Triple(semantic.dangerContainer, semantic.onDangerContainer, Icons.Filled.BrokenImage)
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(6.dp),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = type.label,
                style = MaterialTheme.typography.labelMedium,
                color = fg,
            )
        }
    }
}

fun categoryIcon(category: String): ImageVector = when (PartCategory.fromLabel(category)) {
    PartCategory.LCD -> Icons.Filled.Smartphone
    PartCategory.BATERAI -> Icons.Filled.BatteryChargingFull
    PartCategory.FLEKSIBEL -> Icons.Filled.Cable
    PartCategory.KONEKTOR_CAS -> Icons.Filled.Usb
    PartCategory.KACA_TEMPERED -> Icons.Outlined.Shield
    PartCategory.BACKDOOR -> Icons.Filled.PhoneAndroid
    PartCategory.ALAT -> Icons.Filled.Build
}

@Composable
fun CategoryIconBox(
    category: String,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier,
) {
    val semantic = WuleleTheme.semantic
    val (bg, fg) = when (PartCategory.fromLabel(category)) {
        PartCategory.LCD -> semantic.infoContainer to semantic.onInfoContainer
        PartCategory.BATERAI -> semantic.safeContainer to semantic.onSafeContainer
        PartCategory.FLEKSIBEL -> semantic.violetContainer to semantic.onVioletContainer
        PartCategory.KONEKTOR_CAS -> semantic.warningContainer to semantic.onWarningContainer
        PartCategory.KACA_TEMPERED -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        PartCategory.BACKDOOR -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
        PartCategory.ALAT -> semantic.dangerContainer.copy(alpha = 0.7f) to semantic.onDangerContainer
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .background(bg),
    ) {
        Icon(
            imageVector = categoryIcon(category),
            contentDescription = category,
            tint = fg,
            modifier = Modifier.size(size * 0.52f),
        )
    }
}

@Composable
fun StockHealthBar(
    safeCount: Int,
    lowCount: Int,
    outCount: Int,
    modifier: Modifier = Modifier,
) {
    val total = (safeCount + lowCount + outCount).coerceAtLeast(1)
    val semantic = WuleleTheme.semantic
    val safeColor = semantic.safe
    val lowColor = semantic.warning
    val outColor = semantic.danger
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(99.dp))
    ) {
        val gap = if (size.width > 40f) 4.dp.toPx() else 0f
        val safeW = (safeCount.toFloat() / total) * size.width
        val lowW = (lowCount.toFloat() / total) * size.width
        val outW = (outCount.toFloat() / total) * size.width

        drawRoundRect(
            color = trackColor,
            size = size,
            cornerRadius = CornerRadius(size.height / 2, size.height / 2),
        )

        var x = 0f
        if (safeCount > 0) {
            val w = (safeW - if (lowCount > 0 || outCount > 0) gap / 2 else 0f).coerceAtLeast(4f)
            drawRect(color = safeColor, topLeft = Offset(x, 0f), size = Size(w, size.height))
            x += safeW
        }
        if (lowCount > 0) {
            val w = (lowW - if (outCount > 0) gap / 2 else 0f).coerceAtLeast(4f)
            drawRect(color = lowColor, topLeft = Offset(x + gap / 2, 0f), size = Size(w, size.height))
            x += lowW
        }
        if (outCount > 0) {
            val startX = (x + if (safeCount > 0 || lowCount > 0) gap / 2 else 0f).coerceAtMost(size.width)
            val w = (size.width - startX).coerceAtLeast(4f)
            drawRect(color = outColor, topLeft = Offset(startX, 0f), size = Size(w, size.height))
        }
    }
}

@Composable
fun EmptyStateView(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_empty_box_1798355934404)
    } else {
        null
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
    ) {
        AsyncImage(
            model = R.drawable.img_empty_box_1798355934404,
            contentDescription = stringResource(R.string.cd_empty_illustration),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(116.dp)
                .clip(RoundedCornerShape(20.dp)),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onAction) {
                Icon(
                    imageVector = Icons.Outlined.Inventory2,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = actionLabel)
            }
        }
    }
}
