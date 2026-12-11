package com.vvalves.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

@Composable
internal fun ValveCatalogScreen(modifier: Modifier = Modifier) {
    var categoryKey by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedValveId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedType by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedClass by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedMaterial by rememberSaveable { mutableStateOf<String?>(null) }

    val category = ValveCategory.entries.find { it.name == categoryKey }
    val categoryValves = sampleValves.filter { it.category == category }
    val selectedValve = categoryValves.find { it.id == selectedValveId }
    val clearFilters = {
        selectedType = null
        selectedClass = null
        selectedMaterial = null
    }
    val goBack = {
        if (selectedValve != null) {
            selectedValveId = null
        } else {
            categoryKey = null
            clearFilters()
        }
    }
    BackHandler(enabled = category != null, onBack = goBack)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (category != null) {
            item {
                TextButton(onClick = goBack) {
                    Text(if (selectedValve == null) "Back to categories" else "Back to valve list")
                }
            }
        }

        item {
            Text(
                text = selectedValve?.let { "${it.type} Valve" }
                    ?: category?.let { "${it.label} Valves" }
                    ?: "Valve Catalog",
                style = MaterialTheme.typography.headlineLarge
            )
            Text(
                text = "Sample catalog data",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }

        when {
            category == null -> {
                items(ValveCategory.entries, key = { it.name }) { option ->
                    Card(
                        onClick = { categoryKey = option.name },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(20.dp)) {
                            Text(option.label, style = MaterialTheme.typography.titleLarge)
                            Text(option.description, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            selectedValve != null -> {
                item { ValveSpecifications(selectedValve) }
                item { ValveGallery(selectedValve) }
            }

            else -> {
                val matches = categoryValves.filter {
                    (selectedType == null || it.type == selectedType) &&
                        (selectedClass == null || it.pressureClass == selectedClass) &&
                        (selectedMaterial == null || it.material == selectedMaterial)
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        FilterMenu("Type", selectedType, categoryValves.map { it.type }) {
                            selectedType = it
                        }
                        FilterMenu("Class", selectedClass, categoryValves.map { it.pressureClass }) {
                            selectedClass = it
                        }
                        FilterMenu("Material", selectedMaterial, categoryValves.map { it.material }) {
                            selectedMaterial = it
                        }
                        if (selectedType != null || selectedClass != null || selectedMaterial != null) {
                            TextButton(onClick = clearFilters) { Text("Clear filters") }
                        }
                    }
                }
                if (matches.isEmpty()) {
                    item { Text("No valves match these filters.") }
                }
                items(matches, key = { it.id }) { valve ->
                    Card(
                        onClick = { selectedValveId = valve.id },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text("${valve.type} Valve", style = MaterialTheme.typography.titleMedium)
                            Text("${valve.pressureClass} · ${valve.material}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterMenu(
    label: String,
    selection: String?,
    choices: List<String>,
    onSelection: (String?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxWidth()) {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text("$label: ${selection ?: "All"}")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(text = { Text("All") }, onClick = {
                onSelection(null)
                expanded = false
            })
            choices.distinct().sorted().forEach { choice ->
                DropdownMenuItem(text = { Text(choice) }, onClick = {
                    onSelection(choice)
                    expanded = false
                })
            }
        }
    }
}

@Composable
private fun ValveSpecifications(valve: Valve) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Specifications", style = MaterialTheme.typography.titleLarge)
        val specs = listOf(
            "Catalog ID" to valve.id,
            "Type" to valve.type,
            "Class" to valve.pressureClass,
            "Material" to valve.material,
            "Connection" to valve.connection
        )
        for ((label, value) in specs) {
            HorizontalDivider()
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(label, Modifier.weight(1f))
                Text(value, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
private fun ValveGallery(valve: Valve) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Photos", style = MaterialTheme.typography.titleLarge)
        if (valve.photos.isEmpty()) {
            Surface(color = MaterialTheme.colorScheme.surfaceVariant) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(144.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No product photos available")
                }
            }
        } else {
            var index by rememberSaveable(valve.id) { mutableStateOf(0) }
            val photo = valve.photos[index]
            Image(
                painter = painterResource(photo.resource),
                contentDescription = photo.description,
                modifier = Modifier.fillMaxWidth().height(220.dp)
            )
            if (valve.photos.size > 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(enabled = index > 0, onClick = { index-- }) { Text("Previous") }
                    Text("${index + 1} / ${valve.photos.size}")
                    TextButton(
                        enabled = index < valve.photos.lastIndex,
                        onClick = { index++ }
                    ) { Text("Next") }
                }
            }
        }
    }
}
