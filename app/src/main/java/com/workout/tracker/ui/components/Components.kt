package com.workout.tracker.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.workout.tracker.data.model.Exercise
import com.workout.tracker.data.model.ExerciseType
import com.workout.tracker.ui.theme.*
import com.workout.tracker.viewmodel.TimerState
import com.workout.tracker.viewmodel.TimerViewModel
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.PI

// ── Section Label ────────────────────────────────────────────────────────────

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text     = text,
        modifier = modifier,
        style    = MaterialTheme.typography.bodyMedium.copy(
            fontSize      = 11.sp,
            fontWeight    = FontWeight.Bold,
            color         = TextSecondary,
            letterSpacing = 2.5.sp,
        ),
    )
}

// ── Category Badge ────────────────────────────────────────────────────────────

@Composable
fun CategoryBadge(category: String) {
    val color = categoryColor(category)
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text  = category,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize   = 11.sp,
                fontWeight = FontWeight.Bold,
                color      = color,
            ),
        )
    }
}

// ── Exercise Card ─────────────────────────────────────────────────────────────

@Composable
fun ExerciseCard(
    exercise: Exercise,
    isActive: Boolean,
    onTap: () -> Unit,
    onComplete: (() -> Unit)? = null,
) {
    val typeColor = exerciseTypeColor(exercise.type)
    val borderColor by animateColorAsState(if (isActive) Accent else Divider, label = "border")
    val bgColor     by animateColorAsState(if (isActive) SurfaceElev else Surface, label = "bg")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(
                width = if (isActive) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp),
            )
            .clickable(onClick = onTap)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Icon
        val iconBg = if (exercise.isCompleted) Success.copy(alpha = 0.15f) else typeColor.copy(alpha = 0.12f)
        val icon   = if (exercise.isCompleted) Icons.Rounded.Check else exerciseTypeIcon(exercise.type)
        val iconTint = if (exercise.isCompleted) Success else typeColor

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text  = exercise.name,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize       = 15.sp,
                    color          = if (exercise.isCompleted) TextSecondary else TextPrimary,
                    textDecoration = if (exercise.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                ),
            )
            Spacer(Modifier.height(4.dp))
            Row {
                ExerciseBadge("${exercise.sets} sets × ${exercise.reps} reps", typeColor)
                Spacer(Modifier.width(8.dp))
                ExerciseBadge("${exercise.restSeconds}s rest", TextSecondary, outlined = true)
            }
            exercise.notes?.let {
                Spacer(Modifier.height(4.dp))
                Text(it, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp))
            }
        }

        if (onComplete != null) {
            val checkBg    by animateColorAsState(if (exercise.isCompleted) Success else Color.Transparent, label = "check")
            val checkBorder by animateColorAsState(if (exercise.isCompleted) Success else Divider, label = "chkBorder")

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(checkBg)
                    .border(2.dp, checkBorder, CircleShape)
                    .clickable(onClick = onComplete),
                contentAlignment = Alignment.Center,
            ) {
                if (exercise.isCompleted)
                    Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun ExerciseBadge(label: String, color: Color, outlined: Boolean = false) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (outlined) Color.Transparent else color.copy(alpha = 0.12f))
            .border(
                width = if (outlined) 1.dp else 0.dp,
                color = if (outlined) color.copy(alpha = 0.3f) else Color.Transparent,
                shape = RoundedCornerShape(6.dp),
            )
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = color))
    }
}

private fun exerciseTypeColor(type: ExerciseType): Color = when (type) {
    ExerciseType.CARDIO      -> CardioColor
    ExerciseType.STRENGTH    -> StrengthColor
    ExerciseType.FLEXIBILITY -> FlexColor
}

private fun exerciseTypeIcon(type: ExerciseType): ImageVector = when (type) {
    ExerciseType.CARDIO      -> Icons.Rounded.DirectionsRun
    ExerciseType.STRENGTH    -> Icons.Rounded.FitnessCenter
    ExerciseType.FLEXIBILITY -> Icons.Rounded.SelfImprovement
}

// ── Animated Timer ────────────────────────────────────────────────────────────

@Composable
fun AnimatedTimerWidget(timerVm: TimerViewModel, size: Dp = 200.dp) {
    val remaining by timerVm.remaining.collectAsState()
    val state     by timerVm.state.collectAsState()

    val progress  = timerVm.progress
    val isRunning = state == TimerState.RUNNING
    val isFinished = state == TimerState.FINISHED
    val isUrgent  = remaining <= 5 && remaining > 0

    val animatedProgress by animateFloatAsState(
        targetValue    = progress,
        animationSpec  = tween(500, easing = FastOutSlowInEasing),
        label          = "progress",
    )

    val pulse = rememberInfiniteTransition(label = "pulse")
    val scaleVal by pulse.animateFloat(
        initialValue   = 1f,
        targetValue    = 1.05f,
        animationSpec  = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label          = "scale",
    )
    val glowVal by pulse.animateFloat(
        initialValue   = 0.4f,
        targetValue    = 1f,
        animationSpec  = infiniteRepeatable(tween(1500), RepeatMode.Reverse),
        label          = "glow",
    )

    val arcColor = when {
        isFinished -> Success
        isUrgent   -> Color.Red
        else       -> Accent
    }

    Box(
        modifier = Modifier
            .size(size)
            .scale(if (isRunning && isUrgent) scaleVal else 1f),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokeWidth = 10.dp.toPx()
            val radius = (this.size.width / 2) - 14.dp.toPx()
            val center = Offset(this.size.width / 2, this.size.height / 2)

            // Glow ring
            if (isRunning) {
                drawArc(
                    color      = arcColor.copy(alpha = 0.15f * glowVal),
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter  = false,
                    style      = Stroke(width = 24.dp.toPx(), cap = StrokeCap.Round),
                    topLeft    = Offset(center.x - radius, center.y - radius),
                    size       = Size(radius * 2, radius * 2),
                )
            }

            // Track
            drawCircle(color = Divider, radius = radius, center = center, style = Stroke(width = strokeWidth))

            // Progress arc
            drawArc(
                color      = arcColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter  = false,
                style      = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                topLeft    = Offset(center.x - radius, center.y - radius),
                size       = Size(radius * 2, radius * 2),
            )

            // Tip dot
            if (animatedProgress in 0.01f..0.99f) {
                val tipAngle = (-90 + 360 * animatedProgress) * PI.toFloat() / 180f
                val tipX = center.x + radius * cos(tipAngle)
                val tipY = center.y + radius * sin(tipAngle)
                drawCircle(color = arcColor, radius = 6.dp.toPx(), center = Offset(tipX, tipY))
            }
        }

        if (isFinished) {
            Icon(Icons.Rounded.CheckCircle, null, tint = Success, modifier = Modifier.size(48.dp))
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text  = timerVm.formattedTime,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize      = (size.value * 0.18).sp,
                        color         = if (isUrgent) Color.Red else TextPrimary,
                        letterSpacing = (-2).sp,
                    ),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text  = when (state) {
                        TimerState.IDLE    -> "REST"
                        TimerState.PAUSED  -> "PAUSED"
                        else               -> "REMAINING"
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize      = (size.value * 0.06).sp,
                        fontWeight    = FontWeight.SemiBold,
                        letterSpacing = 2.sp,
                    ),
                )
            }
        }
    }
}

// ── Timer Controls ────────────────────────────────────────────────────────────

@Composable
fun TimerControls(timerVm: TimerViewModel) {
    val state by timerVm.state.collectAsState()

    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment     = Alignment.CenterVertically,
        modifier              = Modifier.fillMaxWidth(),
    ) {
        ControlButton(icon = Icons.Rounded.Replay, onClick = { timerVm.reset() }, size = 48.dp)

        Spacer(Modifier.width(20.dp))

        val isRunning = state == TimerState.RUNNING
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(if (isRunning) Accent else SurfaceElev)
                .border(2.dp, if (isRunning) Accent else Divider, CircleShape)
                .clickable {
                    when (state) {
                        TimerState.RUNNING -> timerVm.pause()
                        TimerState.PAUSED  -> timerVm.resume()
                        else               -> timerVm.start()
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint   = Color.White,
                modifier = Modifier.size(36.dp),
            )
        }

        Spacer(Modifier.width(20.dp))

        ControlButton(icon = Icons.Rounded.SkipNext, onClick = { timerVm.stop() }, size = 48.dp)
    }
}

@Composable
private fun ControlButton(icon: ImageVector, onClick: () -> Unit, size: Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(SurfaceElev)
            .border(1.dp, Divider, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, tint = TextSecondary, modifier = Modifier.size(size / 2))
    }
}

// ── animateColorAsState helper already in Compose ───────────────────────────
