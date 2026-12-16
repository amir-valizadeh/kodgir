package com.otpcopier

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.otpDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "otp_copier_prefs"
)

data class OtpRecord(
    val code: String,
    val source: String,
    val timestampMs: Long
)

object OtpStore {

    private const val MAX_HISTORY_SIZE = 15
    private val KEY_AUTO_COPY_ENABLED = booleanPreferencesKey("auto_copy_enabled")
    private val KEY_AUTO_CLEAR_CLIPBOARD = booleanPreferencesKey("auto_clear_clipboard")
    private val KEY_RECENT_CODES_JSON = stringPreferencesKey("recent_codes_json")

    fun autoCopyEnabledFlow(context: Context): Flow<Boolean> =
        context.applicationContext.otpDataStore.data.map { prefs ->
            prefs[KEY_AUTO_COPY_ENABLED] ?: true
        }

    fun autoClearClipboardFlow(context: Context): Flow<Boolean> =
        context.applicationContext.otpDataStore.data.map { prefs ->
            prefs[KEY_AUTO_CLEAR_CLIPBOARD] ?: false
        }

    fun recentCodesFlow(context: Context): Flow<List<OtpRecord>> =
        context.applicationContext.otpDataStore.data.map { prefs ->
            parseRecords(prefs[KEY_RECENT_CODES_JSON])
        }

    suspend fun isAutoCopyEnabled(context: Context): Boolean =
        autoCopyEnabledFlow(context).first()

    suspend fun setAutoCopyEnabled(context: Context, enabled: Boolean) {
        context.applicationContext.otpDataStore.edit { prefs ->
            prefs[KEY_AUTO_COPY_ENABLED] = enabled
        }
    }

    suspend fun isAutoClearClipboardEnabled(context: Context): Boolean =
        autoClearClipboardFlow(context).first()

    suspend fun setAutoClearClipboard(context: Context, enabled: Boolean) {
        context.applicationContext.otpDataStore.edit { prefs ->
            prefs[KEY_AUTO_CLEAR_CLIPBOARD] = enabled
        }
    }

    suspend fun addRecord(
        context: Context,
        code: String,
        source: String,
        timestampMs: Long = System.currentTimeMillis()
    ) {
        context.applicationContext.otpDataStore.edit { prefs ->
            val current = parseRecords(prefs[KEY_RECENT_CODES_JSON])
            val updated = listOf(OtpRecord(code, source, timestampMs)) +
                current.take(MAX_HISTORY_SIZE - 1)
            prefs[KEY_RECENT_CODES_JSON] = serializeRecords(updated)
        }
    }

    suspend fun clearHistory(context: Context) {
        context.applicationContext.otpDataStore.edit { prefs ->
            prefs.remove(KEY_RECENT_CODES_JSON)
        }
    }

    private fun parseRecords(json: String?): List<OtpRecord> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(json)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val code = obj.optString("code", "")
                    if (code.isNotEmpty()) {
                        add(
                            OtpRecord(
                                code = code,
                                source = obj.optString("source", ""),
                                timestampMs = obj.optLong("timestampMs", 0L)
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun serializeRecords(records: List<OtpRecord>): String {
        val array = JSONArray()
        for (record in records) {
            val obj = JSONObject()
                .put("code", record.code)
                .put("source", record.source)
                .put("timestampMs", record.timestampMs)
            array.put(obj)
        }
        return array.toString()
    }
}
