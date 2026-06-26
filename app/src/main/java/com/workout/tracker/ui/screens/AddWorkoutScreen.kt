package com.workout.tracker.ui.screens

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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.workout.tracker.data.model.Exercise
import com.workout.tracker.data.model.ExerciseType
import com.workout.tracker.data.model.Workout
import com.workout.tracker.ui.components.SectionLabel
import com.workout.tracker.ui.theme.*
import com.workout.tracker.viewmodel.WorkoutViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWorkoutScreen(
    vm: WorkoutViewModel,
    onBack: () -> Unit,
) {
    var workoutName by remember { mutableStateOf("") }
    var category    by remember { mutableStateOf("Strength") }
    val exercises   = remember { mutableStateListOf<Exercise>() }
    val snackState  = remember { SnackbarHostState() }
    var showSheet   by remember { mutableStateOf(false) }

    val categories = listOf("Strength", "Cardio", "Flexibility")

    suspend fun save() {
        when {
            workoutName.isBlank() -> snackState.showSnackbar("Masukkan nama workout!")
            exercises.isEmpty()   -> snackState.showSnackbar("Tambahkan minimal 1 exercise!")
            else -> {
                vm.addWorkout(Workout(name = workoutName.trim(), category = category, exercises = exercises.toList()))
                onBack()
            }
        }
    }

    Scaffold(
        containerColor = Background,
        snackbarHost   = { SnackbarHost(snackState) },
        topBar = {
            TopAppBar(
                colors          = TopAppBarDefaults.topAppBarColors(containerColor = Background),
                title           = { Text("Buat Workout", color = TextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon  = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, null, tint = TextPrimary)
                    }
                },
                actions = {
                    val scope = rememberCoroutineScope()
                    TextButton(onClick = { scope.launch { save() } }) {
                        Text("Simpan", color = Accent, fontWeight = FontWeight.Bold)
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(20.dp),
            modifier       = Modifier.padding(padding).fillMaxSize(),
        ) {
            // Workout name
            item {
                SectionLabel("NAMA WORKOUT")
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value         = workoutName,
                    onValueChange = { workoutName = it },
                    placeholder   = { Text("e.g. Leg Day Crusher", color = TextSecondary) },
                    singleLine    = true,
                    shape         = RoundedCornerShape(14.dp),
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = Accent,
                        unfocusedBorderColor = Divider,
                        focusedContainerColor   = Surface,
                        unfocusedContainerColor = Surface,
                        focusedTextColor   = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(24.dp))
            }

            // Category selector
            item {
                SectionLabel("KATEGORI")
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.forEach { cat ->
                        val selected = category == cat
                        val color    = categoryColor(cat)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) color.copy(alpha = 0.15f) else Surface)
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) color else Divider,
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .clickable { category = cat }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                cat,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize   = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color      = if (selected) color else TextSecondary,
                                ),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(28.dp))
            }

            // Exercises header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically,
                ) {
                    SectionLabel("EXERCISES (${exercises.size})")
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Accent.copy(alpha = 0.12f))
                            .clickable { showSheet = true }
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Add, null, tint = Accent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Tambah", color = Accent, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            // Empty state
            if (exercises.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Surface)
                            .border(1.dp, Divider, RoundedCornerShape(16.dp))
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(Icons.Rounded.AddCircleOutline, null, tint = TextSecondary, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("Belum ada exercise", color = TextSecondary, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text("Tap \"Tambah\" untuk mulai", color = TextSecondary, fontSize = 12.sp)
                    }
                }
            } else {
                itemsIndexed(exercises) { idx, ex ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Surface)
                            .border(1.dp, Divider, RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.DragHandle, null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ex.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextPrimary)
                            Text("${ex.sets}×${ex.reps} · ${ex.restSeconds}s rest", color = TextSecondary, fontSize = 12.sp)
                        }
                        IconButton(onClick = { exercises.removeAt(idx) }) {
                            Icon(Icons.Rounded.DeleteOutline, null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }

    if (showSheet) {
        AddExerciseSheet(
            onDismiss = { showSheet = false },
            onAdd     = { ex -> exercises.add(ex); showSheet = false },
        )
    }
}

// ── Add Exercise Bottom Sheet ─────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddExerciseSheet(
    onDismiss: () -> Unit,
    onAdd:     (Exercise) -> Unit,
) {
    var name   by remember { mutableStateOf("") }
    var muscle by remember { mutableStateOf("") }
    var type   by remember { mutableStateOf(ExerciseType.STRENGTH) }
    var sets   by remember { mutableIntStateOf(3) }
    var reps   by remember { mutableIntStateOf(10) }
    var rest   by remember { mutableIntStateOf(60) }
    var notes  by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor   = SurfaceElev,
        dragHandle       = { BottomSheetDefaults.DragHandle(color = Divider) },
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
        ) {
            Text("Tambah Exercise", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextPrimary)
            Spacer(Modifier.height(20.dp))

            SheetField("NAMA EXERCISE", name, "e.g. Bench Press") { name = it }
            Spacer(Modifier.height(14.dp))
            SheetField("OTOT UTAMA", muscle, "e.g. Chest, Legs") { muscle = it }
            Spacer(Modifier.height(14.dp))

            // Type selector
            Text("TIPE", style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp))
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ExerciseType.values().forEach { t ->
                    val selected = type == t
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) Accent.copy(alpha = 0.15f) else Surface)
                            .border(1.dp, if (selected) Accent else Divider, RoundedCornerShape(10.dp))
                            .clickable { type = t }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        val label = t.name.lowercase().replaceFirstChar { it.uppercase() }
                        Text(label, color = if (selected) Accent else TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Steppers
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Stepper("Sets", sets, 1, 10, 1, modifier = Modifier.weight(1f)) { sets = it }
                Stepper("Reps", reps, 1, 100, 1, modifier = Modifier.weight(1f)) { reps = it }
                Stepper("Rest (s)", rest, 15, 300, 15, modifier = Modifier.weight(1f)) { rest = it }
            }

            Spacer(Modifier.height(14.dp))
            SheetField("CATATAN (OPSIONAL)", notes, "e.g. Hold 30s") { notes = it }
            Spacer(Modifier.height(24.dp))

            Button(
                onClick  = {
                    if (name.isNotBlank()) {
                        onAdd(Exercise(
                            name        = name.trim(),
                            muscleGroup = if (muscle.isBlank()) "General" else muscle.trim(),
                            type        = type,
                            sets        = sets,
                            reps        = reps,
                            restSeconds = rest,
                            notes       = if (notes.isBlank()) null else notes.trim(),
                        ))
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors   = ButtonDefaults.buttonColors(containerColor = Accent),
            ) {
                Text("Tambahkan", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun SheetField(label: String, value: String, hint: String, onChange: (String) -> Unit) {
    Column {
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp))
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value         = value,
            onValueChange = onChange,
            placeholder   = { Text(hint, color = TextSecondary, fontSize = 14.sp) },
            singleLine    = true,
            shape         = RoundedCornerShape(12.dp),
            modifier      = Modifier.fillMaxWidth(),
            colors        = OutlinedTextFieldDefaults.colors(
                focusedBorderColor   = Accent, unfocusedBorderColor = Divider,
                focusedContainerColor   = Surface, unfocusedContainerColor = Surface,
                focusedTextColor   = TextPrimary, unfocusedTextColor = TextPrimary,
            ),
        )
    }
}

@Composable
private fun Stepper(
    label: String,
    value: Int,
    min: Int,
    max: Int,
    step: Int,
    modifier: Modifier = Modifier,
    onChange: (Int) -> Unit,
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp))
        Spacer(Modifier.height(8.dp))
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(Surface)
                .border(1.dp, Divider, RoundedCornerShape(12.dp))
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            IconButton(
                onClick  = { if (value + step <= max) onChange(value + step) },
                enabled  = value + step <= max,
                modifier = Modifier.size(32.dp),
            ) {
                Icon(Icons.Rounded.Add, null, tint = Accent, modifier = Modifier.size(18.dp))
            }
            Text("$value", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
            IconButton(
                onClick  = { if (value - step >= min) onChange(value - step) },
                enabled  = value - step >= min,
                modifier = Modifier.size(32.dp),
            ) {
                Icon(Icons.Rounded.Remove, null, tint = TextSecondary, modifier = Modifier.size(18.dp))
            }
        }
    }
}
