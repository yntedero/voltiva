package com.example.voltiva

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.voltiva.ui.theme.VoltivaTheme

/** Third screen: filters for the station list. */
class SettingsActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val savedSettings = loadSettings(this)

        setContent {
            VoltivaTheme {
                SettingsScreen(
                    savedSettings = savedSettings,
                    onBackClick = { finish() },
                    onSaveClick = { newSettings ->
                        saveSettings(this, newSettings)
                        finish()
                    },
                )
            }
        }
    }
}

private val connectorOptions = listOf("ALL", "TYPE_2", "CCS", "CHADEMO")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    savedSettings: AppSettings,
    onBackClick: () -> Unit,
    onSaveClick: (AppSettings) -> Unit,
) {
    // rememberSaveable keeps the unsaved choices when the screen rotates.
    var connectorFilter by rememberSaveable { mutableStateOf(savedSettings.connectorFilter) }
    var onlyOpen24h by rememberSaveable { mutableStateOf(savedSettings.onlyOpen24h) }
    var dropdownOpen by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(R.string.connector_filter), style = MaterialTheme.typography.titleMedium)
            Box {
                OutlinedButton(onClick = { dropdownOpen = true }) {
                    Text(stringResource(connectorLabel(connectorFilter)))
                }
                DropdownMenu(expanded = dropdownOpen, onDismissRequest = { dropdownOpen = false }) {
                    connectorOptions.forEach { connector ->
                        DropdownMenuItem(
                            text = { Text(stringResource(connectorLabel(connector))) },
                            onClick = {
                                connectorFilter = connector
                                dropdownOpen = false
                            },
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = onlyOpen24h, onCheckedChange = { onlyOpen24h = it })
                Text(stringResource(R.string.only_open_24h))
            }

            Button(onClick = { onSaveClick(AppSettings(connectorFilter, onlyOpen24h)) }) {
                Text(stringResource(R.string.save))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    VoltivaTheme {
        SettingsScreen(savedSettings = AppSettings(), onBackClick = {}, onSaveClick = {})
    }
}
