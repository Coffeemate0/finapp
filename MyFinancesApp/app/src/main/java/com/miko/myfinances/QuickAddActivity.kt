package com.miko.myfinances

import android.app.Activity
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.WindowManager
import android.widget.*

class QuickAddActivity : Activity() {
    private var sel = 0

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val p = Pal(Store.dark(this)); val cats = Store.cats(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(22), dp(22), dp(22), dp(18)); background = round(p.bg, 28)
        }
        root.addView(tv(this, "Add expense", 18f, p.text, true))
        val amount = EditText(this).apply {
            hint = "₱0.00"; textSize = 34f; setTextColor(p.text); setHintTextColor(p.sub); background = null
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL; setPadding(0, dp(8), 0, dp(8))
        }
        root.addView(amount, lp(MATCH, WRAP, 0, 8))

        val chips = ArrayList<TextView>()
        val row = LinearLayout(this)
        fun paint() = chips.forEachIndexed { i, t ->
            t.background = round(if (i == sel) EAST else p.card, 20); t.setTextColor(if (i == sel) CREAM else p.text)
        }
        cats.forEachIndexed { i, c ->
            val t = tv(this, c.icon + " " + c.name, 13f, p.text, true).apply {
                setPadding(dp(14), dp(9), dp(14), dp(9)); setOnClickListener { sel = i; paint() }
            }
            chips.add(t); row.addView(t, lp(WRAP, WRAP, 0, 0, 8, 0))
        }
        paint()
        root.addView(HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false; addView(row) }, lp(MATCH, WRAP, 0, 4, 0, 8))

        val note = EditText(this).apply {
            hint = "Note (optional)"; setTextColor(p.text); setHintTextColor(p.sub); textSize = 14f
            background = round(p.card, 16); setPadding(dp(14), dp(12), dp(14), dp(12)); setSingleLine()
        }
        root.addView(note, lp(MATCH, WRAP, 0, 0, 0, 14))

        val btns = LinearLayout(this)
        val cancel = tv(this, "Cancel", 15f, p.text, true).apply {
            gravity = Gravity.CENTER; setPadding(0, dp(13), 0, dp(13)); background = round(p.card, 24); setOnClickListener { finish() }
        }
        val save = tv(this, "Save", 15f, CREAM, true).apply {
            gravity = Gravity.CENTER; setPadding(0, dp(13), 0, dp(13)); background = round(EAST, 24)
            setOnClickListener {
                val v = amount.text.toString().toDoubleOrNull()
                if (v == null || v <= 0) { amount.error = "Enter an amount"; return@setOnClickListener }
                Store.add(this@QuickAddActivity, cats[sel].name, v, note.text.toString().trim())
                BudgetWidget.refresh(this@QuickAddActivity)
                Toast.makeText(this@QuickAddActivity, "Saved · " + Store.money(Store.remaining(this@QuickAddActivity)) + " left", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
        btns.addView(cancel, lp(0, WRAP, 0, 0, 6, 0).also { it.weight = 1f })
        btns.addView(save, lp(0, WRAP, 6, 0, 0, 0).also { it.weight = 1f })
        root.addView(btns, lp(MATCH, WRAP))

        setContentView(root)
        window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window.setLayout((resources.displayMetrics.widthPixels * 0.92).toInt(), WRAP)
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE or WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        amount.requestFocus()
    }
}
