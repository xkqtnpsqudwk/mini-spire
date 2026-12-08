package com.example.afinal.ui.components

import android.util.Log
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.afinal.domain.card.Card
import com.example.afinal.domain.card.CardAnimMotion
import com.example.afinal.domain.card.CardVfxStyle
import com.example.afinal.domain.engine.ActKey
import com.example.afinal.domain.map.MapGenerator
import com.example.afinal.domain.potion.Potion
import com.example.afinal.domain.potion.PotionCatalog
import com.example.afinal.domain.relic.Relic
import com.example.afinal.ui.assets.AssetRegistry
import com.example.afinal.ui.assets.PixelButton
import com.example.afinal.ui.assets.PixelImage
import com.example.afinal.ui.assets.PixelPanel
import com.example.afinal.ui.assets.SpriteSheetPlayer
import com.example.afinal.ui.theme.AttackCoral
import com.example.afinal.ui.theme.EnergyMint
import com.example.afinal.ui.theme.GoldAccent
import com.example.afinal.ui.theme.PixelCompactFont
import com.example.afinal.ui.theme.PowerViolet
import com.example.afinal.ui.theme.SkillSky
import com.example.afinal.ui.theme.StoneBg
import com.example.afinal.ui.theme.StoneBorder
import com.example.afinal.ui.theme.StoneSurface
import com.example.afinal.ui.theme.TextLight
import com.example.afinal.ui.theme.TextMuted
import com.example.afinal.ui.viewmodel.CombatEffectEvent
import com.example.afinal.ui.viewmodel.CombatTarget
import com.example.afinal.ui.viewmodel.CombatantUiModel
import com.example.afinal.ui.viewmodel.IntentUiModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

@Composable
fun TopHudBar(
    act: Int = 1,
    floor: Int,
    hp: Int,
    maxHp: Int,
    gold: Int,
    relics: List<Relic>,
    potions: List<Potion> = emptyList(),
    inBattle: Boolean = false,
    onUsePotion: (Int) -> Unit = {},
    acquiredKeys: Set<ActKey> = emptySet(),
    masterDeck: List<Card>,
    onPauseClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var inspectedRelic by remember { mutableStateOf<Relic?>(null) }
    var inspectedPotionIndex by remember { mutableStateOf<Int?>(null) }
    var showDeckDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(StoneBg.copy(alpha = 0.94f))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (floor > 0) "${act}막 ${floor}/${MapGenerator.TOTAL_FLOORS}F" else "${act}막 입구",
                color = GoldAccent,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "HP $hp/$maxHp",
                    color = AttackCoral,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.width(10.dp))
                PixelImage(
                    spriteKey = "ui_gold_coin",
                    contentDescription = "골드",
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "$gold",
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(StoneSurface)
                        .border(1.dp, StoneBorder, RoundedCornerShape(4.dp))
                        .clickable { showDeckDialog = true }
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "덱(${masterDeck.size})",
                        color = TextLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (onPauseClick != null) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(StoneSurface)
                            .border(1.dp, GoldAccent.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                            .clickable(onClick = onPauseClick),
                        contentAlignment = Alignment.Center
                    ) {
                        if (AssetRegistry.resolveOrNull("ic_pause") != null) {
                            PixelImage(
                                spriteKey = "ic_pause",
                                contentDescription = "일시정지",
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Text(
                                text = "II",
                                color = GoldAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }

        // Fixed-height relic + Hidden Act 4 Keys strip
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(relics, key = { it.id }) { relic ->
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(StoneSurface.copy(alpha = 0.85f))
                            .border(1.dp, StoneBorder, RoundedCornerShape(4.dp))
                            .clickable { inspectedRelic = relic }
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        PixelImage(
                            spriteKey = relic.spriteKey,
                            contentDescription = relic.name,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            // Visual divider between Relics and Potion Belt
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(18.dp)
                    .background(StoneBorder.copy(alpha = 0.7f))
            )
            Spacer(modifier = Modifier.width(6.dp))

            // 3-slot Potion Belt
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (slot in 0 until PotionCatalog.MAX_POTION_SLOTS) {
                    val potion = potions.getOrNull(slot)
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (potion != null) StoneSurface else StoneBg.copy(alpha = 0.6f))
                            .border(
                                1.dp,
                                if (potion != null) EnergyMint.copy(alpha = 0.85f) else StoneBorder.copy(alpha = 0.5f),
                                RoundedCornerShape(4.dp)
                            )
                            .clickable(enabled = potion != null) { inspectedPotionIndex = slot }
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (potion != null) {
                            PixelImage(
                                spriteKey = potion.spriteKey,
                                contentDescription = potion.name,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(text = "·", color = TextMuted.copy(alpha = 0.5f), fontSize = 10.sp)
                        }
                    }
                }
            }

            // Secret keys remain completely hidden until the player discovers at least one
            if (acquiredKeys.isNotEmpty()) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(18.dp)
                        .background(GoldAccent.copy(alpha = 0.55f))
                )
                Spacer(modifier = Modifier.width(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ActKey.entries.forEach { key ->
                        val owned = key in acquiredKeys
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(StoneSurface.copy(alpha = if (owned) 0.95f else 0.35f))
                                .border(
                                    1.dp,
                                    if (owned) GoldAccent else StoneBorder.copy(alpha = 0.4f),
                                    RoundedCornerShape(4.dp)
                                )
                                .padding(2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (owned && AssetRegistry.resolveOrNull(key.spriteKey) != null) {
                                PixelImage(
                                    spriteKey = key.spriteKey,
                                    contentDescription = key.label,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Relic info shown in a clean dialog so it never shifts the main screen layout
    inspectedRelic?.let { relic ->
        Dialog(onDismissRequest = { inspectedRelic = null }) {
            PixelPanel(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = 16.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    PixelImage(
                        spriteKey = relic.spriteKey,
                        contentDescription = relic.name,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = relic.name,
                        color = GoldAccent,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = relic.description,
                        color = TextLight,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    PixelButton(
                        text = "확인",
                        onClick = { inspectedRelic = null },
                        modifier = Modifier.fillMaxWidth(0.6f),
                        height = 40.dp
                    )
                }
            }
        }
    }

    inspectedPotionIndex?.let { idx ->
        val potion = potions.getOrNull(idx)
        if (potion != null) {
            val canUseNow = inBattle || potion.usableOutOfCombat
            Dialog(onDismissRequest = { inspectedPotionIndex = null }) {
                PixelPanel(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        PixelImage(spriteKey = potion.spriteKey, contentDescription = potion.name, modifier = Modifier.size(44.dp))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = potion.name, color = EnergyMint, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = potion.description, color = TextLight, fontSize = 12.sp, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PixelButton(
                                text = if (canUseNow) "사용하기" else "전투 중 사용",
                                enabled = canUseNow,
                                onClick = {
                                    onUsePotion(idx)
                                    inspectedPotionIndex = null
                                },
                                modifier = Modifier.weight(1f),
                                height = 40.dp
                            )
                            PixelButton(
                                text = "닫기",
                                onClick = { inspectedPotionIndex = null },
                                modifier = Modifier.weight(1f),
                                height = 40.dp
                            )
                        }
                    }
                }
            }
        } else {
            inspectedPotionIndex = null
        }
    }

    if (showDeckDialog) {
        DeckViewerDialog(
            cards = masterDeck,
            onDismiss = { showDeckDialog = false }
        )
    }
}

/**
 * Fixed-width HP bar with overlaid block shield badge on the left edge
 * so gaining/losing block never shifts the bar horizontally.
 */
@Composable
fun PixelHealthBar(
    hp: Int,
    maxHp: Int,
    block: Int,
    width: Dp = 122.dp
) {
    val ratio = (hp.toFloat() / maxHp.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .width(width)
            .height(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            PixelImage(
                spriteKey = "ui_hp_bar_bg",
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )
            if (ratio > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(ratio)
                        .fillMaxHeight()
                ) {
                    PixelImage(
                        spriteKey = "ui_hp_bar_fill",
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.FillBounds
                    )
                }
            }
            Text(
                text = "$hp / $maxHp",
                color = TextLight,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        if (block > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = (-10).dp)
                    .size(26.dp),
                contentAlignment = Alignment.Center
            ) {
                PixelImage(
                    spriteKey = "ui_block_shield",
                    contentDescription = "방어도",
                    modifier = Modifier.fillMaxSize()
                )
                Text(
                    text = "$block",
                    color = TextLight,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
fun IntentBadge(
    intent: IntentUiModel,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(StoneBg.copy(alpha = 0.9f))
            .border(1.dp, GoldAccent.copy(alpha = 0.8f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        PixelImage(
            spriteKey = intent.spriteKey,
            contentDescription = intent.description,
            modifier = Modifier.size(18.dp)
        )
        if (intent.displayValue.isNotEmpty()) {
            Text(
                text = intent.displayValue,
                color = GoldAccent,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp
            )
        }
        Text(
            text = intent.description,
            color = TextLight,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Animated combatant display with fixed-height slots so sprites stay grounded on the arena floor.
 */
@Composable
fun CombatantDisplay(
    combatant: CombatantUiModel,
    targetSide: CombatTarget,
    latestEffect: CombatEffectEvent? = null,
    intent: IntentUiModel? = null,
    isPaused: Boolean = false,
    spriteSize: Dp = 96.dp,
    modifier: Modifier = Modifier
) {
    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }
    val spriteScale = remember { Animatable(1f) }
    val spriteAlpha = remember { Animatable(1f) }
    val popupY = remember { Animatable(0f) }
    val popupAlpha = remember { Animatable(0f) }
    var isHitFlash by remember { mutableStateOf(false) }
    var isPlayingAttackSheet by remember { mutableStateOf(false) }
    var activeVfx by remember { mutableStateOf<CombatEffectEvent?>(null) }

    LaunchedEffect(latestEffect?.eventId) {
        val effect = latestEffect ?: return@LaunchedEffect
        Log.d("MiniSpireCoroutine", "[CombatVfx:$targetSide] START event=${effect.eventId} vfx=${effect.vfxStyle}")
        try {

        val isAttacker = (targetSide == CombatTarget.PLAYER && effect.isPlayerAttacking) ||
            (targetSide == CombatTarget.ENEMY && effect.isEnemyAttacking)

        // Distinct hero/boss attacker choreography per CardAnimMotion
        if (isAttacker) {
            isPlayingAttackSheet = true
            val dir = if (targetSide == CombatTarget.PLAYER) 1f else -1f
            when (effect.animMotion) {
                CardAnimMotion.LUNGE_SLASH -> {
                    offsetX.animateTo(28f * dir, tween(80))
                    offsetX.animateTo(0f, tween(130))
                }
                CardAnimMotion.HEAVY_SLAM -> {
                    offsetY.animateTo(-18f, tween(90))
                    offsetX.animateTo(38f * dir, tween(70))
                    offsetY.animateTo(4f, tween(60))
                    offsetY.animateTo(0f, tween(90))
                    offsetX.animateTo(0f, tween(130))
                }
                CardAnimMotion.MULTI_DASH -> {
                    repeat(2) {
                        offsetX.animateTo(30f * dir, tween(55))
                        offsetX.animateTo(6f * dir, tween(50))
                    }
                    offsetX.animateTo(0f, tween(90))
                }
                CardAnimMotion.SPIN_STRIKE -> {
                    spriteScale.animateTo(1.15f, tween(60))
                    repeat(3) {
                        offsetX.animateTo(26f * dir, tween(45))
                        offsetX.animateTo(-10f * dir, tween(45))
                    }
                    offsetX.animateTo(0f, tween(70))
                    spriteScale.animateTo(1f, tween(80))
                }
                CardAnimMotion.CAST_CHANNEL -> {
                    offsetY.animateTo(-14f, tween(110))
                    spriteScale.animateTo(1.12f, tween(90))
                    delay(80)
                    offsetY.animateTo(0f, tween(110))
                    spriteScale.animateTo(1f, tween(90))
                }
                CardAnimMotion.METEOR_DROP -> {
                    offsetY.animateTo(-20f, tween(130))
                    spriteScale.animateTo(1.18f, tween(100))
                    delay(100)
                    offsetY.animateTo(0f, tween(90))
                    spriteScale.animateTo(1f, tween(110))
                }
                CardAnimMotion.DRAIN_PULSE -> {
                    offsetX.animateTo(22f * dir, tween(80))
                    spriteScale.animateTo(1.12f, tween(80))
                    offsetX.animateTo(0f, tween(120))
                    spriteScale.animateTo(1f, tween(100))
                }
                else -> {
                    offsetX.animateTo(24f * dir, tween(85))
                    offsetX.animateTo(0f, tween(130))
                }
            }
            delay(140)
            isPlayingAttackSheet = false
        }

        // Distinct non-attack self-motion (Fortify, Smoke Evade, Power Awaken)
        if (!isAttacker && targetSide == CombatTarget.PLAYER && effect.target == CombatTarget.PLAYER) {
            when (effect.animMotion) {
                CardAnimMotion.FORTIFY_STANCE -> {
                    spriteScale.animateTo(1.14f, tween(90))
                    spriteScale.animateTo(1f, tween(140))
                }
                CardAnimMotion.SMOKE_EVADE -> {
                    spriteAlpha.animateTo(0.35f, tween(80))
                    offsetX.animateTo(-16f, tween(80))
                    offsetX.animateTo(0f, tween(120))
                    spriteAlpha.animateTo(1f, tween(120))
                }
                CardAnimMotion.POWER_AWAKEN -> {
                    offsetY.animateTo(-14f, tween(120))
                    spriteScale.animateTo(1.18f, tween(120))
                    offsetY.animateTo(0f, tween(140))
                    spriteScale.animateTo(1f, tween(140))
                }
                else -> Unit
            }
        }

        if (effect.target == targetSide) {
            activeVfx = effect
            val isHarmful = effect.vfxStyle in setOf(
                CardVfxStyle.SLASH,
                CardVfxStyle.HEAVY_SMASH,
                CardVfxStyle.TWIN_SLASH,
                CardVfxStyle.PIERCE,
                CardVfxStyle.SHIELD_BASH,
                CardVfxStyle.VAMPIRE_DRAIN,
                CardVfxStyle.ARCANE_BOLT,
                CardVfxStyle.WHIRLWIND,
                CardVfxStyle.EXECUTE,
                CardVfxStyle.LIGHTNING,
                CardVfxStyle.METEOR,
                CardVfxStyle.INTIMIDATE_WAVE,
                CardVfxStyle.POISON_NOVA,
                CardVfxStyle.DEBUFF,
                CardVfxStyle.BOSS_GUARDIAN_SLAM,
                CardVfxStyle.BOSS_SOUL_FLAME,
                CardVfxStyle.BOSS_TIME_WARP,
                CardVfxStyle.BOSS_HEART_PULSE,
                CardVfxStyle.BOMB_EXPLODE,
                CardVfxStyle.DARK_SHACKLES,
                CardVfxStyle.MIND_BLAST,
                CardVfxStyle.HAND_OF_GREED,
                CardVfxStyle.STATUS_BURN,
                CardVfxStyle.CURSE_TRIGGER,
                CardVfxStyle.FIEND_FIRE,
                CardVfxStyle.BLOOD_SLASH,
                CardVfxStyle.BLUDGEON_CRUSH,
                CardVfxStyle.CORRUPTION_BURST,
                CardVfxStyle.BLADE_DANCE,
                CardVfxStyle.CATALYST_BURST,
                CardVfxStyle.BACKSTAB_CRIT,
                CardVfxStyle.HYPERBEAM,
                CardVfxStyle.BLIZZARD_STORM,
                CardVfxStyle.ELECTRODYNAMICS,
                CardVfxStyle.ARCANE_NOVA
            )
            if (isHarmful) {
                isHitFlash = true
                val shakeAmp = when (effect.animMotion) {
                    CardAnimMotion.METEOR_DROP, CardAnimMotion.HEAVY_SLAM -> 16f
                    CardAnimMotion.SPIN_STRIKE, CardAnimMotion.MULTI_DASH -> 12f
                    else -> 9f
                }
                val shakes = if (effect.animMotion == CardAnimMotion.SPIN_STRIKE) 3 else 2
                repeat(shakes) {
                    offsetX.animateTo(-shakeAmp, tween(40))
                    offsetX.animateTo(shakeAmp, tween(40))
                }
                offsetX.animateTo(0f, tween(45))
                isHitFlash = false
            }

            popupY.snapTo(0f)
            popupAlpha.snapTo(1f)
            popupY.animateTo(-34f, tween(520))
            popupAlpha.animateTo(0f, tween(220))
            activeVfx = null
        }
        Log.d("MiniSpireCoroutine", "[CombatVfx:$targetSide] END event=${effect.eventId}")
        } catch (e: CancellationException) {
            Log.d("MiniSpireCoroutine", "[CombatVfx:$targetSide] CANCELLED event=${effect.eventId}")
            throw e
        }
    }

    val idleSheetKey = "${combatant.spriteKey}_idle"
    val attackSheetKey = "${combatant.baseSpriteKey}_attack"
    val hasAttackSheet = remember(attackSheetKey) { AssetRegistry.resolveOrNull(attackSheetKey) != null }
    val activeSheetKey = if (isPlayingAttackSheet && hasAttackSheet) {
        attackSheetKey
    } else {
        idleSheetKey
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Fixed-height header slot for Enemy Intent (empty for Player so both stand on the exact same baseline)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp),
            contentAlignment = Alignment.Center
        ) {
            if (intent != null) {
                IntentBadge(intent = intent)
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = combatant.name,
            color = TextLight,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .background(StoneBg.copy(alpha = 0.72f), RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 1.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))

        Box(
            modifier = Modifier.size(spriteSize),
            contentAlignment = Alignment.Center
        ) {
            SpriteSheetPlayer(
                sheetKey = activeSheetKey,
                frameCount = 4,
                frameDurationMs = if (isPlayingAttackSheet) 85L else 190L,
                loop = !isPlayingAttackSheet,
                isPaused = isPaused,
                triggerKey = if (isPlayingAttackSheet) latestEffect?.eventId ?: 0L else activeSheetKey,
                fallbackSpriteKey = combatant.spriteKey,
                modifier = Modifier
                    .fillMaxSize()
                    .offset(x = offsetX.value.dp, y = offsetY.value.dp)
                    .scale(spriteScale.value),
                alpha = spriteAlpha.value,
                colorFilter = if (isHitFlash) ColorFilter.tint(AttackCoral, BlendMode.SrcAtop) else null
            )

            activeVfx?.let { vfx ->
                SpriteSheetPlayer(
                    sheetKey = vfx.vfxStyle.sheetKey,
                    frameCount = 5,
                    frameDurationMs = 75L,
                    loop = false,
                    triggerKey = vfx.eventId,
                    fallbackSpriteKey = "vfx_slash",
                    modifier = Modifier.size(spriteSize * 1.1f)
                )
            }

            activeVfx?.let { vfx ->
                val popupColor = when (vfx.vfxStyle) {
                    CardVfxStyle.SLASH, CardVfxStyle.HEAVY_SMASH, CardVfxStyle.TWIN_SLASH,
                    CardVfxStyle.PIERCE, CardVfxStyle.SHIELD_BASH, CardVfxStyle.VAMPIRE_DRAIN,
                    CardVfxStyle.WHIRLWIND, CardVfxStyle.EXECUTE, CardVfxStyle.METEOR,
                    CardVfxStyle.BOMB_EXPLODE, CardVfxStyle.STATUS_BURN,
                    CardVfxStyle.FIEND_FIRE, CardVfxStyle.BLOOD_SLASH, CardVfxStyle.BLUDGEON_CRUSH,
                    CardVfxStyle.BACKSTAB_CRIT,
                    CardVfxStyle.BOSS_GUARDIAN_SLAM, CardVfxStyle.BOSS_HEART_PULSE -> AttackCoral
                    CardVfxStyle.ARCANE_BOLT, CardVfxStyle.LIGHTNING, CardVfxStyle.HEAL,
                    CardVfxStyle.PANACEA_CLEANSE, CardVfxStyle.MIND_BLAST,
                    CardVfxStyle.BLADE_DANCE, CardVfxStyle.ACROBATICS_DASH,
                    CardVfxStyle.HYPERBEAM, CardVfxStyle.ELECTRODYNAMICS -> EnergyMint
                    CardVfxStyle.SHIELD, CardVfxStyle.IRON_FORTRESS, CardVfxStyle.FROST_ARMOR,
                    CardVfxStyle.FLAME_BARRIER, CardVfxStyle.BARRICADE_WALL,
                    CardVfxStyle.BLIZZARD_STORM, CardVfxStyle.BUFFER_SHIELD -> SkillSky
                    CardVfxStyle.BUFF, CardVfxStyle.DEMON_AURA, CardVfxStyle.APOTHEOSIS,
                    CardVfxStyle.HAND_OF_GREED, CardVfxStyle.BULLET_TIME, CardVfxStyle.BOSS_TIME_WARP -> GoldAccent
                    CardVfxStyle.DEBUFF, CardVfxStyle.SMOKE_BOMB, CardVfxStyle.INTIMIDATE_WAVE,
                    CardVfxStyle.POISON_NOVA, CardVfxStyle.DARK_SHACKLES, CardVfxStyle.CORRUPTION_BURST,
                    CardVfxStyle.CATALYST_BURST, CardVfxStyle.WRAITH_FORM,
                    CardVfxStyle.ECHO_FORM, CardVfxStyle.ARCANE_NOVA,
                    CardVfxStyle.CURSE_TRIGGER, CardVfxStyle.BOSS_SOUL_FLAME -> PowerViolet
                }
                Text(
                    text = vfx.floatingText,
                    color = popupColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = popupY.value.dp)
                        .alpha(popupAlpha.value)
                        .background(StoneBg.copy(alpha = 0.82f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        PixelHealthBar(
            hp = combatant.hp,
            maxHp = combatant.maxHp,
            block = combatant.block
        )

        Spacer(modifier = Modifier.height(4.dp))
        var inspectedStatus by remember { mutableStateOf<com.example.afinal.ui.viewmodel.StatusUiModel?>(null) }
        Row(
            modifier = Modifier.height(22.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            combatant.statuses.forEach { status ->
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(StoneBg.copy(alpha = 0.85f))
                        .clickable { inspectedStatus = status }
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PixelImage(
                        spriteKey = status.spriteKey,
                        contentDescription = status.name,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "${status.stacks}",
                        color = if (status.isDebuff) AttackCoral else EnergyMint,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        inspectedStatus?.let { st ->
            Dialog(onDismissRequest = { inspectedStatus = null }) {
                PixelPanel(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        PixelImage(spriteKey = st.spriteKey, contentDescription = st.name, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${st.name} (${st.stacks})",
                            color = if (st.isDebuff) AttackCoral else EnergyMint,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = statusTooltipDescription(st.id, st.stacks),
                            color = TextLight,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        PixelButton(text = "닫기", onClick = { inspectedStatus = null }, modifier = Modifier.fillMaxWidth(), height = 38.dp)
                    }
                }
            }
        }
    }
}

/**
 * Pixel-aligned card view matching the exact 64x96 proportions of Aseprite `card_frame_*.png`.
 * Reserves fixed vertical space for selection lift & tooltip so selecting a card never clips or shifts neighbors.
 */
@Composable
fun PixelCardView(
    card: Card,
    canAfford: Boolean = true,
    isSelected: Boolean = false,
    onClick: () -> Unit,
    width: Dp = 116.dp,
    height: Dp = 174.dp,
    priceTag: Int? = null,
    descriptionOverride: String? = null,
    descriptionAccentColor: Color? = null
) {
    val liftOffset by animateDpAsState(targetValue = if (isSelected) (-10).dp else 0.dp, label = "cardLift")
    val extraBottom = if (priceTag != null) 22.dp else 0.dp

    Box(
        modifier = Modifier
            .width(width)
            .height(height + 20.dp + extraBottom),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.offset(y = liftOffset)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .width(width)
                    .height(height)
                    .then(
                        if (isSelected) {
                            Modifier.border(2.dp, GoldAccent, RoundedCornerShape(6.dp))
                        } else {
                            Modifier
                        }
                    )
                    .clickable(onClick = onClick)
            ) {
                val cardW = maxWidth
                val cardH = maxHeight

                PixelImage(
                    spriteKey = card.frameSpriteKey,
                    contentDescription = card.displayName,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds,
                    alpha = if (canAfford) 1f else 0.55f
                )

                // Card title strictly inside the empty header band (x: 22..43/64) between left icon and right cost octagon
                val titleLen = card.displayName.length
                val titleFontSize = when {
                    titleLen <= 3 -> 9.sp
                    titleLen <= 5 -> 8.sp
                    else -> 7.sp
                }
                val titleLineHeight = when {
                    titleLen <= 3 -> 10.sp
                    titleLen <= 5 -> 9.sp
                    else -> 8.sp
                }
                Box(
                    modifier = Modifier
                        .offset(x = cardW * 0.35f, y = cardH * 0.042f)
                        .width(cardW * 0.335f)
                        .height(cardH * 0.152f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = card.displayName,
                        color = if (card.isUpgraded) GoldAccent else TextLight,
                        fontFamily = PixelCompactFont,
                        fontSize = titleFontSize,
                        lineHeight = titleLineHeight,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }

                // Energy cost centered inside the Aseprite Top-Right octagonal slot (x: 45..58/64, y: 4..18/96)
                Box(
                    modifier = Modifier
                        .offset(x = cardW * 0.703f, y = cardH * 0.042f)
                        .width(cardW * 0.219f)
                        .height(cardH * 0.152f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (card.isPlayable) "${card.cost}" else "×",
                        color = if (!card.isPlayable) TextMuted else if (canAfford) EnergyMint else AttackCoral,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                // Card illustration fitted inside the Aseprite middle art window (x: 8..56/64, y: 24..60/96)
                Box(
                    modifier = Modifier
                        .offset(x = cardW * 0.125f, y = cardH * 0.25f)
                        .width(cardW * 0.75f)
                        .height(cardH * 0.375f)
                ) {
                    PixelImage(
                        spriteKey = card.artSpriteKey,
                        contentDescription = card.displayName,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.FillBounds,
                        alpha = if (canAfford) 1f else 0.65f
                    )
                }

                // Entire bottom dark box dedicated to card description (no truncation!)
                Box(
                    modifier = Modifier
                        .offset(x = cardW * 0.094f, y = cardH * 0.675f)
                        .width(cardW * 0.812f)
                        .height(cardH * 0.245f)
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = descriptionOverride ?: card.description,
                        color = descriptionAccentColor ?: TextLight,
                        fontFamily = PixelCompactFont,
                        fontSize = 9.sp,
                        lineHeight = 11.5.sp,
                        fontWeight = FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (isSelected) {
                    Text(
                        text = "탭해 사용",
                        color = StoneBg,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = (-8).dp)
                            .background(GoldAccent, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }

            if (priceTag != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.height(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PixelImage(
                        spriteKey = "ui_gold_coin",
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "$priceTag G",
                        color = GoldAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private fun statusTooltipDescription(id: String, stacks: Int): String = when (id) {
    "vulnerable" -> "받는 공격 피해가 50% 증가합니다. ($stacks 턴 남음)"
    "weak" -> "가하는 공격 피해가 25% 감소합니다. ($stacks 턴 남음)"
    "strength" -> "공격 카드의 피해가 +$stacks 증가합니다."
    "temp_strength" -> "이번 턴 동안 공격 피해가 +$stacks 증가합니다."
    "dexterity" -> "카드로 얻는 방어도가 +$stacks 증가합니다."
    "poison" -> "턴 종료 시 방어도를 무시하고 $stacks 피해를 입고 1 감소합니다."
    "metallicize" -> "턴 종료 시 방어도를 +$stacks 얻습니다."
    "thorns" -> "피격 시 공격자에게 $stacks 반격 피해를 줍니다."
    "artifact" -> "다음 디버프를 ${stacks}회 무효화합니다."
    "buffer" -> "다음 HP 피해를 ${stacks}회 완전히 무효화합니다."
    "intangible" -> "받는 모든 피해를 1로 고정합니다. ($stacks 턴 남음)"
    "blur" -> "다음 턴 시작 시 방어도가 사라지지 않습니다."
    "barricade" -> "턴이 지나도 방어도가 사라지지 않습니다."
    "echo_form" -> "매 턴 처음 사용하는 카드 ${stacks}장을 2회 발동합니다."
    "electrodynamics" -> "매 턴 종료 시 적에게 번개 피해 ${stacks}을 줍니다."
    "accuracy" -> "그림자 단검의 피해가 +$stacks 증가합니다."
    "after_image" -> "카드를 사용할 때마다 방어도 +${stacks}을 얻습니다."
    "thousand_cuts" -> "카드를 사용할 때마다 적에게 피해 ${stacks}을 줍니다."
    else -> "현재 활성화된 효과입니다. (중첩: $stacks)"
}

@Composable
fun DeckViewerDialog(
    cards: List<Card>,
    title: String = "내 마스터 덱",
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        PixelPanel(
            modifier = Modifier
                .fillMaxWidth()
                .height(440.dp),
            contentPadding = 14.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Text(
                    text = "$title (${cards.size}장)",
                    color = GoldAccent,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(cards, key = { it.instanceId }) { card ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(StoneBg.copy(alpha = 0.8f), RoundedCornerShape(4.dp))
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PixelImage(
                                spriteKey = card.artSpriteKey,
                                contentDescription = card.displayName,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${card.displayName} (비용 ${card.cost})",
                                    color = if (card.isUpgraded) GoldAccent else TextLight,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = card.description,
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                PixelButton(
                    text = "닫기",
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
