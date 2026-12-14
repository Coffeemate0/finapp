package com.miko.myfinances

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.view.View
import android.widget.RemoteViews

class BudgetWidget : AppWidgetProvider() {
    override fun onUpdate(c: Context, m: AppWidgetManager, ids: IntArray) {
        for (id in ids) m.updateAppWidget(id, build(c))
    }

    companion object {
        fun refresh(c: Context) {
            val m = AppWidgetManager.getInstance(c)
            for (id in m.getAppWidgetIds(ComponentName(c, BudgetWidget::class.java))) m.updateAppWidget(id, build(c))
        }

        private fun bitmap(frac: Float, fill: Int): Bitmap {
            val b = Bitmap.createBitmap(600, 16, Bitmap.Config.ARGB_8888); val cv = Canvas(b)
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            p.color = 0x33F8F7E2; cv.drawRoundRect(RectF(0f, 0f, 600f, 16f), 8f, 8f, p)
            p.color = fill; cv.drawRoundRect(RectF(0f, 0f, 600f * frac.coerceIn(0.02f, 1f), 16f), 8f, 8f, p)
            return b
        }

        private fun build(c: Context): RemoteViews {
            val rv = RemoteViews(c.packageName, R.layout.widget)
            rv.setInt(R.id.root, "setBackgroundResource", if (Store.dark(c)) R.drawable.widget_bg_dark else R.drawable.widget_bg_light)
            val total = Store.totalBudget(c); val rem = Store.remaining(c)
            val frac = if (total > 0) (rem / total).toFloat() else 0f
            val (label, col) = Store.status(frac, rem)
            rv.setTextViewText(R.id.chip, label); rv.setTextColor(R.id.chip, col)
            rv.setTextViewText(R.id.amount, Store.money(rem)); rv.setTextColor(R.id.amount, if (rem < 0 || frac <= 0.2f) col else CREAM)
            rv.setTextViewText(R.id.sub, "Remaining this pay period · ${Math.round(frac.coerceIn(0f, 1f) * 100)}% left")
            rv.setImageViewBitmap(R.id.bar, bitmap(frac, col))

            val recent = Store.all(c).take(3)
            val rows = arrayOf(intArrayOf(R.id.r1, R.id.r1t, R.id.r1s, R.id.r1a), intArrayOf(R.id.r2, R.id.r2t, R.id.r2s, R.id.r2a), intArrayOf(R.id.r3, R.id.r3t, R.id.r3s, R.id.r3a))
            for (i in 0..2) {
                val e = recent.getOrNull(i)
                rv.setViewVisibility(rows[i][0], if (e == null) View.GONE else View.VISIBLE)
                if (e != null) {
                    rv.setTextViewText(rows[i][1], Store.icon(c, e.cat) + "  " + e.cat)
                    rv.setTextViewText(rows[i][2], Store.dayLabel(e.ts))
                    rv.setTextViewText(rows[i][3], "-" + Store.money(e.amount))
                }
            }
            rv.setTextViewText(R.id.total, "Total recent expenses  " + Store.money(recent.sumOf { it.amount }))

            val fl = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            rv.setOnClickPendingIntent(R.id.btn, PendingIntent.getActivity(c, 1, Intent(c, QuickAddActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), fl))
            rv.setOnClickPendingIntent(R.id.root, PendingIntent.getActivity(c, 0, Intent(c, MainActivity::class.java), fl))
            return rv
        }
    }
}
