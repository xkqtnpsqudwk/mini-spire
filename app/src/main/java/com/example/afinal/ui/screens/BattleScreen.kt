package com.example.afinal.ui.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.afinal.domain.card.Card
import com.example.afinal.domain.card.CardType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import com.example.afinal.ui.assets.PixelButton
import com.example.afinal.ui.assets.PixelImage
import com.example.afinal.ui.assets.SpriteSheetPlayer
import com.example.afinal.ui.components.CombatantDisplay
import com.example.afinal.ui.components.DeckViewerDialog
import com.example.afinal.ui.components.PixelCardView
import com.example.afinal.ui.components.TopHudBar
import com.example.afinal.ui.theme.AttackCoral
import com.example.afinal.ui.theme.EnergyMint
import com.example.afinal.ui.theme.GoldAccent
import com.example.afinal.ui.theme.StoneBg
import com.example.afinal.ui.theme.TextLight
import com.example.afinal.ui.theme.TextMuted
import com.example.afinal.ui.viewmodel.CombatTarget
import com.example.afinal.ui.viewmodel.GameUiState

@Composable
fun BattleScreen(
    uiState: GameUiState,
    onCardTapped: (String) -> Unit,
    onClearSelection: () -> Unit,
    onUsePotion: (Int) -> Unit = {},
    onEndTurn: () -> Unit,
    onPauseClick: () -> Unit
) {
    val battle = uiState.battle ?: return
    var viewingPile by remember { mutableStateOf<String?>(null) }
    var elapsedSeconds by remember(uiState.currentNodeId) { mutableIntStateOf(0) }
    val lifecycleOwner = LocalLifecycleOwner.current

    // 전투 경과 타이머 코루틴: 일시정지(isPaused), 화면 이탈, 앱 백그라운드 전환(ON_STOP) 시 즉시 취소
    LaunchedEffect(uiState.currentNodeId, uiState.isPaused, lifecycleOwner) {
        if (uiState.isPaused) {
            Log.d("MiniSpireCoroutine", "[BattleTimer] PAUSED at ${elapsedSeconds}s (node=${uiState.currentNodeId})")
            return@LaunchedEffect
        }
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            Log.d("MiniSpireCoroutine", "[BattleTimer] START (node=${uiState.currentNodeId}, elapsed=${elapsedSeconds}s)")
            try {
                while (true) {
                    delay(1000L)
                    elapsedSeconds += 1
                    Log.d("MiniSpireCoroutine", "[BattleTimer] TICK ${elapsedSeconds}s")
                }
            } catch (e: CancellationException) {
                Log.d("MiniSpireCoroutine", "[BattleTimer] CANCELLED at ${elapsedSeconds}s (reason=${e.message ?: "scope/lifecycle exit"})")
                throw e
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        PixelImage(
            spriteKey = "bg_battle",
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(modifier = Modifier.fillMaxSize()) {
            TopHudBar(
                act = uiState.currentAct,
                floor = uiState.floor,
                hp = uiState.playerHp,
                maxHp = uiState.playerMaxHp,
                gold = uiState.gold,
                relics = uiState.relics,
                potions = uiState.potions,
                inBattle = true,
                onUsePotion = onUsePotion,
                acquiredKeys = uiState.acquiredKeys,
                masterDeck = uiState.masterDeck,
                onPauseClick = onPauseClick
            )

            // Battle arena (tapping empty arena clears selected card)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClearSelection
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "턴 ${battle.turnNumber}",
                            color = GoldAccent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .background(StoneBg.copy(alpha = 0.8f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                        val min = elapsedSeconds / 60
                        val sec = elapsedSeconds % 60
                        Text(
                            text = "%02d:%02d".format(min, sec),
                            color = if (uiState.isPaused) AttackCoral else TextLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .background(StoneBg.copy(alpha = 0.8f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                    battle.enemy.gimmickBadgeText?.let { gimmick ->
                        Text(
                            text = gimmick,
                            color = EnergyMint,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .background(StoneBg.copy(alpha = 0.86f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                // Combatants locked into equal left/right halves with Intent directly above Enemy
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom
                ) {
                    CombatantDisplay(
                        combatant = battle.player,
                        targetSide = CombatTarget.PLAYER,
                        latestEffect = battle.latestEffect,
                        intent = null,
                        isPaused = uiState.isPaused,
                        spriteSize = 98.dp,
                        modifier = Modifier.weight(1f)
                    )
                    CombatantDisplay(
                        combatant = battle.enemy,
                        targetSide = CombatTarget.ENEMY,
                        latestEffect = battle.latestEffect,
                        intent = battle.enemyIntent,
                        isPaused = uiState.isPaused,
                        spriteSize = 98.dp,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Fixed-height combat log box so messages never shift combatants
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .background(StoneBg.copy(alpha = 0.78f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    val hintMsg = uiState.statusMessage ?: if (battle.selectedCardId != null) {
                        "선택한 카드를 한 번 더 누르면 바로 사용합니다."
                    } else {
                        null
                    }
                    hintMsg?.let { msg ->
                        Text(
                            text = msg,
                            color = if (uiState.statusMessage != null) AttackCoral else EnergyMint,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    battle.recentLogs.takeLast(2).forEach { log ->
                        Text(
                            text = log,
                            color = TextMuted,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Action Bar: Animated Energy Orb, Pile Counts, End Turn Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StoneBg.copy(alpha = 0.9f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(50.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        SpriteSheetPlayer(
                            sheetKey = "ui_energy_orb_sheet",
                            frameCount = 4,
                            frameDurationMs = 200L,
                            loop = true,
                            isPaused = uiState.isPaused,
                            fallbackSpriteKey = "ui_energy_orb",
                            modifier = Modifier.fillMaxSize()
                        )
                        Text(
                            text = "${battle.energy}/${battle.maxEnergy}",
                            color = TextLight,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier
                                .background(StoneBg.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "뽑을 더미: ${battle.drawPileCount} ▸",
                            color = EnergyMint,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .background(StoneBg, RoundedCornerShape(4.dp))
                                .clickable { viewingPile = "draw" }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                        Text(
                            text = "버린 더미: ${battle.discardPileCount} ▸",
                            color = TextMuted,
                            fontSize = 11.sp,
                            modifier = Modifier
                                .background(StoneBg, RoundedCornerShape(4.dp))
                                .clickable { viewingPile = "discard" }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                PixelButton(
                    text = "턴 종료",
                    onClick = onEndTurn,
                    modifier = Modifier.width(124.dp),
                    height = 44.dp,
                    fontSize = 14.sp
                )
            }

            // Hand of Cards (reserved height fits selected lift + badge with zero clipping)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
                    .background(StoneBg.copy(alpha = 0.94f)),
                contentAlignment = Alignment.CenterStart
            ) {
                if (battle.hand.isEmpty()) {
                    Text(
                        text = "손패가 비어 있습니다. [턴 종료]를 눌러주세요.",
                        color = TextMuted,
                        fontSize = 12.sp,
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        items(battle.hand, key = { it.instanceId }) { card ->
                            val (dynamicDesc, descColor) = remember(
                                card.instanceId,
                                card.description,
                                battle.player.statuses,
                                battle.enemy.statuses
                            ) {
                                computeDynamicCardPreview(card, battle.player.statuses, battle.enemy.statuses)
                            }
                            PixelCardView(
                                card = card,
                                canAfford = battle.energy >= card.cost,
                                isSelected = battle.selectedCardId == card.instanceId,
                                onClick = { onCardTapped(card.instanceId) },
                                descriptionOverride = dynamicDesc,
                                descriptionAccentColor = descColor
                            )
                        }
                    }
                }
            }
        }
    }

    if (viewingPile == "draw") {
        DeckViewerDialog(
            cards = battle.drawPile,
            title = "뽑을 더미",
            onDismiss = { viewingPile = null }
        )
    } else if (viewingPile == "discard") {
        DeckViewerDialog(
            cards = battle.discardPile,
            title = "버린 더미",
            onDismiss = { viewingPile = null }
        )
    }
}

private val DAMAGE_REGEX = Regex("피해 (\\d+)")

/**
 * Dynamically previews modified Attack card damage reflecting Strength, Temp Strength,
 * Spell Charge, Accuracy (for Shiv), Double Damage, Weak, and Enemy Vulnerable.
 */
private fun computeDynamicCardPreview(
    card: Card,
    playerStatuses: List<com.example.afinal.ui.viewmodel.StatusUiModel>,
    enemyStatuses: List<com.example.afinal.ui.viewmodel.StatusUiModel>
): Pair<String?, androidx.compose.ui.graphics.Color?> {
    if (card.type != CardType.ATTACK) return null to null
    val raw = card.description
    if (!DAMAGE_REGEX.containsMatchIn(raw)) return null to null

    val strength = (playerStatuses.find { it.id == "strength" }?.stacks ?: 0) +
        (playerStatuses.find { it.id == "temp_strength" }?.stacks ?: 0)
    val spellCharge = playerStatuses.find { it.id == "spell_charge" }?.stacks ?: 0
    val accuracy = if (card.cardId == "shadow_shiv") (playerStatuses.find { it.id == "accuracy" }?.stacks ?: 0) else 0
    val isDouble = (playerStatuses.find { it.id == "double_damage_turn" }?.stacks ?: 0) > 0
    val isWeak = (playerStatuses.find { it.id == "weak" }?.stacks ?: 0) > 0
    val isVuln = (enemyStatuses.find { it.id == "vulnerable" }?.stacks ?: 0) > 0

    if (strength == 0 && spellCharge == 0 && accuracy == 0 && !isDouble && !isWeak && !isVuln) {
        return null to null
    }

    var boosted = false
    var reduced = false
    val updated = DAMAGE_REGEX.replace(raw) { match ->
        val base = match.groupValues[1].toIntOrNull() ?: return@replace match.value
        var calc = (base + strength + spellCharge + accuracy).coerceAtLeast(0)
        if (isDouble) calc *= 2
        if (isWeak) calc = (calc * 0.75).toInt()
        if (isVuln) calc = (calc * 1.5).toInt()
        if (calc > base) boosted = true else if (calc < base) reduced = true
        "피해 $calc"
    }
    val accent = when {
        boosted -> EnergyMint
        reduced -> AttackCoral
        else -> null
    }
    return updated to accent
}
