package com.onlyflows.ui.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.SystemClock
import android.text.SpannableString
import android.text.style.StrikethroughSpan
import android.view.View
import android.widget.RemoteViews
import androidx.core.widget.RemoteViewsCompat
import androidx.core.widget.RemoteViewsCompat.RemoteCollectionItems
import com.onlyflows.R

/** UI-only renderer. Supply real repository state and explicit PendingIntents from the provider. */
object IosWidgetRenderer {
    enum class Variant(val layout: Int, val collection: Boolean = true, val detail: Boolean = false) {
        TODAY_SIMPLE(R.layout.ofw_today_simple),
        TODAY_DETAILS(R.layout.ofw_today_details, detail = true),
        TODAY_AGENDA(R.layout.ofw_today_agenda, detail = true),
        LIST_COMPACT(R.layout.ofw_list_compact), LIST_DETAILS(R.layout.ofw_list_details, detail = true),
        LIST_OVERVIEW(R.layout.ofw_list_overview), INBOX(R.layout.ofw_inbox), UPCOMING(R.layout.ofw_upcoming),
        WEEK(R.layout.ofw_week), PRIORITY(R.layout.ofw_priority), NEXT_TASK(R.layout.ofw_next_task, false),
        PROJECT(R.layout.ofw_project), GOALS(R.layout.ofw_goals), TIMER(R.layout.ofw_timer, false),
        COUNTDOWN(R.layout.ofw_countdown, false), QUICK_CAPTURE(R.layout.ofw_quick_capture)
    }
    enum class Tone { NORMAL, BLUE, RED, ORANGE, GREEN, PURPLE }
    sealed interface Row {
        val key: String
        data class Task(override val key: String, val title: String, val meta: String = "", val trailing: String = "",
            val completed: Boolean = false, val tone: Tone = Tone.NORMAL, val open: Intent? = null,
            val toggle: Intent? = null, val event: Boolean = false) : Row
        data class Section(override val key: String, val title: String, val count: String = "", val tone: Tone = Tone.BLUE) : Row
        data class Link(override val key: String, val title: String, val trailing: String = "", val icon: Int = R.drawable.ofw_list,
            val tone: Tone = Tone.BLUE, val open: Intent? = null) : Row
        data class Goal(override val key: String, val title: String, val meta: String, val progress: Int,
            val ringLabel: String, val tone: Tone = Tone.GREEN, val open: Intent? = null) : Row
    }
    data class Day(val label: String, val date: String, val count: Int, val selected: Boolean, val open: PendingIntent? = null)
    data class Timer(val elapsedMs: Long, val running: Boolean, val paused: Boolean = false)
    data class State(
        val title: String, val dark: Boolean = false, val headerMeta: String = "", val primary: String = "",
        val secondary: String = "", val badge: String = "", val footer: String = "", val footerEnd: String = "",
        val progress: Int = 0, val ringLabel: String = "", val rows: List<Row> = emptyList(),
        val days: List<Day> = emptyList(), val timer: Timer? = null, val empty: String = "All clear",
        val headerAction: PendingIntent? = null, val addAction: PendingIntent? = null,
        val collectionTemplate: PendingIntent? = null, val mainAction: PendingIntent? = null,
        val pauseAction: PendingIntent? = null, val stopAction: PendingIntent? = null,
        val mainActionText: String = "Mark done",
        /** Opens this widget's settings (gear). */
        val settingsAction: PendingIntent? = null,
        /** Detailed rows (meta line) or compact; null = the variant's default. */
        val detail: Boolean? = null,
        /** Multiplies every text size of the layout (user setting). */
        val textScale: Float = 1f,
    )
    private class Palette(val dark: Boolean) {
        private fun c(light: String, night: String) = Color.parseColor(if (dark) night else light)
        val ink = c("#1C1C1E", "#F5F5F7"); val sub = c("#68686F", "#A1A1AA")
        val line = c("#E8E8ED", "#3A3A3E"); val faint = c("#AAAAB1", "#777780")
        val blue = c("#007AFF", "#64AAFF"); val red = c("#D92D26", "#FF6961")
        val orange = c("#B86B00", "#FFBD5B"); val green = c("#248A3D", "#62D681")
        val purple = c("#8E58D8", "#BF9AF7")
        val surface = if (dark) R.drawable.ofw_surface_dark else R.drawable.ofw_surface_light
        val tint = if (dark) R.drawable.ofw_tint_dark else R.drawable.ofw_tint_light
        fun color(t: Tone) = when(t) { Tone.NORMAL -> ink; Tone.BLUE -> blue; Tone.RED -> red; Tone.ORANGE -> orange; Tone.GREEN -> green; Tone.PURPLE -> purple }
    }
    private val addVariants = setOf(Variant.TODAY_SIMPLE, Variant.TODAY_DETAILS, Variant.TODAY_AGENDA, Variant.LIST_COMPACT, Variant.LIST_DETAILS, Variant.INBOX)
    private val headerMetaVariants = setOf(Variant.TODAY_DETAILS, Variant.TODAY_AGENDA, Variant.LIST_OVERVIEW, Variant.UPCOMING, Variant.WEEK, Variant.PRIORITY, Variant.PROJECT, Variant.GOALS, Variant.TIMER)
    private val footVariants = addVariants + setOf(Variant.TIMER, Variant.COUNTDOWN)
    private val progressVariants = setOf(Variant.TODAY_SIMPLE, Variant.TODAY_DETAILS, Variant.TODAY_AGENDA, Variant.PROJECT)
    private fun RemoteViews.label(id: Int, value: String, color: Int) { setTextViewText(id, value); setTextColor(id, color) }
    private fun RemoteViews.click(id: Int, pi: PendingIntent?) { if (pi != null) setOnClickPendingIntent(id, pi) }
    private fun RemoteViews.fill(id: Int, intent: Intent?) { if (intent != null) setOnClickFillInIntent(id, intent) }
    private fun RemoteViews.tint(id: Int, color: Int) { setInt(id, "setColorFilter", color) }
    private fun RemoteViews.bg(id: Int, drawable: Int) { setInt(id, "setBackgroundResource", drawable) }
    private fun RemoteViews.size(id: Int, sp: Float, scale: Float) { if (scale != 1f) setTextViewTextSize(id, android.util.TypedValue.COMPLEX_UNIT_SP, sp * scale) }
    private fun RemoteViews.show(id: Int, visible: Boolean) { setViewVisibility(id, if (visible) View.VISIBLE else View.GONE) }

    fun build(context: Context, appWidgetId: Int, variant: Variant, state: State): RemoteViews {
        val p = Palette(state.dark)
        val k = state.textScale
        val rv = RemoteViews(context.packageName, variant.layout).apply {
            // Base sizes mirror the ofw_* layouts; only applied when the user picked a non-default scale.
            size(R.id.ofw_title, 14f, k)
            if (variant in headerMetaVariants) size(R.id.ofw_header_meta, 10f, k)
            if (variant in footVariants) { size(R.id.ofw_footer, 10f, k); size(R.id.ofw_footer_end, 10f, k) }
            if (variant.collection) size(R.id.ofw_empty, 12f, k)
            when (variant) {
                Variant.TODAY_AGENDA -> { size(R.id.ofw_primary, 14f, k); size(R.id.ofw_secondary, 11f, k); size(R.id.ofw_badge, 11f, k) }
                Variant.PROJECT -> size(R.id.ofw_primary, 14f, k)
                Variant.NEXT_TASK -> { size(R.id.ofw_primary, 21f, k); size(R.id.ofw_secondary, 11f, k); size(R.id.ofw_main_action, 12f, k) }
                Variant.COUNTDOWN -> { size(R.id.ofw_primary, 36f, k); size(R.id.ofw_secondary, 13f, k) }
                Variant.TIMER -> { size(R.id.ofw_chronometer, 32f, k); size(R.id.ofw_timer_fixed, 32f, k); size(R.id.ofw_secondary, 11f, k) }
                else -> Unit
            }
            bg(R.id.ofw_root, p.surface); label(R.id.ofw_title, state.title, p.ink)
            tint(R.id.ofw_icon, when(variant) { Variant.UPCOMING, Variant.WEEK -> p.red; Variant.PRIORITY -> p.orange; Variant.GOALS -> p.green; Variant.COUNTDOWN -> p.purple; else -> p.blue })
            click(R.id.ofw_title, state.headerAction); click(R.id.ofw_icon, state.headerAction)
            tint(R.id.ofw_settings, p.sub); click(R.id.ofw_settings, state.settingsAction); show(R.id.ofw_settings, state.settingsAction != null)
            if (variant in headerMetaVariants) { label(R.id.ofw_header_meta, state.headerMeta, p.sub); show(R.id.ofw_header_meta, state.headerMeta.isNotBlank()) }
            if (variant in addVariants) { bg(R.id.ofw_add, p.tint); tint(R.id.ofw_add, p.blue); click(R.id.ofw_add, state.addAction); show(R.id.ofw_add, state.addAction != null) }
            if (variant in footVariants) { label(R.id.ofw_footer, state.footer, p.sub); label(R.id.ofw_footer_end, state.footerEnd, p.sub) }
            if (variant in progressVariants) setProgressBar(R.id.ofw_progress, 100, state.progress.coerceIn(0, 100), false)
            when(variant) {
                Variant.TODAY_AGENDA, Variant.PROJECT -> {
                    label(R.id.ofw_primary, state.primary, p.ink)
                    setImageViewBitmap(R.id.ofw_ring, ring(context, state.progress, state.ringLabel, p.blue, p, 48))
                    if (variant == Variant.TODAY_AGENDA) { label(R.id.ofw_secondary, state.secondary, p.sub); label(R.id.ofw_badge, state.badge, p.red); show(R.id.ofw_badge, state.badge.isNotBlank()) }
                }
                Variant.WEEK -> {
                    val cells = intArrayOf(R.id.ofw_day_cell_0,R.id.ofw_day_cell_1,R.id.ofw_day_cell_2,R.id.ofw_day_cell_3,R.id.ofw_day_cell_4,R.id.ofw_day_cell_5,R.id.ofw_day_cell_6)
                    val labels = intArrayOf(R.id.ofw_day_label_0,R.id.ofw_day_label_1,R.id.ofw_day_label_2,R.id.ofw_day_label_3,R.id.ofw_day_label_4,R.id.ofw_day_label_5,R.id.ofw_day_label_6)
                    val dates = intArrayOf(R.id.ofw_day_date_0,R.id.ofw_day_date_1,R.id.ofw_day_date_2,R.id.ofw_day_date_3,R.id.ofw_day_date_4,R.id.ofw_day_date_5,R.id.ofw_day_date_6)
                    val dots = intArrayOf(R.id.ofw_day_dot_0,R.id.ofw_day_dot_1,R.id.ofw_day_dot_2,R.id.ofw_day_dot_3,R.id.ofw_day_dot_4,R.id.ofw_day_dot_5,R.id.ofw_day_dot_6)
                    for(i in 0..6) { val d = state.days.getOrNull(i); show(cells[i], d != null); if (d == null) continue
                        label(labels[i], d.label, p.sub); label(dates[i], d.date, if(d.selected) Color.WHITE else p.ink)
                        size(labels[i], 10f, k); size(dates[i], 13f, k); size(dots[i], 9f, k)
                        bg(dates[i], if(d.selected) R.drawable.ofw_blue else android.R.color.transparent)
                        label(dots[i], "•".repeat(d.count.coerceIn(0,3)), p.blue); click(cells[i], d.open)
                    }
                }
                Variant.NEXT_TASK -> { label(R.id.ofw_primary, state.primary, p.ink); label(R.id.ofw_secondary, state.secondary, p.sub); label(R.id.ofw_main_action, state.mainActionText, Color.WHITE); show(R.id.ofw_main_action, state.mainAction != null); click(R.id.ofw_main_action, state.mainAction) }
                Variant.TIMER -> {
                    val timer = state.timer ?: Timer(0,false)
                    setTextColor(R.id.ofw_chronometer, p.ink)
                    // A running Chronometer ticks on the launcher without a per-second app update.
                    // For paused/stopped use a fixed text because setting a stopped base alone can show stale elapsed time.
                    setChronometer(R.id.ofw_chronometer, SystemClock.elapsedRealtime() - timer.elapsedMs.coerceAtLeast(0), null, timer.running)
                    show(R.id.ofw_chronometer, timer.running); show(R.id.ofw_timer_fixed, !timer.running); setTextColor(R.id.ofw_timer_fixed,p.ink)
                    if (!timer.running) { val s = timer.elapsedMs.coerceAtLeast(0)/1000; setTextViewText(R.id.ofw_timer_fixed, if(s >= 3600) "%d:%02d:%02d".format(s/3600,s/60%60,s%60) else "%02d:%02d".format(s/60,s%60)) }
                    label(R.id.ofw_secondary, state.secondary, p.sub)
                    bg(R.id.ofw_pause,p.tint); bg(R.id.ofw_stop,p.tint); tint(R.id.ofw_pause,p.blue); tint(R.id.ofw_stop,p.red)
                    setImageViewResource(R.id.ofw_pause, if(timer.running) R.drawable.ofw_pause else R.drawable.ofw_play)
                    show(R.id.ofw_pause,state.pauseAction != null); show(R.id.ofw_stop,state.stopAction != null)
                    click(R.id.ofw_pause,state.pauseAction); click(R.id.ofw_stop,state.stopAction)
                }
                Variant.COUNTDOWN -> { label(R.id.ofw_primary, state.primary, p.ink); label(R.id.ofw_secondary, state.secondary, p.ink) }
                else -> Unit
            }
            if (variant.collection) {
                label(R.id.ofw_empty, state.empty, p.sub); setEmptyView(R.id.ofw_list,R.id.ofw_empty)
                state.collectionTemplate?.let { setPendingIntentTemplate(R.id.ofw_list,it) }
            }
        }
        if (variant.collection) {
            val items = RemoteCollectionItems.Builder().setHasStableIds(true).setViewTypeCount(5)
            // No display-count truncation. Caller should keep parcel sizes within Android's limits.
            state.rows.forEach { row -> items.addItem(stableId(row.key), buildRow(context, row, state.detail ?: variant.detail, p, k)) }
            RemoteViewsCompat.setRemoteAdapter(context = context, remoteViews = rv, appWidgetId = appWidgetId, viewId = R.id.ofw_list, items = items.build())
        }
        return rv
    }
    fun update(context: Context, appWidgetId: Int, variant: Variant, state: State) {
        val mgr = AppWidgetManager.getInstance(context)
        mgr.updateAppWidget(appWidgetId, build(context, appWidgetId, variant, state))
        if (variant.collection) mgr.notifyAppWidgetViewDataChanged(appWidgetId, R.id.ofw_list)
    }
    private fun stableId(key: String): Long = key.fold(1125899906842597L) { acc, ch -> acc * 31 + ch.code }
    private fun buildRow(context: Context, row: Row, detail: Boolean, p: Palette, k: Float): RemoteViews = when(row) {
        is Row.Task -> RemoteViews(context.packageName, if(detail) R.layout.ofw_row_task_detail else R.layout.ofw_row_task).apply {
            // setPaintFlags is not a RemotableViewMethod (launcher shows "Can't load widget"); a span is.
            setTextViewText(R.id.ofw_row_title, if (row.completed) SpannableString(row.title).apply { setSpan(StrikethroughSpan(), 0, length, 0) } else row.title)
            setTextColor(R.id.ofw_row_title, if(row.completed) p.faint else p.ink)
            label(R.id.ofw_row_trailing,row.trailing,if(row.tone == Tone.NORMAL) p.sub else p.color(row.tone)); show(R.id.ofw_row_trailing,row.trailing.isNotBlank())
            if(detail) { label(R.id.ofw_row_meta,row.meta,p.sub); show(R.id.ofw_row_meta,row.meta.isNotBlank()) }
            setImageViewResource(R.id.ofw_check, when { row.event -> R.drawable.ofw_event; row.completed -> R.drawable.ofw_checked; else -> R.drawable.ofw_unchecked })
            tint(R.id.ofw_check, when { row.completed -> p.blue; row.tone == Tone.NORMAL -> p.faint; else -> p.color(row.tone) })
            fill(R.id.ofw_row,row.open); fill(R.id.ofw_check,row.toggle ?: row.open)
            size(R.id.ofw_row_title, 12f, k); size(R.id.ofw_row_trailing, 10f, k); if (detail) size(R.id.ofw_row_meta, 10f, k)
        }
        is Row.Section -> RemoteViews(context.packageName,R.layout.ofw_row_section).apply { label(R.id.ofw_row_title,row.title,p.color(row.tone)); label(R.id.ofw_row_trailing,row.count,p.sub); size(R.id.ofw_row_title, 11f, k); size(R.id.ofw_row_trailing, 10f, k) }
        is Row.Link -> RemoteViews(context.packageName,R.layout.ofw_row_link).apply { label(R.id.ofw_row_title,row.title,p.ink); label(R.id.ofw_row_trailing,row.trailing,p.sub); setImageViewResource(R.id.ofw_row_icon,row.icon); tint(R.id.ofw_row_icon,p.color(row.tone)); fill(R.id.ofw_row,row.open); size(R.id.ofw_row_title, 12f, k); size(R.id.ofw_row_trailing, 12f, k) }
        is Row.Goal -> RemoteViews(context.packageName,R.layout.ofw_row_goal).apply { label(R.id.ofw_row_title,row.title,p.ink); label(R.id.ofw_row_meta,row.meta,p.sub); setImageViewBitmap(R.id.ofw_row_ring,ring(context,row.progress,row.ringLabel,p.color(row.tone),p,34)); fill(R.id.ofw_row,row.open); size(R.id.ofw_row_title, 12f, k); size(R.id.ofw_row_meta, 10f, k) }
    }
    private fun ring(context: Context, progress: Int, label: String, color: Int, p: Palette, sizeDp: Int): Bitmap {
        val density = context.resources.displayMetrics.density
        // Cap bitmap density to keep collection Binder payloads small.
        val size = (sizeDp * density.coerceAtMost(2f)).toInt().coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(size,size,Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap); val s = size.toFloat(); val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.style = Paint.Style.STROKE; paint.strokeWidth = s*0.1f; paint.strokeCap = Paint.Cap.ROUND
        val inset = paint.strokeWidth/2 + 1; val bounds = RectF(inset,inset,s-inset,s-inset)
        paint.color = p.line; canvas.drawArc(bounds,0f,360f,false,paint)
        paint.color = color; canvas.drawArc(bounds,-90f,progress.coerceIn(0,100)*3.6f,false,paint)
        paint.style = Paint.Style.FILL; paint.color = p.ink; paint.textAlign = Paint.Align.CENTER; paint.typeface = Typeface.create("sans-serif-medium",Typeface.NORMAL); paint.textSize = s*0.25f
        canvas.drawText(label,s/2,s/2-(paint.ascent()+paint.descent())/2,paint)
        return bitmap
    }
}
