package com.onlyflows.ui.widget

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.onlyflows.OnlyFlowsApp
import com.onlyflows.data.local.entity.ProjectEntity
import com.onlyflows.ui.theme.OnlyFlowsTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Widget configuration (shown on placement and via the gear). Filter + theme + details. */
class WidgetConfigActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val widgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) { finish(); return }

        // Default result = cancelled, so abandoning placement removes the widget.
        setResult(RESULT_CANCELED, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId))

        val prefs = WidgetPrefs(this, widgetId)
        // New-style widgets show only the settings their variant uses (OfwOptions); null = classic widget.
        val variant = OfwWidgets.variantOf(this, widgetId)
        val projectsOnly = variant == IosWidgetRenderer.Variant.PROJECT
        val showFilters = variant == null || variant in OfwOptions.listVariants
        val projectSource = variant in OfwOptions.projectSource
        val ranges = OfwOptions.ranges(variant)
        val showDetailsOpt = variant == null || variant in OfwOptions.taskRows
        val showDateStyle = variant in OfwOptions.taskRows || variant == IosWidgetRenderer.Variant.GOALS

        setContent {
            OnlyFlowsTheme {
                var filterType by remember { mutableStateOf(prefs.filterType) }
                var filterId   by remember { mutableStateOf(prefs.filterId) }
                var theme      by remember { mutableStateOf(prefs.theme) }
                var details    by remember { mutableStateOf(variant?.let { prefs.details(it.detail) } ?: prefs.showDetails) }
                var range      by remember { mutableStateOf(variant?.let { prefs.range.ifEmpty { OfwOptions.defaultRange(it) } } ?: "") }
                var events     by remember { mutableStateOf(prefs.showEvents) }
                var dateStyle  by remember { mutableStateOf(prefs.dateStyle) }
                var priorities by remember { mutableStateOf(prefs.priorities) }
                var textScale  by remember { mutableStateOf(prefs.textScale.toString()) }
                var projects   by remember { mutableStateOf<List<ProjectEntity>>(emptyList()) }

                LaunchedEffect(Unit) {
                    projects = withContext(Dispatchers.IO) {
                        com.onlyflows.data.local.AppDatabase.getInstance(this@WidgetConfigActivity)
                            .projectDao().observeActiveProjectsAndLists().first()
                    }
                }

                fun done() {
                    prefs.filterType = filterType
                    prefs.filterId   = filterId
                    prefs.theme      = theme
                    if (showDetailsOpt) prefs.showDetails = details
                    if (ranges.isNotEmpty()) prefs.range = range
                    prefs.showEvents = events
                    prefs.dateStyle  = dateStyle
                    prefs.priorities = priorities
                    prefs.textScale  = textScale.toFloat()
                    WidgetUpdater.updateAll(this@WidgetConfigActivity)
                    setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId))
                    finish()
                }

                @Composable
                fun Toggle(label: String, value: Boolean, onChange: (Boolean) -> Unit) =
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Switch(checked = value, onCheckedChange = onChange)
                    }

                @Composable
                fun Chips(options: List<Pair<String, String>>, value: String, onPick: (String) -> Unit) =
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        options.forEach { (k, l) -> FilterChip(selected = value == k, onClick = { onPick(k) }, label = { Text(l) }) }
                    }

                Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface) {
                    Column(
                        Modifier.fillMaxWidth().heightIn(max = 640.dp)
                            .verticalScroll(rememberScrollState()).padding(20.dp),
                    ) {
                        Text("Widget", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

                        if (ranges.isNotEmpty()) {
                            Spacer(Modifier.height(14.dp))
                            Section(if (showFilters) "Période (vue Upcoming)" else "Période")
                            ranges.forEach { (k, l) -> Pick(l, selected = range == k) { range = k } }
                        }

                        if (variant == IosWidgetRenderer.Variant.PRIORITY) {
                            Spacer(Modifier.height(14.dp))
                            Section("Priorités")
                            Spacer(Modifier.height(8.dp))
                            Chips(listOf("HIGH" to "High", "HIGH_MEDIUM" to "High + Medium"), priorities) { priorities = it }
                        }

                        if (showDateStyle) {
                            Spacer(Modifier.height(14.dp))
                            Section("Dates")
                            Spacer(Modifier.height(8.dp))
                            Chips(listOf("DATE" to "19 Dec", "COUNTDOWN" to "Compte à rebours (in 3d)"), dateStyle) { dateStyle = it }
                        }

                        Spacer(Modifier.height(8.dp))
                        if (variant != null && variant in OfwOptions.events) Toggle("Événements du calendrier", events) { events = it }
                        if (showDetailsOpt) Toggle("Show details", details) { details = it }

                        if (variant != null) {
                            Spacer(Modifier.height(8.dp))
                            Section("Taille du texte")
                            Spacer(Modifier.height(8.dp))
                            Chips(listOf("1.0" to "Normal", "1.2" to "Grand", "1.4" to "Plus grand", "1.6" to "Énorme"), textScale) { textScale = it }
                        }

                        Spacer(Modifier.height(8.dp))
                        Section("Theme")
                        Spacer(Modifier.height(8.dp))
                        Chips(listOf("FOLLOW" to "System", "LIGHT" to "Light", "DARK" to "Dark"), theme) { theme = it }

                        if (showFilters || projectsOnly || projectSource) {
                            Spacer(Modifier.height(16.dp))
                            Section(if (projectsOnly) "Projet" else if (projectSource) "Source" else "Filtre")
                        }
                        if (showFilters) listOf(
                            "TODAY" to "Today", "ANYTIME" to "Anytime", "INBOX" to "Inbox",
                            "UPCOMING" to "Upcoming", "SOMEDAY" to "Someday", "ALL" to "Toutes",
                        ).forEach { (type, label) ->
                            Pick(label, selected = filterType == type) { filterType = type; filterId = "" }
                        }
                        if (projectSource) Pick("Toutes les tâches", selected = filterType != "PROJECT") { filterType = "ALL"; filterId = "" }
                        if (showFilters || projectsOnly || projectSource) projects.forEach { p ->
                            Pick(p.title, selected = filterType == "PROJECT" && filterId == p.id) {
                                filterType = "PROJECT"; filterId = p.id
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { done() }, enabled = !projectsOnly || filterType == "PROJECT", modifier = Modifier.fillMaxWidth()) { Text("Done") }
                    }
                }
            }
        }
    }
}

@Composable
private fun Section(text: String) =
    Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)

@Composable
private fun Pick(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 10.dp),
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        if (selected) Text("✓", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyLarge)
    }
}
