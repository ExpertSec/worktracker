package com.workout.tracker.ui.screens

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
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryScreen(vm: WorkoutViewModel) {
    val history by vm.history.collectAsState()

    LazyColumn(
        contentPadding = PaddingValues(bottom = 100.dp),
        modifier       = Modifier.fillMaxSize().background(Background),
    ) {
        item {
            Column(modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 60.dp, bottom = 24.dp)) {
                Text("PROGRESS", style = MaterialTheme.typography.bodyMedium.copy(color = Accent, letterSpacing = 3.sp, fontSize = 12.sp, fontWeight = FontWeight.Bold))
                Spacer(Modifier.height(6.dp))
                Text("History", style = MaterialTheme.typography.displayLarge)
            }
        }

        if (history.isEmpty()) {
            item {
                Column(
                    modifier = Modifier.fillParentMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(Icons.Rounded.History, null, tint = TextSecondary.copy(alpha = 0.4f), modifier = Modifier.size(64.dp))
                    Spacer(Modifier.height(16.dp))
                    Text("No workouts yet", fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = TextSecondary)
                    Spacer(Modifier.height(8.dp))
                    Text("Complete a workout to see it here", color = TextSecondary, fontSize = 13.sp)
                }
            }
        } else {
            items(history, key = { it.id }) { workout ->
                HistoryCard(workout, modifier = Modifier.padding(horizontal = 24.dp).padding(bottom = 12.dp))
            }
        }
    }
}

@Composable
private fun HistoryCard(workout: Workout, modifier: Modifier = Modifier) {
    val fmt  = remember { SimpleDateFormat("EEE, MMM d · HH:mm", Locale.getDefault()) }
    val date = workout.completedAt?.let { fmt.format(Date(it)) } ?: ""

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Surface)
            .border(1.dp, Divider, RoundedCornerShape(16.dp))
            .padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CategoryBadge(workout.category)
            Spacer(Modifier.weight(1f))
            Text(date, color = TextSecondary, fontSize = 12.sp)
        }
        Spacer(Modifier.height(10.dp))
        Text(workout.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
        Spacer(Modifier.height(12.dp))
        Row {
            HistoryStat(Icons.Rounded.Timer, "${workout.durationMinutes ?: 0} min")
            Spacer(Modifier.width(20.dp))
            HistoryStat(Icons.Rounded.FitnessCenter, "${workout.exercises.size} exercises")
            Spacer(Modifier.width(20.dp))
            HistoryStat(Icons.Rounded.Repeat, "${workout.totalSets} sets")
        }
    }
}

@Composable
private fun HistoryStat(icon: ImageVector, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = TextSecondary, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(5.dp))
        Text(label, color = TextSecondary, fontSize = 13.sp)
    }
}
