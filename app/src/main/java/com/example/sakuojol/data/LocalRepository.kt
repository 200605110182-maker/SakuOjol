package com.example.sakuojol.data

import android.content.Context
import com.example.sakuojol.model.OjolTransaction
import com.example.sakuojol.model.PaymentMethod
import com.example.sakuojol.model.ServiceDeposit
import com.example.sakuojol.model.TransactionType
import org.json.JSONArray
import org.json.JSONObject

class LocalRepository(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadTransactions(): List<OjolTransaction> {
        val raw = prefs.getString(KEY_TRANSACTIONS, null)
        if (raw.isNullOrBlank()) {
            val seed = sampleTransactions()
            saveTransactions(seed)
            return seed
        }
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { idx ->
                val o = arr.getJSONObject(idx)
                OjolTransaction(
                    id = o.getString("id"),
                    type = TransactionType.valueOf(o.getString("type")),
                    amount = o.getLong("amount"),
                    method = PaymentMethod.valueOf(o.getString("method")),
                    category = o.getString("category"),
                    note = o.optString("note", ""),
                    timestampMillis = o.getLong("timestampMillis")
                )
            }
        }.getOrDefault(emptyList())
    }

    fun saveTransactions(items: List<OjolTransaction>) {
        val arr = JSONArray()
        items.forEach { t ->
            arr.put(
                JSONObject().apply {
                    put("id", t.id)
                    put("type", t.type.name)
                    put("amount", t.amount)
                    put("method", t.method.name)
                    put("category", t.category)
                    put("note", t.note)
                    put("timestampMillis", t.timestampMillis)
                }
            )
        }
        prefs.edit().putString(KEY_TRANSACTIONS, arr.toString()).apply()
    }

    fun loadServiceDeposits(): List<ServiceDeposit> {
        val raw = prefs.getString(KEY_DEPOSITS, null)
        if (raw.isNullOrBlank()) {
            val seed = sampleDeposits()
            saveServiceDeposits(seed)
            return seed
        }
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { idx ->
                val o = arr.getJSONObject(idx)
                ServiceDeposit(
                    id = o.getString("id"),
                    amount = o.getLong("amount"),
                    dateLabel = o.getString("dateLabel"),
                    timestampMillis = o.getLong("timestampMillis")
                )
            }
        }.getOrDefault(emptyList())
    }

    fun saveServiceDeposits(items: List<ServiceDeposit>) {
        val arr = JSONArray()
        items.forEach { d ->
            arr.put(
                JSONObject().apply {
                    put("id", d.id)
                    put("amount", d.amount)
                    put("dateLabel", d.dateLabel)
                    put("timestampMillis", d.timestampMillis)
                }
            )
        }
        prefs.edit().putString(KEY_DEPOSITS, arr.toString()).apply()
    }

    fun loadServiceTarget(): Long = prefs.getLong(KEY_TARGET, 300_000L)
    fun saveServiceTarget(value: Long) {
        prefs.edit().putLong(KEY_TARGET, value).apply()
    }

    fun loadDailyAutoAllocation(): Long = prefs.getLong(KEY_AUTO_AMOUNT, 15_000L)
    fun saveDailyAutoAllocation(value: Long) {
        prefs.edit().putLong(KEY_AUTO_AMOUNT, value).apply()
    }

    fun loadAutoAllocationEnabled(): Boolean = prefs.getBoolean(KEY_AUTO_ENABLED, true)
    fun saveAutoAllocationEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_ENABLED, enabled).apply()
    }

    private fun sampleTransactions(): List<OjolTransaction> {
        val now = System.currentTimeMillis()
        return listOf(
            OjolTransaction("tx-1", TransactionType.INCOME, 150_000L, PaymentMethod.EWALLET, "Orderan", "Orderan pagi - siang", now - 3_600_000L),
            OjolTransaction("tx-2", TransactionType.INCOME, 35_000L, PaymentMethod.CASH, "Tips", "Tips tunai pelanggan", now - 2_400_000L),
            OjolTransaction("tx-3", TransactionType.EXPENSE, 30_000L, PaymentMethod.CASH, "Bensin", "Isi Pertalite", now - 1_800_000L),
            OjolTransaction("tx-4", TransactionType.EXPENSE, 10_000L, PaymentMethod.CASH, "Parkir", "Parkir mall & resto", now - 900_000L)
        )
    }

    private fun sampleDeposits(): List<ServiceDeposit> {
        val now = System.currentTimeMillis()
        return listOf(
            ServiceDeposit("dep-1", 15_000L, "Hari ini", now - 7_200_000L),
            ServiceDeposit("dep-2", 15_000L, "Kemarin", now - 86_400_000L),
            ServiceDeposit("dep-3", 20_000L, "2 hari lalu", now - 172_800_000L)
        )
    }

    companion object {
        private const val PREFS_NAME = "sakuojol_prefs"
        private const val KEY_TRANSACTIONS = "transactions_json"
        private const val KEY_DEPOSITS = "deposits_json"
        private const val KEY_TARGET = "service_target"
        private const val KEY_AUTO_AMOUNT = "daily_auto_amount"
        private const val KEY_AUTO_ENABLED = "auto_enabled"
    }
}
