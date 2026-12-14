package com.miko.myfinances

import android.app.Activity
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.*
import java.util.Calendar

class MainActivity : Activity() {
    override fun onResume() { super.onResume(); render() }

    private fun render() {
        val dark = Store.dark(this); val p = Pal(dark)
        window.statusBarColor = p.bg; window.navigationBarColor = p.bg
        window.decorView.systemUiVisibility = if (dark) 0 else View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(24), dp(20), dp(40)) }
        val sv = ScrollView(this).apply { setBackgroundColor(p.bg); addView(col) }

        val head = LinearLayout(this)
        head.addView(tv(this, "My Finances", 24f, p.text, true), LinearLayout.LayoutParams(0, WRAP, 1f))
        head.addView(tv(this, if (dark) "☀" else "☾", 24f, p.text).apply {
            setPadding(dp(12), 0, dp(4), 0)
            setOnClickListener { Store.setDark(this@MainActivity, !dark); BudgetWidget.refresh(this@MainActivity); render() }
        })
        col.addView(head, lp(MATCH, WRAP, 0, 0, 0, 14))

        val total = Store.totalBudget(this); val rem = Store.remaining(this)
        val frac = if (total > 0) (rem / total).toFloat() else 0f
        val (label, scol) = Store.status(frac, rem)
        val hero = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; background = round(p.hero, 28); setPadding(dp(22), dp(20), dp(22), dp(20)) }
        val top = LinearLayout(this)
        top.addView(tv(this, "REMAINING THIS PAY PERIOD", 11f, 0xCCF8F7E2.toInt(), true), LinearLayout.LayoutParams(0, WRAP, 1f))
        top.addView(tv(this, label, 12f, scol, true))
        hero.addView(top, lp(MATCH, WRAP))
        hero.addView(tv(this, Store.money(rem), 38f, CREAM, true), lp(MATCH, WRAP, 0, 8, 0, 10))
        hero.addView(bar(this, frac, scol, 0x33F8F7E2), lp(MATCH, dp(8)))
        hero.addView(tv(this, "${Math.round(frac.coerceIn(0f, 1f) * 100)}% remaining of ${Store.money(total)}", 12f, 0xCCF8F7E2.toInt()), lp(MATCH, WRAP, 0, 8, 0, 14))
        hero.addView(tv(this, "+  Add Expense", 15f, EAST, true).apply {
            gravity = Gravity.CENTER; setPadding(0, dp(14), 0, dp(14)); background = round(CREAM, 26)
            setOnClickListener { startActivity(Intent(this@MainActivity, QuickAddActivity::class.java)) }
        }, lp(MATCH, WRAP))
        col.addView(hero, lp(MATCH, WRAP))

        val ps = Store.periodStart(this)
        val per = LinearLayout(this)
        per.addView(tv(this, "Pay period  ${Store.fmt(ps)} – ${Store.fmt(ps + 13L * 86400000L)}", 12f, p.sub), LinearLayout.LayoutParams(0, WRAP, 1f))
        per.addView(tv(this, "Set payday", 12f, p.text, true).apply { setOnClickListener { pickPayday() } })
        col.addView(per, lp(MATCH, WRAP, 4, 12, 4, 6))

        col.addView(tv(this, "Budgets", 16f, p.text, true), lp(MATCH, WRAP, 0, 14, 0, 4))
        for (cat in Store.cats(this)) {
            val spent = Store.spentIn(this, cat.name)
            val f = if (cat.budget > 0) (1 - spent / cat.budget).toFloat() else 0f
            val low = f < 0.2f
            val card = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; background = round(p.card, 20); setPadding(dp(16), dp(14), dp(16), dp(14)) }
            val r = LinearLayout(this)
            r.addView(tv(this, cat.icon + "  " + cat.name, 14f, p.text, true), LinearLayout.LayoutParams(0, WRAP, 1f))
            r.addView(tv(this, Store.money(cat.budget - spent) + " left", 13f, if (low) CORAL else p.text, true))
            card.addView(r, lp(MATCH, WRAP))
            card.addView(bar(this, f, if (low) CORAL else p.fill, p.track), lp(MATCH, dp(8), 0, 10, 0, 6))
            card.addView(tv(this, "${Store.money(spent)} of ${Store.money(cat.budget)}  ·  tap to edit", 11f, p.sub))
            card.setOnClickListener { editBudget(cat) }
            col.addView(card, lp(MATCH, WRAP, 0, 8, 0, 0))
        }

        col.addView(tv(this, "Recent expenses", 16f, p.text, true), lp(MATCH, WRAP, 0, 22, 0, 4))
        val recent = Store.all(this).take(8)
        if (recent.isEmpty()) col.addView(tv(this, "No expenses yet. Tap Add Expense.", 13f, p.sub), lp(MATCH, WRAP, 0, 6))
        for (e in recent) {
            val row = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; setPadding(0, dp(8), 0, dp(8)) }
            row.addView(tv(this, Store.icon(this, e.cat), 18f, p.text).apply { gravity = Gravity.CENTER; background = round(p.card, 14) }, lp(dp(44), dp(44), 0, 0, 12, 0))
            val mid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            mid.addView(tv(this, e.cat, 14f, p.text, true))
            mid.addView(tv(this, Store.dayLabel(e.ts) + if (e.note.isNotEmpty()) "  ·  " + e.note else "", 11f, p.sub))
            row.addView(mid, LinearLayout.LayoutParams(0, WRAP, 1f))
            row.addView(tv(this, "-" + Store.money(e.amount), 14f, CORAL, true))
            row.setOnLongClickListener {
                AlertDialog.Builder(this).setTitle("Delete this expense?").setPositiveButton("Delete") { _, _ ->
                    Store.delete(this, e.id); BudgetWidget.refresh(this); render()
                }.setNegativeButton("Cancel", null).show(); true
            }
            col.addView(row, lp(MATCH, WRAP))
        }
        if (recent.isNotEmpty()) col.addView(tv(this, "Hold an expense to delete it", 11f, p.sub), lp(MATCH, WRAP, 0, 6))
        setContentView(sv)
    }

    private fun editBudget(cat: Cat) {
        val et = EditText(this).apply { inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL; setText(cat.budget.toString()); setPadding(dp(24), dp(16), dp(24), dp(8)) }
        AlertDialog.Builder(this).setTitle("Budget for " + cat.name).setView(et).setPositiveButton("Save") { _, _ ->
            et.text.toString().toDoubleOrNull()?.let { Store.setBudget(this, cat.name, it); BudgetWidget.refresh(this); render() }
        }.setNegativeButton("Cancel", null).show()
    }

    private fun pickPayday() {
        val c = Calendar.getInstance()
        DatePickerDialog(this, { _, y, m, d ->
            val s = Calendar.getInstance(); s.set(y, m, d, 0, 0, 0); s.set(Calendar.MILLISECOND, 0)
            Store.setPeriodStart(this, s.timeInMillis); BudgetWidget.refresh(this); render()
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
    }
}
