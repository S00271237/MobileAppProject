package com.example.mobileappproject.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mobileappproject.R
import com.example.mobileappproject.ui.theme.MobileAppProjectTheme

@Composable
fun SettingsScreen(
    themeMode: String,
    lightLevel: Float,
    onThemeSelected: (String) -> Unit,
    onTestReminder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val options = listOf(
        "system" to R.string.theme_system,
        "light" to R.string.theme_light,
        "dark" to R.string.theme_dark,
        "auto" to R.string.theme_auto
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.theme),
            style = MaterialTheme.typography.titleMedium
        )

        options.forEach { (mode, label) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = themeMode == mode,
                        onClick = { onThemeSelected(mode) }
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = themeMode == mode,
                    onClick = { onThemeSelected(mode) }
                )
                Text(stringResource(label))
            }
        }

        if (themeMode == "auto") {
            Text(
                text = if (lightLevel >= 0f) {
                    stringResource(R.string.light_reading, lightLevel)
                } else {
                    stringResource(R.string.no_light_sensor)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        Text(
            text = stringResource(R.string.reminders),
            style = MaterialTheme.typography.titleMedium
        )
        Button(
            onClick = onTestReminder,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.test_reminder))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    MobileAppProjectTheme {
        SettingsScreen(
            themeMode = "auto",
            lightLevel = 120f,
            onThemeSelected = {},
            onTestReminder = {}
        )
    }
}