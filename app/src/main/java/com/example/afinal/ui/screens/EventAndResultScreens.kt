package com.example.afinal.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.afinal.ui.assets.PixelButton
import com.example.afinal.ui.assets.PixelImage
import com.example.afinal.ui.assets.PixelPanel
import com.example.afinal.ui.components.PixelCardView
import com.example.afinal.ui.components.TopHudBar
import com.example.afinal.ui.theme.AttackCoral
import com.example.afinal.ui.theme.EnergyMint
import com.example.afinal.ui.theme.GoldAccent
import com.example.afinal.ui.theme.StoneBg
import com.example.afinal.ui.theme.TextLight
import com.example.afinal.ui.theme.TextMuted
import com.example.afinal.ui.viewmodel.GameUiState

@Composable
fun RewardScreen(
    uiState: GameUiState,
    onSelectCard: (String) -> Unit,
    onClaimPotion: () -> Unit = {},
    onSkip: () -> Unit,
    onPauseClick: () -> Unit
) {
    val reward = uiState.reward ?: return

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
                acquiredKeys = uiState.acquiredKeys,
                masterDeck = uiState.masterDeck,
                onPauseClick = onPauseClick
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
                        text = "전투 승리!",
                        color = GoldAccent,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PixelImage(
                            spriteKey = "ui_gold_coin",
                            contentDescription = "골드",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "+${reward.gold} 골드 획득!",
                            color = GoldAccent,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    reward.relic?.let { relic ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .background(StoneBg.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PixelImage(
                                spriteKey = relic.spriteKey,
                                contentDescription = relic.name,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "유물 획득: ${relic.name}",
                                    color = EnergyMint,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = relic.description,
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                    reward.potion?.let { potion ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .background(StoneBg.copy(alpha = 0.88f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                PixelImage(spriteKey = potion.spriteKey, contentDescription = potion.name, modifier = Modifier.size(26.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(text = potion.name, color = EnergyMint, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text(text = potion.description, color = TextMuted, fontSize = 10.sp, maxLines = 1)
                                }
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            PixelButton(
                                text = "획득",
                                onClick = onClaimPotion,
                                enabled = uiState.potions.size < 3,
                                modifier = Modifier.width(66.dp),
                                height = 34.dp,
                                fontSize = 11.sp
                            )
                        }
                    }
                    reward.unlockedKey?.let { key ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${key.label}을(를) 손에 넣었다...",
                            color = GoldAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier
                                .background(StoneBg.copy(alpha = 0.88f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "덱에 추가할 카드 1장을 선택하세요",
                        color = TextLight,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .background(StoneBg.copy(alpha = 0.72f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        items(reward.cardChoices, key = { it.instanceId }) { card ->
                            PixelCardView(
                                card = card,
                                onClick = { onSelectCard(card.instanceId) }
                            )
                        }
                    }
                }

                PixelButton(
                    text = "보상 건너뛰기",
                    onClick = onSkip,
                    modifier = Modifier.fillMaxWidth(0.75f)
                )
            }
        }
    }
}

@Composable
fun RestScreen(
    uiState: GameUiState,
    onHeal: () -> Unit,
    onUpgradeCard: (String) -> Unit,
    onForgeRedKey: () -> Unit,
    onPauseClick: () -> Unit
) {
    var selectingUpgrade by remember { mutableStateOf(false) }
    val upgradableCards = uiState.masterDeck.filter { !it.isUpgraded && it.canBeUpgraded }

    Box(modifier = Modifier.fillMaxSize()) {
        PixelImage(
            spriteKey = "bg_rest",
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
                acquiredKeys = uiState.acquiredKeys,
                masterDeck = uiState.masterDeck,
                onPauseClick = onPauseClick
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "휴식처 (모닥불)",
                    color = GoldAccent,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (selectingUpgrade) "강화할 카드 1장을 선택하세요." else "체력을 회복하거나 카드를 강화할 수 있습니다.",
                    color = TextLight,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .background(StoneBg.copy(alpha = 0.72f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))

                if (!selectingUpgrade) {
                    // Leave upper half open so the campfire in bg_rest.png stays unobstructed
                    Spacer(modifier = Modifier.weight(1.3f))
                    PixelButton(
                        text = "휴식하기 (최대 HP 30% 회복)",
                        onClick = onHeal,
                        modifier = Modifier.fillMaxWidth(0.85f),
                        height = 54.dp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    PixelButton(
                        text = "카드 강화 (${upgradableCards.size}장 가능)",
                        onClick = { selectingUpgrade = true },
                        enabled = upgradableCards.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth(0.85f),
                        height = 52.dp
                    )
                    if (uiState.canForgeRedKeyAtRest) {
                        Spacer(modifier = Modifier.height(14.dp))
                        PixelButton(
                            text = "기억 회상",
                            onClick = onForgeRedKey,
                            modifier = Modifier.fillMaxWidth(0.85f),
                            height = 48.dp
                        )
                    }
                    Spacer(modifier = Modifier.weight(0.4f))
                } else {
                    PixelPanel(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = 14.dp
                    ) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(upgradableCards, key = { it.instanceId }) { card ->
                                val preview = card.upgrade()
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(StoneBg.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        PixelImage(
                                            spriteKey = card.artSpriteKey,
                                            contentDescription = card.displayName,
                                            modifier = Modifier.size(34.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = "${card.displayName} → ${preview.displayName}",
                                                color = GoldAccent,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = preview.description,
                                                color = TextLight,
                                                fontSize = 11.sp,
                                                maxLines = 2
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    PixelButton(
                                        text = "강화",
                                        onClick = { onUpgradeCard(card.instanceId) },
                                        modifier = Modifier.width(62.dp),
                                        height = 34.dp,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    PixelButton(
                        text = "뒤로",
                        onClick = { selectingUpgrade = false },
                        modifier = Modifier.fillMaxWidth(0.6f),
                        height = 44.dp
                    )
                }
            }
        }
    }
}

@Composable
fun ShopScreen(
    uiState: GameUiState,
    onBuyCard: (String) -> Unit,
    onBuyRelic: () -> Unit,
    onBuyPotion: () -> Unit = {},
    onClaimBlueKey: () -> Unit,
    onRemoveCard: (String) -> Unit,
    onLeave: () -> Unit,
    onPauseClick: () -> Unit
) {
    val shop = uiState.shop ?: return
    var removingCard by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        PixelImage(
            spriteKey = "bg_shop",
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
                acquiredKeys = uiState.acquiredKeys,
                masterDeck = uiState.masterDeck,
                onPauseClick = onPauseClick
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "첨탑 상점",
                    color = GoldAccent,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                // Fixed-height status banner so messages never shift UI layout
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(26.dp),
                    contentAlignment = Alignment.Center
                ) {
                    uiState.statusMessage?.let { msg ->
                        Text(
                            text = msg,
                            color = EnergyMint,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .background(StoneBg.copy(alpha = 0.82f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                if (!removingCard) {
                    // Push shelves slightly below the top wooden awning of bg_shop.png
                    Spacer(modifier = Modifier.weight(0.35f))

                    // Fixed-height card shelf (220dp comfortably fits 168dp card + lift + price tag)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (shop.cards.isEmpty()) {
                            Text(
                                text = "판매 중인 카드를 모두 구매했습니다.",
                                color = TextMuted,
                                fontSize = 13.sp,
                                modifier = Modifier
                                    .background(StoneBg.copy(alpha = 0.8f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        } else {
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                                contentPadding = PaddingValues(horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                items(shop.cards, key = { it.instanceId }) { card ->
                                    PixelCardView(
                                        card = card,
                                        canAfford = uiState.gold >= card.shopPrice,
                                        onClick = { onBuyCard(card.instanceId) },
                                        width = 108.dp,
                                        height = 162.dp,
                                        priceTag = card.shopPrice
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Fixed-height relic shelf spaced cleanly below the card price tags
                    PixelPanel(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(88.dp),
                        contentPadding = 12.dp
                    ) {
                        val relic = shop.relic
                        if (relic == null) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "유물 품절",
                                    color = TextMuted,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PixelImage(
                                        spriteKey = relic.spriteKey,
                                        contentDescription = relic.name,
                                        modifier = Modifier.size(34.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = relic.name,
                                            color = GoldAccent,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = relic.description,
                                            color = TextLight,
                                            fontSize = 11.sp,
                                            maxLines = 2
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                PixelButton(
                                    text = "${relic.shopPrice}G",
                                    onClick = onBuyRelic,
                                    enabled = uiState.gold >= relic.shopPrice,
                                    modifier = Modifier.width(78.dp),
                                    height = 38.dp,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Potion shelf
                    PixelPanel(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp),
                        contentPadding = 10.dp
                    ) {
                        val potion = shop.potion
                        if (potion == null) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(text = "물약 품절", color = TextMuted, fontSize = 12.sp)
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                    PixelImage(spriteKey = potion.spriteKey, contentDescription = potion.name, modifier = Modifier.size(28.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(text = potion.name, color = EnergyMint, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Text(text = potion.description, color = TextLight, fontSize = 10.sp, maxLines = 1)
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                PixelButton(
                                    text = "${potion.shopPrice}G",
                                    onClick = onBuyPotion,
                                    enabled = uiState.gold >= potion.shopPrice && uiState.potions.size < 3,
                                    modifier = Modifier.width(78.dp),
                                    height = 34.dp,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    if (shop.blueKeyAvailable) {
                        PixelButton(
                            text = "낯선 푸른 조각 챙기기",
                            onClick = onClaimBlueKey,
                            modifier = Modifier.fillMaxWidth(0.85f),
                            height = 44.dp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    PixelButton(
                        text = if (shop.cardRemovalUsed) "카드 제거 완료" else "카드 제거 (${shop.cardRemovalPrice}G)",
                        onClick = { removingCard = true },
                        enabled = !shop.cardRemovalUsed && uiState.gold >= shop.cardRemovalPrice && uiState.masterDeck.size > 1,
                        modifier = Modifier.fillMaxWidth(0.85f),
                        height = 46.dp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    PixelButton(
                        text = "상점 나가기",
                        onClick = onLeave,
                        modifier = Modifier.fillMaxWidth(0.85f),
                        height = 48.dp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                } else {
                    Text(
                        text = "제거할 카드를 선택하세요 (${shop.cardRemovalPrice}G)",
                        color = AttackCoral,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    PixelPanel(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = 10.dp
                    ) {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(uiState.masterDeck.filter { it.canBeRemovedAtShop }, key = { it.instanceId }) { card ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(StoneBg.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${card.displayName} (${card.description})",
                                        color = TextLight,
                                        fontSize = 11.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    PixelButton(
                                        text = "제거",
                                        onClick = {
                                            onRemoveCard(card.instanceId)
                                            removingCard = false
                                        },
                                        modifier = Modifier.width(64.dp),
                                        height = 34.dp,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    PixelButton(
                        text = "취소",
                        onClick = { removingCard = false },
                        modifier = Modifier.fillMaxWidth(0.6f)
                    )
                }
            }
        }
    }
}

@Composable
fun ResultScreen(
    uiState: GameUiState,
    onNewRun: () -> Unit,
    onReturnTitle: () -> Unit
) {
    val record = uiState.lastResultRecord
    val isVictory = record?.isVictory == true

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
            verticalArrangement = Arrangement.Center
        ) {
            PixelPanel(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = 20.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = when {
                            record?.isTrueVictory == true -> "첨탑의 심장을 잠재웠다!"
                            isVictory -> "첨탑 정복 성공!"
                            else -> "도전 실패"
                        },
                        color = if (isVictory) EnergyMint else AttackCoral,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = when {
                            record?.isTrueVictory == true -> "오랜 침묵 끝에 첨탑의 고동이 완전히 멎었습니다."
                            isVictory -> "정상에 올랐으나, 어딘가 깊은 곳에서 희미한 고동이 울립니다..."
                            else -> "다시 도전해 더 강한 덱을 완성해 보세요."
                        },
                        color = TextMuted,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    record?.let { r ->
                        val ascSuffix = if (r.ascensionLevel > 0) " · 승천 ${r.ascensionLevel}" else ""
                        Text(text = "직업: ${r.heroName}$ascSuffix", color = EnergyMint, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "도달 기록: ${r.actReached}막 ${r.floorReached}층 / ${com.example.afinal.domain.map.MapGenerator.TOTAL_FLOORS}층", color = GoldAccent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "처치한 적: ${r.enemiesDefeated}마리", color = TextLight, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "최종 덱 크기: ${r.deckSize}장 · 유물: ${r.relicCount}개", color = TextLight, fontSize = 13.sp)
                    }
                    Spacer(modifier = Modifier.height(22.dp))
                    PixelButton(
                        text = "다시 도전하기",
                        onClick = onNewRun,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    PixelButton(
                        text = "타이틀로",
                        onClick = onReturnTitle,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun EventScreen(
    uiState: GameUiState,
    onChooseOption: (String) -> Unit,
    onUsePotion: (Int) -> Unit = {},
    onPauseClick: () -> Unit
) {
    val event = uiState.activeEvent ?: return

    Box(modifier = Modifier.fillMaxSize()) {
        PixelImage(
            spriteKey = "bg_rest",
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
                onUsePotion = onUsePotion,
                acquiredKeys = uiState.acquiredKeys,
                masterDeck = uiState.masterDeck,
                onPauseClick = onPauseClick
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                PixelPanel(modifier = Modifier.fillMaxWidth(), contentPadding = 18.dp) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "미지의 사건",
                            color = EnergyMint,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = event.title,
                            color = GoldAccent,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = event.narrative,
                            color = TextLight,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        event.options.forEach { option ->
                            PixelButton(
                                text = option.label,
                                onClick = { onChooseOption(option.id) },
                                modifier = Modifier.fillMaxWidth(),
                                height = 46.dp,
                                fontSize = 13.sp
                            )
                            Text(
                                text = option.hint,
                                color = TextMuted,
                                fontSize = 10.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BossRewardScreen(
    uiState: GameUiState,
    onClaimBossCard: (String) -> Unit,
    onClaimBossRelic: (String) -> Unit,
    onProceedNextAct: () -> Unit,
    onPauseClick: () -> Unit
) {
    val bossReward = uiState.bossReward ?: return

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
                acquiredKeys = uiState.acquiredKeys,
                masterDeck = uiState.masterDeck,
                onPauseClick = onPauseClick
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${uiState.currentAct}막 보스 처치!",
                        color = GoldAccent,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "+${bossReward.gold} 골드 · 희귀 카드 1장과 보스 유물 1개를 선택하세요",
                        color = EnergyMint,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }

                // Rare Card Choices (3)
                if (!bossReward.cardClaimed) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        items(bossReward.rareCardChoices, key = { it.instanceId }) { card ->
                            PixelCardView(
                                card = card,
                                onClick = { onClaimBossCard(card.instanceId) },
                                width = 104.dp,
                                height = 156.dp
                            )
                        }
                    }
                } else {
                    Text(
                        text = "희귀 카드 선택 완료!",
                        color = EnergyMint,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .background(StoneBg.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                // Boss Relic Choices
                PixelPanel(modifier = Modifier.fillMaxWidth(), contentPadding = 10.dp) {
                    if (bossReward.relicClaimed) {
                        Text(
                            text = "보스 유물 획득 완료!",
                            color = GoldAccent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(text = "보스 유물 선택", color = GoldAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            bossReward.relicChoices.forEach { relic ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(StoneBg.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                        PixelImage(spriteKey = relic.spriteKey, contentDescription = relic.name, modifier = Modifier.size(30.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(text = relic.name, color = GoldAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Text(text = relic.description, color = TextLight, fontSize = 10.sp)
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    PixelButton(
                                        text = "선택",
                                        onClick = { onClaimBossRelic(relic.id) },
                                        modifier = Modifier.width(64.dp),
                                        height = 34.dp,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }

                PixelButton(
                    text = "${uiState.currentAct + 1}막으로 이동 (HP 회복)",
                    onClick = onProceedNextAct,
                    modifier = Modifier.fillMaxWidth(0.85f),
                    height = 48.dp
                )
            }
        }
    }
}
