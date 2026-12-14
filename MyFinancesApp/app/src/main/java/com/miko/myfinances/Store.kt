package com.miko.myfinances

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

data class Cat(val name: String, val budget: Double, val icon: String)
data class Exp(val id: Long, val cat: String, val amount: Double, val note: String, val ts: Long)

object Store {
    private fun p(c: Context) = c.getSharedPreferences("mf", Context.MODE_PRIVATE)
    fun dark(c: Context) = p(c).getBoolean("dark", false)
    fun setDark(c: Context, v: Boolean) = p(c).edit().putBoolean("dark", v).apply()

    fun cats(c: Context): List<Cat> {
        val s = p(c).getString("cats", null)
        if (s == null) {
            val d = listOf(Cat("Food & Drinks", 2000.0, "🍴"), Cat("Transportation", 1000.0, "🚗"),
                Cat("Personal Expense", 1000.0, "🛍️"), Cat("Bills", 1000.0, "🧾"))
            saveCats(c, d); return d
        }
        val a = JSONArray(s)
        return List(a.length()) { val o = a.getJSONObject(it); Cat(o.getString("n"), o.getDouble("b"), o.getString("i")) }
    }
    private fun saveCats(c: Context, l: List<Cat>) {
        val a = JSONArray()
        for (x in l) a.put(JSONObject().put("n", x.name).put("b", x.budget).put("i", x.icon))
        p(c).edit().putString("cats", a.toString()).apply()
    }
    fun setBudget(c: Context, name: String, v: Double) = saveCats(c, cats(c).map { if (it.name == name) it.copy(budget = v) else it })

    fun all(c: Context): List<Exp> {
        val a = JSONArray(p(c).getString("exps", "[]"))
        return List(a.length()) { val o = a.getJSONObject(it); Exp(o.getLong("id"), o.getString("c"), o.getDouble("a"), o.getString("n"), o.getLong("t")) }
            .sortedByDescending { it.ts }
    }
    private fun saveExps(c: Context, l: List<Exp>) {
        val a = JSONArray()
        for (e in l) a.put(JSONObject().put("id", e.id).put("c", e.cat).put("a", e.amount).put("n", e.note).put("t", e.ts))
        p(c).edit().putString("exps", a.toString()).apply()
    }
    fun add(c: Context, cat: String, amt: Double, note: String) {
        val now = System.currentTimeMillis()
        saveExps(c, all(c) + Exp(now, cat, amt, note, now))
    }
    fun delete(c: Context, id: Long) = saveExps(c, all(c).filter { it.id != id })

    // Pay period: 14 days, starting from a Friday payday. Rolls forward automatically.
    fun periodStart(c: Context): Long {
        var s = p(c).getLong("ps", 0L)
        val cal = Calendar.getInstance()
        if (s == 0L) {
            cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
            while (cal.get(Calendar.DAY_OF_WEEK) != Calendar.FRIDAY) cal.add(Calendar.DAY_OF_YEAR, -1)
            s = cal.timeInMillis
        }
        val now = System.currentTimeMillis()
        cal.timeInMillis = s
        while (true) {
            val n = cal.clone() as Calendar; n.add(Calendar.DAY_OF_YEAR, 14)
            if (n.timeInMillis <= now) cal.timeInMillis = n.timeInMillis else break
        }
        if (cal.timeInMillis != p(c).getLong("ps", 0L)) p(c).edit().putLong("ps", cal.timeInMillis).apply()
        return cal.timeInMillis
    }
    fun setPeriodStart(c: Context, ts: Long) = p(c).edit().putLong("ps", ts).apply()

    fun inPeriod(c: Context): List<Exp> { val s = periodStart(c); return all(c).filter { it.ts >= s } }
    fun totalBudget(c: Context) = cats(c).sumOf { it.budget }
    fun spent(c: Context) = inPeriod(c).sumOf { it.amount }
    fun spentIn(c: Context, cat: String) = inPeriod(c).filter { it.cat == cat }.sumOf { it.amount }
    fun remaining(c: Context) = totalBudget(c) - spent(c)

    fun status(frac: Float, rem: Double): Pair<String, Int> = when {
        rem < 0 -> "Over budget" to CORAL
        frac > 0.4f -> "On track" to CREAM
        frac > 0.2f -> "Getting low" to AMBER
        else -> "Almost depleted" to CORAL
    }
    fun money(v: Double) = (if (v < 0) "-" else "") + "₱" + String.format(Locale.US, "%,.2f", Math.abs(v))
    fun fmt(ts: Long): String = SimpleDateFormat("MMM d", Locale.US).format(Date(ts))
    fun dayLabel(ts: Long): String {
        val a = Calendar.getInstance(); val b = Calendar.getInstance(); b.timeInMillis = ts
        fun same() = a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
        if (same()) return "Today"
        a.add(Calendar.DAY_OF_YEAR, -1)
        return if (same()) "Yesterday" else fmt(ts)
    }
    fun icon(c: Context, cat: String) = cats(c).find { it.name == cat }?.icon ?: "💸"
}
