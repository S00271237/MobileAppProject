package com.example.mobileappproject

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mobileappproject.ui.theme.MobileAppProjectTheme


@Composable
fun ActiveWorkoutScreen(
    uiState: WorkoutUiState,
    onCompleteSet: () -> Unit,
    lightLevel: Float,
    onDone: () -> Unit,
    onStartRest: () -> Unit,
    onSkipRest: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        val exercise = uiState.currentExercise

        when {
            uiState.isFinished -> {
                Text(
                    text = stringResource(R.string.workout_complete),
                    style = MaterialTheme.typography.headlineMedium
                )
                Button(onClick = onDone) {
                    Text(stringResource(R.string.done))
                }
            }

            exercise == null -> {
                Text(
                    text = stringResource(R.string.no_exercises),
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            else -> {
                Text(
                    text = "Exercise ${uiState.exerciseIndex + 1} of ${uiState.exercises.size}",
                    style = MaterialTheme.typography.labelLarge
                )
                LinearProgressIndicator(
                    progress = { uiState.exerciseIndex.toFloat() / uiState.exercises.size },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Set ${uiState.currentSet} of ${exercise.sets}",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "${exercise.reps} reps",
                    style = MaterialTheme.typography.bodyLarge
                )
                if (exercise.description.isNotBlank()) {
                    Text(
                        text = exercise.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = onCompleteSet,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.complete_set))
                }

                if (uiState.restSecondsLeft > 0) {
                    Text(
                        text = stringResource(R.string.rest_seconds, uiState.restSecondsLeft),
                        style = MaterialTheme.typography.displaySmall
                    )
                    TextButton(onClick = onSkipRest) {
                        Text(stringResource(R.string.skip_rest))
                    }
                } else {
                    OutlinedButton(
                        onClick = onStartRest,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.start_rest))
                    }
                }

                Text(
                    text = stringResource(R.string.sensor_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (lightLevel >= 0f) {
                    Text(
                        text = stringResource(R.string.light_reading, lightLevel),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ActiveWorkoutScreenPreview() {
    MobileAppProjectTheme {
        ActiveWorkoutScreen(
            uiState = WorkoutUiState(
                exercises = listOf(
                    Exercise(id = 1, planId = 1, name = "Bench press", sets = 4, reps = 8, description = "Pause at the bottom"),
                    Exercise(id = 2, planId = 1, name = "Shoulder press", sets = 3, reps = 10)
                ),
                currentSet = 2
            ),
            onCompleteSet = {},
            onDone = {},
            onStartRest = {},
            onSkipRest = {},
            lightLevel = 120f
        )
    }
}