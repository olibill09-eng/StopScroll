package com.stopscroll.app

import android.app.Activity
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.*

object Ui {
    const val WHITE = 0xFFFFFFFF.toInt()
    const val BG_TOP = 0xFF2C2D31.toInt()
    const val BG_BOTTOM = 0xFF18191B.toInt()
    const val ORANGE = 0xFFFF5A1F.toInt()
    const val MUTED = 0xFF9A9BA1.toInt()
    const val GLASS = 0x2EFFFFFF
    const val GLASS_STRONG = 0x45FFFFFF
    const val STROKE = 0x24FFFFFF

    fun dp(c: Context, v: Int) = (v * c.resources.displayMetrics.density).toInt()

    fun styleWindow(a: Activity) {
        a.window.setBackgroundDrawable(
            GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(BG_TOP, BG_BOTTOM))
        )
        a.window.statusBarColor = BG_TOP
        a.window.navigationBarColor = BG_BOTTOM
    }

    fun glass(c: Context, radius: Int = 24, color: Int = GLASS) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(c, radius).toFloat()
        setStroke(dp(c, 1), STROKE)
    }

    fun card(c: Context) = LinearLayout(c).apply {
        orientation = LinearLayout.VERTICAL
        background = glass(c)
        val p = dp(c, 18); setPadding(p, p, p, p)
    }

    fun title(c: Context, t: String, size: Float = 30f) = TextView(c).apply {
        text = t; textSize = size; setTextColor(WHITE); typeface = Typeface.DEFAULT_BOLD
    }

    fun body(c: Context, t: String, size: Float = 14f) = TextView(c).apply {
        text = t; textSize = size; setTextColor(MUTED)
    }

    fun primary(c: Context, t: String, onClick: () -> Unit) = Button(c).apply {
        text = t; isAllCaps = false; textSize = 16f; typeface = Typeface.DEFAULT_BOLD
        setTextColor(WHITE); stateListAnimator = null
        minimumHeight = dp(c, 56)
        background = GradientDrawable().apply { setColor(ORANGE); cornerRadius = dp(c, 32).toFloat() }
        setOnClickListener { onClick() }
    }

    fun ghost(c: Context, t: String, onClick: () -> Unit) = Button(c).apply {
        text = t; isAllCaps = false; textSize = 15f
        setTextColor(WHITE); stateListAnimator = null
        minimumHeight = dp(c, 48)
        background = glass(c, 28)
        setOnClickListener { onClick() }
    }

    fun input(c: Context, hint: String) = EditText(c).apply {
        this.hint = hint; setHintTextColor(MUTED); setTextColor(WHITE); textSize = 16f
        background = glass(c, 18)
        val p = dp(c, 14); setPadding(p, p, p, p)
    }

    fun switchTint(sw: Switch) {
        val states = arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf())
        sw.thumbTintList = ColorStateList(states, intArrayOf(ORANGE, 0xFFB5B6BB.toInt()))
        sw.trackTintList = ColorStateList(states, intArrayOf(0x99FF5A1F.toInt(), 0x55FFFFFF))
    }

    fun LinearLayout.addM(v: android.view.View, top: Int = 0, w: Int = -1, h: Int = -2) {
        val lp = LinearLayout.LayoutParams(w, h)
        lp.topMargin = dp(context, top)
        addView(v, lp)
    }

    fun center(v: TextView) { v.gravity = Gravity.CENTER }
}
