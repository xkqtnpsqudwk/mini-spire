package com.example.afinal.domain.event

import com.example.afinal.domain.card.CardCatalog
import com.example.afinal.domain.card.InjuryCurseCard
import com.example.afinal.domain.card.RegretCurseCard
import com.example.afinal.domain.card.RewardSource
import com.example.afinal.domain.model.Player
import com.example.afinal.domain.potion.PotionCatalog
import com.example.afinal.domain.relic.RelicCatalog
import kotlin.math.roundToInt
import kotlin.random.Random

data class EventOption(
    val id: String,
    val label: String,
    val hint: String,
    val isEnabled: (Player) -> Boolean = { true },
    val execute: (Player, Random) -> String
)

data class RandomEvent(
    val id: String,
    val title: String,
    val narrative: String,
    val options: List<EventOption>
)

/**
 * 10 Slay-the-Spire inspired risk-reward Mystery (?) events for branching map exploration.
 */
object RandomEventCatalog {

    fun randomEvent(random: Random = Random.Default): RandomEvent =
        allEvents()[random.nextInt(allEvents().size)]

    fun allEvents(): List<RandomEvent> = listOf(
        RandomEvent(
            id = "blood_altar",
            title = "피의 제단",
            narrative = "검붉은 수정 제단이 맥박처럼 빛나고 있습니다. 피를 바치면 고대의 유물을 얻을 수 있을 것 같습니다.",
            options = listOf(
                EventOption(
                    id = "offer_blood",
                    label = "피를 바친다",
                    hint = "HP -10 · 무작위 유물 1개 획득",
                    isEnabled = { it.hp > 10 },
                    execute = { player, rng ->
                        player.takeDirectDamage(10)
                        val relic = RelicCatalog.allObtainableRelics()
                            .filterNot { player.hasRelic(it.id) }
                            .shuffled(rng)
                            .firstOrNull()
                        if (relic != null) {
                            player.addRelic(relic)
                            "피를 바쳐 유물 [${relic.name}]을(를) 얻었습니다!"
                        } else {
                            player.addGold(80)
                            "모든 유물을 보유 중이라 대신 80 골드를 얻었습니다."
                        }
                    }
                ),
                EventOption(
                    id = "leave",
                    label = "그냥 지나친다",
                    hint = "변화 없음",
                    execute = { _, _ -> "조용히 제단을 뒤로하고 떠났습니다." }
                )
            )
        ),
        RandomEvent(
            id = "ancient_forge",
            title = "고대의 모루",
            narrative = "꺼지지 않는 푸른 불꽃이 타오르는 대장간을 발견했습니다. 무기와 주문을 벼릴 수 있습니다.",
            options = listOf(
                EventOption(
                    id = "upgrade_two",
                    label = "무작위 카드 2장 강화",
                    hint = "강화 가능한 카드 2장 즉시 강화",
                    execute = { player, rng ->
                        val candidates = player.masterDeck
                            .filter { !it.isUpgraded && it.canBeUpgraded }
                            .shuffled(rng)
                            .take(2)
                        candidates.forEach { player.upgradeCardInMasterDeck(it.instanceId) }
                        if (candidates.isEmpty()) "강화할 카드가 없어 휴식만 취했습니다."
                        else "${candidates.joinToString(", ") { it.baseName }} 카드를 강화했습니다!"
                    }
                ),
                EventOption(
                    id = "rest_heal",
                    label = "불빛 아래서 휴식",
                    hint = "HP +20% 회복",
                    execute = { player, _ ->
                        val healed = player.heal((player.maxHp * 0.20).roundToInt())
                        "따뜻한 불빛 아래서 HP +$healed 회복했습니다."
                    }
                )
            )
        ),
        RandomEvent(
            id = "cursed_chest",
            title = "저주받은 보물상자",
            narrative = "황금빛 보물이 가득 찬 상자입니다. 하지만 불길한 검은 안개가 자물쇠를 감싸고 있습니다.",
            options = listOf(
                EventOption(
                    id = "open_chest",
                    label = "상자를 연다",
                    hint = "+110 골드 · 저주 [후회] 1장 획득",
                    execute = { player, _ ->
                        player.addGold(110)
                        player.addCardToMasterDeck(RegretCurseCard())
                        "110 골드를 챙겼지만 [후회] 저주가 덱에 스며들었습니다..."
                    }
                ),
                EventOption(
                    id = "ignore_chest",
                    label = "건드리지 않는다",
                    hint = "안전하게 이동",
                    execute = { _, _ -> "불길한 상자를 무시하고 발걸음을 옮겼습니다." }
                )
            )
        ),
        RandomEvent(
            id = "purifying_spring",
            title = "정화의 샘",
            narrative = "맑은 은빛 물이 솟아오르는 샘입니다. 불필요한 카드나 상처를 씻어낼 수 있습니다.",
            options = listOf(
                EventOption(
                    id = "remove_weakest",
                    label = "기본/저주 카드 1장 정화",
                    hint = "덱에서 저주 또는 기본 카드 1장 무료 제거",
                    isEnabled = { it.masterDeck.size > 1 },
                    execute = { player, _ ->
                        val target = player.masterDeck.firstOrNull { !it.isPlayable && it.canBeRemovedAtShop }
                            ?: player.masterDeck.firstOrNull { it.canBeRemovedAtShop }
                        if (target != null && player.removeCardFromMasterDeck(target.instanceId)) {
                            "[${target.displayName}] 카드를 깨끗이 정화했습니다!"
                        } else {
                            "제거할 수 있는 카드가 없습니다."
                        }
                    }
                ),
                EventOption(
                    id = "drink_water",
                    label = "샘물을 마신다",
                    hint = "최대 HP +5 증가",
                    execute = { player, _ ->
                        player.increaseMaxHp(5)
                        "맑은 샘물을 마셔 최대 HP가 +5 증가했습니다!"
                    }
                )
            )
        ),
        RandomEvent(
            id = "wandering_alchemist",
            title = "떠돌이 연금술사",
            narrative = "수상한 약병을 가득 멘 연금술사가 말을 걸어옵니다. '모험가여, 귀한 물약 하나 시험해 보겠나?'",
            options = listOf(
                EventOption(
                    id = "buy_potion",
                    label = "물약 2개 구매 (50 골드)",
                    hint = "골드 -50 · 무작위 물약 최대 2개 획득",
                    isEnabled = { it.gold >= 50 && it.hasPotionSpace },
                    execute = { player, rng ->
                        player.spendGold(50)
                        val gained = mutableListOf<String>()
                        repeat(2) {
                            if (player.hasPotionSpace) {
                                val p = PotionCatalog.randomPotion(rng)
                                if (player.addPotion(p)) gained.add(p.name)
                            }
                        }
                        "연금술사에게 [${gained.joinToString(", ")}]을(를) 얻었습니다!"
                    }
                ),
                EventOption(
                    id = "free_sample",
                    label = "무료 시음병만 받기",
                    hint = "무작위 물약 1개 획득",
                    isEnabled = { it.hasPotionSpace },
                    execute = { player, rng ->
                        val p = PotionCatalog.randomPotion(rng)
                        player.addPotion(p)
                        "시음용 [${p.name}] 1개를 받았습니다."
                    }
                ),
                EventOption(
                    id = "decline",
                    label = "거절한다",
                    hint = "변화 없음",
                    execute = { _, _ -> "정중히 거절하고 길을 계속 갔습니다." }
                )
            )
        ),
        RandomEvent(
            id = "golden_shrine",
            title = "황금 성소",
            narrative = "빛나는 황금 조각상이 여행자를 반깁니다. 기도하거나 금화를 떼어낼 수 있습니다.",
            options = listOf(
                EventOption(
                    id = "pray",
                    label = "성소에 기도한다",
                    hint = "+55 골드",
                    execute = { player, _ ->
                        player.addGold(55)
                        "성소의 축복으로 55 골드를 얻었습니다!"
                    }
                ),
                EventOption(
                    id = "desecrate",
                    label = "황금을 뜯어낸다",
                    hint = "+150 골드 · 저주 [부상] 1장 획득",
                    execute = { player, _ ->
                        player.addGold(150)
                        player.addCardToMasterDeck(InjuryCurseCard())
                        "150 골드를 얻었지만 [부상] 저주를 받았습니다."
                    }
                )
            )
        ),
        RandomEvent(
            id = "forgotten_library",
            title = "잊혀진 도서관",
            narrative = "먼지 쌓인 서가 사이로 희귀한 고대 비술서 한 권이 빛나고 있습니다.",
            options = listOf(
                EventOption(
                    id = "read_tome",
                    label = "희귀 비술서를 읽는다",
                    hint = "직업 희귀 카드 1장 즉시 획득",
                    execute = { player, rng ->
                        val rare = CardCatalog.randomRewardChoices(
                            count = 1,
                            extraFactories = player.heroClass.classRewardFactories(),
                            source = RewardSource.BOSS_BATTLE,
                            random = rng
                        ).firstOrNull()
                        if (rare != null) {
                            player.addCardToMasterDeck(rare)
                            "희귀 카드 [${rare.displayName}]을(를) 익혔습니다!"
                        } else {
                            "책장이 텅 비어 있었습니다."
                        }
                    }
                ),
                EventOption(
                    id = "nap",
                    label = "조용히 눈을 붙인다",
                    hint = "HP +25% 회복",
                    execute = { player, _ ->
                        val healed = player.heal((player.maxHp * 0.25).roundToInt())
                        "도서관에서 쉬어 HP +$healed 회복했습니다."
                    }
                )
            )
        ),
        RandomEvent(
            id = "shadow_merchant",
            title = "어둠의 거래상",
            narrative = "망토를 깊게 눌러쓴 상인이 속삭입니다. '생명력 조금과 내 귀한 물건을 바꾸지 않겠나?'",
            options = listOf(
                EventOption(
                    id = "trade_hp_gold",
                    label = "체력 8을 내주고 90 골드 받기",
                    hint = "HP -8 · +90 골드",
                    isEnabled = { it.hp > 8 },
                    execute = { player, _ ->
                        player.takeDirectDamage(8)
                        player.addGold(90)
                        "체력 8을 대가로 90 골드를 거래했습니다."
                    }
                ),
                EventOption(
                    id = "walk_away",
                    label = "거래를 거절한다",
                    hint = "변화 없음",
                    execute = { _, _ -> "수상한 거래상을 뒤로하고 자리를 떴습니다." }
                )
            )
        ),
        RandomEvent(
            id = "mana_fountain",
            title = "마력의 분수",
            narrative = "푸른 비전 에너지가 솟구치는 분수입니다. 손을 담그면 내면의 힘이 깨어납니다.",
            options = listOf(
                EventOption(
                    id = "absorb_mana",
                    label = "마력을 흡수한다",
                    hint = "최대 HP +7 증가 · HP +7 회복",
                    execute = { player, _ ->
                        player.increaseMaxHp(7)
                        "마력을 흡수해 최대 HP가 +7 증가했습니다!"
                    }
                ),
                EventOption(
                    id = "bottle_mana",
                    label = "병에 담아둔다",
                    hint = "무작위 물약 1개 + 30 골드",
                    execute = { player, rng ->
                        player.addGold(30)
                        val p = PotionCatalog.randomPotion(rng)
                        val added = player.addPotion(p)
                        if (added) "30 골드와 [${p.name}]을(를) 얻었습니다!"
                        else "물약 슬롯이 가득 차 30 골드만 챙겼습니다."
                    }
                )
            )
        ),
        RandomEvent(
            id = "spire_blessing",
            title = "첨탑의 축복",
            narrative = "빛줄기가 천장에서 내려와 당신의 앞길을 비춥니다.",
            options = listOf(
                EventOption(
                    id = "full_heal",
                    label = "치유의 빛을 받는다",
                    hint = "HP +35% 회복",
                    execute = { player, _ ->
                        val healed = player.heal((player.maxHp * 0.35).roundToInt())
                        "축복의 빛으로 HP +$healed 회복했습니다!"
                    }
                ),
                EventOption(
                    id = "power_blessing",
                    label = "강화의 빛을 받는다",
                    hint = "무작위 카드 1장 강화 · +40 골드",
                    execute = { player, rng ->
                        player.addGold(40)
                        val card = player.masterDeck.filter { !it.isUpgraded && it.canBeUpgraded }.shuffled(rng).firstOrNull()
                        if (card != null) {
                            player.upgradeCardInMasterDeck(card.instanceId)
                            "40 골드와 함께 [${card.baseName}] 카드가 강화되었습니다!"
                        } else {
                            "40 골드를 얻었습니다!"
                        }
                    }
                )
            )
        )
    )
}
