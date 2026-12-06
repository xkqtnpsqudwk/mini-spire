package com.example.afinal.data

import android.content.Context
import android.content.SharedPreferences
import com.example.afinal.domain.model.RunRecord
import org.json.JSONArray
import org.json.JSONObject

/**
 * Abstraction for persisting and loading completed run history.
 */
interface RunRecordRepository {
    fun saveRecord(record: RunRecord)
    fun loadRecords(): List<RunRecord>
    fun clearRecords()
    fun getMaxUnlockedAscension(): Int = 0
    fun unlockAscensionUpTo(level: Int) {}
}

/**
 * SharedPreferences + JSON implementation of [RunRecordRepository].
 */
class SharedPrefsRunRecordRepository(
    context: Context
) : RunRecordRepository {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun saveRecord(record: RunRecord) {
        val current = loadRecords().toMutableList()
        current.add(0, record)
        val trimmed = current.take(MAX_RECORDS)
        val array = JSONArray()
        for (item in trimmed) {
            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("timestampMillis", item.timestampMillis)
                    put("isVictory", item.isVictory)
                    put("floorReached", item.floorReached)
                    put("enemiesDefeated", item.enemiesDefeated)
                    put("deckSize", item.deckSize)
                    put("relicCount", item.relicCount)
                    put("heroName", item.heroName)
                    put("actReached", item.actReached)
                    put("isTrueVictory", item.isTrueVictory)
                    put("ascensionLevel", item.ascensionLevel)
                }
            )
        }
        prefs.edit().putString(KEY_RECORDS, array.toString()).apply()
    }

    override fun getMaxUnlockedAscension(): Int =
        prefs.getInt(KEY_MAX_ASCENSION, 0).coerceIn(0, MAX_ASCENSION)

    override fun unlockAscensionUpTo(level: Int) {
        val clamped = level.coerceIn(0, MAX_ASCENSION)
        if (clamped > getMaxUnlockedAscension()) {
            prefs.edit().putInt(KEY_MAX_ASCENSION, clamped).apply()
        }
    }

    override fun loadRecords(): List<RunRecord> {
        val raw = prefs.getString(KEY_RECORDS, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        RunRecord(
                            id = obj.getString("id"),
                            timestampMillis = obj.getLong("timestampMillis"),
                            isVictory = obj.getBoolean("isVictory"),
                            floorReached = obj.getInt("floorReached"),
                            enemiesDefeated = obj.getInt("enemiesDefeated"),
                            deckSize = obj.getInt("deckSize"),
                            relicCount = obj.getInt("relicCount"),
                            heroName = obj.optString("heroName", "아이언나이트"),
                            actReached = obj.optInt("actReached", 1),
                            isTrueVictory = obj.optBoolean("isTrueVictory", false),
                            ascensionLevel = obj.optInt("ascensionLevel", 0)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    override fun clearRecords() {
        prefs.edit().remove(KEY_RECORDS).apply()
    }

    companion object {
        private const val PREFS_NAME = "mini_spire_records"
        private const val KEY_RECORDS = "run_records_json"
        private const val KEY_MAX_ASCENSION = "max_unlocked_ascension"
        private const val MAX_RECORDS = 30
        const val MAX_ASCENSION = 5
    }
}

class InMemoryRunRecordRepository : RunRecordRepository {
    private val records = mutableListOf<RunRecord>()
    private var maxAscension = 0

    override fun saveRecord(record: RunRecord) {
        records.add(0, record)
    }

    override fun loadRecords(): List<RunRecord> = records.toList()

    override fun clearRecords() {
        records.clear()
    }

    override fun getMaxUnlockedAscension(): Int = maxAscension

    override fun unlockAscensionUpTo(level: Int) {
        if (level > maxAscension) maxAscension = level.coerceAtMost(5)
    }
}
