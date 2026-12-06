package com.example.afinal.domain.map

import com.example.afinal.domain.enemy.Enemy
import com.example.afinal.domain.enemy.EnemyFactory
import com.example.afinal.domain.event.RandomEvent
import com.example.afinal.domain.event.RandomEventCatalog
import kotlin.random.Random

enum class NodeType(val label: String, val spriteKey: String) {
    BATTLE("일반 전투", "ic_node_battle"),
    ELITE("엘리트", "ic_node_elite"),
    EVENT("미지(?)", "ic_node_event"),
    REST("휴식처", "ic_node_rest"),
    SHOP("상점", "ic_node_shop"),
    BOSS("보스", "ic_node_boss")
}

sealed class NodeEntryResult {
    data class StartBattle(val enemy: Enemy) : NodeEntryResult()
    data class OpenEvent(val event: RandomEvent) : NodeEntryResult()
    data object OpenRest : NodeEntryResult()
    data object OpenShop : NodeEntryResult()
}

/**
 * Abstract base class for branching dungeon map nodes.
 * Each concrete node implements [enter] polymorphically.
 */
abstract class MapNode(
    val id: String,
    val act: Int,
    val floor: Int,
    val column: Int,
    val type: NodeType,
    val nextNodeIds: List<String>
) {
    val label: String get() = type.label
    val spriteKey: String get() = type.spriteKey

    abstract fun enter(random: Random = Random.Default, ascensionLevel: Int = 0): NodeEntryResult
}

class BattleNode(
    id: String,
    floor: Int,
    column: Int,
    nextNodeIds: List<String>,
    act: Int = 1
) : MapNode(id, act, floor, column, NodeType.BATTLE, nextNodeIds) {
    override fun enter(random: Random, ascensionLevel: Int): NodeEntryResult =
        NodeEntryResult.StartBattle(EnemyFactory.createNormalEnemy(act, floor, random, ascensionLevel))
}

class EliteNode(
    id: String,
    floor: Int,
    column: Int,
    nextNodeIds: List<String>,
    act: Int = 1
) : MapNode(id, act, floor, column, NodeType.ELITE, nextNodeIds) {
    override fun enter(random: Random, ascensionLevel: Int): NodeEntryResult =
        NodeEntryResult.StartBattle(EnemyFactory.createEliteEnemy(act, floor, ascensionLevel))
}

class EventNode(
    id: String,
    floor: Int,
    column: Int,
    nextNodeIds: List<String>,
    act: Int = 1
) : MapNode(id, act, floor, column, NodeType.EVENT, nextNodeIds) {
    override fun enter(random: Random, ascensionLevel: Int): NodeEntryResult =
        NodeEntryResult.OpenEvent(RandomEventCatalog.randomEvent(random))
}

class RestNode(
    id: String,
    floor: Int,
    column: Int,
    nextNodeIds: List<String>,
    act: Int = 1
) : MapNode(id, act, floor, column, NodeType.REST, nextNodeIds) {
    override fun enter(random: Random, ascensionLevel: Int): NodeEntryResult = NodeEntryResult.OpenRest
}

class ShopNode(
    id: String,
    floor: Int,
    column: Int,
    nextNodeIds: List<String>,
    act: Int = 1
) : MapNode(id, act, floor, column, NodeType.SHOP, nextNodeIds) {
    override fun enter(random: Random, ascensionLevel: Int): NodeEntryResult = NodeEntryResult.OpenShop
}

class BossNode(
    id: String,
    floor: Int,
    column: Int,
    act: Int = 1
) : MapNode(id, act, floor, column, NodeType.BOSS, emptyList()) {
    override fun enter(random: Random, ascensionLevel: Int): NodeEntryResult =
        NodeEntryResult.StartBattle(EnemyFactory.createBossEnemy(act, ascensionLevel))
}

/**
 * Generates a 17-floor branching dungeon map for Acts 1..4 (matching Slay the Spire Act length).
 * Guarantees:
 * - Floor 1: Starting Normal Battles
 * - Floors 2..15: 2~3 branching lanes (Battle / Elite / Shop / Rest)
 * - Floor 16: Pre-boss Rest Site
 * - Floor 17: Act Boss
 * - STRICT INVARIANT: No RestNode may ever connect directly to another RestNode.
 */
object MapGenerator {
    const val TOTAL_FLOORS: Int = 17

    fun actTitle(act: Int): String = when (act) {
        1 -> "1막: 석조 첨탑"
        2 -> "2막: 심연의 도시"
        3 -> "3막: 시간의 성채"
        else -> "종막: 첨탑의 심장"
    }

    fun generateAct1Map(random: Random = Random.Default): List<MapNode> =
        generateActMap(act = 1, random = random)

    fun generateActMap(act: Int, random: Random = Random.Default): List<MapNode> {
        val columnsByFloor = Array(TOTAL_FLOORS + 1) { emptyList<Int>() }
        columnsByFloor[1] = listOf(0, 2)
        for (floor in 2..TOTAL_FLOORS - 2) {
            columnsByFloor[floor] = if (floor % 2 == 0) listOf(0, 1, 2) else listOf(0, 2)
        }
        columnsByFloor[TOTAL_FLOORS - 1] = listOf(1)
        columnsByFloor[TOTAL_FLOORS] = listOf(1)

        // Precompute outgoing edges from floor -> floor+1
        val edgesByNode = mutableMapOf<String, List<String>>()
        val parentsByNode = mutableMapOf<String, MutableList<String>>()

        for (floor in 1 until TOTAL_FLOORS) {
            val fromCols = columnsByFloor[floor]
            val toCols = columnsByFloor[floor + 1]
            for (c in fromCols) {
                val fromId = nodeId(act, floor, c)
                val targets = when {
                    toCols.size == 1 -> listOf(toCols.first())
                    fromCols.size == 2 && toCols.size == 3 -> if (c == 0) listOf(0, 1) else listOf(1, 2)
                    fromCols.size == 3 && toCols.size == 2 -> when (c) {
                        0 -> listOf(0)
                        1 -> listOf(0, 2)
                        else -> listOf(2)
                    }
                    else -> listOf(toCols.minBy { kotlin.math.abs(it - c) })
                }
                val targetIds = targets.map { nodeId(act, floor + 1, it) }
                edgesByNode[fromId] = targetIds
                for (tid in targetIds) {
                    parentsByNode.getOrPut(tid) { mutableListOf() }.add(fromId)
                }
            }
        }

        // Assign node types bottom-up enforcing strict no-consecutive-Rest rule
        val typeByNode = mutableMapOf<String, NodeType>()
        for (floor in 1..TOTAL_FLOORS) {
            for (col in columnsByFloor[floor]) {
                val id = nodeId(act, floor, col)
                val type = when (floor) {
                    1 -> NodeType.BATTLE
                    TOTAL_FLOORS - 1 -> NodeType.REST
                    TOTAL_FLOORS -> NodeType.BOSS
                    else -> pickFloorNodeType(
                        floor = floor,
                        col = col,
                        parentTypes = parentsByNode[id].orEmpty().mapNotNull { typeByNode[it] },
                        random = random
                    )
                }
                typeByNode[id] = type
            }
        }

        val nodes = mutableListOf<MapNode>()
        for (floor in 1..TOTAL_FLOORS) {
            for (col in columnsByFloor[floor]) {
                val id = nodeId(act, floor, col)
                val nextIds = edgesByNode[id].orEmpty()
                val type = typeByNode.getValue(id)
                nodes.add(createNode(id, act, floor, col, type, nextIds))
            }
        }
        return nodes
    }

    private fun pickFloorNodeType(
        floor: Int,
        col: Int,
        parentTypes: List<NodeType>,
        random: Random
    ): NodeType {
        // Floor 48 connects to Floor 49 (guaranteed REST), so Floor 48 must NEVER be REST
        val restAllowed = floor >= 4 &&
            floor < TOTAL_FLOORS - 2 &&
            parentTypes.none { it == NodeType.REST }

        val eliteAllowed = floor >= 5 && parentTypes.none { it == NodeType.ELITE }
        val shopAllowed = floor >= 3 && parentTypes.none { it == NodeType.SHOP }

        // Ensure reliable Shops and Elites in every 17-floor Act for pacing and Hidden Act 4 keys
        if ((floor == 6 || floor == 12) && col == 1 && shopAllowed) return NodeType.SHOP
        if ((floor == 8 || floor == 13) && col == 0 && eliteAllowed) return NodeType.ELITE

        val roll = random.nextInt(100)
        return when {
            restAllowed && roll < 15 -> NodeType.REST
            eliteAllowed && roll < 28 -> NodeType.ELITE
            shopAllowed && roll < 38 -> NodeType.SHOP
            floor >= 2 && roll < 60 -> NodeType.EVENT
            else -> NodeType.BATTLE
        }
    }

    private fun nodeId(act: Int, floor: Int, col: Int): String = "a${act}_f${floor}_c$col"

    fun createNode(
        id: String,
        act: Int,
        floor: Int,
        column: Int,
        type: NodeType,
        nextIds: List<String>
    ): MapNode = when (type) {
        NodeType.BATTLE -> BattleNode(id, floor, column, nextIds, act)
        NodeType.ELITE -> EliteNode(id, floor, column, nextIds, act)
        NodeType.EVENT -> EventNode(id, floor, column, nextIds, act)
        NodeType.REST -> RestNode(id, floor, column, nextIds, act)
        NodeType.SHOP -> ShopNode(id, floor, column, nextIds, act)
        NodeType.BOSS -> BossNode(id, floor, column, act)
    }
}
