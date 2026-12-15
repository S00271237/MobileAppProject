package com.example.mobileappproject

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mobileappproject.ui.theme.MobileAppProjectTheme
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.res.stringResource


@Composable
fun PlanListScreen(
    plans: List<WorkoutPlan>,
    onPlanClicked: (Int) -> Unit,
    onAddClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClicked) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.add_plan)   // add this string
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(plans, key = { it.id }) { plan ->
                PlanCard(
                    plan = plan,
                    onClick = { onPlanClicked(plan.id) }
                )
            }
        }
    }
}

@Composable
fun PlanCard(
    plan: WorkoutPlan,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = plan.name,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PlanListScreenPreview() {
    MobileAppProjectTheme {
        PlanListScreen(
            plans = listOf(
                WorkoutPlan(id = 1, name = "Push Day"),
                WorkoutPlan(id = 2, name = "Pull Day"),
                WorkoutPlan(id = 3, name = "Leg Day")
            ),
            onPlanClicked = {},
            onAddClicked = {}
        )
    }
}

@Composable
fun PlaceholderScreen(placeholder: String)
{
    Text(
        text = placeholder,
        style = MaterialTheme.typography.titleMedium
    )
}