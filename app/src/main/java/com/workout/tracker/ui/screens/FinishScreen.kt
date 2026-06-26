package com.workout.tracker.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState.Saver.restore
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.workout.tracker.ui.theme.*
import com.workout.tracker.viewmodel.WorkoutViewModel
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun FinishScreen(
    vm: WorkoutViewModel,
    onHome: () -> Unit,
) {
    val history = vm.history.collectAsState().value
    val last    = history.firstOrNull()

    // Scale animation
    val scaleAnim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        scaleAnim.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
    }

    // Confetti
    val confetti = remember { ConfettiParticle.generate(60) }
    val confettiProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        confettiProgress.animateTo(1f, tween(3000, easing = LinearEasing))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .systemBarsPadding(),
    ) {
        // Confetti layer
        Canvas(modifier = Modifier.fillMaxSize()) {
            confetti.forEach { p ->
                val t = ((confettiProgress.value - p.delay) / (1f - p.delay)).coerceIn(0f, 1f)
                if (t <= 0f) return@forEach
                val x     = p.x * size.width + sin(t * 6 + p.angle) * 30
                val y     = -40f + t * p.speed * (size.height + 80)
                val alpha = (1f - t * t).coerceIn(0f, 1f)
                val rotDeg = t * p.angle * 4 * (180f / PI.toFloat())

                withTransform({
                    translate(x, y)
                    rotate(degrees = rotDeg, pivot = Offset.Zero)
                }) {
                    drawRect(
                        color   = p.color.copy(alpha = alpha),
                        topLeft = Offset(-p.size / 2, -p.size / 4),
                        size    = Size(p.size, p.size * 0.5f),
                    )
                }
            }
        }

        // Content
        Column(
            modifier            = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // Trophy
            Box(
                modifier = Modifier
                    .scale(scaleAnim.value)
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(Accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.EmojiEvents, null, tint = Accent, modifier = Modifier.size(64.dp))
            }

            Spacer(Modifier.height(28.dp))
            Text("WORKOUT COMPLETE!", color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
            Spacer(Modifier.height(12.dp))
            Text(last?.name ?: "Great job!", style = MaterialTheme.typography.displayLarge.copy(fontSize = 28.sp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)

            Spacer(Modifier.height(40.dp))

            if (last != null) {
                Row(horizontalArrangement = Arrangement.Center) {
                    StatBlock(Icons.Rounded.Timer,         "${last.durationMinutes ?: 0}", "min")
                    Spacer(Modifier.width(24.dp))
                    StatBlock(Icons.Rounded.FitnessCenter, "${last.exercises.size}",        "exercises")
                    Spacer(Modifier.width(24.dp))
                    StatBlock(Icons.Rounded.Repeat,        "${last.totalSets}",             "sets")
                }
            }

            Spacer(Modifier.height(48.dp))

            Button(
                onClick  = onHome,
                modifier = Modifier.fillMaxWidth(),
                colors   = ButtonDefaults.buttonColors(containerColor = Accent),
            ) {
                Text("Back to Home", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun StatBlock(icon: ImageVector, value: String, unit: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = Accent, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(6.dp))
        Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, color = TextPrimary, lineHeight = 28.sp)
        Text(unit,  color = TextSecondary, fontSize = 12.sp, letterSpacing = 0.5.sp)
    }
}

// ── Confetti data ─────────────────────────────────────────────────────────────

private data class ConfettiParticle(
    val x: Float,
    val delay: Float,
    val speed: Float,
    val size: Float,
    val color: Color,
    val angle: Float,
) {
    companion object {
        private val colors = listOf(Accent, Success, CardioColor, FlexColor, Color.Yellow)
        fun generate(count: Int) = List(count) {
            ConfettiParticle(
                x     = Random.nextFloat(),
                delay = Random.nextFloat() * 1.5f,
                speed = 0.3f + Random.nextFloat() * 0.7f,
                size  = 6f + Random.nextFloat() * 8f,
                color = colors.random(),
                angle = Random.nextFloat() * 2f * PI.toFloat(),
            )
        }
    }
}
