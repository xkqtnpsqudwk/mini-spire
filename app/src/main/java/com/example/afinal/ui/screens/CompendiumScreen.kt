package com.example.afinal.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.afinal.domain.card.Card
import com.example.afinal.domain.card.CardAffiliation
import com.example.afinal.domain.card.CardCatalog
import com.example.afinal.domain.card.CardType
import com.example.afinal.domain.potion.Potion
import com.example.afinal.domain.potion.PotionCatalog
import com.example.afinal.domain.relic.Relic
import com.example.afinal.domain.relic.RelicCatalog
import com.example.afinal.domain.relic.RelicRarity
import com.example.afinal.ui.assets.PixelButton
import com.example.afinal.ui.assets.PixelImage
import com.example.afinal.ui.assets.PixelPanel
import com.example.afinal.ui.components.PixelCardView
import com.example.afinal.ui.theme.AttackCoral
import com.example.afinal.ui.theme.EnergyMint
import com.example.afinal.ui.theme.GoldAccent
import com.example.afinal.ui.theme.PowerViolet
import com.example.afinal.ui.theme.SkillSky
import com.example.afinal.ui.theme.StoneBg
import com.example.afinal.ui.theme.StoneBorder
import com.example.afinal.ui.theme.TextLight
import com.example.afinal.ui.theme.TextMuted

private enum class CompendiumTab { CARDS, RELICS, POTIONS }

@Composable
fun CompendiumScreen(
    onBack: () -> Unit
) {
    val allCards = remember { CardCatalog.allCompendiumCards() }
    val allRelics = remember { RelicCatalog.all24Relics() }
    val allPotions = remember { PotionCatalog.all8Potions() }

    var activeTab by remember { mutableStateOf(CompendiumTab.CARDS) }
    var selectedAffiliation by remember { mutableStateOf<CardAffiliation?>(null) }
    var selectedType by remember { mutableStateOf<CardType?>(null) }
    var previewUpgraded by remember { mutableStateOf(false) }
    var inspectedCard by remember { mutableStateOf<Card?>(null) }

    val filteredCards = remember(allCards, selectedAffiliation, selectedType, previewUpgraded) {
        allCards
            .filter { selectedAffiliation == null || it.affiliation == selectedAffiliation }
            .filter { selectedType == null || it.type == selectedType }
            .map { card -> if (previewUpgraded && card.canBeUpgraded) card.upgrade() else card }
    }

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
                .padding(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "첨탑 도감",
                        color = GoldAccent,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = when (activeTab) {
                            CompendiumTab.CARDS -> "표시 중: ${filteredCards.size} / ${allCards.size}장"
                            CompendiumTab.RELICS -> "전체 유물: ${allRelics.size}종"
                            CompendiumTab.POTIONS -> "전체 포션: ${allPotions.size}종"
                        },
                        color = EnergyMint,
                        fontSize = 11.sp
                    )
                }

                // Mode switch: Cards vs Relics vs Potions
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    FilterChipButton(
                        label = "카드(${allCards.size})",
                        selected = activeTab == CompendiumTab.CARDS,
                        onClick = { activeTab = CompendiumTab.CARDS }
                    )
                    FilterChipButton(
                        label = "유물(${allRelics.size})",
                        selected = activeTab == CompendiumTab.RELICS,
                        onClick = { activeTab = CompendiumTab.RELICS }
                    )
                    FilterChipButton(
                        label = "포션(${allPotions.size})",
                        selected = activeTab == CompendiumTab.POTIONS,
                        onClick = { activeTab = CompendiumTab.POTIONS }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (activeTab == CompendiumTab.CARDS) {
                // Affiliation Filter Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChipButton(
                        label = "전체",
                        selected = selectedAffiliation == null,
                        onClick = { selectedAffiliation = null }
                    )
                    CardAffiliation.entries.forEach { aff ->
                        FilterChipButton(
                            label = aff.label,
                            selected = selectedAffiliation == aff,
                            onClick = { selectedAffiliation = aff }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Type Filter + Upgrade Toggle Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        FilterChipButton("전체", selectedType == null) { selectedType = null }
                        FilterChipButton("공격", selectedType == CardType.ATTACK) { selectedType = CardType.ATTACK }
                        FilterChipButton("스킬", selectedType == CardType.SKILL) { selectedType = CardType.SKILL }
                        FilterChipButton("파워", selectedType == CardType.POWER) { selectedType = CardType.POWER }
                    }
                    FilterChipButton(
                        label = if (previewUpgraded) "강화(+) ON" else "강화(+)",
                        selected = previewUpgraded,
                        accentColor = EnergyMint,
                        onClick = { previewUpgraded = !previewUpgraded }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                PixelPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = 8.dp
                ) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        contentPadding = PaddingValues(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredCards, key = { "${it.cardId}_${it.isUpgraded}" }) { card ->
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                PixelCardView(
                                    card = card,
                                    canAfford = true,
                                    isSelected = false,
                                    onClick = { inspectedCard = card },
                                    width = 104.dp,
                                    height = 156.dp
                                )
                            }
                        }
                    }
                }
            } else if (activeTab == CompendiumTab.RELICS) {
                // Relic Compendium List
                PixelPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = 10.dp
                ) {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(allRelics, key = { it.id }) { relic ->
                            RelicCompendiumRow(relic = relic)
                        }
                    }
                }
            } else {
                // Potion Compendium List
                PixelPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = 10.dp
                ) {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(allPotions, key = { it.id }) { potion ->
                            PotionCompendiumRow(potion = potion)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            PixelButton(
                text = "돌아가기",
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
                height = 46.dp
            )
        }
    }

    inspectedCard?.let { card ->
        CardDetailDialog(
            card = card,
            onDismiss = { inspectedCard = null }
        )
    }
}

@Composable
private fun FilterChipButton(
    label: String,
    selected: Boolean,
    accentColor: Color = GoldAccent,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) accentColor else StoneBg.copy(alpha = 0.88f))
            .border(1.dp, if (selected) accentColor else StoneBorder, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) StoneBg else TextLight,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun RelicCompendiumRow(relic: Relic) {
    val rarityColor = when (relic.rarity) {
        RelicRarity.STARTER -> EnergyMint
        RelicRarity.COMMON -> TextLight
        RelicRarity.UNCOMMON -> SkillSky
        RelicRarity.RARE -> GoldAccent
        RelicRarity.BOSS -> PowerViolet
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(StoneBg.copy(alpha = 0.86f), RoundedCornerShape(6.dp))
            .border(1.dp, StoneBorder, RoundedCornerShape(6.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PixelImage(
            spriteKey = relic.spriteKey,
            contentDescription = relic.name,
            modifier = Modifier.size(34.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = relic.name,
                    color = GoldAccent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "[${relic.rarity.label}]",
                    color = rarityColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = relic.description,
                color = TextLight,
                fontSize = 11.sp,
                lineHeight = 14.sp
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "${relic.shopPrice}G",
            color = TextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun PotionCompendiumRow(potion: Potion) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(StoneBg.copy(alpha = 0.86f), RoundedCornerShape(6.dp))
            .border(1.dp, EnergyMint.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PixelImage(
            spriteKey = potion.spriteKey,
            contentDescription = potion.name,
            modifier = Modifier.size(34.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = potion.name,
                    color = EnergyMint,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = if (potion.usableOutOfCombat) "[상시 사용]" else "[전투 전용]",
                    color = if (potion.usableOutOfCombat) GoldAccent else TextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = potion.description,
                color = TextLight,
                fontSize = 11.sp,
                lineHeight = 14.sp
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "${potion.shopPrice}G",
            color = TextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun CardDetailDialog(
    card: Card,
    onDismiss: () -> Unit
) {
    val upgradedPreview = remember(card) { if (!card.isUpgraded && card.canBeUpgraded) card.upgrade() else null }

    Dialog(onDismissRequest = onDismiss) {
        PixelPanel(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = 16.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${card.affiliation.label} · [${card.rarity.label}] ${card.displayName}",
                    color = GoldAccent,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                PixelCardView(
                    card = card,
                    canAfford = true,
                    isSelected = false,
                    onClick = {},
                    width = 128.dp,
                    height = 192.dp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = card.description,
                    color = TextLight,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
                if (upgradedPreview != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "강화(+): ${upgradedPreview.description}",
                        color = EnergyMint,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
                if (card.shopPrice > 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "상점 가격: ${card.shopPrice}G",
                        color = AttackCoral,
                        fontSize = 11.sp
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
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
