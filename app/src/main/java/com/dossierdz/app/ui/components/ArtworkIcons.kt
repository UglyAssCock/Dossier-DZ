package com.dossierdz.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dossierdz.app.data.ArtworkKind

@Composable
fun ArtworkIllustration(
    kind: ArtworkKind,
    modifier: Modifier = Modifier,
    size: Dp = 54.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        when (kind) {
            ArtworkKind.PASSPORT -> {
                // Shadow/back page
                drawRoundRect(
                    color = Color(0xFFDDE5ED),
                    topLeft = Offset(w * 0.20f, h * 0.07f),
                    size = Size(w * 0.66f, h * 0.84f),
                    cornerRadius = CornerRadius(w * 0.08f)
                )
                // Navy/Dark-Teal Biometric Passport Cover
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFF15375A), Color(0xFF0B2239))
                    ),
                    topLeft = Offset(w * 0.15f, h * 0.10f),
                    size = Size(w * 0.68f, h * 0.84f),
                    cornerRadius = CornerRadius(w * 0.08f)
                )
                // Gold header lines ("الجمهورية الجزائرية")
                drawRoundRect(
                    color = Color(0xFFEAB308),
                    topLeft = Offset(w * 0.27f, h * 0.20f),
                    size = Size(w * 0.44f, h * 0.04f),
                    cornerRadius = CornerRadius(4f)
                )
                drawRoundRect(
                    color = Color(0xFFFACC15).copy(alpha = 0.8f),
                    topLeft = Offset(w * 0.32f, h * 0.27f),
                    size = Size(w * 0.34f, h * 0.03f),
                    cornerRadius = CornerRadius(4f)
                )
                // Gold Seal Circle
                drawCircle(
                    color = Color(0xFFFACC15),
                    radius = w * 0.13f,
                    center = Offset(w * 0.49f, h * 0.52f),
                    style = Stroke(width = w * 0.035f)
                )
                drawCircle(
                    color = Color(0xFFEAB308),
                    radius = w * 0.05f,
                    center = Offset(w * 0.49f, h * 0.52f)
                )
                // Biometric symbol at bottom
                drawRoundRect(
                    color = Color(0xFFFACC15),
                    topLeft = Offset(w * 0.39f, h * 0.77f),
                    size = Size(w * 0.20f, h * 0.06f),
                    cornerRadius = CornerRadius(4f)
                )
            }

            ArtworkKind.ID_CARD -> {
                // Card body
                drawRoundRect(
                    color = Color(0xFFD6ECFF),
                    topLeft = Offset(w * 0.08f, h * 0.18f),
                    size = Size(w * 0.84f, h * 0.64f),
                    cornerRadius = CornerRadius(w * 0.10f)
                )
                // Top blue header strip
                drawRoundRect(
                    color = Color(0xFF1E78D6),
                    topLeft = Offset(w * 0.08f, h * 0.18f),
                    size = Size(w * 0.84f, h * 0.16f),
                    cornerRadius = CornerRadius(w * 0.10f)
                )
                // Photo box on left
                drawRoundRect(
                    color = Color(0xFF93C5FD),
                    topLeft = Offset(w * 0.16f, h * 0.40f),
                    size = Size(w * 0.24f, h * 0.32f),
                    cornerRadius = CornerRadius(w * 0.05f)
                )
                drawCircle(
                    color = Color(0xFF1D4ED8),
                    radius = w * 0.06f,
                    center = Offset(w * 0.28f, h * 0.50f)
                )
                // Text lines on right
                drawRoundRect(
                    color = Color(0xFF2563EB),
                    topLeft = Offset(w * 0.47f, h * 0.43f),
                    size = Size(w * 0.36f, h * 0.06f),
                    cornerRadius = CornerRadius(4f)
                )
                drawRoundRect(
                    color = Color(0xFF60A5FA),
                    topLeft = Offset(w * 0.47f, h * 0.54f),
                    size = Size(w * 0.28f, h * 0.05f),
                    cornerRadius = CornerRadius(4f)
                )
                drawRoundRect(
                    color = Color(0xFFF59E0B),
                    topLeft = Offset(w * 0.47f, h * 0.65f),
                    size = Size(w * 0.16f, h * 0.08f),
                    cornerRadius = CornerRadius(4f)
                )
            }

            ArtworkKind.HOUSE -> {
                // Walls
                drawRoundRect(
                    color = Color(0xFFFBBF24),
                    topLeft = Offset(w * 0.20f, h * 0.44f),
                    size = Size(w * 0.60f, h * 0.44f),
                    cornerRadius = CornerRadius(w * 0.05f)
                )
                // Red pitched roof
                val roof = Path().apply {
                    moveTo(w * 0.10f, h * 0.47f)
                    lineTo(w * 0.50f, h * 0.14f)
                    lineTo(w * 0.90f, h * 0.47f)
                    close()
                }
                drawPath(path = roof, color = Color(0xFFEF4444))
                // Door
                drawRoundRect(
                    color = Color(0xFF78350F),
                    topLeft = Offset(w * 0.42f, h * 0.60f),
                    size = Size(w * 0.16f, h * 0.28f),
                    cornerRadius = CornerRadius(w * 0.03f)
                )
                // Window
                drawRoundRect(
                    color = Color(0xFF38BDF8),
                    topLeft = Offset(w * 0.26f, h * 0.54f),
                    size = Size(w * 0.11f, h * 0.11f),
                    cornerRadius = CornerRadius(3f)
                )
            }

            ArtworkKind.BRIEFCASE -> {
                // Handle
                drawRoundRect(
                    color = Color(0xFF78350F),
                    topLeft = Offset(w * 0.36f, h * 0.16f),
                    size = Size(w * 0.28f, h * 0.16f),
                    cornerRadius = CornerRadius(w * 0.05f),
                    style = Stroke(width = w * 0.06f)
                )
                // Bag body
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFFB45309), Color(0xFF78350F))
                    ),
                    topLeft = Offset(w * 0.12f, h * 0.28f),
                    size = Size(w * 0.76f, h * 0.56f),
                    cornerRadius = CornerRadius(w * 0.10f)
                )
                // Flap divider
                drawLine(
                    color = Color(0xFF451A03),
                    start = Offset(w * 0.12f, h * 0.52f),
                    end = Offset(w * 0.88f, h * 0.52f),
                    strokeWidth = w * 0.03f
                )
                // Gold clasp
                drawRoundRect(
                    color = Color(0xFFFBBF24),
                    topLeft = Offset(w * 0.43f, h * 0.46f),
                    size = Size(w * 0.14f, h * 0.13f),
                    cornerRadius = CornerRadius(w * 0.03f)
                )
            }

            ArtworkKind.JUSTICE_SCALES -> {
                val gold = Color(0xFFD97706)
                val lightGold = Color(0xFFF59E0B)
                // Base & Pillar
                drawRoundRect(
                    color = gold,
                    topLeft = Offset(w * 0.30f, h * 0.80f),
                    size = Size(w * 0.40f, h * 0.08f),
                    cornerRadius = CornerRadius(w * 0.04f)
                )
                drawLine(
                    color = gold,
                    start = Offset(w * 0.50f, h * 0.16f),
                    end = Offset(w * 0.50f, h * 0.82f),
                    strokeWidth = w * 0.06f,
                    cap = StrokeCap.Round
                )
                // Crossbar
                drawLine(
                    color = lightGold,
                    start = Offset(w * 0.18f, h * 0.28f),
                    end = Offset(w * 0.82f, h * 0.28f),
                    strokeWidth = w * 0.055f,
                    cap = StrokeCap.Round
                )
                // Left & right pans
                listOf(0.22f, 0.78f).forEach { cx ->
                    drawLine(
                        color = gold,
                        start = Offset(w * cx, h * 0.28f),
                        end = Offset(w * (cx - 0.10f), h * 0.56f),
                        strokeWidth = w * 0.025f
                    )
                    drawLine(
                        color = gold,
                        start = Offset(w * cx, h * 0.28f),
                        end = Offset(w * (cx + 0.10f), h * 0.56f),
                        strokeWidth = w * 0.025f
                    )
                    drawArc(
                        color = lightGold,
                        startAngle = 0f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(w * (cx - 0.12f), h * 0.50f),
                        size = Size(w * 0.24f, h * 0.14f)
                    )
                }
            }

            ArtworkKind.GRADUATION_CAP -> {
                // Cap base
                drawRoundRect(
                    color = Color(0xFF1E3A8A),
                    topLeft = Offset(w * 0.26f, h * 0.48f),
                    size = Size(w * 0.48f, h * 0.22f),
                    cornerRadius = CornerRadius(w * 0.06f)
                )
                // Diamond top
                val diamond = Path().apply {
                    moveTo(w * 0.50f, h * 0.20f)
                    lineTo(w * 0.90f, h * 0.39f)
                    lineTo(w * 0.50f, h * 0.57f)
                    lineTo(w * 0.10f, h * 0.39f)
                    close()
                }
                drawPath(path = diamond, color = Color(0xFF1D4ED8))
                // Gold tassel
                drawLine(
                    color = Color(0xFFF59E0B),
                    start = Offset(w * 0.50f, h * 0.39f),
                    end = Offset(w * 0.80f, h * 0.48f),
                    strokeWidth = w * 0.035f
                )
                drawLine(
                    color = Color(0xFFF59E0B),
                    start = Offset(w * 0.80f, h * 0.48f),
                    end = Offset(w * 0.80f, h * 0.72f),
                    strokeWidth = w * 0.04f,
                    cap = StrokeCap.Round
                )
            }

            ArtworkKind.CAR -> {
                // Wheels
                drawRoundRect(
                    color = Color(0xFF1E293B),
                    topLeft = Offset(w * 0.16f, h * 0.68f),
                    size = Size(w * 0.16f, h * 0.16f),
                    cornerRadius = CornerRadius(w * 0.04f)
                )
                drawRoundRect(
                    color = Color(0xFF1E293B),
                    topLeft = Offset(w * 0.68f, h * 0.68f),
                    size = Size(w * 0.16f, h * 0.16f),
                    cornerRadius = CornerRadius(w * 0.04f)
                )
                // Cabin
                val cabin = Path().apply {
                    moveTo(w * 0.24f, h * 0.46f)
                    lineTo(w * 0.32f, h * 0.24f)
                    lineTo(w * 0.68f, h * 0.24f)
                    lineTo(w * 0.76f, h * 0.46f)
                    close()
                }
                drawPath(path = cabin, color = Color(0xFF2563EB))
                // Windshield
                val glass = Path().apply {
                    moveTo(w * 0.29f, h * 0.44f)
                    lineTo(w * 0.35f, h * 0.29f)
                    lineTo(w * 0.65f, h * 0.29f)
                    lineTo(w * 0.71f, h * 0.44f)
                    close()
                }
                drawPath(path = glass, color = Color(0xFFBAE6FD))
                // Body
                drawRoundRect(
                    color = Color(0xFF1D4ED8),
                    topLeft = Offset(w * 0.12f, h * 0.44f),
                    size = Size(w * 0.76f, h * 0.28f),
                    cornerRadius = CornerRadius(w * 0.09f)
                )
                // Headlights
                drawCircle(color = Color(0xFFFDE047), radius = w * 0.055f, center = Offset(w * 0.24f, h * 0.57f))
                drawCircle(color = Color(0xFFFDE047), radius = w * 0.055f, center = Offset(w * 0.76f, h * 0.57f))
            }

            ArtworkKind.CALCULATOR -> {
                drawRoundRect(
                    color = Color(0xFF1E3A5F),
                    topLeft = Offset(w * 0.20f, h * 0.12f),
                    size = Size(w * 0.60f, h * 0.76f),
                    cornerRadius = CornerRadius(w * 0.10f)
                )
                // Display screen
                drawRoundRect(
                    color = Color(0xFF67E8F9),
                    topLeft = Offset(w * 0.28f, h * 0.20f),
                    size = Size(w * 0.44f, h * 0.16f),
                    cornerRadius = CornerRadius(w * 0.04f)
                )
                // Buttons grid
                for (row in 0..2) {
                    for (col in 0..2) {
                        val btnColor = if (row == 2 && col == 2) Color(0xFFF59E0B) else Color(0xFFE2E8F0)
                        drawRoundRect(
                            color = btnColor,
                            topLeft = Offset(w * (0.28f + col * 0.16f), h * (0.43f + row * 0.14f)),
                            size = Size(w * 0.11f, h * 0.09f),
                            cornerRadius = CornerRadius(3f)
                        )
                    }
                }
            }

            ArtworkKind.FAMILY -> {
                // Left parent (Blue)
                drawCircle(color = Color(0xFFFBBF24), radius = w * 0.09f, center = Offset(w * 0.30f, h * 0.30f))
                drawRoundRect(
                    color = Color(0xFF2563EB),
                    topLeft = Offset(w * 0.18f, h * 0.42f),
                    size = Size(w * 0.24f, h * 0.38f),
                    cornerRadius = CornerRadius(w * 0.09f)
                )
                // Right parent (Coral/Orange)
                drawCircle(color = Color(0xFFFBBF24), radius = w * 0.09f, center = Offset(w * 0.70f, h * 0.32f))
                drawRoundRect(
                    color = Color(0xFFEA580C),
                    topLeft = Offset(w * 0.58f, h * 0.44f),
                    size = Size(w * 0.24f, h * 0.36f),
                    cornerRadius = CornerRadius(w * 0.09f)
                )
                // Child in center (Emerald)
                drawCircle(color = Color(0xFFFCD34D), radius = w * 0.08f, center = Offset(w * 0.50f, h * 0.45f))
                drawRoundRect(
                    color = Color(0xFF10B981),
                    topLeft = Offset(w * 0.39f, h * 0.55f),
                    size = Size(w * 0.22f, h * 0.30f),
                    cornerRadius = CornerRadius(w * 0.08f)
                )
            }

            ArtworkKind.HEART_HEALTH -> {
                val heart = Path().apply {
                    moveTo(w * 0.50f, h * 0.84f)
                    cubicTo(w * 0.12f, h * 0.60f, w * 0.08f, h * 0.24f, w * 0.31f, h * 0.20f)
                    cubicTo(w * 0.42f, h * 0.18f, w * 0.50f, h * 0.28f, w * 0.50f, h * 0.32f)
                    cubicTo(w * 0.50f, h * 0.28f, w * 0.58f, h * 0.18f, w * 0.69f, h * 0.20f)
                    cubicTo(w * 0.92f, h * 0.24f, w * 0.88f, h * 0.60f, w * 0.50f, h * 0.84f)
                    close()
                }
                drawPath(path = heart, color = Color(0xFFEF4444))
                // White pulse line
                val pulse = Path().apply {
                    moveTo(w * 0.24f, h * 0.50f)
                    lineTo(w * 0.38f, h * 0.50f)
                    lineTo(w * 0.45f, h * 0.36f)
                    lineTo(w * 0.54f, h * 0.62f)
                    lineTo(w * 0.61f, h * 0.50f)
                    lineTo(w * 0.76f, h * 0.50f)
                }
                drawPath(
                    path = pulse,
                    color = Color.White,
                    style = Stroke(width = w * 0.045f, cap = StrokeCap.Round)
                )
            }

            ArtworkKind.MINISTRY_BUILDING -> {
                val navy = Color(0xFF1E3A5F)
                // Roof pediment
                val pediment = Path().apply {
                    moveTo(w * 0.12f, h * 0.36f)
                    lineTo(w * 0.50f, h * 0.14f)
                    lineTo(w * 0.88f, h * 0.36f)
                    close()
                }
                drawPath(path = pediment, color = navy)
                // Base steps
                drawRoundRect(
                    color = navy,
                    topLeft = Offset(w * 0.12f, h * 0.76f),
                    size = Size(w * 0.76f, h * 0.10f),
                    cornerRadius = CornerRadius(3f)
                )
                // 4 Pillars
                listOf(0.20f, 0.37f, 0.54f, 0.71f).forEach { x ->
                    drawRoundRect(
                        color = Color(0xFF335C85),
                        topLeft = Offset(w * x, h * 0.38f),
                        size = Size(w * 0.09f, h * 0.37f),
                        cornerRadius = CornerRadius(2f)
                    )
                }
            }

            ArtworkKind.DIGITAL_GLOBE -> {
                val blue = Color(0xFF0284C7)
                drawCircle(
                    color = Color(0xFFE0F2FE),
                    radius = w * 0.38f,
                    center = Offset(w * 0.50f, h * 0.50f)
                )
                drawCircle(
                    color = blue,
                    radius = w * 0.38f,
                    center = Offset(w * 0.50f, h * 0.50f),
                    style = Stroke(width = w * 0.045f)
                )
                drawOval(
                    color = blue,
                    topLeft = Offset(w * 0.32f, h * 0.12f),
                    size = Size(w * 0.36f, h * 0.76f),
                    style = Stroke(width = w * 0.035f)
                )
                drawLine(
                    color = blue,
                    start = Offset(w * 0.12f, h * 0.50f),
                    end = Offset(w * 0.88f, h * 0.50f),
                    strokeWidth = w * 0.035f
                )
                drawLine(
                    color = blue,
                    start = Offset(w * 0.17f, h * 0.34f),
                    end = Offset(w * 0.83f, h * 0.34f),
                    strokeWidth = w * 0.03f
                )
                drawLine(
                    color = blue,
                    start = Offset(w * 0.17f, h * 0.66f),
                    end = Offset(w * 0.83f, h * 0.66f),
                    strokeWidth = w * 0.03f
                )
            }

            ArtworkKind.MILITARY_SHIELD -> {
                val shield = Path().apply {
                    moveTo(w * 0.50f, h * 0.12f)
                    lineTo(w * 0.84f, h * 0.24f)
                    lineTo(w * 0.80f, h * 0.56f)
                    quadraticTo(w * 0.72f, h * 0.78f, w * 0.50f, h * 0.88f)
                    quadraticTo(w * 0.28f, h * 0.78f, w * 0.20f, h * 0.56f)
                    lineTo(w * 0.16f, h * 0.24f)
                    close()
                }
                drawPath(path = shield, color = Color(0xFF166534))
                drawCircle(color = Color(0xFFFACC15), radius = w * 0.14f, center = Offset(w * 0.50f, h * 0.48f))
            }

            ArtworkKind.STORE_BUSINESS -> {
                // Shop body
                drawRoundRect(
                    color = Color(0xFFFDE68A),
                    topLeft = Offset(w * 0.16f, h * 0.40f),
                    size = Size(w * 0.68f, h * 0.46f),
                    cornerRadius = CornerRadius(w * 0.05f)
                )
                // Awning stripes
                drawRoundRect(
                    color = Color(0xFFDC2626),
                    topLeft = Offset(w * 0.12f, h * 0.22f),
                    size = Size(w * 0.76f, h * 0.20f),
                    cornerRadius = CornerRadius(w * 0.06f)
                )
                // Door & window
                drawRoundRect(
                    color = Color(0xFF0284C7),
                    topLeft = Offset(w * 0.24f, h * 0.54f),
                    size = Size(w * 0.22f, h * 0.32f),
                    cornerRadius = CornerRadius(3f)
                )
                drawRoundRect(
                    color = Color(0xFF38BDF8),
                    topLeft = Offset(w * 0.54f, h * 0.52f),
                    size = Size(w * 0.20f, h * 0.18f),
                    cornerRadius = CornerRadius(3f)
                )
            }

            ArtworkKind.AGRICULTURE_LEAF -> {
                val leaf = Path().apply {
                    moveTo(w * 0.22f, h * 0.80f)
                    cubicTo(w * 0.18f, h * 0.36f, w * 0.46f, h * 0.14f, w * 0.82f, h * 0.18f)
                    cubicTo(w * 0.84f, h * 0.54f, w * 0.62f, h * 0.82f, w * 0.22f, h * 0.80f)
                    close()
                }
                drawPath(path = leaf, color = Color(0xFF16A34A))
                drawLine(
                    color = Color(0xFFBBF7D0),
                    start = Offset(w * 0.24f, h * 0.78f),
                    end = Offset(w * 0.72f, h * 0.28f),
                    strokeWidth = w * 0.045f,
                    cap = StrokeCap.Round
                )
            }

            ArtworkKind.AIRPLANE_TRAVEL -> {
                drawCircle(
                    color = Color(0xFFE0F2FE),
                    radius = w * 0.38f,
                    center = Offset(w * 0.50f, h * 0.50f)
                )
                val plane = Path().apply {
                    moveTo(w * 0.78f, h * 0.22f)
                    lineTo(w * 0.20f, h * 0.46f)
                    lineTo(w * 0.42f, h * 0.54f)
                    lineTo(w * 0.52f, h * 0.78f)
                    close()
                }
                drawPath(path = plane, color = Color(0xFF0284C7))
            }

            ArtworkKind.LETTER_TEMPLATE -> {
                // Sheet
                drawRoundRect(
                    color = Color(0xFFF8FAFC),
                    topLeft = Offset(w * 0.18f, h * 0.12f),
                    size = Size(w * 0.62f, h * 0.76f),
                    cornerRadius = CornerRadius(w * 0.07f)
                )
                drawRoundRect(
                    color = Color(0xFF64748B),
                    topLeft = Offset(w * 0.18f, h * 0.12f),
                    size = Size(w * 0.62f, h * 0.76f),
                    cornerRadius = CornerRadius(w * 0.07f),
                    style = Stroke(width = w * 0.035f)
                )
                // Lines
                listOf(0.28f, 0.42f, 0.56f).forEach { y ->
                    drawRoundRect(
                        color = Color(0xFF0A6836),
                        topLeft = Offset(w * 0.28f, h * y),
                        size = Size(w * 0.42f, h * 0.05f),
                        cornerRadius = CornerRadius(3f)
                    )
                }
                // Pen nib accent
                drawLine(
                    color = Color(0xFFD97706),
                    start = Offset(w * 0.54f, h * 0.76f),
                    end = Offset(w * 0.84f, h * 0.46f),
                    strokeWidth = w * 0.07f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
fun DossierFolderFlagMiniIcon(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        // White paper sheet peeking out
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.22f, h * 0.14f),
            size = Size(w * 0.58f, h * 0.50f),
            cornerRadius = CornerRadius(w * 0.06f)
        )
        // Green folder front
        val folder = Path().apply {
            moveTo(w * 0.10f, h * 0.30f)
            lineTo(w * 0.40f, h * 0.30f)
            lineTo(w * 0.48f, h * 0.38f)
            lineTo(w * 0.90f, h * 0.38f)
            lineTo(w * 0.90f, h * 0.84f)
            lineTo(w * 0.10f, h * 0.84f)
            close()
        }
        drawPath(path = folder, color = Color(0xFF22C55E))
        // White right half accent + red crescent dot
        drawCircle(
            color = Color.White,
            radius = w * 0.18f,
            center = Offset(w * 0.68f, h * 0.61f)
        )
        drawCircle(
            color = Color(0xFFD91E2A),
            radius = w * 0.11f,
            center = Offset(w * 0.68f, h * 0.61f)
        )
    }
}
