package com.example.afinal.ui.assets

import android.util.Log
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.afinal.R
import com.example.afinal.ui.theme.StoneBg
import com.example.afinal.ui.theme.TextLight
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import java.util.concurrent.ConcurrentHashMap

/**
 * Aseprite로 제작된 175종의 픽셀아트 PNG 리소스를 도메인 키(spriteKey)로 매핑하는 중앙 레지스트리.
 * - [bitmapCache] (`ConcurrentHashMap<Int, ImageBitmap>`)를 통해 디코딩된 비트맵을 앱 전역에서 재사용해
 *   도감 275장 스크롤 및 17층 맵 렌더링 시 중복 디코딩과 GC 부하를 제거합니다.
 * - 모든 픽셀아트는 [FilterQuality.None](최근접 이웃 보간)으로 도트 경계가 흐려지지 않게 렌더링합니다.
 */
object AssetRegistry {
    private val keyToRes: Map<String, Int> = mapOf(
        // Backgrounds
        "bg_title" to R.drawable.bg_title,
        "bg_battle" to R.drawable.bg_battle,
        "bg_map" to R.drawable.bg_map,
        "bg_rest" to R.drawable.bg_rest,
        "bg_shop" to R.drawable.bg_shop,

        // Characters & Enemies (Static fallbacks)
        "char_player" to R.drawable.char_player,
        "char_rogue" to R.drawable.portrait_rogue,
        "char_mage" to R.drawable.portrait_mage,
        "enemy_slime" to R.drawable.enemy_slime,
        "enemy_goblin" to R.drawable.enemy_goblin,
        "enemy_knight" to R.drawable.enemy_knight,
        "enemy_guardian" to R.drawable.enemy_guardian,
        "enemy_guardian_defensive" to R.drawable.enemy_guardian_defensive_idle,
        "enemy_boss_act2" to R.drawable.enemy_boss_act2_idle,
        "enemy_boss_act3" to R.drawable.enemy_boss_act3_idle,
        "enemy_boss_act4" to R.drawable.enemy_boss_act4_idle,

        // Hero Portraits
        "portrait_knight" to R.drawable.portrait_knight,
        "portrait_rogue" to R.drawable.portrait_rogue,
        "portrait_mage" to R.drawable.portrait_mage,

        // Character & Enemy Animation Sheets (4-frame horizontal strips)
        "char_player_idle" to R.drawable.char_player_idle,
        "char_player_attack" to R.drawable.char_player_attack,
        "char_rogue_idle" to R.drawable.char_rogue_idle,
        "char_rogue_attack" to R.drawable.char_rogue_attack,
        "char_mage_idle" to R.drawable.char_mage_idle,
        "char_mage_attack" to R.drawable.char_mage_attack,
        "enemy_slime_idle" to R.drawable.enemy_slime_idle,
        "enemy_goblin_idle" to R.drawable.enemy_goblin_idle,
        "enemy_knight_idle" to R.drawable.enemy_knight_idle,
        "enemy_cultist" to R.drawable.enemy_cultist_idle,
        "enemy_cultist_idle" to R.drawable.enemy_cultist_idle,
        "enemy_jaw_worm" to R.drawable.enemy_jaw_worm_idle,
        "enemy_jaw_worm_idle" to R.drawable.enemy_jaw_worm_idle,
        "enemy_centurion" to R.drawable.enemy_centurion_idle,
        "enemy_centurion_idle" to R.drawable.enemy_centurion_idle,
        "enemy_shadow_assassin" to R.drawable.enemy_shadow_assassin_idle,
        "enemy_shadow_assassin_idle" to R.drawable.enemy_shadow_assassin_idle,
        "enemy_orb_walker" to R.drawable.enemy_orb_walker_idle,
        "enemy_orb_walker_idle" to R.drawable.enemy_orb_walker_idle,
        "enemy_dark_knight" to R.drawable.enemy_dark_knight_idle,
        "enemy_dark_knight_idle" to R.drawable.enemy_dark_knight_idle,
        "enemy_guardian_idle" to R.drawable.enemy_guardian_idle,
        "enemy_guardian_defensive_idle" to R.drawable.enemy_guardian_defensive_idle,
        "enemy_guardian_attack" to R.drawable.enemy_guardian_attack,
        "enemy_boss_act2_idle" to R.drawable.enemy_boss_act2_idle,
        "enemy_boss_act2_attack" to R.drawable.enemy_boss_act2_attack,
        "enemy_boss_act3_idle" to R.drawable.enemy_boss_act3_idle,
        "enemy_boss_act3_attack" to R.drawable.enemy_boss_act3_attack,
        "enemy_boss_act4_idle" to R.drawable.enemy_boss_act4_idle,
        "enemy_boss_act4_attack" to R.drawable.enemy_boss_act4_attack,

        // Combat VFX Sheets (5-frame horizontal strips)
        "vfx_slash" to R.drawable.vfx_slash,
        "vfx_heavy_smash" to R.drawable.vfx_heavy_smash,
        "vfx_twin_slash" to R.drawable.vfx_twin_slash,
        "vfx_pierce" to R.drawable.vfx_pierce,
        "vfx_shield_bash" to R.drawable.vfx_shield_bash,
        "vfx_vampire_drain" to R.drawable.vfx_vampire_drain,
        "vfx_arcane_bolt" to R.drawable.vfx_arcane_bolt,
        "vfx_whirlwind" to R.drawable.vfx_whirlwind,
        "vfx_execute" to R.drawable.vfx_execute,
        "vfx_lightning" to R.drawable.vfx_lightning,
        "vfx_meteor" to R.drawable.vfx_meteor,
        "vfx_shield" to R.drawable.vfx_shield,
        "vfx_iron_fortress" to R.drawable.vfx_iron_fortress,
        "vfx_frost_armor" to R.drawable.vfx_frost_armor,
        "vfx_smoke_bomb" to R.drawable.vfx_smoke_bomb,
        "vfx_intimidate_wave" to R.drawable.vfx_intimidate_wave,
        "vfx_poison_nova" to R.drawable.vfx_poison_nova,
        "vfx_demon_aura" to R.drawable.vfx_demon_aura,
        "vfx_buff" to R.drawable.vfx_buff,
        "vfx_debuff" to R.drawable.vfx_debuff,
        "vfx_heal" to R.drawable.vfx_heal,
        "vfx_bomb_explode" to R.drawable.vfx_bomb_explode,
        "vfx_apotheosis" to R.drawable.vfx_apotheosis,
        "vfx_dark_shackles" to R.drawable.vfx_dark_shackles,
        "vfx_mind_blast" to R.drawable.vfx_mind_blast,
        "vfx_panacea_cleanse" to R.drawable.vfx_panacea_cleanse,
        "vfx_hand_of_greed" to R.drawable.vfx_hand_of_greed,
        "vfx_status_burn" to R.drawable.vfx_status_burn,
        "vfx_curse_trigger" to R.drawable.vfx_curse_trigger,
        "vfx_boss_guardian_slam" to R.drawable.vfx_boss_guardian_slam,
        "vfx_boss_soul_flame" to R.drawable.vfx_boss_soul_flame,
        "vfx_boss_time_warp" to R.drawable.vfx_boss_time_warp,
        "vfx_boss_heart_pulse" to R.drawable.vfx_boss_heart_pulse,
        "vfx_flame_barrier" to R.drawable.vfx_flame_barrier,
        "vfx_fiend_fire" to R.drawable.vfx_fiend_fire,
        "vfx_blood_slash" to R.drawable.vfx_blood_slash,
        "vfx_barricade_wall" to R.drawable.vfx_barricade_wall,
        "vfx_bludgeon_crush" to R.drawable.vfx_bludgeon_crush,
        "vfx_corruption_burst" to R.drawable.vfx_corruption_burst,
        "vfx_blade_dance" to R.drawable.vfx_blade_dance,
        "vfx_catalyst_burst" to R.drawable.vfx_catalyst_burst,
        "vfx_wraith_form" to R.drawable.vfx_wraith_form,
        "vfx_bullet_time" to R.drawable.vfx_bullet_time,
        "vfx_backstab_crit" to R.drawable.vfx_backstab_crit,
        "vfx_acrobatics_dash" to R.drawable.vfx_acrobatics_dash,
        "vfx_hyperbeam" to R.drawable.vfx_hyperbeam,
        "vfx_blizzard_storm" to R.drawable.vfx_blizzard_storm,
        "vfx_echo_form" to R.drawable.vfx_echo_form,
        "vfx_electrodynamics" to R.drawable.vfx_electrodynamics,
        "vfx_arcane_nova" to R.drawable.vfx_arcane_nova,
        "vfx_buffer_shield" to R.drawable.vfx_buffer_shield,

        // Pause Menu & Hidden Act 4 Keys
        "ui_pause_panel" to R.drawable.ui_pause_panel,
        "ic_pause" to R.drawable.ic_pause,
        "ic_key_red" to R.drawable.ic_key_red,
        "ic_key_green" to R.drawable.ic_key_green,
        "ic_key_blue" to R.drawable.ic_key_blue,

        // Animated UI Sheets
        "ui_energy_orb_sheet" to R.drawable.ui_energy_orb_sheet,
        "ui_game_logo" to R.drawable.ui_game_logo,
        "ui_game_logo_sheet" to R.drawable.ui_game_logo_sheet,

        // Card Frames
        "card_frame_attack" to R.drawable.card_frame_attack,
        "card_frame_skill" to R.drawable.card_frame_skill,
        "card_frame_power" to R.drawable.card_frame_power,
        "card_frame_status" to R.drawable.card_frame_status,
        "card_frame_curse" to R.drawable.card_frame_curse,

        // Card Illustrations
        "art_strike" to R.drawable.art_strike,
        "art_bash" to R.drawable.art_bash,
        "art_twin_strike" to R.drawable.art_twin_strike,
        "art_body_slam" to R.drawable.art_body_slam,
        "art_pommel" to R.drawable.art_pommel,
        "art_reaper" to R.drawable.art_reaper,
        "art_defend" to R.drawable.art_defend,
        "art_iron_wall" to R.drawable.art_iron_wall,
        "art_poison" to R.drawable.art_poison,
        "art_intimidate" to R.drawable.art_intimidate,
        "art_trance" to R.drawable.art_trance,
        "art_adrenaline" to R.drawable.art_adrenaline,
        "art_inflame" to R.drawable.art_inflame,
        "art_metallicize" to R.drawable.art_metallicize,
        "art_whirlwind" to R.drawable.art_whirlwind,
        "art_execute" to R.drawable.art_execute,
        "art_lightning" to R.drawable.art_lightning,
        "art_meteor" to R.drawable.art_meteor,
        "art_smoke_bomb" to R.drawable.art_smoke_bomb,
        "art_frost_armor" to R.drawable.art_frost_armor,
        "art_demon_form" to R.drawable.art_demon_form,
        "art_poison_nova" to R.drawable.art_poison_nova,

        // UI Controls & HUD
        "ui_panel" to R.drawable.ui_panel,
        "ui_btn_normal" to R.drawable.ui_btn_normal,
        "ui_btn_pressed" to R.drawable.ui_btn_pressed,
        "ui_energy_orb" to R.drawable.ui_energy_orb,
        "ui_hp_bar_bg" to R.drawable.ui_hp_bar_bg,
        "ui_hp_bar_fill" to R.drawable.ui_hp_bar_fill,
        "ui_block_shield" to R.drawable.ui_block_shield,
        "ui_gold_coin" to R.drawable.ui_gold_coin,

        // Intent Icons
        "ic_intent_attack" to R.drawable.ic_intent_attack,
        "ic_intent_defend" to R.drawable.ic_intent_defend,
        "ic_intent_attack_defend" to R.drawable.ic_intent_attack_defend,
        "ic_intent_debuff" to R.drawable.ic_intent_debuff,
        "ic_intent_buff" to R.drawable.ic_intent_buff,

        // Status Icons
        "ic_status_vulnerable" to R.drawable.ic_status_vulnerable,
        "ic_status_weak" to R.drawable.ic_status_weak,
        "ic_status_strength" to R.drawable.ic_status_strength,
        "ic_status_poison" to R.drawable.ic_status_poison,
        "ic_status_metallicize" to R.drawable.ic_status_metallicize,
        "ic_status_thorns" to R.drawable.ic_status_thorns,

        // Relic Icons
        "ic_relic_blood" to R.drawable.ic_relic_blood,
        "ic_relic_anchor" to R.drawable.ic_relic_anchor,
        "ic_relic_lantern" to R.drawable.ic_relic_lantern,
        "ic_relic_vajra" to R.drawable.ic_relic_vajra,
        "ic_relic_idol" to R.drawable.ic_relic_idol,
        "ic_relic_bag_prep" to R.drawable.ic_relic_bag_prep,
        "ic_relic_marbles" to R.drawable.ic_relic_marbles,
        "ic_relic_akabeko" to R.drawable.ic_relic_akabeko,
        "ic_relic_orichalcum" to R.drawable.ic_relic_orichalcum,
        "ic_relic_hourglass" to R.drawable.ic_relic_hourglass,
        "ic_relic_shuriken" to R.drawable.ic_relic_shuriken,
        "ic_relic_kunai" to R.drawable.ic_relic_kunai,
        "ic_relic_letter_opener" to R.drawable.ic_relic_letter_opener,
        "ic_relic_meat_bone" to R.drawable.ic_relic_meat_bone,
        "ic_relic_pen_nib" to R.drawable.ic_relic_pen_nib,
        "ic_relic_snecko_skull" to R.drawable.ic_relic_snecko_skull,
        "ic_relic_crown" to R.drawable.ic_relic_crown,

        // Potion Icons
        "ic_potion_fire" to R.drawable.ic_potion_fire,
        "ic_potion_block" to R.drawable.ic_potion_block,
        "ic_potion_strength" to R.drawable.ic_potion_strength,
        "ic_potion_energy" to R.drawable.ic_potion_energy,
        "ic_potion_heal" to R.drawable.ic_potion_heal,
        "ic_potion_poison" to R.drawable.ic_potion_poison,
        "ic_potion_swift" to R.drawable.ic_potion_swift,
        "ic_potion_weak" to R.drawable.ic_potion_weak,

        // Map Node Icons
        "ic_node_battle" to R.drawable.ic_node_battle,
        "ic_node_elite" to R.drawable.ic_node_elite,
        "ic_node_event" to R.drawable.ic_node_event,
        "ic_node_rest" to R.drawable.ic_node_rest,
        "ic_node_shop" to R.drawable.ic_node_shop,
        "ic_node_boss" to R.drawable.ic_node_boss
    )

    private val bitmapCache = ConcurrentHashMap<Int, ImageBitmap>()

    @DrawableRes
    fun resolve(spriteKey: String): Int = keyToRes[spriteKey] ?: R.drawable.ui_panel

    @DrawableRes
    fun resolveOrNull(spriteKey: String): Int? = keyToRes[spriteKey]

    @Composable
    fun cachedBitmap(@DrawableRes resId: Int): ImageBitmap {
        val existing = bitmapCache[resId]
        if (existing != null) return existing
        val resources = LocalContext.current.resources
        return remember(resId) {
            bitmapCache.getOrPut(resId) {
                ImageBitmap.imageResource(resources, resId)
            }
        }
    }
}

/**
 * Renders an Aseprite PNG sprite with nearest-neighbor scaling ([FilterQuality.None])
 * so pixel art stays razor-sharp on high-DPI Android displays.
 */
@Composable
fun PixelImage(
    spriteKey: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    alpha: Float = 1f,
    colorFilter: ColorFilter? = null
) {
    val resId = remember(spriteKey) { AssetRegistry.resolve(spriteKey) }
    val bitmap = AssetRegistry.cachedBitmap(resId)
    Image(
        bitmap = bitmap,
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale,
        filterQuality = FilterQuality.None,
        alpha = alpha,
        colorFilter = colorFilter
    )
}

/**
 * Plays a horizontal-strip Aseprite sprite sheet frame by frame with [FilterQuality.None].
 * If [sheetKey] is not registered yet, falls back cleanly to [fallbackSpriteKey].
 */
@Composable
fun SpriteSheetPlayer(
    sheetKey: String,
    frameCount: Int,
    frameDurationMs: Long = 160L,
    loop: Boolean = true,
    isPaused: Boolean = false,
    triggerKey: Any = Unit,
    fallbackSpriteKey: String? = null,
    modifier: Modifier = Modifier,
    alpha: Float = 1f,
    colorFilter: ColorFilter? = null,
    onFinished: () -> Unit = {}
) {
    val resId = remember(sheetKey) { AssetRegistry.resolveOrNull(sheetKey) }
    if (resId == null) {
        if (fallbackSpriteKey != null) {
            PixelImage(
                spriteKey = fallbackSpriteKey,
                contentDescription = null,
                modifier = modifier,
                alpha = alpha,
                colorFilter = colorFilter
            )
        }
        return
    }

    val bitmap = AssetRegistry.cachedBitmap(resId)
    val currentFrameState = remember(sheetKey, triggerKey) { mutableIntStateOf(0) }
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(sheetKey, triggerKey, frameCount, loop, isPaused, lifecycleOwner) {
        if (isPaused) {
            Log.d("MiniSpireCoroutine", "[SpriteSheet:$sheetKey] PAUSED at frame=${currentFrameState.intValue}")
            return@LaunchedEffect
        }
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            Log.d("MiniSpireCoroutine", "[SpriteSheet:$sheetKey] START (loop=$loop)")
            try {
                if (!loop) currentFrameState.intValue = 0
                if (loop) {
                    while (true) {
                        delay(frameDurationMs)
                        currentFrameState.intValue = (currentFrameState.intValue + 1) % frameCount.coerceAtLeast(1)
                    }
                } else {
                    for (f in 0 until frameCount) {
                        currentFrameState.intValue = f
                        delay(frameDurationMs)
                    }
                    onFinished()
                }
            } catch (e: CancellationException) {
                Log.d("MiniSpireCoroutine", "[SpriteSheet:$sheetKey] CANCELLED at frame=${currentFrameState.intValue}")
                throw e
            }
        }
    }

    Canvas(modifier = modifier) {
        val safeCount = frameCount.coerceAtLeast(1)
        val frameWidth = bitmap.width / safeCount
        val frameHeight = bitmap.height
        val srcX = (currentFrameState.intValue % safeCount) * frameWidth

        drawImage(
            image = bitmap,
            srcOffset = IntOffset(srcX, 0),
            srcSize = IntSize(frameWidth, frameHeight),
            dstOffset = IntOffset.Zero,
            dstSize = IntSize(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1)),
            alpha = alpha,
            colorFilter = colorFilter,
            filterQuality = FilterQuality.None
        )
    }
}

/**
 * 9-slice Aseprite pixel-art panel backed by `ui_panel.png` (64x48).
 * Keeps corners and borders razor-sharp at any panel height without vertical border distortion.
 */
@Composable
fun PixelPanel(
    modifier: Modifier = Modifier,
    contentPadding: Dp = 12.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val bitmap = AssetRegistry.cachedBitmap(R.drawable.ui_panel)
    Box(
        modifier = modifier,
        propagateMinConstraints = true
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width.toInt().coerceAtLeast(1)
            val h = size.height.toInt().coerceAtLeast(1)
            val srcW = bitmap.width
            val srcH = bitmap.height
            val capSrc = 8 // 8px corner cap in 64x48 ui_panel.png
            val capDst = minOf(24, w / 3, h / 3).coerceAtLeast(1)

            val midSrcW = (srcW - capSrc * 2).coerceAtLeast(1)
            val midSrcH = (srcH - capSrc * 2).coerceAtLeast(1)
            val midDstW = (w - capDst * 2).coerceAtLeast(1)
            val midDstH = (h - capDst * 2).coerceAtLeast(1)

            // 4 Corners
            drawImage(bitmap, IntOffset(0, 0), IntSize(capSrc, capSrc), IntOffset(0, 0), IntSize(capDst, capDst), filterQuality = FilterQuality.None)
            drawImage(bitmap, IntOffset(srcW - capSrc, 0), IntSize(capSrc, capSrc), IntOffset(w - capDst, 0), IntSize(capDst, capDst), filterQuality = FilterQuality.None)
            drawImage(bitmap, IntOffset(0, srcH - capSrc), IntSize(capSrc, capSrc), IntOffset(0, h - capDst), IntSize(capDst, capDst), filterQuality = FilterQuality.None)
            drawImage(bitmap, IntOffset(srcW - capSrc, srcH - capSrc), IntSize(capSrc, capSrc), IntOffset(w - capDst, h - capDst), IntSize(capDst, capDst), filterQuality = FilterQuality.None)

            // 4 Edges
            drawImage(bitmap, IntOffset(capSrc, 0), IntSize(midSrcW, capSrc), IntOffset(capDst, 0), IntSize(midDstW, capDst), filterQuality = FilterQuality.None)
            drawImage(bitmap, IntOffset(capSrc, srcH - capSrc), IntSize(midSrcW, capSrc), IntOffset(capDst, h - capDst), IntSize(midDstW, capDst), filterQuality = FilterQuality.None)
            drawImage(bitmap, IntOffset(0, capSrc), IntSize(capSrc, midSrcH), IntOffset(0, capDst), IntSize(capDst, midDstH), filterQuality = FilterQuality.None)
            drawImage(bitmap, IntOffset(srcW - capSrc, capSrc), IntSize(capSrc, midSrcH), IntOffset(w - capDst, capDst), IntSize(capDst, midDstH), filterQuality = FilterQuality.None)

            // Center fill
            drawImage(bitmap, IntOffset(capSrc, capSrc), IntSize(midSrcW, midSrcH), IntOffset(capDst, capDst), IntSize(midDstW, midDstH), filterQuality = FilterQuality.None)
        }
        Box(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

/**
 * Aseprite pixel-art button backed by `ui_btn_normal.png` (bright gold) and `ui_btn_pressed.png` (dark brown).
 * Uses dark obsidian text on the bright normal button and light text when pressed for high legibility.
 */
@Composable
fun PixelButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 46.dp,
    fontSize: TextUnit = 14.sp,
    normalTextColor: Color = StoneBg,
    pressedTextColor: Color = TextLight
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val sprite = if (isPressed || !enabled) "ui_btn_pressed" else "ui_btn_normal"
    val resolvedTextColor = when {
        !enabled -> TextLight.copy(alpha = 0.45f)
        isPressed -> pressedTextColor
        else -> normalTextColor
    }

    Box(
        modifier = modifier
            .height(height)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        PixelImage(
            spriteKey = sprite,
            contentDescription = text,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds,
            alpha = if (enabled) 1f else 0.55f
        )
        Text(
            text = text,
            color = resolvedTextColor,
            fontSize = fontSize,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.offset(y = if (isPressed && enabled) 1.dp else 0.dp)
        )
    }
}
