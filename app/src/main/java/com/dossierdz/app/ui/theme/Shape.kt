package com.dossierdz.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** Corner radii used across the app so cards, sheets and chips share one geometry. */
object DzShape {
    val ChipRadius = 10.dp
    val ControlRadius = 12.dp
    val CardRadius = 16.dp
    val SheetRadius = 24.dp
}

val DossierShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(DzShape.ChipRadius),
    medium = RoundedCornerShape(DzShape.ControlRadius),
    large = RoundedCornerShape(DzShape.CardRadius),
    extraLarge = RoundedCornerShape(DzShape.SheetRadius)
)
