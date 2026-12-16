package com.example.mobileappproject

import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.rememberNavController
import com.example.mobileappproject.ui.theme.MobileAppProjectTheme


@Composable
fun HomeScreen(
    onSeePlansClicked: () -> Unit,
    onEditPlanClicked: () -> Unit,
    onBeginWorkoutClicked: () -> Unit,
    onPhotosClicked: () -> Unit,
    onSettingsClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Button(
            onClick = onSeePlansClicked
        ) {
            Text(stringResource(R.string.see_workout_plans))
        }
        Button(
            onClick = onEditPlanClicked
        ) {
            Text(stringResource(R.string.edit_workout_plan))
        }
        Button(
            onClick = onBeginWorkoutClicked
        ) {
            Text(stringResource(R.string.begin_workout))
        }
        Button(
            onClick = onPhotosClicked
        ) {
            Text(stringResource(R.string.progress_photos))
        }
        Button(
            onClick = onSettingsClicked
        ) {
            Text(stringResource(R.string.settings))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    MobileAppProjectTheme(){
        HomeScreen(
            onSeePlansClicked = {},
            onEditPlanClicked = {},
            onBeginWorkoutClicked = {},
            onPhotosClicked = {},
            onSettingsClicked = {}
        )
    }
}