package com.example.afinal.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.afinal.domain.model.RunRecord
import com.example.afinal.ui.assets.PixelButton
import com.example.afinal.ui.assets.PixelImage
import com.example.afinal.ui.assets.PixelPanel
import com.example.afinal.ui.assets.SpriteSheetPlayer
import com.example.afinal.ui.components.AudioSettingsDialog
import com.example.afinal.ui.theme.AttackCoral
import com.example.afinal.ui.theme.EnergyMint
import com.example.afinal.ui.theme.GoldAccent
import com.example.afinal.ui.theme.StoneBg
import com.example.afinal.ui.theme.TextLight
import com.example.afinal.ui.theme.TextMuted
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TitleScreen(
    runHistory: List<RunRecord>,
    savedRunSummary: String? = null,
    bgmVolume: Float = 0.7f,
    sfxVolume: Float = 0.85f,
    isBgmMuted: Boolean = false,
    isSfxMuted: Boolean = false,
    onBgmVolumeChange: (Float) -> Unit = {},
    onSfxVolumeChange: (Float) -> Unit = {},
    onSfxPreview: () -> Unit = {},
    onToggleBgm: () -> Unit = {},
    onToggleSfx: () -> Unit = {},
    onContinueRun: () -> Unit = {},
    onStartRun: () -> Unit,
    onOpenCompendium: () -> Unit = {},
    onOpenHistory: () -> Unit
) {
    val wins = runHistory.count { it.isVictory }
    var showAudioDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        PixelImage(
            spriteKey = "bg_title",
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                PixelButton(
                    text = "사운드 설정",
                    onClick = { showAudioDialog = true },
                    modifier = Modifier.width(108.dp),
                    height = 34.dp,
                    fontSize = 11.sp
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                SpriteSheetPlayer(
                    sheetKey = "ui_game_logo_sheet",
                    frameCount = 4,
                    frameDurationMs = 240L,
                    loop = true,
                    fallbackSpriteKey = "ui_game_logo",
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .aspectRatio(160f / 64f)
                )
                Spacer(modifier = Modifier.height(22.dp))
                SpriteSheetPlayer(
                    sheetKey = "char_player_idle",
                    frameCount = 4,
                    frameDurationMs = 200L,
                    loop = true,
                    fallbackSpriteKey = "char_player",
                    modifier = Modifier.size(116.dp)
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (runHistory.isNotEmpty()) {
                    Text(
                        text = "총 ${runHistory.size}회 도전 · ${wins}회 클리어",
                        color = TextLight,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .background(StoneBg.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                if (savedRunSummary != null) {
                    PixelButton(
                        text = "이어하기",
                        onClick = onContinueRun,
                        modifier = Modifier.fillMaxWidth(0.78f),
                        height = 50.dp,
                        fontSize = 16.sp
                    )
                    Text(
                        text = savedRunSummary,
                        color = EnergyMint,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .padding(top = 3.dp, bottom = 8.dp)
                            .background(StoneBg.copy(alpha = 0.78f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                PixelButton(
                    text = "새 모험 시작",
                    onClick = onStartRun,
                    modifier = Modifier.fillMaxWidth(0.78f),
                    height = if (savedRunSummary != null) 46.dp else 52.dp,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(0.78f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PixelButton(
                        text = "카드·유물 도감",
                        onClick = onOpenCompendium,
                        modifier = Modifier.weight(1f),
                        height = 46.dp,
                        fontSize = 12.sp
                    )
                    PixelButton(
                        text = "모험 기록",
                        onClick = onOpenHistory,
                        modifier = Modifier.weight(1f),
                        height = 46.dp,
                        fontSize = 12.sp
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }

    if (showAudioDialog) {
        AudioSettingsDialog(
            bgmVolume = bgmVolume,
            sfxVolume = sfxVolume,
            isBgmMuted = isBgmMuted,
            isSfxMuted = isSfxMuted,
            onBgmVolumeChange = onBgmVolumeChange,
            onSfxVolumeChange = onSfxVolumeChange,
            onSfxPreview = onSfxPreview,
            onToggleBgm = onToggleBgm,
            onToggleSfx = onToggleSfx,
            onDismiss = { showAudioDialog = false }
        )
    }
}

@Composable
fun HistoryScreen(
    records: List<RunRecord>,
    onBack: () -> Unit
) {
    val formatter = SimpleDateFormat("MM/dd HH:mm", Locale.getDefault())
    val wins = records.count { it.isVictory }
    val winRate = if (records.isEmpty()) 0 else (wins * 100) / records.size

    Box(modifier = Modifier.fillMaxSize()) {
        PixelImage(
            spriteKey = "bg_map",
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "모험 전적",
                color = GoldAccent,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "총 ${records.size}전 ${wins}승 (승률 $winRate%)",
                color = EnergyMint,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(12.dp))

            PixelPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = 12.dp
            ) {
                if (records.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "아직 기록된 모험이 없습니다.",
                            color = TextMuted,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(records, key = { it.id }) { record ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(StoneBg.copy(alpha = 0.82f), RoundedCornerShape(6.dp))
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = when {
                                            record.isTrueVictory -> "심장 정복 (${record.heroName})"
                                            record.isVictory -> "승리 (${record.heroName} · ${record.actReached}막 클리어)"
                                            else -> "패배 (${record.heroName} · ${record.actReached}막 ${record.floorReached}층)"
                                        },
                                        color = if (record.isVictory) EnergyMint else AttackCoral,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = "처치 ${record.enemiesDefeated} · 덱 ${record.deckSize}장 · 유물 ${record.relicCount}개",
                                        color = TextLight,
                                        fontSize = 11.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = formatter.format(Date(record.timestampMillis)),
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            PixelButton(
                text = "타이틀로 돌아가기",
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
