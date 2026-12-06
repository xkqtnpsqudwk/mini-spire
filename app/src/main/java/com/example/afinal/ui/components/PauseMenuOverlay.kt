package com.example.afinal.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.afinal.domain.card.Card
import com.example.afinal.ui.assets.AssetRegistry
import com.example.afinal.ui.assets.PixelButton
import com.example.afinal.ui.assets.PixelImage
import com.example.afinal.ui.assets.PixelPanel
import com.example.afinal.ui.theme.AttackCoral
import com.example.afinal.ui.theme.EnergyMint
import com.example.afinal.ui.theme.GoldAccent
import com.example.afinal.ui.theme.StoneBg
import com.example.afinal.ui.theme.StoneBorder
import com.example.afinal.ui.theme.TextLight
import com.example.afinal.ui.theme.TextMuted
import kotlin.math.roundToInt

/**
 * Reusable BGM & SFX volume slider + mute toggle block.
 */
@Composable
fun AudioVolumeControls(
    bgmVolume: Float,
    sfxVolume: Float,
    isBgmMuted: Boolean,
    isSfxMuted: Boolean,
    onBgmVolumeChange: (Float) -> Unit,
    onSfxVolumeChange: (Float) -> Unit,
    onSfxPreview: () -> Unit,
    onToggleBgm: () -> Unit,
    onToggleSfx: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(StoneBg.copy(alpha = 0.78f), RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        VolumeSliderRow(
            label = "BGM",
            volume = if (isBgmMuted) 0f else bgmVolume,
            isMuted = isBgmMuted,
            onVolumeChange = onBgmVolumeChange,
            onToggleMute = onToggleBgm
        )
        VolumeSliderRow(
            label = "SFX",
            volume = if (isSfxMuted) 0f else sfxVolume,
            isMuted = isSfxMuted,
            onVolumeChange = onSfxVolumeChange,
            onValueChangeFinished = onSfxPreview,
            onToggleMute = onToggleSfx
        )
    }
}

@Composable
private fun VolumeSliderRow(
    label: String,
    volume: Float,
    isMuted: Boolean,
    onVolumeChange: (Float) -> Unit,
    onValueChangeFinished: (() -> Unit)? = null,
    onToggleMute: () -> Unit
) {
    val pct = (volume * 100f).roundToInt()
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = GoldAccent,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier
                .width(34.dp)
                .clickable(onClick = onToggleMute)
        )
        Slider(
            value = volume,
            onValueChange = onVolumeChange,
            onValueChangeFinished = onValueChangeFinished,
            valueRange = 0f..1f,
            modifier = Modifier
                .weight(1f)
                .height(28.dp),
            colors = SliderDefaults.colors(
                thumbColor = GoldAccent,
                activeTrackColor = EnergyMint,
                inactiveTrackColor = StoneBorder
            )
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = if (isMuted || pct == 0) "음소거" else "$pct%",
            color = if (isMuted || pct == 0) AttackCoral else TextLight,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .width(38.dp)
                .clickable(onClick = onToggleMute)
        )
    }
}

@Composable
fun AudioSettingsDialog(
    bgmVolume: Float,
    sfxVolume: Float,
    isBgmMuted: Boolean,
    isSfxMuted: Boolean,
    onBgmVolumeChange: (Float) -> Unit,
    onSfxVolumeChange: (Float) -> Unit,
    onSfxPreview: () -> Unit,
    onToggleBgm: () -> Unit,
    onToggleSfx: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        PixelPanel(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = 16.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "사운드 설정",
                    color = GoldAccent,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                AudioVolumeControls(
                    bgmVolume = bgmVolume,
                    sfxVolume = sfxVolume,
                    isBgmMuted = isBgmMuted,
                    isSfxMuted = isSfxMuted,
                    onBgmVolumeChange = onBgmVolumeChange,
                    onSfxVolumeChange = onSfxVolumeChange,
                    onSfxPreview = onSfxPreview,
                    onToggleBgm = onToggleBgm,
                    onToggleSfx = onToggleSfx
                )
                Text(
                    text = "BGM/SFX 글자를 탭하면 빠르게 음소거됩니다",
                    color = TextMuted,
                    fontSize = 10.sp
                )
                PixelButton(
                    text = "닫기",
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    height = 42.dp
                )
            }
        }
    }
}

/**
 * Full-screen dim overlay with Aseprite Pause Menu UI (`ui_pause_panel.png`).
 * Triggered by hardware/gesture Back or the TopHudBar pause button.
 */
@Composable
fun PauseMenuOverlay(
    actTitle: String,
    floor: Int,
    masterDeck: List<Card>,
    bgmVolume: Float = 0.7f,
    sfxVolume: Float = 0.85f,
    isBgmMuted: Boolean = false,
    isSfxMuted: Boolean = false,
    onBgmVolumeChange: (Float) -> Unit = {},
    onSfxVolumeChange: (Float) -> Unit = {},
    onSfxPreview: () -> Unit = {},
    onToggleBgm: () -> Unit = {},
    onToggleSfx: () -> Unit = {},
    onOpenCompendium: () -> Unit = {},
    onResume: () -> Unit,
    onReturnToTitle: () -> Unit,
    onExitApp: () -> Unit
) {
    var showDeck by remember { mutableStateOf(false) }
    val hasCustomPausePanel = remember { AssetRegistry.resolveOrNull("ui_pause_panel") != null }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(314.dp)
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            if (hasCustomPausePanel) {
                PixelImage(
                    spriteKey = "ui_pause_panel",
                    contentDescription = "일시정지 메뉴",
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.FillBounds
                )
                PauseMenuContent(
                    actTitle = actTitle,
                    floor = floor,
                    deckSize = masterDeck.size,
                    bgmVolume = bgmVolume,
                    sfxVolume = sfxVolume,
                    isBgmMuted = isBgmMuted,
                    isSfxMuted = isSfxMuted,
                    onBgmVolumeChange = onBgmVolumeChange,
                    onSfxVolumeChange = onSfxVolumeChange,
                    onSfxPreview = onSfxPreview,
                    onToggleBgm = onToggleBgm,
                    onToggleSfx = onToggleSfx,
                    onOpenCompendium = onOpenCompendium,
                    onResume = onResume,
                    onOpenDeck = { showDeck = true },
                    onReturnToTitle = onReturnToTitle,
                    onExitApp = onExitApp,
                    modifier = Modifier.padding(start = 22.dp, end = 22.dp, top = 34.dp, bottom = 30.dp)
                )
            } else {
                PixelPanel(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = 20.dp
                ) {
                    PauseMenuContent(
                        actTitle = actTitle,
                        floor = floor,
                        deckSize = masterDeck.size,
                        bgmVolume = bgmVolume,
                        sfxVolume = sfxVolume,
                        isBgmMuted = isBgmMuted,
                        isSfxMuted = isSfxMuted,
                        onBgmVolumeChange = onBgmVolumeChange,
                        onSfxVolumeChange = onSfxVolumeChange,
                        onSfxPreview = onSfxPreview,
                        onToggleBgm = onToggleBgm,
                        onToggleSfx = onToggleSfx,
                        onOpenCompendium = onOpenCompendium,
                        onResume = onResume,
                        onOpenDeck = { showDeck = true },
                        onReturnToTitle = onReturnToTitle,
                        onExitApp = onExitApp
                    )
                }
            }
        }
    }

    if (showDeck) {
        DeckViewerDialog(
            cards = masterDeck,
            onDismiss = { showDeck = false }
        )
    }
}

@Composable
private fun PauseMenuContent(
    actTitle: String,
    floor: Int,
    deckSize: Int,
    bgmVolume: Float,
    sfxVolume: Float,
    isBgmMuted: Boolean,
    isSfxMuted: Boolean,
    onBgmVolumeChange: (Float) -> Unit,
    onSfxVolumeChange: (Float) -> Unit,
    onSfxPreview: () -> Unit,
    onToggleBgm: () -> Unit,
    onToggleSfx: () -> Unit,
    onOpenCompendium: () -> Unit,
    onResume: () -> Unit,
    onOpenDeck: () -> Unit,
    onReturnToTitle: () -> Unit,
    onExitApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text(
            text = "일시 정지",
            color = GoldAccent,
            fontSize = 19.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = if (floor > 0) "$actTitle · ${floor}층" else "$actTitle · 입구",
            color = EnergyMint,
            fontSize = 11.sp
        )
        AudioVolumeControls(
            bgmVolume = bgmVolume,
            sfxVolume = sfxVolume,
            isBgmMuted = isBgmMuted,
            isSfxMuted = isSfxMuted,
            onBgmVolumeChange = onBgmVolumeChange,
            onSfxVolumeChange = onSfxVolumeChange,
            onSfxPreview = onSfxPreview,
            onToggleBgm = onToggleBgm,
            onToggleSfx = onToggleSfx
        )
        PixelButton(
            text = "계속하기",
            onClick = onResume,
            modifier = Modifier.fillMaxWidth(),
            height = 40.dp
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PixelButton(
                text = "내 덱 ($deckSize)",
                onClick = onOpenDeck,
                modifier = Modifier.weight(1f),
                height = 38.dp,
                fontSize = 12.sp
            )
            PixelButton(
                text = "도감",
                onClick = onOpenCompendium,
                modifier = Modifier.weight(1f),
                height = 38.dp,
                fontSize = 12.sp
            )
        }
        PixelButton(
            text = "저장 후 타이틀로",
            onClick = onReturnToTitle,
            modifier = Modifier.fillMaxWidth(),
            height = 38.dp
        )
        PixelButton(
            text = "게임 종료",
            onClick = onExitApp,
            modifier = Modifier.fillMaxWidth(),
            height = 38.dp
        )
        Text(
            text = "뒤로가기 버튼으로 닫기",
            color = TextMuted,
            fontSize = 10.sp
        )
    }
}
