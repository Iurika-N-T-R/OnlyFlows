package com.onlyflows.ui.widget

import android.content.Context

/** Per-widget settings keyed by appWidgetId (synchronous SharedPreferences — read inside RemoteViews build). */
class WidgetPrefs(context: Context, private val widgetId: Int) {
    private val sp = context.applicationContext.getSharedPreferences("onlyflows_widget", Context.MODE_PRIVATE)
    private fun k(name: String) = "${name}_$widgetId"

    var filterType: String
        get() = sp.getString(k("filter_type"), "TODAY") ?: "TODAY"
        set(v) = sp.edit().putString(k("filter_type"), v).apply()

    var filterId: String
        get() = sp.getString(k("filter_id"), "") ?: ""
        set(v) = sp.edit().putString(k("filter_id"), v).apply()

    var theme: String
        get() = sp.getString(k("theme"), "FOLLOW") ?: "FOLLOW"
        set(v) = sp.edit().putString(k("theme"), v).apply()

    var showDetails: Boolean
        get() = sp.getBoolean(k("show_details"), true)
        set(v) = sp.edit().putBoolean(k("show_details"), v).apply()

    /** Countdown widget: selected DateTracker id or a BUILTIN_* constant. */
    var trackerId: String
        get() = sp.getString(k("tracker_id"), "") ?: ""
        set(v) = sp.edit().putString(k("tracker_id"), v).apply()

    /** Week widget: selected day as epochDay, -1 = today. */
    var weekDay: Long
        get() = sp.getLong(k("week_day"), -1L)
        set(v) = sp.edit().putLong(k("week_day"), v).apply()

    /** iOS-style widgets: time window (TODAY, TODAY_TOMORROW, WEEK, 7D, MONTH, 3M, ALL); "" = widget default. */
    var range: String
        get() = sp.getString(k("range"), "") ?: ""
        set(v) = sp.edit().putString(k("range"), v).apply()

    var showEvents: Boolean
        get() = sp.getBoolean(k("show_events"), true)
        set(v) = sp.edit().putBoolean(k("show_events"), v).apply()

    /** Priority widget: HIGH or HIGH_MEDIUM. */
    var priorities: String
        get() = sp.getString(k("priorities"), "HIGH_MEDIUM") ?: "HIGH_MEDIUM"
        set(v) = sp.edit().putString(k("priorities"), v).apply()

    /** Row dates as "19 Dec" (DATE) or a day countdown like "in 3d" (COUNTDOWN). */
    var dateStyle: String
        get() = sp.getString(k("date_style"), "DATE") ?: "DATE"
        set(v) = sp.edit().putString(k("date_style"), v).apply()

    /** iOS-style widgets: text size multiplier. */
    var textScale: Float
        get() = sp.getFloat(k("text_scale"), 1f)
        set(v) = sp.edit().putFloat(k("text_scale"), v).apply()

    /** [showDetails] with a per-widget default when the user never chose. */
    fun details(default: Boolean) = if (sp.contains(k("show_details"))) showDetails else default

    fun clear() = sp.edit().remove(k("week_day")).remove(k("range")).remove(k("show_events")).remove(k("priorities")).remove(k("date_style")).remove(k("text_scale"))
        .remove(k("filter_type")).remove(k("filter_id"))
        .remove(k("theme")).remove(k("show_details"))
        .remove(k("tracker_id")).apply()
}
