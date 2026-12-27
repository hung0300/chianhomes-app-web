package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.BookingRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.chianDataStore: DataStore<Preferences> by preferencesDataStore(name = "chian_homes_prefs")

class ChianPreferencesRepository(private val context: Context) {

    private val favoriteRoomIdsKey = stringSetPreferencesKey("favorite_room_ids")
    private val bookingsJsonKey = stringPreferencesKey("saved_bookings_json")
    private val languageCodeKey = stringPreferencesKey("app_language_code")
    private val darkModeKey = booleanPreferencesKey("app_dark_mode_enabled")
    private val heritageStampsKey = stringPreferencesKey("heritage_passport_stamps_json")

    val isDarkMode: Flow<Boolean?> = context.chianDataStore.data.map { prefs ->
        prefs[darkModeKey]
    }

    val appLanguage: Flow<AppLanguage> = context.chianDataStore.data.map { prefs ->
        if (prefs[languageCodeKey] == AppLanguage.EN.code) AppLanguage.EN else AppLanguage.VI
    }

    val favoriteRoomIds: Flow<Set<String>> = context.chianDataStore.data.map { prefs ->
        prefs[favoriteRoomIdsKey] ?: emptySet()
    }

    val savedBookings: Flow<List<BookingRecord>> = context.chianDataStore.data.map { prefs ->
        decodeBookings(prefs[bookingsJsonKey] ?: "[]")
    }

    val heritageStamps: Flow<Map<String, String>> = context.chianDataStore.data.map { prefs ->
        decodeHeritageStamps(prefs[heritageStampsKey] ?: "{}")
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.chianDataStore.edit { prefs ->
            prefs[darkModeKey] = enabled
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.chianDataStore.edit { prefs ->
            prefs[languageCodeKey] = language.code
        }
    }

    suspend fun toggleFavoriteRoom(roomId: String) {
        context.chianDataStore.edit { prefs ->
            val current = prefs[favoriteRoomIdsKey] ?: emptySet()
            prefs[favoriteRoomIdsKey] = if (roomId in current) {
                current - roomId
            } else {
                current + roomId
            }
        }
    }

    suspend fun saveBooking(record: BookingRecord) {
        context.chianDataStore.edit { prefs ->
            val existing = decodeBookings(prefs[bookingsJsonKey] ?: "[]")
            val updated = listOf(record) + existing.filterNot { it.code == record.code }
            prefs[bookingsJsonKey] = encodeBookings(updated.take(20))
        }
    }

    suspend fun deleteBooking(code: String) {
        context.chianDataStore.edit { prefs ->
            val existing = decodeBookings(prefs[bookingsJsonKey] ?: "[]")
            prefs[bookingsJsonKey] = encodeBookings(existing.filterNot { it.code == code })
        }
    }

    suspend fun toggleHeritageStamp(siteId: String, dateLabel: String) {
        context.chianDataStore.edit { prefs ->
            val existing = decodeHeritageStamps(prefs[heritageStampsKey] ?: "{}").toMutableMap()
            if (siteId in existing) {
                existing.remove(siteId)
            } else {
                existing[siteId] = dateLabel
            }
            prefs[heritageStampsKey] = encodeHeritageStamps(existing)
        }
    }

    private fun encodeHeritageStamps(stamps: Map<String, String>): String {
        val obj = JSONObject()
        stamps.forEach { (id, date) ->
            obj.put(id, date)
        }
        return obj.toString()
    }

    private fun decodeHeritageStamps(raw: String): Map<String, String> {
        return runCatching {
            val obj = JSONObject(raw)
            val result = mutableMapOf<String, String>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                result[key] = obj.optString(key, "")
            }
            result.toMap()
        }.getOrDefault(emptyMap())
    }

    private fun encodeBookings(records: List<BookingRecord>): String {
        val array = JSONArray()
        records.forEach { rec ->
            val obj = JSONObject().apply {
                put("code", rec.code)
                put("roomId", rec.roomId)
                put("roomName", rec.roomName)
                put("branchName", rec.branchName)
                put("checkInLabel", rec.checkInLabel)
                put("checkOutLabel", rec.checkOutLabel)
                put("nights", rec.nights)
                put("adults", rec.adults)
                put("children", rec.children)
                put("guestName", rec.guestName)
                put("guestPhone", rec.guestPhone)
                put("guestEmail", rec.guestEmail)
                put("addOns", JSONArray(rec.selectedAddOnNames))
                put("specialRequest", rec.specialRequest)
                put("totalVnd", rec.totalVnd)
                put("createdTimestamp", rec.createdTimestamp)
            }
            array.put(obj)
        }
        return array.toString()
    }

    private fun decodeBookings(raw: String): List<BookingRecord> {
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val addOnsArr = obj.optJSONArray("addOns") ?: JSONArray()
                    val addOns = buildList {
                        for (j in 0 until addOnsArr.length()) {
                            add(addOnsArr.optString(j))
                        }
                    }
                    add(
                        BookingRecord(
                            code = obj.getString("code"),
                            roomId = obj.getString("roomId"),
                            roomName = obj.getString("roomName"),
                            branchName = obj.getString("branchName"),
                            checkInLabel = obj.getString("checkInLabel"),
                            checkOutLabel = obj.getString("checkOutLabel"),
                            nights = obj.getInt("nights"),
                            adults = obj.getInt("adults"),
                            children = obj.getInt("children"),
                            guestName = obj.getString("guestName"),
                            guestPhone = obj.getString("guestPhone"),
                            guestEmail = obj.optString("guestEmail", ""),
                            selectedAddOnNames = addOns,
                            specialRequest = obj.optString("specialRequest", ""),
                            totalVnd = obj.getLong("totalVnd"),
                            createdTimestamp = obj.getLong("createdTimestamp"),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
