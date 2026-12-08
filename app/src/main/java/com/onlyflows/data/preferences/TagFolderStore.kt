package com.onlyflows.data.preferences

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Tag folders the user created before putting any tag in them.
 *
 * A folder is otherwise only the `groupName` its tags share, so an empty one has nowhere to live.
 * These names are kept here until a tag joins them (from then on the tags carry the folder).
 * ponytail: device-local SharedPreferences, not synced over LAN — an empty folder is a
 * placeholder; move to a Room table synced like tags if people start relying on it across devices.
 */
object TagFolderStore {
    private const val PREFS = "tag_folders"
    private const val KEY = "empty_folders"

    private var flow: MutableStateFlow<Set<String>>? = null

    fun observe(context: Context): StateFlow<Set<String>> = state(context).asStateFlow()

    fun add(context: Context, name: String) = edit(context) { it + name.trim() }

    fun remove(context: Context, name: String) = edit(context) { set -> set.filterNot { it.equals(name, ignoreCase = true) }.toSet() }

    /** Renaming to null dissolves the folder. */
    fun rename(context: Context, old: String, new: String?) = edit(context) { set ->
        if (set.none { it.equals(old, ignoreCase = true) }) set
        else set.filterNot { it.equals(old, ignoreCase = true) }.toSet() + listOfNotNull(new?.trim()?.takeIf { it.isNotEmpty() })
    }

    @Synchronized
    private fun state(context: Context): MutableStateFlow<Set<String>> =
        flow ?: MutableStateFlow(
            context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getStringSet(KEY, emptySet()).orEmpty().toSet()
        ).also { flow = it }

    @Synchronized
    private fun edit(context: Context, change: (Set<String>) -> Set<String>) {
        val s = state(context)
        val next = change(s.value)
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putStringSet(KEY, next).apply()
        s.value = next
    }
}
