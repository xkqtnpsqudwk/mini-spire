package com.example.afinal.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.afinal.domain.map.MapGenerator
import com.example.afinal.domain.map.MapNode
import com.example.afinal.ui.assets.PixelImage
import com.example.afinal.ui.components.TopHudBar
import com.example.afinal.ui.theme.EnergyMint
import com.example.afinal.ui.theme.GoldAccent
import com.example.afinal.ui.theme.StoneBg
import com.example.afinal.ui.theme.StoneBorder
import com.example.afinal.ui.theme.StoneSurface
import com.example.afinal.ui.theme.TextLight
import com.example.afinal.ui.theme.TextMuted
import com.example.afinal.ui.viewmodel.GameUiState
import kotlin.math.roundToInt

/**
 * High-performance 50-floor LazyColumn branching map.
 * Each floor band (50F down to 1F) renders its own stone chamber, walls, connecting paths, and nodes in 1:1 sync.
 */
@Composable
fun MapScreen(
    uiState: GameUiState,
    onSelectNode: (String) -> Unit,
    onUsePotion: (Int) -> Unit = {},
    onPauseClick: () -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "nodePulse")
    val availableScaleState = pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "availableNodeScale"
    )
    val dashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f) }

    val totalFloors = (uiState.mapNodes.maxOfOrNull { it.floor } ?: MapGenerator.TOTAL_FLOORS).coerceAtLeast(2)
    val floorsDescending = remember(totalFloors) { (totalFloors downTo 1).toList() }
    val nodesByFloor = remember(uiState.mapNodes) { uiState.mapNodes.groupBy { it.floor } }
    val nodeById = remember(uiState.mapNodes) { uiState.mapNodes.associateBy { it.id } }

    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = (totalFloors - uiState.floor.coerceAtLeast(1) - 3).coerceIn(0, totalFloors - 1)
    )

    LaunchedEffect(uiState.currentAct, uiState.floor) {
        val targetIndex = (totalFloors - uiState.floor.coerceAtLeast(1) - 3).coerceIn(0, totalFloors - 1)
        listState.scrollToItem(targetIndex)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StoneBg)
    ) {
        TopHudBar(
            act = uiState.currentAct,
            floor = uiState.floor,
            hp = uiState.playerHp,
            maxHp = uiState.playerMaxHp,
            gold = uiState.gold,
            relics = uiState.relics,
            potions = uiState.potions,
            inBattle = false,
            onUsePotion = onUsePotion,
            acquiredKeys = uiState.acquiredKeys,
            masterDeck = uiState.masterDeck,
            onPauseClick = onPauseClick
        )

        Text(
            text = uiState.statusMessage ?: "${uiState.actTitle} — 빛나는 방을 눌러 이동하세요",
            color = EnergyMint,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .background(StoneBg)
                .padding(horizontal = 12.dp, vertical = 5.dp)
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            items(floorsDescending, key = { floor -> "${uiState.currentAct}_$floor" }) { floor ->
                val floorNodes = nodesByFloor[floor].orEmpty()
                val lowerNodes = nodesByFloor[floor - 1].orEmpty()

                FloorBandRow(
                    floor = floor,
                    totalFloors = totalFloors,
                    floorNodes = floorNodes,
                    lowerNodes = lowerNodes,
                    nodeById = nodeById,
                    currentNodeId = uiState.currentNodeId,
                    visitedNodeIds = uiState.visitedNodeIds,
                    availableNodeIds = uiState.availableNodeIds,
                    isCurrentFloor = floor == uiState.floor,
                    availableScaleProvider = { availableScaleState.value },
                    dashEffect = dashEffect,
                    onSelectNode = onSelectNode
                )
            }
        }
    }
}

@Composable
private fun FloorBandRow(
    floor: Int,
    totalFloors: Int,
    floorNodes: List<MapNode>,
    lowerNodes: List<MapNode>,
    nodeById: Map<String, MapNode>,
    currentNodeId: String?,
    visitedNodeIds: Set<String>,
    availableNodeIds: Set<String>,
    isCurrentFloor: Boolean,
    availableScaleProvider: () -> Float,
    dashEffect: PathEffect,
    onSelectNode: (String) -> Unit
) {
    val floorHeightDp = 104.dp
    val nodeCircleDp = 48.dp
    val nodeBoxWidthDp = 96.dp

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(floorHeightDp)
    ) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { floorHeightDp.toPx() }
        val pillarWidthPx = with(density) { 14.dp.toPx() }
        val nodeBoxHalfWidthPx = with(density) { (nodeBoxWidthDp / 2).toPx() }
        val nodeCircleHalfPx = with(density) { (nodeCircleDp / 2).toPx() }
        val centerY = heightPx * 0.44f

        fun colX(col: Int): Float {
            val usableLeft = pillarWidthPx + widthPx * 0.04f
            val usableWidth = widthPx - usableLeft * 2f
            val frac = when (col) {
                0 -> 0.16f
                1 -> 0.50f
                else -> 0.84f
            }
            return usableLeft + frac * usableWidth
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val chamberColor = if ((totalFloors - floor) % 2 == 0) Color(0xFF141B26) else Color(0xFF1A2332)
            val wallColor = Color(0xFF0E141D)
            val dividerColor = StoneBorder.copy(alpha = 0.5f)

            drawRect(
                color = chamberColor,
                topLeft = Offset(pillarWidthPx, 0f),
                size = Size(size.width - pillarWidthPx * 2f, size.height)
            )
            drawLine(
                color = dividerColor,
                start = Offset(pillarWidthPx, size.height),
                end = Offset(size.width - pillarWidthPx, size.height),
                strokeWidth = 2f
            )

            // Left & right stone spire walls
            drawRect(color = wallColor, topLeft = Offset.Zero, size = Size(pillarWidthPx, size.height))
            drawRect(
                color = wallColor,
                topLeft = Offset(size.width - pillarWidthPx, 0f),
                size = Size(pillarWidthPx, size.height)
            )
            drawLine(
                color = StoneBorder.copy(alpha = 0.7f),
                start = Offset(pillarWidthPx, 0f),
                end = Offset(pillarWidthPx, size.height),
                strokeWidth = 2f
            )
            drawLine(
                color = StoneBorder.copy(alpha = 0.7f),
                start = Offset(size.width - pillarWidthPx, 0f),
                end = Offset(size.width - pillarWidthPx, size.height),
                strokeWidth = 2f
            )

            val dash = dashEffect

            // Outgoing edges upward (floor -> floor + 1)
            floorNodes.forEach { from ->
                val start = Offset(colX(from.column), centerY)
                from.nextNodeIds.forEach { targetId ->
                    val to = nodeById[targetId] ?: return@forEach
                    val end = Offset(colX(to.column), centerY - heightPx)
                    val isActivePath = from.id == currentNodeId && targetId in availableNodeIds
                    val isTraversed = from.id in visitedNodeIds && targetId in visitedNodeIds
                    drawLine(
                        color = when {
                            isActivePath -> EnergyMint
                            isTraversed -> GoldAccent
                            else -> StoneBorder
                        },
                        start = start,
                        end = end,
                        strokeWidth = if (isActivePath || isTraversed) 5f else 3f,
                        pathEffect = if (isTraversed) null else dash
                    )
                }
            }

            // Incoming edges from lower floor (floor - 1 -> floor) so lines join seamlessly across row boundary
            lowerNodes.forEach { from ->
                val start = Offset(colX(from.column), centerY + heightPx)
                from.nextNodeIds.forEach { targetId ->
                    val to = nodeById[targetId] ?: return@forEach
                    if (to.floor != floor) return@forEach
                    val end = Offset(colX(to.column), centerY)
                    val isActivePath = from.id == currentNodeId && targetId in availableNodeIds
                    val isTraversed = from.id in visitedNodeIds && targetId in visitedNodeIds
                    drawLine(
                        color = when {
                            isActivePath -> EnergyMint
                            isTraversed -> GoldAccent
                            else -> StoneBorder
                        },
                        start = start,
                        end = end,
                        strokeWidth = if (isActivePath || isTraversed) 5f else 3f,
                        pathEffect = if (isTraversed) null else dash
                    )
                }
            }
        }

        // Left wall floor tag
        Text(
            text = "${floor}F",
            color = if (isCurrentFloor) GoldAccent else TextMuted.copy(alpha = 0.7f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .offset { IntOffset((pillarWidthPx + 8f).roundToInt(), 8) }
                .background(StoneSurface.copy(alpha = 0.75f), RoundedCornerShape(3.dp))
                .padding(horizontal = 4.dp, vertical = 1.dp)
        )

        // Floor nodes
        floorNodes.forEach { node ->
            val cx = colX(node.column)
            val isAvailable = node.id in availableNodeIds
            val isVisited = node.id in visitedNodeIds
            val isCurrent = node.id == currentNodeId

            val borderColor = when {
                isAvailable -> EnergyMint
                isCurrent -> GoldAccent
                isVisited -> GoldAccent.copy(alpha = 0.55f)
                else -> StoneBorder
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(nodeBoxWidthDp)
                    .offset {
                        IntOffset(
                            x = (cx - nodeBoxHalfWidthPx).roundToInt(),
                            y = (centerY - nodeCircleHalfPx).roundToInt()
                        )
                    }
            ) {
                Box(
                    modifier = Modifier
                        .size(nodeCircleDp)
                        .graphicsLayer {
                            if (isAvailable) {
                                val s = availableScaleProvider()
                                scaleX = s
                                scaleY = s
                            }
                        }
                        .clip(CircleShape)
                        .background(
                            when {
                                isAvailable -> StoneBg.copy(alpha = 0.96f)
                                isVisited -> StoneBg.copy(alpha = 0.65f)
                                else -> StoneBg.copy(alpha = 0.85f)
                            }
                        )
                        .border(
                            width = if (isAvailable || isCurrent) 2.5.dp else 1.dp,
                            color = borderColor,
                            shape = CircleShape
                        )
                        .clickable(enabled = isAvailable) { onSelectNode(node.id) }
                        .padding(7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PixelImage(
                        spriteKey = node.spriteKey,
                        contentDescription = node.label,
                        modifier = Modifier.fillMaxSize(),
                        alpha = if (isAvailable || isCurrent) 1f else if (isVisited) 0.5f else 0.78f
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = node.label,
                    color = if (isAvailable) TextLight else TextMuted,
                    fontSize = 9.5.sp,
                    fontWeight = if (isAvailable) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .background(StoneBg.copy(alpha = 0.84f), RoundedCornerShape(3.dp))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                )
            }
        }
    }
}
