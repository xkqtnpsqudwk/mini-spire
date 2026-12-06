package com.example.afinal.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.afinal.domain.model.HeroClass
import com.example.afinal.ui.assets.PixelButton
import com.example.afinal.ui.assets.PixelImage
import com.example.afinal.ui.assets.PixelPanel
import com.example.afinal.ui.assets.SpriteSheetPlayer
import com.example.afinal.ui.theme.AttackCoral
import com.example.afinal.ui.theme.EnergyMint
import com.example.afinal.ui.theme.GoldAccent
import com.example.afinal.ui.theme.StoneBg
import com.example.afinal.ui.theme.StoneBorder
import com.example.afinal.ui.theme.StoneSurface
import com.example.afinal.ui.theme.TextLight
import com.example.afinal.ui.theme.TextMuted

@Composable
fun CharacterSelectScreen(
    heroes: List<HeroClass>,
    selectedHeroId: String,
    selectedAscension: Int = 0,
    maxUnlockedAscension: Int = 0,
    onSelectHero: (String) -> Unit,
    onSelectAscension: (Int) -> Unit = {},
    onStartRun: () -> Unit,
    onBack: () -> Unit
) {
    val selected = heroes.find { it.id == selectedHeroId } ?: heroes.first()
    val starterDeckPreview = selected.createStarterDeck()
        .groupBy { it.baseName }
        .entries
        .joinToString(" · ") { "${it.key}×${it.value.size}" }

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
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "직업 선택",
                    color = GoldAccent,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(12.dp))

                // 3 Hero portrait selector cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    heroes.forEach { hero ->
                        val isChosen = hero.id == selected.id
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isChosen) StoneSurface else StoneBg.copy(alpha = 0.85f))
                                .border(
                                    width = if (isChosen) 2.5.dp else 1.dp,
                                    color = if (isChosen) GoldAccent else StoneBorder,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { onSelectHero(hero.id) }
                                .padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            PixelImage(
                                spriteKey = hero.portraitSpriteKey,
                                contentDescription = hero.name,
                                modifier = Modifier.size(52.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = hero.name,
                                color = if (isChosen) GoldAccent else TextLight,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = "HP ${hero.maxHp}",
                                color = AttackCoral,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            // Selected Hero animated preview & details
            PixelPanel(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = 16.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SpriteSheetPlayer(
                        sheetKey = "${selected.spriteKey}_idle",
                        frameCount = 4,
                        frameDurationMs = 190L,
                        loop = true,
                        fallbackSpriteKey = selected.spriteKey,
                        modifier = Modifier.size(110.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${selected.name} — ${selected.title}",
                        color = GoldAccent,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = selected.traitSummary,
                        color = EnergyMint,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "시작 덱: $starterDeckPreview",
                        color = TextMuted,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Ascension Selector (0..5)
                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .background(StoneBg.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                        .border(1.dp, StoneBorder, RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (selectedAscension == 0) "난이도: 기본 (승천 0)" else "난이도: 승천 $selectedAscension",
                            color = if (selectedAscension > 0) AttackCoral else GoldAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when (selectedAscension) {
                                0 -> if (maxUnlockedAscension == 0) "클리어 시 승천 단계가 해금됩니다" else "최대 승천 $maxUnlockedAscension 해금됨"
                                1 -> "엘리트 체력 +15%, 엘리트 골드 +10"
                                2 -> "일반·엘리트 적 공격력 +1 추가"
                                3 -> "보스 체력 +20% 증가"
                                4 -> "휴식처 회복량 30% → 25%"
                                else -> "막 클리어 회복 75% · 시작 저주 [첨탑의 낙인]"
                            },
                            color = TextMuted,
                            fontSize = 10.sp
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        PixelButton(
                            text = "-",
                            enabled = selectedAscension > 0,
                            onClick = { onSelectAscension(selectedAscension - 1) },
                            modifier = Modifier.width(32.dp),
                            height = 30.dp,
                            fontSize = 13.sp
                        )
                        PixelButton(
                            text = "+",
                            enabled = selectedAscension < maxUnlockedAscension,
                            onClick = { onSelectAscension(selectedAscension + 1) },
                            modifier = Modifier.width(32.dp),
                            height = 30.dp,
                            fontSize = 13.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                PixelButton(
                    text = "${selected.name} 출정하기",
                    onClick = onStartRun,
                    modifier = Modifier.fillMaxWidth(0.85f),
                    height = 52.dp,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                PixelButton(
                    text = "뒤로가기",
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth(0.85f),
                    height = 44.dp
                )
            }
        }
    }
}
