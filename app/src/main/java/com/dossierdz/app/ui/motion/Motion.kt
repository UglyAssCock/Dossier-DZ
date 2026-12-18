package com.dossierdz.app.ui.motion

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

/**
 * Motion tokens for DOSSIER DZ.
 *
 * Rules the app follows:
 * - Entering/exiting elements use a strong ease-out so movement starts immediately.
 * - On-screen movement uses ease-in-out. Nothing uses ease-in.
 * - UI motion stays under 300ms; exits are faster than entrances.
 * - Nothing animates in from scale(0): entrances start at 0.96+ with opacity.
 * - Only transform and alpha are animated (via graphicsLayer), never layout.
 *
 * Compose honors the system "Remove animations" / animator duration scale setting, so all of
 * these collapse to instant changes for users who turn motion off.
 */
object DzMotion {
    /** Strong ease-out for UI interactions, entrances and exits. */
    val EaseOut: Easing = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

    /** Strong ease-in-out for elements moving or morphing on screen. */
    val EaseInOut: Easing = CubicBezierEasing(0.77f, 0f, 0.175f, 1f)

    /** iOS-like sheet/drawer curve. */
    val EaseDrawer: Easing = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)

    const val DurationPress = 160
    const val DurationFast = 150
    const val DurationMedium = 220
    const val DurationScreenEnter = 280
    const val DurationScreenExit = 200

    const val PressedScale = 0.97f

    /** Distance a screen or list item travels while it fades in. Kept short on purpose. */
    val EnterOffset = 8.dp
}

/**
 * Subtle press feedback for any tappable surface: scales to 0.97 while the finger is down.
 *
 * It observes pointer events on the Initial pass without consuming them, so it composes with the
 * ripple/click handling of Card(onClick), Surface(onClick), clickable, etc.
 */
fun Modifier.pressScale(pressedScale: Float = DzMotion.PressedScale): Modifier = composed {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = tween(DzMotion.DurationPress, easing = DzMotion.EaseOut),
        label = "pressScale"
    )
    this
        .pointerInput(Unit) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                pressed = true
                waitForUpOrCancellation(pass = PointerEventPass.Initial)
                pressed = false
            }
        }
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
}

/**
 * Tracks when a screen first appeared so its list items can stagger in exactly once per app
 * session. Returning to a tab, scrolling items into view, or changing search filters shows
 * content instantly: those happen tens of times a day and must never feel slowed by decoration.
 */
@Stable
class EntranceStagger internal constructor(private val startedAt: Long) {
    internal fun isWithinEntranceWindow(): Boolean =
        SystemClock.uptimeMillis() - startedAt < ENTRANCE_WINDOW_MS

    internal companion object {
        const val ENTRANCE_WINDOW_MS = 450L
        const val MAX_STAGGERED_ITEMS = 8
    }
}

private val playedEntrances = mutableSetOf<String>()

@Composable
fun rememberEntranceStagger(screenKey: String): EntranceStagger = remember(screenKey) {
    val firstTime = playedEntrances.add(screenKey)
    // An already-played screen gets a window that has long expired, so nothing animates.
    EntranceStagger(if (firstTime) SystemClock.uptimeMillis() else Long.MIN_VALUE / 2)
}

/**
 * Fade + 8dp rise for the first items of a screen, with short non-uniform delays.
 * Never blocks interaction: the item is fully hit-testable while it animates.
 */
fun Modifier.staggerEnter(stagger: EntranceStagger, index: Int): Modifier = composed {
    val shouldAnimate = remember {
        index < EntranceStagger.MAX_STAGGERED_ITEMS && stagger.isWithinEntranceWindow()
    }
    if (!shouldAnimate) return@composed this

    val offsetPx = with(LocalDensity.current) { DzMotion.EnterOffset.toPx() }
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        // 0, 40, 75, 105, 130... ms: tighter as the cascade continues.
        val delayMs = (0 until index).sumOf { (40 - it * 5).coerceAtLeast(20) }
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = DzMotion.DurationScreenEnter,
                delayMillis = delayMs,
                easing = DzMotion.EaseOut
            )
        )
    }
    graphicsLayer {
        val p = progress.value
        alpha = p
        translationY = (1f - p) * offsetPx
    }
}

/**
 * State feedback for toggles such as favorites: when [active] flips to true the element
 * settles from 0.85 to 1 with a gentle spring. Nothing plays on first composition.
 */
fun Modifier.popOnActivate(active: Boolean): Modifier = composed {
    val scale = remember { Animatable(1f) }
    var previous by remember { mutableStateOf(active) }
    LaunchedEffect(active) {
        if (active && !previous) {
            scale.snapTo(0.85f)
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow)
            )
        }
        previous = active
    }
    graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
}
