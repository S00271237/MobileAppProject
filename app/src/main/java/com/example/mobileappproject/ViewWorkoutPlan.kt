package com.example.mobileappproject

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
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

data class WorkoutPlan(
    val id: Int,
    val name: String,
    val exerciseCount: Int
)

val samplePlans = listOf(
    WorkoutPlan(1, "Push Day", 5),
    WorkoutPlan(2, "Pull Day", 4),
    WorkoutPlan(3, "Leg Day", 5),
)

@Composable
fun PlanListScreen(
    plans: List<WorkoutPlan>,
    onPlanClicked: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(plans, key = {it.id}) { plan ->
            PlanCard(
                plan = plan,
                onClick = { onPlanClicked(plan.id) }
            )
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
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = modifier.padding(16.dp)
        ) {
            Text(
                text = plan.name
            )
            Text(
                text = "${plan.exerciseCount} exercises"
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PlanListScreenPreview() {
    MobileAppProjectTheme {
        PlanListScreen(plans = samplePlans, onPlanClicked = {})
    }
}
