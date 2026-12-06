package com.example.afinal.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

data class SavedCardEntry(
    val cardId: String,
    val isUpgraded: Boolean
)

data class SavedNodeEntry(
    val id: String,
    val act: Int,
    val floor: Int,
    val column: Int,
    val type: String,
    val nextNodeIds: List<String>
)

/**
 * Full serializable snapshot of an in-progress Mini Spire run for Save & Continue.
 */
data class SavedRunSnapshot(
    val heroId: String,
    val heroName: String,
    val hp: Int,
    val maxHp: Int,
    val gold: Int,
    val masterDeck: List<SavedCardEntry>,
    val relicIds: List<String>,
    val potionIds: List<String> = emptyList(),
    val currentAct: Int,
    val currentFloor: Int,
    val currentNodeId: String?,
    val visitedNodeIds: List<String>,
    val acquiredKeys: List<String>,
    val enemiesDefeated: Int,
    val cardRemovalCount: Int = 0,
    val ascensionLevel: Int = 0,
    val phase: String,
    val mapNodes: List<SavedNodeEntry>,
    val savedAtMillis: Long = System.currentTimeMillis()
)

interface RunSaveRepository {
    fun saveRun(snapshot: SavedRunSnapshot)
    fun loadRun(): SavedRunSnapshot?
    fun clearSavedRun()
}

class SharedPrefsRunSaveRepository(
    context: Context
) : RunSaveRepository {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun saveRun(snapshot: SavedRunSnapshot) {
        val root = JSONObject().apply {
            put("heroId", snapshot.heroId)
            put("heroName", snapshot.heroName)
            put("hp", snapshot.hp)
            put("maxHp", snapshot.maxHp)
            put("gold", snapshot.gold)
            put("currentAct", snapshot.currentAct)
            put("currentFloor", snapshot.currentFloor)
            put("currentNodeId", snapshot.currentNodeId ?: JSONObject.NULL)
            put("enemiesDefeated", snapshot.enemiesDefeated)
            put("cardRemovalCount", snapshot.cardRemovalCount)
            put("ascensionLevel", snapshot.ascensionLevel)
            put("phase", snapshot.phase)
            put("savedAtMillis", snapshot.savedAtMillis)

            put("potionIds", JSONArray().apply {
                snapshot.potionIds.forEach { put(it) }
            })

            put("masterDeck", JSONArray().apply {
                snapshot.masterDeck.forEach { card ->
                    put(JSONObject().apply {
                        put("cardId", card.cardId)
                        put("isUpgraded", card.isUpgraded)
                    })
                }
            })

            put("relicIds", JSONArray().apply {
                snapshot.relicIds.forEach { put(it) }
            })

            put("visitedNodeIds", JSONArray().apply {
                snapshot.visitedNodeIds.forEach { put(it) }
            })

            put("acquiredKeys", JSONArray().apply {
                snapshot.acquiredKeys.forEach { put(it) }
            })

            put("mapNodes", JSONArray().apply {
                snapshot.mapNodes.forEach { node ->
                    put(JSONObject().apply {
                        put("id", node.id)
                        put("act", node.act)
                        put("floor", node.floor)
                        put("column", node.column)
                        put("type", node.type)
                        put("nextNodeIds", JSONArray().apply {
                            node.nextNodeIds.forEach { put(it) }
                        })
                    })
                }
            })
        }
        prefs.edit().putString(KEY_SAVED_RUN, root.toString()).apply()
    }

    override fun loadRun(): SavedRunSnapshot? {
        val raw = prefs.getString(KEY_SAVED_RUN, null) ?: return null
        return try {
            val root = JSONObject(raw)
            val deckArr = root.getJSONArray("masterDeck")
            val deck = buildList(deckArr.length()) {
                for (i in 0 until deckArr.length()) {
                    val obj = deckArr.getJSONObject(i)
                    add(SavedCardEntry(obj.getString("cardId"), obj.optBoolean("isUpgraded", false)))
                }
            }
            val relicsArr = root.getJSONArray("relicIds")
            val relics = buildList(relicsArr.length()) {
                for (i in 0 until relicsArr.length()) add(relicsArr.getString(i))
            }
            val potionsArr = root.optJSONArray("potionIds")
            val potions = if (potionsArr != null) {
                buildList(potionsArr.length()) {
                    for (i in 0 until potionsArr.length()) add(potionsArr.getString(i))
                }
            } else {
                emptyList()
            }
            val visitedArr = root.getJSONArray("visitedNodeIds")
            val visited = buildList(visitedArr.length()) {
                for (i in 0 until visitedArr.length()) add(visitedArr.getString(i))
            }
            val keysArr = root.getJSONArray("acquiredKeys")
            val keys = buildList(keysArr.length()) {
                for (i in 0 until keysArr.length()) add(keysArr.getString(i))
            }
            val nodesArr = root.getJSONArray("mapNodes")
            val nodes = buildList(nodesArr.length()) {
                for (i in 0 until nodesArr.length()) {
                    val obj = nodesArr.getJSONObject(i)
                    val nextArr = obj.getJSONArray("nextNodeIds")
                    val nextIds = buildList(nextArr.length()) {
                        for (j in 0 until nextArr.length()) add(nextArr.getString(j))
                    }
                    add(
                        SavedNodeEntry(
                            id = obj.getString("id"),
                            act = obj.getInt("act"),
                            floor = obj.getInt("floor"),
                            column = obj.getInt("column"),
                            type = obj.getString("type"),
                            nextNodeIds = nextIds
                        )
                    )
                }
            }
            val nodeIdRaw = if (root.isNull("currentNodeId")) null else root.optString("currentNodeId", "").ifEmpty { null }
            SavedRunSnapshot(
                heroId = root.getString("heroId"),
                heroName = root.optString("heroName", "아이언나이트"),
                hp = root.getInt("hp"),
                maxHp = root.getInt("maxHp"),
                gold = root.getInt("gold"),
                masterDeck = deck,
                relicIds = relics,
                potionIds = potions,
                currentAct = root.getInt("currentAct"),
                currentFloor = root.optInt("currentFloor", 0),
                currentNodeId = nodeIdRaw,
                visitedNodeIds = visited,
                acquiredKeys = keys,
                enemiesDefeated = root.optInt("enemiesDefeated", 0),
                cardRemovalCount = root.optInt("cardRemovalCount", 0),
                ascensionLevel = root.optInt("ascensionLevel", 0),
                phase = root.optString("phase", "MAP"),
                mapNodes = nodes,
                savedAtMillis = root.optLong("savedAtMillis", 0L)
            )
        } catch (_: Exception) {
            null
        }
    }

    override fun clearSavedRun() {
        prefs.edit().remove(KEY_SAVED_RUN).apply()
    }

    companion object {
        private const val PREFS_NAME = "mini_spire_save_slot"
        private const val KEY_SAVED_RUN = "active_run_snapshot_json"
    }
}

class InMemoryRunSaveRepository : RunSaveRepository {
    private var saved: SavedRunSnapshot? = null
    override fun saveRun(snapshot: SavedRunSnapshot) { saved = snapshot }
    override fun loadRun(): SavedRunSnapshot? = saved
    override fun clearSavedRun() { saved = null }
}
