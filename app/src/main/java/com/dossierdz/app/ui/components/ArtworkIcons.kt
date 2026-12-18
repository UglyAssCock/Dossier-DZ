package com.dossierdz.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.FamilyRestroom
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dossierdz.app.data.ArtworkKind

/** One consistent line-icon per document family, replacing the old multicolor illustrations. */
fun ArtworkKind.icon(): ImageVector = when (this) {
    ArtworkKind.PASSPORT -> Icons.Outlined.Book
    ArtworkKind.ID_CARD -> Icons.Outlined.Badge
    ArtworkKind.HOUSE -> Icons.Outlined.Home
    ArtworkKind.BRIEFCASE -> Icons.Outlined.WorkOutline
    ArtworkKind.JUSTICE_SCALES -> Icons.Outlined.Gavel
    ArtworkKind.GRADUATION_CAP -> Icons.Outlined.School
    ArtworkKind.CAR -> Icons.Outlined.DirectionsCar
    ArtworkKind.CALCULATOR -> Icons.Outlined.Calculate
    ArtworkKind.FAMILY -> Icons.Outlined.FamilyRestroom
    ArtworkKind.HEART_HEALTH -> Icons.Outlined.MonitorHeart
    ArtworkKind.MINISTRY_BUILDING -> Icons.Outlined.AccountBalance
    ArtworkKind.DIGITAL_GLOBE -> Icons.Outlined.Language
    ArtworkKind.MILITARY_SHIELD -> Icons.Outlined.Shield
    ArtworkKind.STORE_BUSINESS -> Icons.Outlined.Storefront
    ArtworkKind.AGRICULTURE_LEAF -> Icons.Outlined.Eco
    ArtworkKind.AIRPLANE_TRAVEL -> Icons.Outlined.Flight
    ArtworkKind.LETTER_TEMPLATE -> Icons.Outlined.Description
}

/**
 * Monochrome icon tile: brand-green line icon on a soft green squircle.
 * [size] is the tile size; the glyph is drawn at ~46% of it.
 */
@Composable
fun ArtworkIllustration(
    kind: ArtworkKind,
    modifier: Modifier = Modifier,
    size: Dp = 54.dp
) {
    val primary = MaterialTheme.colorScheme.primary
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.3f))
            .background(primary.copy(alpha = 0.09f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = kind.icon(),
            contentDescription = null,
            tint = primary,
            modifier = Modifier.size(size * 0.46f)
        )
    }
}
