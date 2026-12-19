package com.stopscroll.app

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.*
import com.stopscroll.app.Ui.addM
import kotlin.random.Random

class LockActivity : Activity() {
    private lateinit var prefs: Prefs
    private var target = ""

    // Tic-tac-toe : 0 vide, 1 toi (X), 2 bot (O)
    private val b = IntArray(9)
    private val cells = ArrayList<Button>()
    private lateinit var status: TextView
    private val lines = arrayOf(
        intArrayOf(0, 1, 2), intArrayOf(3, 4, 5), intArrayOf(6, 7, 8),
        intArrayOf(0, 3, 6), intArrayOf(1, 4, 7), intArrayOf(2, 5, 8),
        intArrayOf(0, 4, 8), intArrayOf(2, 4, 6)
    )

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        prefs = Prefs(this)
        Ui.styleWindow(this)
        target = intent.getStringExtra("pkg") ?: ""
        setup()
    }

    override fun onNewIntent(i: Intent) {
        super.onNewIntent(i)
        intent = i
        target = i.getStringExtra("pkg") ?: target
        setup()
    }

    private fun appLabel(): String = try {
        packageManager.getApplicationLabel(packageManager.getApplicationInfo(target, 0)).toString()
    } catch (e: Exception) { "cette application" }

    private fun setup() {
        val p = Ui.dp(this, 24)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(p, p * 2, p, p)
        }
        // petite barre orange en haut
        root.addM(View(this).apply {
            background = GradientDrawable().apply { setColor(Ui.ORANGE); cornerRadius = 8f }
        }, 0, Ui.dp(this, 44), Ui.dp(this, 4))
        root.addM(TextView(this).apply { text = "🌙"; textSize = 56f; gravity = Gravity.CENTER }, 28)
        root.addM(Ui.title(this, "Fais une pause", 26f).apply { gravity = Gravity.CENTER }, 12)
        root.addM(Ui.body(this, "Tu veux ouvrir ${appLabel()}.\nEst-ce vraiment nécessaire ?").apply {
            gravity = Gravity.CENTER
        }, 8)

        val card = Ui.card(this)
        status = Ui.body(this, "", 15f).apply { gravity = Gravity.CENTER }
        card.addM(status)
        root.addM(card, 24)

        if (prefs.mode == "game") buildGame(card) else buildPin(card, root)

        root.addM(Ui.ghost(this, "Annuler") { goHome() }, 16)
        setContentView(ScrollView(this).apply { isFillViewport = true; addView(root) })
    }

    private fun buildPin(card: LinearLayout, root: LinearLayout) {
        status.text = "Entre ton code"
        val et = Ui.input(this, "••••").apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            gravity = Gravity.CENTER; textSize = 28f
        }
        card.addM(et, 14)
        root.addM(Ui.primary(this, "Valider") {
            if (et.text.toString() == prefs.pin) success()
            else { et.setText(""); status.text = "Mauvais code, réessaie" }
        }, 16)
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)
        et.requestFocus()
    }

    private fun buildGame(card: LinearLayout) {
        b.fill(0); cells.clear()
        status.text = "Bats le bot au morpion (tu es X)"
        val grid = GridLayout(this).apply { rowCount = 3; columnCount = 3 }
        val size = Ui.dp(this, 84); val m = Ui.dp(this, 5)
        for (i in 0 until 9) {
            val btn = Button(this).apply {
                textSize = 30f; typeface = Typeface.DEFAULT_BOLD
                stateListAnimator = null
                background = Ui.glass(this@LockActivity, 20)
                setOnClickListener { play(i) }
            }
            val lp = GridLayout.LayoutParams().apply { width = size; height = size; setMargins(m, m, m, m) }
            grid.addView(btn, lp); cells.add(btn)
        }
        card.addM(grid, 14).also { (grid.layoutParams as LinearLayout.LayoutParams).gravity = Gravity.CENTER_HORIZONTAL }
    }

    private fun play(i: Int) {
        if (b[i] != 0) return
        b[i] = 1
        if (checkEnd()) return
        botMove()
        checkEnd()
    }

    private fun botMove() {
        var m = -1
        // 55% du temps le bot joue bien, sinon au hasard : il est battable
        if (Random.nextInt(100) < 55) {
            m = findMove(2)
            if (m < 0) m = findMove(1)
            if (m < 0 && b[4] == 0) m = 4
        }
        if (m < 0) m = b.indices.filter { b[it] == 0 }.random()
        b[m] = 2
    }

    private fun findMove(who: Int): Int {
        for (l in lines) {
            val v = l.map { b[it] }
            if (v.count { it == who } == 2 && v.count { it == 0 } == 1) return l[v.indexOf(0)]
        }
        return -1
    }

    private fun winner(): Int {
        for (l in lines) if (b[l[0]] != 0 && b[l[0]] == b[l[1]] && b[l[1]] == b[l[2]]) return b[l[0]]
        return 0
    }

    private fun checkEnd(): Boolean {
        for (i in 0 until 9) {
            cells[i].text = when (b[i]) { 1 -> "X"; 2 -> "O"; else -> "" }
            cells[i].setTextColor(if (b[i] == 1) Ui.ORANGE else Ui.WHITE)
        }
        val w = winner()
        when {
            w == 1 -> { success(); return true }
            w == 2 -> { status.text = "Perdu ! Nouvelle partie"; b.fill(0); refresh(); return true }
            b.all { it != 0 } -> { status.text = "Égalité, on recommence"; b.fill(0); refresh(); return true }
        }
        return false
    }

    private fun refresh() = cells.forEach { it.text = "" }

    private fun success() {
        prefs.unlock(target)
        packageManager.getLaunchIntentForPackage(target)?.let { startActivity(it) }
        finish()
    }

    private fun goHome() {
        startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        finish()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() = goHome()
}
