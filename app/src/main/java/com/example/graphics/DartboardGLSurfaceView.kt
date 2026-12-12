package com.example.graphics

import android.annotation.SuppressLint
import android.content.Context
import android.opengl.GLSurfaceView
import android.view.MotionEvent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.physics.DartFlightResult
import com.example.physics.DartPhysicsEngine
import com.example.physics.ThrowParameters
import com.example.scoring.DartHit
import com.example.settings.GraphicsQuality
import kotlin.math.min

class DartboardGLView(
    context: Context,
    val renderer: DartboardRenderer,
    private val canInteract: () -> Boolean,
    private val onThrowTriggered: (ThrowParameters) -> Unit,
    private val onPowerFeedback: (Float?) -> Unit
) : GLSurfaceView(context) {

    private var downX = 0f
    private var downY = 0f
    private var isDragging = false

    init {
        setEGLContextClientVersion(2)
        setRenderer(renderer)
        renderMode = RENDERMODE_CONTINUOUSLY
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!canInteract()) {
            if (isDragging) {
                isDragging = false
                renderer.setAimingParams(null)
                onPowerFeedback(null)
            }
            return false
        }

        val scale = min(width, height).coerceAtLeast(1).toFloat()

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y
                isDragging = true
                onPowerFeedback(0f)
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                if (!isDragging) return false
                val dxNorm = (event.x - downX) / scale
                val dyNorm = (event.y - downY) / scale
                val params = DartPhysicsEngine.computeThrowFromDrag(dxNorm, dyNorm)
                renderer.setAimingParams(params)
                val power = ((dyNorm - 0.045f) / 0.34f).coerceIn(0f, 1f)
                onPowerFeedback(if (dyNorm >= 0.045f) power else 0f)
                return true
            }

            MotionEvent.ACTION_UP -> {
                if (!isDragging) return false
                isDragging = false
                val dxNorm = (event.x - downX) / scale
                val dyNorm = (event.y - downY) / scale
                val params = DartPhysicsEngine.computeThrowFromDrag(dxNorm, dyNorm)
                renderer.setAimingParams(null)
                onPowerFeedback(null)
                if (params != null) {
                    onThrowTriggered(params)
                }
                return true
            }

            MotionEvent.ACTION_CANCEL -> {
                isDragging = false
                renderer.setAimingParams(null)
                onPowerFeedback(null)
                return true
            }
        }
        return super.onTouchEvent(event)
    }
}

@Composable
fun Dartboard3DView(
    modifier: Modifier = Modifier,
    embeddedDarts: List<EmbeddedDartVisual>,
    activePlayerIndex: Int,
    canInteract: Boolean,
    graphicsQuality: GraphicsQuality,
    showTrajectoryGuide: Boolean,
    zoomEnabled: Boolean,
    pendingFlight: Pair<DartFlightResult, Int>?,
    flightId: Long,
    onFlightImpact: (DartHit) -> Unit,
    onThrowTriggered: (ThrowParameters) -> Unit,
    onPowerFeedback: (Float?) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val currentCanInteract = androidx.compose.runtime.rememberUpdatedState(canInteract)
    val currentOnThrow = androidx.compose.runtime.rememberUpdatedState(onThrowTriggered)
    val currentOnPower = androidx.compose.runtime.rememberUpdatedState(onPowerFeedback)
    val currentOnImpact = androidx.compose.runtime.rememberUpdatedState(onFlightImpact)

    val renderer = remember {
        DartboardRenderer(
            onFlightImpact = { hit ->
                currentOnImpact.value(hit)
            }
        )
    }

    val glView = remember {
        DartboardGLView(
            context = context,
            renderer = renderer,
            canInteract = { currentCanInteract.value },
            onThrowTriggered = { currentOnThrow.value(it) },
            onPowerFeedback = { currentOnPower.value(it) }
        )
    }

    LaunchedEffect(embeddedDarts, activePlayerIndex) {
        renderer.updateBoardState(embeddedDarts, activePlayerIndex)
    }

    LaunchedEffect(graphicsQuality) {
        renderer.setGraphicsQuality(graphicsQuality)
    }

    LaunchedEffect(showTrajectoryGuide) {
        renderer.setShowTrajectoryGuide(showTrajectoryGuide)
    }

    LaunchedEffect(zoomEnabled) {
        renderer.setZoomEnabled(zoomEnabled)
    }

    LaunchedEffect(flightId) {
        if (pendingFlight != null) {
            renderer.startFlightAnimation(pendingFlight.first, pendingFlight.second)
        }
    }

    LaunchedEffect(embeddedDarts.size) {
        val newest = embeddedDarts.lastOrNull()
        if (newest != null && (System.nanoTime() - newest.impactTimeNanos) < 500_000_000L) {
            renderer.spawnImpactParticles(
                newest.hit.xMeters,
                newest.hit.yMeters,
                newest.hit.points >= 50 || newest.hit.ring == com.example.scoring.HitRing.TRIPLE
            )
        }
    }

    DisposableEffect(lifecycleOwner, glView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> glView.onResume()
                Lifecycle.Event.ON_PAUSE -> glView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    AndroidView(
        factory = { glView },
        modifier = modifier
    )
}
