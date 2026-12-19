package com.stopscroll.app

import android.app.Activity
import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.widget.*
import com.stopscroll.app.Ui.addM

class MainActivity : Activity() {
    private lateinit var prefs: Prefs

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        prefs = Prefs(this)
        Ui.styleWindow(this)

        val pad = Ui.dp(this, 20)
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(pad, pad, pad, pad * 2) }
        setContentView(ScrollView(this).apply { addView(col) })

        col.addM(Ui.title(this, "StopScroll", 34f), 12)
        col.addM(Ui.body(this, "Un petit obstacle avant de te perdre dans tes apps."), 4)

        // Service
        val c1 = Ui.card(this)
        c1.addM(Ui.title(this, "Service", 18f))
        c1.addM(Ui.body(this, "Obligatoire : active StopScroll dans les réglages d'accessibilité."), 6)
        c1.addM(Ui.primary(this, "Activer le service") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }, 14)
        col.addM(c1, 24)

        // Mode
        val c2 = Ui.card(this)
        c2.addM(Ui.title(this, "Déverrouillage", 18f))
        c2.addM(segmented(listOf("Code PIN", "Morpion"), if (prefs.mode == "game") 1 else 0) {
            prefs.mode = if (it == 1) "game" else "pin"
        }, 14)

        val pin = Ui.input(this, "Code (chiffres)").apply {
            inputType = InputType.TYPE_CLASS_NUMBER; setText(prefs.pin)
        }
        c2.addM(Ui.body(this, "Code PIN"), 16)
        c2.addM(pin, 6)
        c2.addM(Ui.ghost(this, "Enregistrer le code") {
            val v = pin.text.toString()
            if (v.length < 3) toast("Minimum 3 chiffres") else { prefs.pin = v; toast("Code enregistré") }
        }, 8)

        val grace = Ui.input(this, "Minutes").apply {
            inputType = InputType.TYPE_CLASS_NUMBER; setText(prefs.graceMin.toString())
        }
        c2.addM(Ui.body(this, "Minutes avant de redemander"), 16)
        c2.addM(grace, 6)
        c2.addM(Ui.ghost(this, "Enregistrer la durée") {
            prefs.graceMin = (grace.text.toString().toIntOrNull() ?: 5).coerceIn(0, 120)
            toast("Durée enregistrée")
        }, 8)
        col.addM(c2, 16)

        // Apps
        col.addM(Ui.title(this, "Applications", 18f), 24)
        val c3 = Ui.card(this)
        val i = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = packageManager.queryIntentActivities(i, 0)
            .map { it.activityInfo.packageName to it.loadLabel(packageManager).toString() }
            .filter { it.first != packageName }
            .distinctBy { it.first }
            .sortedBy { it.second.lowercase() }
        val locked = prefs.locked.toMutableSet()
        for ((pkg, label) in apps) {
            val row = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
            row.addView(TextView(this).apply { text = label; textSize = 16f; setTextColor(Ui.WHITE) },
                LinearLayout.LayoutParams(0, -2, 1f))
            val sw = Switch(this).apply {
                isChecked = pkg in locked
                Ui.switchTint(this)
                setOnCheckedChangeListener { _, on ->
                    if (on) locked.add(pkg) else locked.remove(pkg)
                    prefs.locked = locked.toSet()
                }
            }
            row.addView(sw)
            c3.addM(row, 0)
            row.setPadding(0, Ui.dp(this, 10), 0, Ui.dp(this, 10))
        }
        col.addM(c3, 10)
    }

    private fun segmented(labels: List<String>, selected: Int, onSel: (Int) -> Unit): LinearLayout {
        val box = LinearLayout(this).apply {
            background = Ui.glass(this@MainActivity, 28)
            val p = Ui.dp(this@MainActivity, 4); setPadding(p, p, p, p)
        }
        val tvs = labels.map {
            TextView(this).apply {
                text = it; gravity = Gravity.CENTER; textSize = 15f
                setPadding(0, Ui.dp(this@MainActivity, 12), 0, Ui.dp(this@MainActivity, 12))
            }
        }
        fun paint(sel: Int) = tvs.forEachIndexed { idx, t ->
            t.setTextColor(if (idx == sel) Ui.WHITE else Ui.MUTED)
            t.background = if (idx == sel) GradientDrawable().apply {
                setColor(Ui.GLASS_STRONG); cornerRadius = Ui.dp(this@MainActivity, 24).toFloat()
            } else null
        }
        tvs.forEachIndexed { idx, t ->
            box.addView(t, LinearLayout.LayoutParams(0, -2, 1f))
            t.setOnClickListener { paint(idx); onSel(idx) }
        }
        paint(selected)
        return box
    }

    private fun toast(m: String) = Toast.makeText(this, m, Toast.LENGTH_SHORT).show()
}
