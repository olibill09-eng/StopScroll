package com.stopscroll.app

import android.content.Context

class Prefs(c: Context) {
    private val sp = c.getSharedPreferences("cfg", Context.MODE_PRIVATE)

    var locked: Set<String>
        get() = sp.getStringSet("locked", emptySet())!!.toSet()
        set(v) { sp.edit().putStringSet("locked", v).apply() }

    var pin: String
        get() = sp.getString("pin", "1234")!!
        set(v) { sp.edit().putString("pin", v).apply() }

    // "pin" ou "game"
    var mode: String
        get() = sp.getString("mode", "pin")!!
        set(v) { sp.edit().putString("mode", v).apply() }

    // Minutes pendant lesquelles l'app reste déverrouillée après réussite
    var graceMin: Int
        get() = sp.getInt("grace", 5)
        set(v) { sp.edit().putInt("grace", v).apply() }

    fun unlock(pkg: String) {
        sp.edit().putLong("u_$pkg", System.currentTimeMillis() + graceMin * 60_000L).apply()
    }

    fun isUnlocked(pkg: String) = System.currentTimeMillis() < sp.getLong("u_$pkg", 0L)
}
