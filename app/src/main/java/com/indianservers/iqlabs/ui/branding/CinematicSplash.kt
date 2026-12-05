package com.indianservers.iqlabs.ui.branding

import android.app.Activity
import android.content.ContextWrapper
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.indianservers.iqlabs.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.*

const val CINEMATIC_SPLASH_DURATION_MS = 1500L
private val space = Color(0xFF050824)

/** One finite camera/light sequence; never shown again on ordinary resume. */
@Composable
fun CinematicSplash(reducedMotion: Boolean, onFinished: () -> Unit) {
    val timeline = remember { Animatable(0f) }
    val finish by rememberUpdatedState(onFinished)
    val context = LocalContext.current
    val view = LocalView.current
    DisposableEffect(view) {
        var owner = context
        while (owner is ContextWrapper && owner !is Activity) owner = owner.baseContext
        val controller = (owner as? Activity)?.let { WindowCompat.getInsetsController(it.window, view) }
        val oldStatus = controller?.isAppearanceLightStatusBars
        val oldNavigation = controller?.isAppearanceLightNavigationBars
        val applyIntroBars = Runnable {
            controller?.isAppearanceLightStatusBars = false
            controller?.isAppearanceLightNavigationBars = false
            controller?.hide(WindowInsetsCompat.Type.statusBars())
        }
        // On a cold launch Compose can run before the window is attached.
        view.post(applyIntroBars)
        onDispose {
            view.removeCallbacks(applyIntroBars)
            controller?.show(WindowInsetsCompat.Type.statusBars())
            if (oldStatus != null) controller?.isAppearanceLightStatusBars = oldStatus
            if (oldNavigation != null) controller?.isAppearanceLightNavigationBars = oldNavigation
        }
    }
    LaunchedEffect(Unit) {
        // Timing does not depend on animation scale: reduced-motion users still
        // get the same 1.5s intro, with a static image and no light sweeps.
        if (reducedMotion) timeline.snapTo(1f)
        else launch { timeline.animateTo(1f, tween(CINEMATIC_SPLASH_DURATION_MS.toInt(), easing = LinearEasing)) }
        delay(CINEMATIC_SPLASH_DURATION_MS)
        finish()
    }
    val p = timeline.value
    Box(Modifier.fillMaxSize().background(space).semantics { contentDescription = "IQ Labs cinematic introduction" }) {
        Image(painterResource(R.drawable.iq_labs_cinematic_splash), "IQ Labs Brain Gym. Play. Think. Grow.",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize().graphicsLayer {
                val zoom = if (reducedMotion) 1f else 1.045f - .045f * p
                scaleX = zoom; scaleY = zoom
                alpha = if (reducedMotion) 1f else .4f + .6f * (p / .16f).coerceIn(0f, 1f)
            })
        Canvas(Modifier.fillMaxSize()) {
            val artWidth = min(size.width, size.height * 841f / 1870f)
            val artHeight = artWidth * 1870f / 841f
            val artTop = (size.height - artHeight) / 2f
            val centre = Offset(size.width / 2f, artTop + artHeight * .31f)
            if (!reducedMotion) {
                val glow = sin(PI * p).toFloat().coerceAtLeast(0f)
                val orbit = Size(artWidth * .94f, artHeight * .27f)
                val origin = centre - Offset(orbit.width / 2, orbit.height / 2)
                rotate(-18f, centre) {
                    val start = -170f + p * 250f
                    drawArc(Color(0xFF8055FF).copy(alpha = glow * .22f), start, 68f, false, origin, orbit,
                        style = Stroke(12.dp.toPx(), cap = StrokeCap.Round))
                    drawArc(Brush.linearGradient(listOf(Color(0xFF4EEAFF), Color(0xFFCF91FF))), start, 68f, false,
                        origin, orbit, alpha = glow * .8f, style = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round))
                }
                repeat(12) { i ->
                    val x = ((i * .163f + .07f + p * .045f) % 1f) * size.width
                    val y = artTop + ((i * .231f + .08f - p * .07f + 1f) % 1f) * artHeight * .52f
                    val point = Offset(x, y)
                    drawCircle(Color(0xFF87EFFF).copy(alpha = glow * .65f), 1.2.dp.toPx(), point)
                    drawLine(Color(0xFF9786FF).copy(alpha = glow * .25f), point - Offset(14.dp.toPx(), -6.dp.toPx()), point, 1.dp.toPx())
                }
                // Brief angled lens sweep, with no flashing or infinite motion.
                val lightX = -size.width + p * size.width * 3f
                drawRect(Brush.linearGradient(listOf(Color.Transparent, Color.White.copy(alpha = .08f * glow), Color.Transparent),
                    Offset(lightX - artWidth * .17f, 0f), Offset(lightX + artWidth * .17f, size.height)))
                val reveal = ((p - .18f) / .32f).coerceIn(0f, 1f)
                drawRect(Brush.verticalGradient(listOf(Color.Transparent, space.copy(alpha = 1 - reveal), space.copy(alpha = 1 - reveal)),
                    startY = artTop + artHeight * .49f, endY = artTop + artHeight * .67f))
            }
            // Replace the reference's baked-in bottom credit with live branding.
            drawRect(Brush.verticalGradient(0f to Color.Transparent, .81f to Color.Transparent, .91f to space, 1f to space))
        }
        IndianServersFooter(Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 16.dp), cinematic = true)
    }
}
