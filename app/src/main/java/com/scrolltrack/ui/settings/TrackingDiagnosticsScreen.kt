package com.scrolltrack.ui.settings

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.scrolltrack.R
import com.scrolltrack.core.DistanceFormatter
import com.scrolltrack.core.DurationFormatter
import com.scrolltrack.designsystem.components.ScrollTrackButton
import com.scrolltrack.designsystem.components.ScrollTrackCard
import com.scrolltrack.designsystem.components.ScrollTrackSwitch
import com.scrolltrack.designsystem.theme.ScrollTrackTheme
import com.scrolltrack.domain.model.DayStats
import com.scrolltrack.tracking.scroll.PackageDiagnostics
import com.scrolltrack.tracking.usage.AppUsage
import com.scrolltrack.tracking.usage.UsageLoadResult

@Composable
fun TrackingDiagnosticsScreen(viewModel: TrackingDiagnosticsViewModel = hiltViewModel()) {
    val snapshot by viewModel.snapshot.collectAsStateWithLifecycle()
    val connected by viewModel.serviceConnected.collectAsStateWithLifecycle()
    val includeNotImportant by viewModel.includeNotImportantViews.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val spacing = ScrollTrackTheme.spacing
    val colors = ScrollTrackTheme.colors
    val usage by viewModel.usage.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    var showDisclosure by rememberSaveable { mutableStateOf(false) }
    var showClearDialog by rememberSaveable { mutableStateOf(false) }
    val openUsageSettings: () -> Unit = {
        val base = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(Intent(base).setData(Uri.parse("package:" + context.packageName)))
        } catch (e: ActivityNotFoundException) {
            context.startActivity(base)
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refreshUsage() }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = colors.surfaceElevated,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = { Text(stringResource(R.string.history_clear_title)) },
            text = { Text(stringResource(R.string.history_clear_body)) },
            confirmButton = {
                TextButton(onClick = {
                    showClearDialog = false
                    viewModel.clearHistory()
                }) {
                    Text(stringResource(R.string.history_clear_confirm), color = colors.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(stringResource(R.string.disclosure_cancel), color = colors.textSecondary)
                }
            },
        )
    }

    if (showDisclosure) {
        AlertDialog(
            onDismissRequest = { showDisclosure = false },
            containerColor = colors.surfaceElevated,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = { Text(stringResource(R.string.disclosure_title)) },
            text = { Text(stringResource(R.string.disclosure_body)) },
            confirmButton = {
                TextButton(onClick = {
                    showDisclosure = false
                    context.startActivity(
                        Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                }) {
                    Text(stringResource(R.string.disclosure_continue), color = colors.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDisclosure = false }) {
                    Text(stringResource(R.string.disclosure_cancel), color = colors.textSecondary)
                }
            },
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("screen_diagnostics"),
        contentPadding = PaddingValues(spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        item {
            Text(
                text = stringResource(R.string.diag_title),
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(Modifier.height(spacing.xs))
            Text(
                text = stringResource(R.string.diag_intro),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
        }

        item {
            ScrollTrackCard {
                SectionTitle(stringResource(R.string.diag_status_title))
                Text(
                    text = stringResource(
                        if (connected) R.string.diag_status_connected else R.string.diag_status_disconnected,
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (connected) colors.success else colors.warning,
                )
                Spacer(Modifier.height(spacing.sm))
                Text(
                    text = stringResource(R.string.diag_restricted_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
                Spacer(Modifier.height(spacing.md))
                ScrollTrackButton(
                    text = stringResource(R.string.diag_open_accessibility),
                    onClick = { showDisclosure = true },
                )
            }
        }

        item { UsageCard(usage, openUsageSettings, viewModel::refreshUsage) }

        item { HistoryCard(history, viewModel::syncNow) { showClearDialog = true } }

        item {
            ScrollTrackCard {
                SectionTitle(stringResource(R.string.diag_summary_title))
                StatRow(stringResource(R.string.diag_events_received), snapshot.eventsReceived.toString())
                StatRow(stringResource(R.string.diag_measured_delta), snapshot.measuredByDelta.toString())
                StatRow(stringResource(R.string.diag_measured_position), snapshot.measuredByPosition.toString())
                StatRow(stringResource(R.string.diag_unmeasured), snapshot.unmeasured.toString())
                StatRow(stringResource(R.string.diag_no_movement), snapshot.noMovement.toString())
                StatRow(stringResource(R.string.diag_excluded_jumps), snapshot.excludedJumps.toString())
                StatRow(
                    stringResource(R.string.diag_coverage),
                    snapshot.coverage?.let { "%.0f%%".format(it * 100) } ?: stringResource(R.string.diag_not_available),
                )
                StatRow(stringResource(R.string.diag_total_distance), "%.2f m".format(snapshot.totalMeters))
            }
        }

        item {
            ScrollTrackCard {
                SectionTitle(stringResource(R.string.diag_experiment_title))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.diag_experiment_label),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textPrimary,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = spacing.md),
                    )
                    ScrollTrackSwitch(
                        checked = includeNotImportant,
                        onCheckedChange = viewModel::setIncludeNotImportantViews,
                    )
                }
                Spacer(Modifier.height(spacing.xs))
                Text(
                    text = stringResource(R.string.diag_experiment_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            }
        }

        item { CalibrationCard() }

        item {
            Text(
                text = stringResource(R.string.diag_apps_title),
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary,
                modifier = Modifier.semantics { heading() },
            )
        }

        if (snapshot.packages.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.diag_apps_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            }
        } else {
            items(snapshot.packages, key = { it.packageName }) { PackageRow(it) }
        }

        item {
            ScrollTrackButton(
                text = stringResource(R.string.diag_reset),
                onClick = viewModel::reset,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = ScrollTrackTheme.colors.textPrimary,
        modifier = Modifier
            .padding(bottom = ScrollTrackTheme.spacing.sm)
            .semantics { heading() },
    )
}

@Composable
private fun StatRow(label: String, value: String) {
    val colors = ScrollTrackTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = ScrollTrackTheme.spacing.xs),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            modifier = Modifier
                .weight(1f)
                .padding(end = ScrollTrackTheme.spacing.sm),
        )
        Text(text = value, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
    }
}

@Composable
private fun PackageRow(item: PackageDiagnostics) {
    val colors = ScrollTrackTheme.colors
    ScrollTrackCard {
        Text(
            text = item.packageName,
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary,
        )
        StatRow(stringResource(R.string.diag_package_events), item.events.toString())
        StatRow(stringResource(R.string.diag_package_measured), item.measured.toString())
        StatRow(stringResource(R.string.diag_package_distance), "%.2f m".format(item.meters))
    }
}

@Composable
private fun CalibrationCard() {
    val colors = ScrollTrackTheme.colors
    val spacing = ScrollTrackTheme.spacing
    val metrics = LocalContext.current.resources.displayMetrics
    val density = LocalDensity.current
    val barLengthXPx = RULER_CM / CM_PER_INCH * metrics.xdpi
    val barLengthYPx = RULER_CM / CM_PER_INCH * metrics.ydpi

    ScrollTrackCard {
        SectionTitle(stringResource(R.string.diag_calibration_title))
        Text(
            text = stringResource(R.string.diag_calibration_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
        )
        Spacer(Modifier.height(spacing.sm))
        StatRow(stringResource(R.string.diag_dpi_x), "%.1f".format(metrics.xdpi))
        StatRow(stringResource(R.string.diag_dpi_y), "%.1f".format(metrics.ydpi))
        StatRow(stringResource(R.string.diag_density_dpi), metrics.densityDpi.toString())
        Spacer(Modifier.height(spacing.md))
        with(density) {
            Box(
                Modifier
                    .width(barLengthXPx.toDp())
                    .height(8.dp)
                    .background(colors.primary),
            )
            Spacer(Modifier.height(spacing.md))
            Box(
                Modifier
                    .width(8.dp)
                    .height(barLengthYPx.toDp())
                    .background(colors.tertiary),
            )
        }
    }
}

private const val RULER_CM = 5f
private const val CM_PER_INCH = 2.54f

@Composable
private fun UsageCard(usage: UsageLoadResult?, onGrant: () -> Unit, onRefresh: () -> Unit) {
    val colors = ScrollTrackTheme.colors
    val spacing = ScrollTrackTheme.spacing
    ScrollTrackCard {
        SectionTitle(stringResource(R.string.usage_title))
        when (usage) {
            null -> Text(
                text = stringResource(R.string.usage_loading),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
            UsageLoadResult.PermissionMissing -> {
                Text(
                    text = stringResource(R.string.usage_permission_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
                Spacer(Modifier.height(spacing.md))
                ScrollTrackButton(text = stringResource(R.string.usage_grant), onClick = onGrant)
            }
            is UsageLoadResult.Ready -> {
                val summary = usage.summary
                StatRow(stringResource(R.string.usage_total_time), DurationFormatter.format(summary.totalForegroundMs))
                StatRow(stringResource(R.string.usage_total_openings), summary.totalOpenings.toString())
                Spacer(Modifier.height(spacing.sm))
                Text(
                    text = stringResource(R.string.usage_apps_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textPrimary,
                )
                if (summary.apps.isEmpty()) {
                    Text(
                        text = stringResource(R.string.usage_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                    )
                } else {
                    summary.apps.take(MAX_USAGE_ROWS).forEach { UsageAppRow(it) }
                }
                Spacer(Modifier.height(spacing.sm))
                Text(
                    text = stringResource(R.string.usage_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
                Spacer(Modifier.height(spacing.md))
                ScrollTrackButton(text = stringResource(R.string.usage_refresh), onClick = onRefresh)
            }
        }
    }
}

@Composable
private fun UsageAppRow(item: AppUsage) {
    StatRow(
        label = item.packageName,
        value = stringResource(R.string.usage_app_value, DurationFormatter.format(item.foregroundMs), item.openings),
    )
}

private const val MAX_USAGE_ROWS = 12

@Composable
private fun HistoryCard(history: List<DayStats>, onSync: () -> Unit, onClear: () -> Unit) {
    val colors = ScrollTrackTheme.colors
    val spacing = ScrollTrackTheme.spacing
    val formatter = DateTimeFormatter.ofPattern("EEE d MMM")
    ScrollTrackCard {
        SectionTitle(stringResource(R.string.history_title))
        Text(
            text = stringResource(R.string.history_intro),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
        )
        Spacer(Modifier.height(spacing.sm))
        history.asReversed().forEach { day ->
            val label = LocalDate.ofEpochDay(day.epochDay).format(formatter)
            val value = if (!day.usageMeasured && !day.hasAnyData) {
                stringResource(R.string.history_not_measured)
            } else {
                stringResource(
                    R.string.history_row_value,
                    DurationFormatter.format(day.screenTimeMs),
                    day.openings,
                    DistanceFormatter.format(day.scrollMeters),
                )
            }
            StatRow(label, value)
        }
        Spacer(Modifier.height(spacing.md))
        ScrollTrackButton(text = stringResource(R.string.history_sync), onClick = onSync)
        Spacer(Modifier.height(spacing.sm))
        ScrollTrackButton(text = stringResource(R.string.history_clear), onClick = onClear, destructive = true)
    }
}
