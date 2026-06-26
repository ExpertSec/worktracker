package com.workout.tracker.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.workout.tracker.ui.components.AnimatedTimerWidget
import com.workout.tracker.ui.components.ExerciseCard
import com.workout.tracker.ui.components.TimerControls
import com.workout.tracker.ui.theme.*
import com.workout.tracker.viewmodel.TimerViewModel
import com.workout.tracker.viewmodel.WorkoutViewModel

@Composable
fun ActiveWorkoutScreen(
    vm: WorkoutViewModel,
    timerVm: TimerViewModel,
    onFinish: () -> Unit,
    onCancel: () -> Unit,
) {
    val workout = vm.activeWorkout.collectAsState().value ?: return

    var activeIdx by remember { mutableIntStateOf(0) }
    var showFinishDialog by remember { mutableStateOf(false) }

    val completedCount = workout.exercises.count { it.isCompleted }
    val progress       = workout.completionProgress

    val animProgress by animateFloatAsState(
        targetValue   = progress,
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label         = "progress",
    )

    if (showFinishDialog) {
        val allDone = workout.exercises.all { it.isCompleted }
        if (allDone) {
            vm.finishWorkout(); timerVm.stop(); onFinish()
        } else {
            AlertDialog(
                onDismissRequest = { showFinishDialog = false },
                containerColor   = SurfaceElev,
                shape            = RoundedCornerShape(20.dp),
                title            = { Text("Finish early?", color = TextPrimary) },
                text             = { Text("You still have incomplete exercises. Finish anyway?", color = TextSecondary) },
                confirmButton    = {
                    Button(onClick = { vm.finishWorkout(); timerVm.stop(); onFinish() }) { Text("Finish") }
                },
                dismissButton    = {
                    TextButton(onClick = { showFinishDialog = false }) { Text("Cancel", color = TextSecondary) }
                },
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .systemBarsPadding(),
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { vm.cancelWorkout(); timerVm.stop(); onCancel() }) {
                Icon(Icons.Rounded.Close, null, tint = TextSecondary)
            }
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(workout.name, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = TextPrimary)
                Text("$completedCount / ${workout.exercises.size} done", color = TextSecondary, fontSize = 12.sp)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Accent)
                    .clickable { showFinishDialog = true }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text("Finish", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        // Progress bar
        LinearProgressIndicator(
            progress        = { animProgress },
            modifier        = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(4.dp)),
            color           = Accent,
            trackColor      = Divider,
        )

        // Timer section
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier            = Modifier.fillMaxWidth().padding(vertical = 16.dp),
        ) {
            AnimatedTimerWidget(timerVm = timerVm, size = 200.dp)
            Spacer(Modifier.height(16.dp))

            // Start rest button
            if (activeIdx < workout.exercises.size) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceElev)
                        .border(1.dp, Divider, RoundedCornerShape(12.dp))
                        .clickable {
                            val ex = workout.exercises[activeIdx]
                            timerVm.setDuration(ex.restSeconds)
                            timerVm.start()
                        }
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Timer, null, tint = Accent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Start Rest Timer", color = Accent, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }

            Spacer(Modifier.height(12.dp))
            TimerControls(timerVm = timerVm)
        }

        // Exercise list
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp),
            modifier       = Modifier.weight(1f),
        ) {
            itemsIndexed(workout.exercises, key = { _, ex -> ex.id }) { i, ex ->
                ExerciseCard(
                    exercise  = ex,
                    isActive  = i == activeIdx,
                    onTap     = { activeIdx = i },
                    onComplete = {
                        if (ex.isCompleted) {
                            vm.uncompleteExercise(ex.id)
                        } else {
                            vm.completeExercise(ex.id)
                            timerVm.setDuration(ex.restSeconds)
                            timerVm.start()
                            val nextIdx = workout.exercises.indexOfFirst { !it.isCompleted && it.id != ex.id }
                            if (nextIdx != -1) activeIdx = nextIdx
                        }
                    },
                )
            }
        }
    }
}
