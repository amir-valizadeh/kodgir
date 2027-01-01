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
    val timestampMs: Long,
    val packageName: String = ""
)

object OtpStore {

    private const val MAX_HISTORY_SIZE = 15
    private val KEY_AUTO_COPY_ENABLED = booleanPreferencesKey("auto_copy_enabled")
    private val KEY_AUTO_CLEAR_CLIPBOARD = booleanPreferencesKey("auto_clear_clipboard")
    private val KEY_AUTO_MARK_READ = booleanPreferencesKey("auto_mark_read")
    private val KEY_KEEP_ALIVE_NOTIFICATION = booleanPreferencesKey("keep_alive_notification")
    private val KEY_RECENT_CODES_JSON = stringPreferencesKey("recent_codes_json")
    private val KEY_MUTED_PACKAGES_JSON = stringPreferencesKey("muted_packages_json")

    fun autoCopyEnabledFlow(context: Context): Flow<Boolean> =
        context.applicationContext.otpDataStore.data.map { prefs ->
            prefs[KEY_AUTO_COPY_ENABLED] ?: true
        }

    fun autoClearClipboardFlow(context: Context): Flow<Boolean> =
        context.applicationContext.otpDataStore.data.map { prefs ->
            prefs[KEY_AUTO_CLEAR_CLIPBOARD] ?: false
        }

    fun autoMarkReadFlow(context: Context): Flow<Boolean> =
        context.applicationContext.otpDataStore.data.map { prefs ->
            prefs[KEY_AUTO_MARK_READ] ?: false
        }

    fun keepAliveNotificationFlow(context: Context): Flow<Boolean> =
        context.applicationContext.otpDataStore.data.map { prefs ->
            prefs[KEY_KEEP_ALIVE_NOTIFICATION] ?: false
        }

    fun recentCodesFlow(context: Context): Flow<List<OtpRecord>> =
        context.applicationContext.otpDataStore.data.map { prefs ->
            parseRecords(prefs[KEY_RECENT_CODES_JSON])
        }

    fun mutedPackagesFlow(context: Context): Flow<Map<String, String>> =
        context.applicationContext.otpDataStore.data.map { prefs ->
            parseMutedPackages(prefs[KEY_MUTED_PACKAGES_JSON])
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

    suspend fun isAutoMarkReadEnabled(context: Context): Boolean =
        autoMarkReadFlow(context).first()

    suspend fun setAutoMarkRead(context: Context, enabled: Boolean) {
        context.applicationContext.otpDataStore.edit { prefs ->
            prefs[KEY_AUTO_MARK_READ] = enabled
        }
    }

    suspend fun setKeepAliveNotification(context: Context, enabled: Boolean) {
        context.applicationContext.otpDataStore.edit { prefs ->
            prefs[KEY_KEEP_ALIVE_NOTIFICATION] = enabled
        }
    }

    suspend fun isPackageMuted(context: Context, packageName: String): Boolean {
        if (packageName.isBlank()) return false
        return mutedPackagesFlow(context).first().containsKey(packageName)
    }

    suspend fun mutePackage(context: Context, packageName: String, label: String) {
        if (packageName.isBlank()) return
        context.applicationContext.otpDataStore.edit { prefs ->
            val current = parseMutedPackages(prefs[KEY_MUTED_PACKAGES_JSON]).toMutableMap()
            current[packageName] = label.ifBlank { packageName }
            prefs[KEY_MUTED_PACKAGES_JSON] = serializeMutedPackages(current)
        }
    }

    suspend fun unmutePackage(context: Context, packageName: String) {
        context.applicationContext.otpDataStore.edit { prefs ->
            val current = parseMutedPackages(prefs[KEY_MUTED_PACKAGES_JSON]).toMutableMap()
            current.remove(packageName)
            prefs[KEY_MUTED_PACKAGES_JSON] = serializeMutedPackages(current)
        }
    }

    suspend fun addRecord(
        context: Context,
        code: String,
        source: String,
        timestampMs: Long = System.currentTimeMillis(),
        packageName: String = ""
    ) {
        context.applicationContext.otpDataStore.edit { prefs ->
            val current = parseRecords(prefs[KEY_RECENT_CODES_JSON])
            val updated = listOf(OtpRecord(code, source, timestampMs, packageName)) +
                current.take(MAX_HISTORY_SIZE - 1)
            prefs[KEY_RECENT_CODES_JSON] = serializeRecords(updated)
        }
    }

    suspend fun removeRecord(context: Context, target: OtpRecord) {
        context.applicationContext.otpDataStore.edit { prefs ->
            val current = parseRecords(prefs[KEY_RECENT_CODES_JSON])
            val index = current.indexOfFirst {
                it.code == target.code && it.timestampMs == target.timestampMs && it.source == target.source
            }
            if (index >= 0) {
                val updated = current.toMutableList().apply { removeAt(index) }
                prefs[KEY_RECENT_CODES_JSON] = serializeRecords(updated)
            }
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
                                timestampMs = obj.optLong("timestampMs", 0L),
                                packageName = obj.optString("packageName", "")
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
                .put("packageName", record.packageName)
            array.put(obj)
        }
        return array.toString()
    }

    private fun parseMutedPackages(json: String?): Map<String, String> {
        if (json.isNullOrBlank()) return emptyMap()
        return try {
            val obj = JSONObject(json)
            val result = LinkedHashMap<String, String>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                result[key] = obj.optString(key, key)
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun serializeMutedPackages(map: Map<String, String>): String {
        val obj = JSONObject()
        for ((pkg, label) in map) {
            obj.put(pkg, label)
        }
        return obj.toString()
    }
}
