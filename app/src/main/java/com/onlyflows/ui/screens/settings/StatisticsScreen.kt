package com.onlyflows.ui.screens.settings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.onlyflows.domain.model.DailyCount
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    onBack: () -> Unit = {},
    viewModel: StatisticsViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Statistics",
                        style      = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
        ) {
            item {
                SectionLabel("Overview")
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier            = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StatCard(
                        label = "Projects",
                        value = state.projectCount.toString(),
                        modifier = Modifier.weight(1f),
                    )
                    StatCard(
                        label = "Active tasks",
                        value = state.activeTaskCount.toString(),
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier            = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StatCard(
                        label = "Completed",
                        value = state.completedTaskCount.toString(),
                        tint  = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                    StatCard(
                        label = "Abandoned",
                        value = state.abandonedTaskCount.toString(),
                        tint  = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                SectionLabel("Completed tasks")
                Spacer(Modifier.height(8.dp))

                // Period selector chips
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(7 to "7 d", 30 to "30 d", 90 to "90 d").forEach { (days, label) ->
                        FilterChip(
                            selected = state.selectedPeriodDays == days,
                            onClick  = { viewModel.selectPeriod(days) },
                            label    = { Text(label) },
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))

                CompletionBarChart(
                    data       = state.dailyCompletions,
                    periodDays = state.selectedPeriodDays,
                    barColor   = MaterialTheme.colorScheme.primary,
                    modifier   = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                )
                // The bars have no axis: say the number they stand for
                val total = state.dailyCompletions.sumOf { it.count }
                val peak  = state.dailyCompletions.maxOfOrNull { it.count } ?: 0
                Spacer(Modifier.height(6.dp))
                Text(
                    "$total completed in the last ${state.selectedPeriodDays} days" + if (peak > 0) " · best day: $peak" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            item {
                Spacer(Modifier.height(4.dp))
                SectionLabel("Storage")
                Spacer(Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape    = RoundedCornerShape(12.dp),
                    colors   = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    ),
                ) {
                    Row(
                        modifier            = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment   = Alignment.CenterVertically,
                    ) {
                        Text(
                            "Database",
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Text(
                            text  = "%.2f MB".format(state.dbSizeMb),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text  = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    tint: Color = Color.Unspecified,
    modifier: Modifier = Modifier,
) {
    val resolvedTint = if (tint == Color.Unspecified) MaterialTheme.colorScheme.onSurface else tint
    Card(
        modifier = modifier,
        shape    = RoundedCornerShape(12.dp),
        colors   = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(
            modifier            = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text  = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = resolvedTint,
            )
            Text(
                text  = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun CompletionBarChart(
    data: List<DailyCount>,
    periodDays: Int,
    barColor: Color,
    modifier: Modifier = Modifier,
) {
    if (data.isEmpty()) {
        Box(
            modifier         = modifier,
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "No data for this period",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    // Build a full date range filled with zeros
    val formatter = DateTimeFormatter.ISO_LOCAL_DATE
    val today     = LocalDate.now()
    val fullRange = (0 until periodDays).map { offset ->
        today.minusDays((periodDays - 1 - offset).toLong()).format(formatter)
    }
    val dataMap  = data.associate { it.date to it.count }
    val counts   = fullRange.map { date -> dataMap[date] ?: 0 }
    val maxCount = counts.maxOrNull()?.takeIf { it > 0 } ?: 1

    val trackColor = MaterialTheme.colorScheme.outlineVariant
    Column(modifier) {
    Canvas(modifier = Modifier.fillMaxWidth().weight(1f)) {
        val barCount   = counts.size
        val totalWidth = size.width
        val totalHeight = size.height
        val barSpacing = 2.dp.toPx()
        val barWidth   = (totalWidth - barSpacing * (barCount - 1)) / barCount

        counts.forEachIndexed { index, count ->
            val barHeight = (count.toFloat() / maxCount) * totalHeight
            val x = index * (barWidth + barSpacing)
            val y = totalHeight - barHeight
            // Faint baseline so empty days still read as days
            val track = 3.dp.toPx()
            drawRect(trackColor, Offset(x, totalHeight - track), Size(barWidth, track))
            if (barHeight > 0f) {
                drawRect(
                    color   = barColor,
                    topLeft = Offset(x, y),
                    size    = Size(barWidth, barHeight),
                )
            }
        }
    }
    Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        val label = DateTimeFormatter.ofPattern("d MMM")
        Text(today.minusDays((periodDays - 1).toLong()).format(label), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Today", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    }
}
