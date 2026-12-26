package com.example.familytree

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset

/** সেটিংস: থিম, স্ত্রীর নাম দেখানো, ট্রির ধরন, লুকানো নামের তালিকা। SharedPreferences-এ সংরক্ষিত থাকে */
class AppSettings(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    /** "system" | "day" | "night" */
    var theme by mutableStateOf(prefs.getString("theme", "system") ?: "system")
        private set

    /** স্ত্রীর নাম সবসময় স্বামীর ঘরে দেখানো হয় (সেটিংসে আর বন্ধ করার সুইচ নেই) */
    var showWives by mutableStateOf(true)
        private set

    /** এডিট মোড: ডিফল্ট বন্ধ। সংরক্ষিত হয় না, তাই অ্যাপ থেকে বের হলে (এক্সিট) আবার বন্ধ হয়ে যায় */
    var editMode by mutableStateOf(false)
        private set

    fun updateEditMode(v: Boolean) { editMode = v }

    /** "left" = বাম থেকে ডানে, "spiral" = প্যাঁচানো গোল, "curve" = বাঁকা লাইনের গাছ */
    var layout by mutableStateOf(
        (prefs.getString("layout", "left") ?: "left").let { if (it in listOf("left", "spiral", "curve")) it else "left" }
    )
        private set

    /** শো/হাইড: যাদের লুকানো হয়েছে (তাদের ও তাদের নিচের সবার নাম দেখানো হয় না) */
    var hidden by mutableStateOf(
        prefs.getStringSet("hidden", emptySet())?.mapNotNull { it.toLongOrNull() }?.toSet() ?: emptySet()
    )
        private set

    /** হাইড/আনহাইড বাটন: true হলে শো/হাইড তালিকার লুকানো নামগুলো সত্যিই লুকানো থাকে, false হলে সব দেখায় */
    var hideActive by mutableStateOf(prefs.getBoolean("hideActive", true))
        private set

    fun toggleHideActive() {
        hideActive = !hideActive
        prefs.edit().putBoolean("hideActive", hideActive).apply()
    }

    /** গোল ভিউ: টেনে সরানো নামগুলোর জায়গা (dp এককে, নামের id অনুযায়ী) */
    var offsets by mutableStateOf(loadOffsets())
        private set

    private fun loadOffsets(): Map<Long, Offset> =
        (prefs.getString("offsets", "") ?: "").split(";").mapNotNull { e ->
            val q = e.split(",")
            if (q.size != 3) return@mapNotNull null
            val id = q[0].toLongOrNull()
            val x = q[1].toFloatOrNull()
            val y = q[2].toFloatOrNull()
            if (id != null && x != null && y != null) id to Offset(x, y) else null
        }.toMap()

    fun setOffset(id: Long, o: Offset) {
        offsets = offsets + (id to o)
        saveOffsets()
    }

    fun resetOffsets() {
        offsets = emptyMap()
        saveOffsets()
    }

    private fun saveOffsets() {
        prefs.edit()
            .putString("offsets", offsets.entries.joinToString(";") { "${it.key},${it.value.x},${it.value.y}" })
            .apply()
    }

    fun updateTheme(v: String) { theme = v; prefs.edit().putString("theme", v).apply() }
    fun updateShowWives(v: Boolean) { showWives = v; prefs.edit().putBoolean("showWives", v).apply() }
    fun updateLayout(v: String) { layout = v; prefs.edit().putString("layout", v).apply() }

    fun toggleHidden(id: Long) {
        val hiding = id !in hidden
        hidden = if (hiding) hidden + id else hidden - id
        saveHidden()
        // কোনো নাম লুকাতে চাইলে হাইড চালু না থাকলে চালু করে দেওয়া, যাতে পরিবর্তন সাথে সাথে চোখে পড়ে
        if (hiding && !hideActive) {
            hideActive = true
            prefs.edit().putBoolean("hideActive", true).apply()
        }
    }

    /**
     * নামে চাপ: এই নামের সরাসরি সন্তানরা সবাই লুকানো থাকলে সবাইকে দেখায়, নইলে সবাইকে লুকায়
     * (তাদের নিচের সবাইও সাথে লুকায়)। নামটা নিজে সবসময় দেখা যায়।
     */
    fun toggleChildrenHidden(ids: List<Long>) {
        if (ids.isEmpty()) return
        val allHidden = hideActive && ids.all { it in hidden }
        hidden = if (allHidden) hidden - ids.toSet() else hidden + ids
        saveHidden()
        if (!allHidden && !hideActive) {
            hideActive = true
            prefs.edit().putBoolean("hideActive", true).apply()
        }
    }

    fun clearHidden() {
        hidden = emptySet()
        saveHidden()
    }

    private fun saveHidden() {
        prefs.edit().putStringSet("hidden", hidden.map { it.toString() }.toSet()).apply()
    }
}
