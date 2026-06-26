package com.workout.tracker.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.workout.tracker.data.model.Workout
import com.workout.tracker.ui.components.SectionLabel
import com.workout.tracker.ui.theme.*
import com.workout.tracker.viewmodel.WorkoutViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun StatsScreen(vm: WorkoutViewModel) {
    val history by vm.history.collectAsState()
    val stats    = vm.weeklyStats

    LazyColumn(
        contentPadding = PaddingValues(bottom = 100.dp),
        modifier       = Modifier.fillMaxSize().background(Background),
    ) {
        // Header
        item {
            Column(modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 60.dp, bottom = 24.dp)) {
                Text("ANALYTICS", style = MaterialTheme.typography.bodyMedium.copy(color = Accent, letterSpacing = 3.sp, fontSize = 12.sp, fontWeight = FontWeight.Bold))
                Spacer(Modifier.height(6.dp))
                Text("Stats", style = MaterialTheme.typography.displayLarge)
            }
        }

        // This week
        item {
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                SectionLabel("MINGGU INI")
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard("Sesi",    "${stats["sessions"]}",  Icons.Rounded.CalendarToday,  Accent,       Modifier.weight(1f))
                    StatCard("Menit",   "${stats["minutes"]}",   Icons.Rounded.Timer,           CardioColor,  Modifier.weight(1f))
                    StatCard("Latihan", "${stats["exercises"]}", Icons.Rounded.FitnessCenter,   FlexColor,    Modifier.weight(1f))
                }
            }
        }

        // 7-day bar chart
        item {
            Column(modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 28.dp)) {
                SectionLabel("AKTIVITAS 7 HARI")
                Spacer(Modifier.height(16.dp))
                WeeklyBarChart(history)
            }
        }

        // Category breakdown
        item {
            Column(modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 28.dp)) {
                SectionLabel("KATEGORI WORKOUT")
                Spacer(Modifier.height(16.dp))
                CategoryChart(history)
            }
        }

        // All-time totals
        item {
            Column(modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 28.dp)) {
                SectionLabel("TOTAL KESELURUHAN")
                Spacer(Modifier.height(12.dp))
                AllTimeTotals(history)
            }
        }
    }
}

// ── Stat Card ─────────────────────────────────────────────────────────────────

@Composable
private fun StatCard(label: String, value: String, icon: ImageVector, color: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Surface)
            .border(1.dp, Divider, RoundedCornerShape(16.dp))
            .padding(16.dp),
    ) {
        Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(10.dp))
        Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, color = TextPrimary, lineHeight = 26.sp)
        Spacer(Modifier.height(2.dp))
        Text(label, color = TextSecondary, fontSize = 11.sp)
    }
}

// ── Weekly Bar Chart (manual Canvas) ─────────────────────────────────────────

@Composable
private fun WeeklyBarChart(history: List<Workout>) {
    val now   = remember { Calendar.getInstance() }
    val fmt   = remember { SimpleDateFormat("EEE", Locale.getDefault()) }

    val bars  = remember(history) {
        (6 downTo 0).map { offset ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) }
            val count = history.count { w ->
                w.completedAt != null &&
                Calendar.getInstance().apply { timeInMillis = w.completedAt }.let {
                    it.get(Calendar.YEAR)       == cal.get(Calendar.YEAR) &&
                    it.get(Calendar.DAY_OF_YEAR) == cal.get(Calendar.DAY_OF_YEAR)
                }
            }
            val label = fmt.format(cal.time)
            Pair(label, count)
        }
    }
    val maxVal = bars.maxOfOrNull { it.second }?.coerceAtLeast(1) ?: 1

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Surface)
            .border(1.dp, Divider, RoundedCornerShape(20.dp))
            .padding(16.dp),
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth().height(120.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment     = Alignment.Bottom,
            ) {
                bars.forEachIndexed { idx, (_, count) ->
                    val isToday   = idx == 6
                    val fraction  = count / maxVal.toFloat()
                    val barColor  = if (count > 0) (if (isToday) Accent else Accent.copy(alpha = 0.6f)) else Divider

                    Box(
                        modifier = Modifier.width(22.dp).fillMaxHeight(),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(fraction.coerceAtLeast(0.04f))
                                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                .background(barColor),
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                bars.forEachIndexed { idx, (label, _) ->
                    val isToday = idx == 6
                    Text(label, color = if (isToday) Accent else TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

// ── Category donut chart (manual Canvas) ─────────────────────────────────────

@Composable
private fun CategoryChart(history: List<Workout>) {
    val counts = remember(history) {
        history.groupBy { it.category }.mapValues { it.value.size }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Surface)
            .border(1.dp, Divider, RoundedCornerShape(20.dp))
            .padding(20.dp),
    ) {
        if (counts.isEmpty()) {
            Text("Belum ada data", color = TextSecondary, fontSize = 13.sp, modifier = Modifier.padding(vertical = 16.dp))
        } else {
            val total   = counts.values.sum()
            var startAngle = -90f

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(120.dp), contentAlignment = Alignment.Center) {
                    androidx.compose.foundation.Canvas(modifier = Modifier.size(120.dp)) {
                        val radius = size.minDimension / 2
                        val stroke = androidx.compose.ui.graphics.drawscope.Stroke(width = radius * 0.55f)
                        counts.forEach { (cat, count) ->
                            val sweep = 360f * count / total
                            drawArc(
                                color      = categoryColor(cat),
                                startAngle = startAngle,
                                sweepAngle = sweep - 3f,
                                useCenter  = false,
                                style      = stroke,
                            )
                            startAngle += sweep
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$total", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = TextPrimary, lineHeight = 22.sp)
                        Text("total", color = TextSecondary, fontSize = 10.sp)
                    }
                }

                Spacer(Modifier.width(24.dp))

                Column {
                    counts.forEach { (cat, count) ->
                        val pct = (count * 100f / total).toInt()
                        Row(
                            modifier = Modifier.padding(bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(categoryColor(cat)))
                            Spacer(Modifier.width(8.dp))
                            Text(cat, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextPrimary, modifier = Modifier.weight(1f))
                            Text("$pct%", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

// ── All-time totals ───────────────────────────────────────────────────────────

@Composable
private fun AllTimeTotals(history: List<Workout>) {
    val totalSessions  = history.size
    val totalMinutes   = history.sumOf { it.durationMinutes ?: 0 }
    val totalExercises = history.sumOf { it.exercises.size }
    val totalSets      = history.sumOf { it.totalSets }

    val timeLabel = if (totalMinutes >= 60) "${totalMinutes / 60}j ${totalMinutes % 60}m" else "${totalMinutes}m"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Surface)
            .border(1.dp, Divider, RoundedCornerShape(20.dp))
            .padding(20.dp),
    ) {
        TotalRow("Total Sesi Workout",  "$totalSessions sesi",    Icons.Rounded.CalendarMonth,  isLast = false)
        HorizontalDivider(color = Divider, modifier = Modifier.padding(vertical = 0.dp))
        TotalRow("Total Waktu Aktif",   timeLabel,                Icons.Rounded.Timer,           isLast = false)
        HorizontalDivider(color = Divider)
        TotalRow("Total Exercise",      "$totalExercises latihan", Icons.Rounded.FitnessCenter,  isLast = false)
        HorizontalDivider(color = Divider)
        TotalRow("Total Sets",          "$totalSets sets",         Icons.Rounded.Repeat,          isLast = true)
    }
}

@Composable
private fun TotalRow(label: String, value: String, icon: ImageVector, isLast: Boolean) {
    Row(
        modifier          = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = Accent, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, color = TextSecondary, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Text(value, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary)
    }
}
