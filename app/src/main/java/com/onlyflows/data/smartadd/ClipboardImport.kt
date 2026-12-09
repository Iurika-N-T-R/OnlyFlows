package com.onlyflows.data.smartadd

import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import com.onlyflows.domain.model.ProjectType
import com.onlyflows.domain.smartadd.Batch

/**
 * Smart clipboard: when the app gets focus back, looks for an OnlyFlows import JSON in the clipboard.
 *
 * Android rules it follows: the clipboard is read only while our window has focus (Android 10+),
 * the content itself is read only when the clip changed since last time (its description and
 * timestamp are free, but each read shows Android 12+'s "pasted from clipboard" notice), clips
 * marked sensitive (passwords, Android 13+) and non-text clips are never read.
 */
object ClipboardImport {

    class Offer(val text: String, val batch: Batch) {
        /** "1 project · 1 list · 6 tasks" */
        val description: String get() {
            val c = batch.containers
            val tasks = batch.tasks.size + c.sumOf { it.tasks.size }
            val notes = c.sumOf { it.notes.size }
            return listOfNotNull(
                c.count { it.type == ProjectType.PROJECT }.plural("project"),
                c.count { it.type == ProjectType.LIST }.plural("list"),
                c.count { it.type == ProjectType.NOTE }.plural("notebook"),
                tasks.plural("task"),
                notes.plural("note"),
            ).joinToString(" · ")
        }
        private fun Int.plural(word: String) = if (this == 0) null else "$this $word${if (this > 1) "s" else ""}"
    }

    private const val MAX_CHARS = 1_000_000

    /** An import to offer, or null: nothing new, not JSON, not OnlyFlows-shaped, or already offered. */
    fun check(context: Context): Offer? {
        val cm = context.getSystemService(ClipboardManager::class.java) ?: return null
        val desc = cm.primaryClipDescription ?: return null
        if (!desc.hasMimeType("text/*")) return null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            desc.extras?.getBoolean(ClipDescription.EXTRA_IS_SENSITIVE) == true) return null

        val prefs = context.getSharedPreferences("clipboard_import", Context.MODE_PRIVATE)
        // Same clip as last look: don't read it again.
        if (desc.timestamp != 0L && desc.timestamp == prefs.getLong("seen_stamp", 0L)) return null

        // Android 10/11 can still refuse the read (null) just after focus gain: only mark the clip
        // seen once it was actually read, so the caller's retry gets it.
        val raw = read(cm) ?: return null
        if (raw.length > MAX_CHARS) return null
        val text = unfence(raw).trim()
        if (!text.startsWith("{") && !text.startsWith("[")) { prefs.edit().putLong("seen_stamp", desc.timestamp).apply(); return null }
        // ponytail: String.hashCode as the "already offered" key; a collision only hides one offer
        val hash = text.hashCode().toString()
        val offered = prefs.getString("offered", "").orEmpty().split(',').filter { it.isNotEmpty() }
        if (hash in offered) return null
        val batch = FileImporter.importJson(text)
        // Not an import: never read this clip again. An import stays readable until answered.
        if (batch == null) { prefs.edit().putLong("seen_stamp", desc.timestamp).apply(); return null }
        return Offer(text, batch)
    }

    /** Called once the user answered the offer (import or cancel): it won't be offered again. Not on
     *  detection, so a prompt lost before being seen (activity recreated, focus bounce) comes back. */
    fun markOffered(context: Context, text: String) {
        val prefs = context.getSharedPreferences("clipboard_import", Context.MODE_PRIVATE)
        val offered = prefs.getString("offered", "").orEmpty().split(',').filter { it.isNotEmpty() }
        prefs.edit().putString("offered", (offered + text.hashCode().toString()).takeLast(50).joinToString(","))
            .putLong("seen_stamp", 0L).apply()
    }

    /** The clipboard's text, unfenced, read on a user's tap (paste button): no seen / offered checks. */
    fun readText(context: Context): String? =
        context.getSystemService(ClipboardManager::class.java)?.let(::read)?.let { unfence(it).trim() }

    /** The current clip's timestamp (free to read, no "pasted" notice), 0 when unknown. */
    fun stamp(context: Context): Long =
        context.getSystemService(ClipboardManager::class.java)?.primaryClipDescription?.timestamp ?: 0L

    private fun read(cm: ClipboardManager): String? =
        cm.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text?.toString()
}
