package com.example.mobileappproject.ui.plans

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mobileappproject.R
import com.example.mobileappproject.data.Exercise
import com.example.mobileappproject.ui.theme.MobileAppProjectTheme

@Composable
fun EditPlanScreen(
    onSave: (String) -> Unit,
    onCancel: () -> Unit,
    initialName: String = "",
    exercises: List<Exercise> = emptyList(),
    isExistingPlan: Boolean = false,
    onDeleteExercise: (Exercise) -> Unit = {},
    onAddExercise: (name: String, sets: Int, reps: Int, description: String) -> Unit = { _, _, _, _ -> },
    isWide: Boolean = false,
    modifier: Modifier = Modifier
) {
    var name by rememberSaveable(initialName) { mutableStateOf(initialName) }
    var showDialog by rememberSaveable { mutableStateOf(false) }

    if (isWide) {
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                PlanNameField(name = name, onNameChange = { name = it })
                Spacer(modifier = Modifier.weight(1f))
                SaveCancelRow(onSave = { onSave(name) }, onCancel = onCancel)
            }
            ExercisesSection(
                exercises = exercises,
                isExistingPlan = isExistingPlan,
                onDeleteExercise = onDeleteExercise,
                onAddClicked = { showDialog = true },
                modifier = Modifier.weight(1f)
            )
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PlanNameField(name = name, onNameChange = { name = it })
            ExercisesSection(
                exercises = exercises,
                isExistingPlan = isExistingPlan,
                onDeleteExercise = onDeleteExercise,
                onAddClicked = { showDialog = true },
                modifier = Modifier.weight(1f)
            )
            SaveCancelRow(onSave = { onSave(name) }, onCancel = onCancel)
        }
    }

    if (showDialog) {
        AddExerciseDialog(
            onDismiss = { showDialog = false },
            onConfirm = { exName, sets, reps, description ->
                onAddExercise(exName, sets, reps, description)
                showDialog = false
            }
        )
    }
}

@Composable
fun PlanNameField(
    name: String,
    onNameChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = name,
        onValueChange = onNameChange,
        label = { Text(stringResource(R.string.plan_list)) },
        singleLine = true,
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun ExercisesSection(
    exercises: List<Exercise>,
    isExistingPlan: Boolean,
    onDeleteExercise: (Exercise) -> Unit,
    onAddClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.exercises),
            style = MaterialTheme.typography.titleMedium
        )
        if (isExistingPlan) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(exercises, key = { it.id }) { exercise ->
                    ExerciseCard(
                        exercise = exercise,
                        onDeleteClicked = { onDeleteExercise(exercise) }
                    )
                }
            }
            OutlinedButton(
                onClick = onAddClicked,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.add_exercise))
            }
        } else {
            Text(
                text = stringResource(R.string.save_plan_first),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun SaveCancelRow(
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedButton(
            onClick = onCancel,
            modifier = Modifier.weight(1f)
        ) {
            Text(stringResource(R.string.cancel))
        }
        Button(
            onClick = onSave,
            modifier = Modifier.weight(1f)
        ) {
            Text(stringResource(R.string.save))
        }
    }
}

@Composable
fun ExerciseCard(
    exercise: Exercise,
    onDeleteClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${exercise.sets} x ${exercise.reps}",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (exercise.description.isNotBlank()) {
                    Text(
                        text = exercise.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            IconButton(onClick = onDeleteClicked) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = stringResource(R.string.delete_exercise)
                )
            }
        }
    }
}
@Preview(showBackground = true)
@Composable
fun EditPlanScreenPreview(){
    MobileAppProjectTheme() {
        EditPlanScreen(
            initialName = "Push Day",
            onSave = {},
            onCancel = {}
        )
    }
}


@Composable
fun AddExerciseDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, sets: Int, reps: Int, description: String) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var sets by rememberSaveable { mutableStateOf("") }
    var reps by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_exercise)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.exercise_name)) },
                    singleLine = true
                )

                OutlinedTextField(
                    value = sets,
                    onValueChange = { sets = it },
                    label = { Text(stringResource(R.string.sets)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                OutlinedTextField(
                    value = reps,
                    onValueChange = { reps = it },
                    label = { Text(stringResource(R.string.reps)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(stringResource(R.string.notes_optional)) }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onConfirm(name, sets.toIntOrNull() ?: 0, reps.toIntOrNull() ?: 0, description)
            }) {
                Text(stringResource(R.string.add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
