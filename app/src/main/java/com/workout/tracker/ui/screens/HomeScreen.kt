package com.workout.tracker.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.workout.tracker.data.model.Workout
import com.workout.tracker.ui.components.CategoryBadge
import com.workout.tracker.ui.theme.*
import com.workout.tracker.viewmodel.WorkoutViewModel

@Composable
fun HomeScreen(
    vm: WorkoutViewModel,
    onStartWorkout: (Workout) -> Unit,
) {
    val workouts by vm.workouts.collectAsState()
    val stats = vm.weeklyStats

    LazyColumn(
        contentPadding = PaddingValues(bottom = 100.dp),
        modifier        = Modifier
            .fillMaxSize()
            .background(Background),
    ) {
        // Header
        item {
            Column(modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 60.dp)) {
                Text(
                    "LET'S GRIND",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color         = Accent,
                        letterSpacing = 3.sp,
                        fontSize      = 12.sp,
                        fontWeight    = FontWeight.Bold,
                    ),
                )
                Spacer(Modifier.height(6.dp))
                Text("Your Workouts", style = MaterialTheme.typography.displayLarge)
            }
        }

        // Weekly stats strip
        item {
            Row(
                modifier = Modifier
                    .padding(horizontal = 24.dp, vertical = 24.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Surface)
                    .border(1.dp, Divider, RoundedCornerShape(20.dp))
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment     = Alignment.CenterVertically,
            ) {
                StatChip("${stats["sessions"]}", "Sessions", Icons.Rounded.CalendarToday)
                Box(modifier = Modifier.width(1.dp).height(36.dp).background(Divider))
                StatChip("${stats["minutes"]}m", "Active", Icons.Rounded.Timer)
                Box(modifier = Modifier.width(1.dp).height(36.dp).background(Divider))
                StatChip("${stats["exercises"]}", "Exercises", Icons.Rounded.FitnessCenter)
            }
        }

        // Section label
        item {
            Text(
                "PROGRAMS",
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 12.dp),
                style    = MaterialTheme.typography.bodyMedium.copy(
                    letterSpacing = 2.5.sp,
                    fontSize      = 11.sp,
                    fontWeight    = FontWeight.Bold,
                    color         = TextSecondary,
                ),
            )
        }

        // Workout cards
        items(workouts, key = { it.id }) { workout ->
            WorkoutCard(
                workout   = workout,
                onTap     = { onStartWorkout(workout) },
                onDelete  = { vm.deleteWorkout(workout.id) },
                modifier  = Modifier.padding(horizontal = 24.dp).padding(bottom = 14.dp),
            )
        }
    }
}

@Composable
private fun StatChip(value: String, label: String, icon: ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Accent, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(6.dp))
            Text(value, style = MaterialTheme.typography.displayLarge.copy(fontSize = 22.sp))
        }
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp, letterSpacing = 0.5.sp))
    }
}

@Composable
private fun WorkoutCard(
    workout: Workout,
    onTap: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    val catColor = categoryColor(workout.category)
    val catIcon  = when (workout.category.lowercase()) {
        "cardio"      -> Icons.Rounded.DirectionsRun
        "flexibility" -> Icons.Rounded.SelfImprovement
        else          -> Icons.Rounded.FitnessCenter
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest  = { showDeleteDialog = false },
            containerColor    = SurfaceElev,
            shape             = RoundedCornerShape(20.dp),
            title             = { Text("Hapus Workout?", color = TextPrimary) },
            text              = { Text("Hapus \"${workout.name}\"?", color = TextSecondary) },
            confirmButton     = {
                Button(
                    onClick = { showDeleteDialog = false; onDelete() },
                    colors  = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) { Text("Hapus") }
            },
            dismissButton     = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Batal", color = TextSecondary)
                }
            },
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Surface)
            .border(1.dp, Divider, RoundedCornerShape(20.dp))
            .combinedClickable(
                onClick     = onTap,
                onLongClick = { showDeleteDialog = true },
            )
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(catColor.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(catIcon, null, tint = catColor, modifier = Modifier.size(28.dp))
        }

        Spacer(Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(workout.name, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                CategoryBadge(workout.category)
                Spacer(Modifier.width(8.dp))
                Text("${workout.exercises.size} exercises", style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp))
            }
        }

        Icon(Icons.Rounded.ChevronRight, null, tint = TextSecondary)
    }
}
