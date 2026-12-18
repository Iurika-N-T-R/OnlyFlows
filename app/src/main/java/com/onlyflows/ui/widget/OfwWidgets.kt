package com.onlyflows.ui.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.util.Log
import com.onlyflows.MainActivity
import com.onlyflows.OnlyFlowsApp
import com.onlyflows.R
import com.onlyflows.data.calendar.CalendarRepository
import com.onlyflows.data.preferences.CalendarPreferences
import com.onlyflows.domain.model.AgendaEvent
import com.onlyflows.domain.model.TaskGroup
import com.onlyflows.domain.model.GoalFrequency
import com.onlyflows.domain.model.ProjectType
import com.onlyflows.domain.model.Task
import com.onlyflows.domain.model.TaskPriority
import com.onlyflows.domain.model.TimeEntry
import com.onlyflows.domain.model.currentPeriodStart
import com.onlyflows.ui.navigation.Screen
import com.onlyflows.ui.widget.IosWidgetRenderer.Row
import com.onlyflows.ui.widget.IosWidgetRenderer.State
import com.onlyflows.ui.widget.IosWidgetRenderer.Tone
import com.onlyflows.ui.widget.IosWidgetRenderer.Variant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.ChronoUnit
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale

// ── Providers: one picker entry per variant (manifest needs a distinct class for each) ──

abstract class OfwProvider(private val variant: Variant) : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        ids.forEach { id ->
            runCatching { IosWidgetRenderer.update(context, id, variant, runBlocking { OfwData.state(context, id, variant) }) }
                .onFailure { Log.e("OfwWidget", "build failed for $variant/$id", it) }
        }
        WidgetUpdater.scheduleNextRefresh(context)
    }
    override fun onDisabled(context: Context) = WidgetUpdater.scheduleNextRefresh(context)
    override fun onDeleted(context: Context, ids: IntArray) = ids.forEach { WidgetPrefs(context, it).clear() }
}

class OfwTodaySimpleWidget : OfwProvider(Variant.TODAY_SIMPLE)
class OfwTodayDetailsWidget : OfwProvider(Variant.TODAY_DETAILS)
class OfwTodayAgendaWidget : OfwProvider(Variant.TODAY_AGENDA)
class OfwListCompactWidget : OfwProvider(Variant.LIST_COMPACT)
class OfwListDetailsWidget : OfwProvider(Variant.LIST_DETAILS)
class OfwListOverviewWidget : OfwProvider(Variant.LIST_OVERVIEW)
class OfwInboxWidget : OfwProvider(Variant.INBOX)
class OfwUpcomingWidget : OfwProvider(Variant.UPCOMING)
class OfwWeekWidget : OfwProvider(Variant.WEEK)
class OfwPriorityWidget : OfwProvider(Variant.PRIORITY)
class OfwNextTaskWidget : OfwProvider(Variant.NEXT_TASK)
class OfwProjectWidget : OfwProvider(Variant.PROJECT)
class OfwGoalsWidget : OfwProvider(Variant.GOALS)
class OfwTimerWidget : OfwProvider(Variant.TIMER)
class OfwCountdownWidget : OfwProvider(Variant.COUNTDOWN)
class OfwQuickCaptureWidget : OfwProvider(Variant.QUICK_CAPTURE)

object OfwWidgets {
    private val byClass = mapOf(
        OfwTodaySimpleWidget::class.java to Variant.TODAY_SIMPLE, OfwTodayDetailsWidget::class.java to Variant.TODAY_DETAILS,
        OfwTodayAgendaWidget::class.java to Variant.TODAY_AGENDA, OfwListCompactWidget::class.java to Variant.LIST_COMPACT,
        OfwListDetailsWidget::class.java to Variant.LIST_DETAILS, OfwListOverviewWidget::class.java to Variant.LIST_OVERVIEW,
        OfwInboxWidget::class.java to Variant.INBOX, OfwUpcomingWidget::class.java to Variant.UPCOMING,
        OfwWeekWidget::class.java to Variant.WEEK, OfwPriorityWidget::class.java to Variant.PRIORITY,
        OfwNextTaskWidget::class.java to Variant.NEXT_TASK, OfwProjectWidget::class.java to Variant.PROJECT,
        OfwGoalsWidget::class.java to Variant.GOALS, OfwTimerWidget::class.java to Variant.TIMER,
        OfwCountdownWidget::class.java to Variant.COUNTDOWN, OfwQuickCaptureWidget::class.java to Variant.QUICK_CAPTURE,
    )
    val providers: List<Class<out OfwProvider>> = byClass.keys.toList()

    /** Null for the legacy OnlyFlows / Countdown widgets. */
    fun variantOf(context: Context, widgetId: Int): Variant? {
        val cls = AppWidgetManager.getInstance(context).getAppWidgetInfo(widgetId)?.provider?.className ?: return null
        return byClass.entries.firstOrNull { it.key.name == cls }?.value
    }
}

// ── Actions that change widget state without opening anything (non-exported) ──

class OfwActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val time = (context.applicationContext as OnlyFlowsApp).container.timeEntryRepository
                when (intent.action) {
                    ACTION_WEEK_DAY -> WidgetPrefs(context, intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0))
                        .weekDay = intent.getLongExtra(EXTRA_DAY, -1L)
                    ACTION_TIMER_TOGGLE -> {
                        val taskId = intent.getStringExtra(WidgetClickActivity.EXTRA_TASK_ID) ?: return@launch
                        val active = time.getActiveEntry(taskId)
                        if (active != null) time.stopEntry(active.id)
                        else time.insert(TimeEntry("te_${System.currentTimeMillis()}", taskId, LocalDateTime.now()))
                    }
                    ACTION_TIMER_STOP -> {
                        time.getAnyActive()?.let { time.stopEntry(it.id) }
                        time.getLatest()?.let { timerPrefs(context).edit().putString(KEY_TIMER_DISMISSED, it.id).apply() }
                    }
                }
                WidgetUpdater.updateAll(context)
            } finally { pending.finish() }
        }
    }

    companion object {
        const val ACTION_WEEK_DAY = "com.onlyflows.widget.WEEK_DAY"
        const val ACTION_TIMER_TOGGLE = "com.onlyflows.widget.TIMER_TOGGLE"
        const val ACTION_TIMER_STOP = "com.onlyflows.widget.TIMER_STOP"
        const val EXTRA_DAY = "extra_day"
    }
}

private const val KEY_TIMER_DISMISSED = "ofw_timer_dismissed"
private fun timerPrefs(context: Context) =
    context.applicationContext.getSharedPreferences("onlyflows_widget", Context.MODE_PRIVATE)

// ── Data ────────────────────────────────────────────────────────────────────

/** Settings each variant offers (read by WidgetConfigActivity). */
internal object OfwOptions {
    val todayVariants = setOf(Variant.TODAY_SIMPLE, Variant.TODAY_DETAILS, Variant.TODAY_AGENDA)
    val listVariants = setOf(Variant.LIST_COMPACT, Variant.LIST_DETAILS)
    /** Task rows: details toggle + date style. */
    val taskRows = todayVariants + listVariants + setOf(Variant.INBOX, Variant.UPCOMING, Variant.WEEK, Variant.PRIORITY, Variant.PROJECT, Variant.NEXT_TASK)
    /** Source = all tasks or one project/list. */
    val projectSource = setOf(Variant.UPCOMING, Variant.WEEK, Variant.PRIORITY, Variant.NEXT_TASK)
    val events = todayVariants + listVariants + setOf(Variant.UPCOMING, Variant.WEEK)
    val todayRanges = listOf("TODAY" to "Today", "TODAY_TOMORROW" to "Today & tomorrow")
    val upcomingRanges = listOf("WEEK" to "This week", "7D" to "Next 7 days", "MONTH" to "This month", "3M" to "Next 3 months", "ALL" to "Everything")
    fun ranges(v: Variant?) = when {
        v in todayVariants -> todayRanges
        v == Variant.UPCOMING || v in listVariants -> upcomingRanges
        else -> emptyList()
    }
    fun defaultRange(v: Variant) = if (v in todayVariants) "TODAY" else if (v == Variant.UPCOMING) "7D" else "ALL"
}

private object OfwData {
    private val hm = DateTimeFormatter.ofPattern("HH:mm")
    private val dm = DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())
    private val dayFmt = DateTimeFormatter.ofPattern("EEE d MMM", Locale.getDefault())
    private val sort = compareBy<Task>({ it.dueDate ?: LocalDate.MAX }, { it.dueTime }, { if (it.isStarred) 0 else 1 }, { it.sortOrder })
    private val tones = listOf(Tone.GREEN, Tone.PURPLE, Tone.BLUE, Tone.ORANGE)

    private class Ctx(val prefs: WidgetPrefs, val today: LocalDate, val projects: Map<String, String>, val tags: Map<String, String>)

    suspend fun state(context: Context, id: Int, variant: Variant): State {
        val c = (context.applicationContext as OnlyFlowsApp).container
        val prefs = WidgetPrefs(context, id)
        val dark = when (prefs.theme) {
            "DARK" -> true; "LIGHT" -> false
            else -> context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
        }
        val today = LocalDate.now()
        val tasks = c.taskRepository
        val projectList = c.projectRepository.observeAllProjectsAndLists().first()
        val projects = projectList.associate { it.id to it.title }
        val x = Ctx(prefs, today, projects, c.tagRepository.observeAll().first().associate { it.id to it.name })
        val range = prefs.range.ifEmpty { OfwOptions.defaultRange(variant) }
        val showEvents = variant in OfwOptions.events && prefs.showEvents
        val open = openPI(context, id, null)
        val template = PendingIntent.getActivity(context, "ofw-row-$id".hashCode(),
            Intent(context, WidgetClickActivity::class.java), PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val sourceId = prefs.filterId.takeIf { prefs.filterType == "PROJECT" && it.isNotEmpty() }
        fun Task.inSource() = sourceId == null || projectId == sourceId
        val base = State(title = "", dark = dark, headerAction = open, collectionTemplate = template,
            settingsAction = configPI(context, id, variant == Variant.COUNTDOWN),
            detail = if (variant in OfwOptions.taskRows) prefs.details(variant.detail) else null,
            textScale = prefs.textScale)

        return when (variant) {
            Variant.TODAY_SIMPLE, Variant.TODAY_DETAILS, Variant.TODAY_AGENDA -> {
                val overdue = tasks.observeOverdue().first().active().distinctBy { it.id }.sortedWith(sort)
                val overdueIds = overdue.mapTo(HashSet()) { it.id }
                val todays = tasks.observeToday().first().active().distinctBy { it.id }.filterNot { it.id in overdueIds }
                val evening = todays.filter { it.scheduledGroup == TaskGroup.THIS_EVENING }
                val daytime = todays - evening.toSet()
                val done = tasks.observeTodayCompleted().first().distinctBy { it.id }
                val tomorrow = today.plusDays(1)
                val withTomorrow = range == "TODAY_TOMORROW"
                val ev = if (showEvents) events(context, today, if (withTomorrow) tomorrow else today) else emptyList()
                val rows = mutableListOf<Row>()
                fun section(key: String, label: String, tone: Tone, items: List<Row>, count: Int) {
                    if (items.isEmpty()) return
                    rows += Row.Section("group:$key", label, count.toString(), tone); rows += items
                }
                section("overdue", "Overdue", Tone.RED, overdue.map { x.taskRow(it, Tone.RED) }, overdue.size)
                val evToday = ev.filter { it.first == today }.map { it.second }
                section("today", "Today", Tone.BLUE, x.dayRows(daytime, evToday), daytime.size + evToday.size)
                section("evening", "This Evening", Tone.PURPLE, x.dayRows(evening, emptyList()), evening.size)
                if (withTomorrow) {
                    val tmTasks = tasks.observeUpcoming().first().active().filter { it.dueDate == tomorrow }
                    val evTm = ev.filter { it.first == tomorrow }.map { it.second }
                    section("tomorrow", "Tomorrow", Tone.ORANGE, x.dayRows(tmTasks, evTm), tmTasks.size + evTm.size)
                }
                val left = overdue.size + todays.size; val total = left + done.size
                base.copy(title = if (withTomorrow) "Today & Tomorrow" else "Today",
                    headerMeta = today.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)),
                    primary = "$left left", secondary = "${done.size} / $total done", badge = if (overdue.isEmpty()) "" else "${overdue.size} overdue",
                    footer = "$left remaining", footerEnd = "${done.size} / $total done",
                    progress = if (total == 0) 100 else done.size * 100 / total, ringLabel = "${done.size}/$total",
                    rows = rows, addAction = addPI(context, id, "TODAY", ""))
            }
            Variant.LIST_COMPACT, Variant.LIST_DETAILS -> {
                val (type, fid) = prefs.filterType to prefs.filterId
                var list = when (type) {
                    "TODAY" -> tasks.observeToday(); "ANYTIME" -> tasks.observeAnytime(); "INBOX" -> tasks.observeInbox()
                    "UPCOMING" -> tasks.observeUpcoming(); "SOMEDAY" -> tasks.observeSomeday()
                    "PROJECT" -> tasks.observeByProject(fid); else -> tasks.observeAll()
                }.first().active().distinctBy { it.id }
                // The time window applies to dated views; Anytime/Someday/Inbox have no dates to cut on.
                val end = rangeEnd(range, today)
                if (type == "UPCOMING" && end != null) list = list.filter { it.dueDate == null || it.dueDate <= end }
                val ev = when {
                    !showEvents -> emptyList()
                    type == "TODAY" -> events(context, today, today)
                    type == "UPCOMING" -> events(context, today, end ?: today.plusDays(365))
                    else -> emptyList()
                }
                val title = when (type) {
                    "TODAY" -> "Today"; "ANYTIME" -> "Anytime"; "INBOX" -> "Inbox"; "UPCOMING" -> "Upcoming"
                    "SOMEDAY" -> "Someday"; "PROJECT" -> projects[fid] ?: "List"; else -> "All tasks"
                }
                base.copy(title = title, rows = x.mixed(list, ev), footer = "${list.size} remaining",
                    footerEnd = if (type == "UPCOMING") rangeLabel(range) else "",
                    headerAction = if (type == "PROJECT") openPI(context, id, Screen.ProjectDetail.createRoute(fid)) else open,
                    addAction = addPI(context, id, type, fid))
            }
            Variant.INBOX -> {
                val list = tasks.observeInbox().first().active().sortedWith(sort)
                base.copy(title = "Inbox", rows = list.map { x.taskRow(it) }, footer = "${list.size} to organize",
                    addAction = addPI(context, id, "INBOX", ""))
            }
            Variant.UPCOMING -> {
                val end = rangeEnd(range, today)
                val list = tasks.observeUpcoming().first().active()
                    .filter { it.dueDate!! > today && (end == null || it.dueDate <= end) && it.inSource() }
                val ev = if (showEvents && sourceId == null) events(context, today.plusDays(1), end ?: today.plusDays(365)) else emptyList()
                val days = (list.map { it.dueDate!! } + ev.map { it.first }).distinct().sorted()
                val rows = days.flatMap { d ->
                    val ts = list.filter { it.dueDate == d }; val es = ev.filter { it.first == d }.map { it.second }
                    listOf(Row.Section("day:$d", x.dayTitle(d), (ts.size + es.size).toString(), Tone.RED)) + x.dayRows(ts, es)
                }
                base.copy(title = sourceId?.let { projects[it] } ?: "Upcoming", headerMeta = rangeLabel(range), rows = rows,
                    empty = "Nothing ${rangeLabel(range).lowercase()}")
            }
            Variant.WEEK -> {
                val monday = today.with(DayOfWeek.MONDAY)
                val week = (0L..6L).map { monday.plusDays(it) }
                val selected = LocalDate.ofEpochDay(prefs.weekDay).takeIf { prefs.weekDay >= 0 && it in week } ?: today
                val byDay = tasks.observeUpcoming().first().active().filter { it.dueDate in week && it.inSource() }.groupBy { it.dueDate!! }
                val ev = if (showEvents && sourceId == null) events(context, monday, week.last()).groupBy({ it.first }, { it.second }) else emptyMap()
                val days = week.map { d ->
                    IosWidgetRenderer.Day(d.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault()), d.dayOfMonth.toString(),
                        byDay[d].orEmpty().size + ev[d].orEmpty().size, d == selected,
                        PendingIntent.getBroadcast(context, "ofw-week-$id-${d.dayOfWeek}".hashCode(),
                            Intent(context, OfwActionReceiver::class.java).setAction(OfwActionReceiver.ACTION_WEEK_DAY)
                                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id).putExtra(OfwActionReceiver.EXTRA_DAY, d.toEpochDay()),
                            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))
                }
                base.copy(title = sourceId?.let { projects[it] } ?: "This week", headerMeta = "${monday.dayOfMonth}–${week.last().format(dm)}",
                    days = days, rows = x.dayRows(byDay[selected].orEmpty(), ev[selected].orEmpty()), empty = "Nothing planned")
            }
            Variant.PRIORITY -> {
                val levels = if (prefs.priorities == "HIGH") setOf(TaskPriority.HIGH) else setOf(TaskPriority.HIGH, TaskPriority.MEDIUM)
                val list = tasks.observeAll().first().active().filter { it.priority in levels && it.inSource() }
                    .sortedWith(compareBy<Task> { if (it.priority == TaskPriority.HIGH) 0 else 1 }.then(sort))
                base.copy(title = sourceId?.let { "Priority · ${projects[it]}" } ?: "Priority", headerMeta = list.size.toString(),
                    rows = list.map { x.taskRow(it, if (it.priority == TaskPriority.HIGH) Tone.RED else Tone.ORANGE) }, empty = "No priority tasks")
            }
            Variant.NEXT_TASK -> {
                val next = (tasks.observeOverdue().first() + tasks.observeToday().first()).active().filter { it.inSource() }.distinctBy { it.id }.minWithOrNull(sort)
                    ?: tasks.observeUpcoming().first().active().filter { it.inSource() }.minWithOrNull(sort)
                    ?: sourceId?.let { sid -> tasks.observeByProject(sid).first().active().minByOrNull { it.sortOrder } }
                if (next == null) base.copy(title = "Up next", primary = "Nothing next", secondary = "All clear")
                else base.copy(title = "Up next", primary = next.title,
                    secondary = listOf(x.trailing(next), x.meta(next)).filter { it.isNotEmpty() }.joinToString(" · "),
                    headerAction = clickPI(context, "ofw-next-open-$id", Intent(WidgetClickActivity.OPEN_TASK).putExtra(WidgetClickActivity.EXTRA_TASK_ID, next.id)),
                    mainAction = clickPI(context, "ofw-next-done-$id", Intent(WidgetClickActivity.COMPLETE_TASK)
                        .putExtra(WidgetClickActivity.EXTRA_TASK_ID, next.id).putExtra(WidgetClickActivity.EXTRA_COMPLETED, true)))
            }
            Variant.PROJECT -> {
                val project = projectList.firstOrNull { prefs.filterType == "PROJECT" && it.id == prefs.filterId }
                    ?: return base.copy(title = "Project", empty = "Pick a project with ⚙", headerAction = configPI(context, id))
                val all = tasks.observeByProject(project.id).first()
                val done = all.count { it.isCompleted }
                val pct = if (all.isEmpty()) 0 else done * 100 / all.size
                base.copy(title = project.title, headerMeta = project.dueDate?.let { "Due " + x.dateText(it) } ?: "",
                    primary = "$done / ${all.size} tasks", progress = pct, ringLabel = "$pct%",
                    rows = all.active().sortedBy { it.sortOrder }.map { x.taskRow(it) },
                    headerAction = openPI(context, id, Screen.ProjectDetail.createRoute(project.id)))
            }
            Variant.GOALS -> {
                val goals = c.goalRepository.observeActive().first()
                var reached = 0
                val rows = goals.mapIndexed { i, g ->
                    // Read-only view of an expired period: the app resets it on next open.
                    val count = if (g.frequency != GoalFrequency.ONCE && g.periodStart != currentPeriodStart(g.frequency, today)) 0 else g.currentCount
                    val target = g.targetCount.coerceAtLeast(1)
                    val ok = g.isCompleted || count >= target
                    if (ok) reached++
                    Row.Goal("goal:${g.id}", "${g.emoji} ${g.title}".trim(),
                        if (ok) "Goal reached" else "$count of $target" + period(g.frequency) + (g.deadline?.let { " · " + x.dateText(it) } ?: ""),
                        if (ok) 100 else count * 100 / target, if (ok) "✓" else "$count/$target",
                        if (ok) Tone.GREEN else tones[i % tones.size],
                        Intent(WidgetClickActivity.OPEN_ROUTE).putExtra(MainActivity.EXTRA_ROUTE, Screen.GoalDetail.createRoute(g.id)))
                }
                base.copy(title = "Goals", headerMeta = "$reached / ${goals.size} reached", rows = rows, empty = "No goals yet",
                    headerAction = openPI(context, id, Screen.Goals.route))
            }
            Variant.TIMER -> timer(context, id, base, today, projects)
            Variant.COUNTDOWN -> {
                if (prefs.trackerId.isEmpty()) return base.copy(title = "Countdown", primary = "–", secondary = "Pick a date with ⚙", headerAction = configPI(context, id, true))
                val cd = computeCountdown(context, prefs.trackerId)
                base.copy(title = "Countdown", secondary = cd.title,
                    primary = when { cd.days == 0L -> "Today"; cd.unit == "days ago" -> "${cd.days} days ago"; else -> "${cd.days} days" },
                    footer = cd.date?.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)) ?: "")
            }
            Variant.QUICK_CAPTURE -> {
                fun dest(key: String, title: String, icon: Int, type: String, fid: String, tone: Tone) = Row.Link(key, title, "+", icon, tone,
                    Intent(WidgetClickActivity.QUICK_ADD).putExtra(WidgetQuickAddActivity.EXTRA_FILTER_TYPE, type).putExtra(WidgetQuickAddActivity.EXTRA_FILTER_ID, fid))
                val rows = listOf(dest("today", "Today", R.drawable.ofw_sun, "TODAY", "", Tone.BLUE), dest("inbox", "Inbox", R.drawable.ofw_inbox, "INBOX", "", Tone.BLUE)) +
                    projectList.filter { it.type != ProjectType.NOTE }.mapIndexed { i, p ->
                        dest("p:${p.id}", p.title, if (p.type == ProjectType.LIST) R.drawable.ofw_list else R.drawable.ofw_folder, "PROJECT", p.id, tones[i % tones.size])
                    }
                base.copy(title = "Quick add", rows = rows)
            }
            Variant.LIST_OVERVIEW -> {
                val remaining = tasks.observeAllProjectProgress().first().associate { it.projectId to it.total - it.completed }
                val lists = projectList.filter { it.type != ProjectType.NOTE }
                base.copy(title = "My lists", headerMeta = "${lists.size} lists", rows = lists.mapIndexed { i, p ->
                    Row.Link("p:${p.id}", p.title, (remaining[p.id] ?: 0).toString(),
                        if (p.type == ProjectType.LIST) R.drawable.ofw_list else R.drawable.ofw_folder, tones[i % tones.size],
                        Intent(WidgetClickActivity.OPEN_ROUTE).putExtra(MainActivity.EXTRA_ROUTE, Screen.ProjectDetail.createRoute(p.id)))
                }, empty = "No lists yet")
            }
        }
    }

    // ── Time windows ──

    /** Inclusive last day of a range; null = no limit. */
    fun rangeEnd(range: String, today: LocalDate): LocalDate? = when (range) {
        "TODAY" -> today; "TODAY_TOMORROW" -> today.plusDays(1)
        "WEEK" -> today.with(DayOfWeek.SUNDAY); "7D" -> today.plusDays(7)
        "MONTH" -> today.withDayOfMonth(today.lengthOfMonth()); "3M" -> today.plusMonths(3)
        else -> null
    }

    fun rangeLabel(range: String) = (OfwOptions.todayRanges + OfwOptions.upcomingRanges).firstOrNull { it.first == range }?.second ?: "Everything"

    // ── Calendar events (same source and filters as the classic widget) ──

    private suspend fun events(context: Context, from: LocalDate, to: LocalDate): List<Pair<LocalDate, AgendaEvent>> {
        val repo = CalendarRepository(context)
        if (!repo.hasPermission() || to < from) return emptyList()
        val disabled = CalendarPreferences(context).disabledCalendarIds.first()
        return repo.getEventsForDateRange(from, to, disabled)
            .flatMap { (d, list) -> list.map { d to it } }
            .filter { it.first in from..to }
            .distinctBy { "${it.first}:${it.second.id}" }
    }

    // ── Rows ──

    private fun Ctx.dateText(d: LocalDate): String {
        if (prefs.dateStyle != "COUNTDOWN") return d.format(dm)
        val n = ChronoUnit.DAYS.between(today, d)
        return when { n == 0L -> "Today"; n == 1L -> "Tomorrow"; n == -1L -> "Yesterday"; n > 0 -> "in ${n}d"; else -> "${-n}d late" }
    }

    private fun Ctx.dayTitle(d: LocalDate): String =
        if (prefs.dateStyle == "COUNTDOWN") "${dateText(d)} · ${d.format(dayFmt)}" else d.format(dayFmt)

    private fun Ctx.trailing(t: Task): String = when (val d = t.dueDate) {
        null -> ""
        today -> t.dueTime?.format(hm) ?: ""
        else -> dateText(d) + (t.dueTime?.let { " " + it.format(hm) } ?: "")
    }

    /** Who/what, like the classic widget: project · #tags · ★⚑≡☑↻🔔📎🔒. */
    private fun Ctx.meta(t: Task): String = listOfNotNull(
        projects[t.projectId],
        t.tagIds.mapNotNull { tags[it] }.takeIf { it.isNotEmpty() }?.joinToString(" ") { "#$it" },
        buildString {
            if (t.isStarred) append("★"); if (t.priority != TaskPriority.NONE) append("⚑")
            if (t.hasNote || t.note.isNotBlank()) append("≡"); if (t.hasChecklist) append("☑")
            if (t.recurrence != null) append("↻"); if (t.hasReminders) append("🔔")
            if (t.hasAttachments) append("📎"); if (t.dependsOnTaskId != null) append("🔒")
        }.ifEmpty { null },
    ).joinToString(" · ")

    private fun Ctx.taskRow(t: Task, tone: Tone? = null, trail: String = trailing(t)) = Row.Task(
        key = "task:${t.id}", title = t.title, meta = meta(t), trailing = trail, completed = t.isCompleted,
        tone = tone ?: if (!t.isCompleted && t.dueDate?.isBefore(today) == true) Tone.RED else Tone.NORMAL,
        open = Intent(WidgetClickActivity.OPEN_TASK).putExtra(WidgetClickActivity.EXTRA_TASK_ID, t.id),
        toggle = Intent(WidgetClickActivity.COMPLETE_TASK).putExtra(WidgetClickActivity.EXTRA_TASK_ID, t.id)
            .putExtra(WidgetClickActivity.EXTRA_COMPLETED, !t.isCompleted),
    )

    private fun Ctx.eventRow(e: AgendaEvent, trailing: String) = Row.Task(
        key = "evt:${e.id}:${e.startMillis}", title = e.title, trailing = trailing, tone = Tone.BLUE, event = true,
        open = Intent(WidgetClickActivity.OPEN_EVENT).putExtra(WidgetClickActivity.EXTRA_EVENT_ID, e.id),
    )

    /** One day: events and tasks interleaved by time (all-day events first, untimed tasks last). */
    private fun Ctx.dayRows(ts: List<Task>, evs: List<AgendaEvent>): List<Row> =
        (evs.map { (if (it.isAllDay) LocalTime.MIN else eventSortKey(it).toLocalTime()) to eventRow(it, it.time ?: "All day") } +
            ts.sortedWith(sort).map { t -> (t.dueTime ?: LocalTime.MAX) to taskRow(t, trail = if (t.dueDate != null && t.dueDate < today) trailing(t) else t.dueTime?.format(hm) ?: "") })
            .sortedBy { it.first }.map { it.second }

    /** Several days in one flat list: chronological, undated tasks last. */
    private fun Ctx.mixed(ts: List<Task>, evs: List<Pair<LocalDate, AgendaEvent>>): List<Row> =
        (ts.map { t -> t.dueDate?.atTime(t.dueTime ?: LocalTime.MAX) to taskRow(t) } +
            evs.map { (d, e) -> eventSortKey(e) to eventRow(e, listOfNotNull(if (d != today) dateText(d) else null, e.time ?: "All day").joinToString(" · ")) })
            .sortedWith(compareBy(nullsLast()) { it.first }).map { it.second }

    private suspend fun timer(context: Context, id: Int, base: State, today: LocalDate, projects: Map<String, String>): State {
        val c = (context.applicationContext as OnlyFlowsApp).container
        val time = c.timeEntryRepository
        val now = LocalDateTime.now()
        val dayStart = today.atStartOfDay()
        val todayMs = time.getSince(dayStart).sumOf {
            Duration.between(maxOf(it.startedAt, dayStart), it.endedAt ?: now).toMillis().coerceAtLeast(0)
        }
        val idle = base.copy(title = "Time tracking", secondary = "Start a timer from a task", timer = IosWidgetRenderer.Timer(0, false),
            footer = "Today total", footerEnd = fmt(todayMs))
        val active = time.getAnyActive()
        // Paused = last entry stopped from the widget's pause (not its stop) or from the app.
        val entry = active ?: time.getLatest()?.takeIf { it.id != timerPrefs(context).getString(KEY_TIMER_DISMISSED, null) } ?: return idle
        val task = c.taskRepository.observeById(entry.taskId).first() ?: return idle
        val totalMs = time.getTotalCompletedSeconds(task.id) * 1000 +
            (active?.let { Duration.between(it.startedAt, now).toMillis() } ?: 0)
        fun action(name: String) = PendingIntent.getBroadcast(context, "ofw-$name-$id".hashCode(),
            Intent(context, OfwActionReceiver::class.java).setAction(name).putExtra(WidgetClickActivity.EXTRA_TASK_ID, task.id),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        return idle.copy(headerMeta = if (active != null) "Running" else "Paused",
            secondary = listOfNotNull(task.title, projects[task.projectId]).joinToString(" · "),
            timer = IosWidgetRenderer.Timer(totalMs, active != null, active == null),
            pauseAction = action(OfwActionReceiver.ACTION_TIMER_TOGGLE), stopAction = action(OfwActionReceiver.ACTION_TIMER_STOP),
            headerAction = clickPI(context, "ofw-timer-open-$id", Intent(WidgetClickActivity.OPEN_TASK).putExtra(WidgetClickActivity.EXTRA_TASK_ID, task.id)))
    }

    private fun period(f: GoalFrequency) = when (f) {
        GoalFrequency.ONCE -> ""; GoalFrequency.DAILY -> " · today"; GoalFrequency.WEEKLY -> " · this week"
        GoalFrequency.MONTHLY -> " · this month"; GoalFrequency.YEARLY -> " · this year"
    }

    private fun fmt(ms: Long): String { val m = ms / 60000; return if (m >= 60) "${m / 60}h ${m % 60}m" else "${m}m" }

    private fun List<Task>.active() = filter { !it.isCompleted && !it.isArchived }

    private fun openPI(context: Context, id: Int, route: String?): PendingIntent = PendingIntent.getActivity(context,
        "ofw-open-$id-$route".hashCode(),
        Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            .apply { route?.let { putExtra(MainActivity.EXTRA_ROUTE, it) } },
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

    /** Explicit, immutable intent to the non-exported click dispatcher (fixed buttons, not list rows). */
    private fun clickPI(context: Context, key: String, intent: Intent): PendingIntent = PendingIntent.getActivity(context,
        key.hashCode(), intent.setClass(context, WidgetClickActivity::class.java),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

    private fun addPI(context: Context, id: Int, type: String, fid: String): PendingIntent = PendingIntent.getActivity(context,
        "ofw-add-$id".hashCode(),
        Intent(context, WidgetQuickAddActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            .putExtra(WidgetQuickAddActivity.EXTRA_FILTER_TYPE, type).putExtra(WidgetQuickAddActivity.EXTRA_FILTER_ID, fid),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

    private fun configPI(context: Context, id: Int, countdown: Boolean = false): PendingIntent = PendingIntent.getActivity(context,
        "ofw-config-$id".hashCode(),
        Intent(context, if (countdown) CountdownWidgetConfigActivity::class.java else WidgetConfigActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
}
