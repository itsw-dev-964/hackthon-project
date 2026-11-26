package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.engine.BudgetEngine
import com.example.model.CapStatus
import com.example.model.RoomCategory
import com.example.model.SimulationState
import com.example.ui.components.GlassCard
import com.example.ui.components.icon
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber500
import com.example.ui.theme.Cyan400
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Rose400
import com.example.ui.theme.Rose500
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    state: SimulationState,
    onRoomClick: (RoomCategory) -> Unit,
    onAdvanceMonth: () -> Unit,
    onTriggerChallenge: () -> Unit,
    modifier: Modifier = Modifier
) {
    val monthlyIncome = BudgetEngine.calculateMonthlyIncome(state)
    val monthlyExpenses = BudgetEngine.calculateMonthlyExpenses(state, includeVaultTransfers = false)
    val roomRows = listOf(
        listOf(RoomCategory.KITCHEN, RoomCategory.LIVING_ROOM),
        listOf(RoomCategory.GARAGE, RoomCategory.STUDY),
        listOf(RoomCategory.VAULT)
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Smart Home Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, Slate700.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_smart_home_hero_1795592770764),
                    contentDescription = stringResource(R.string.virtual_home_title),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Slate950.copy(alpha = 0.25f),
                                    Slate950.copy(alpha = 0.92f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        color = Slate950.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = stringResource(R.string.app_subtitle),
                            style = MaterialTheme.typography.labelMedium,
                            color = Emerald400,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = "دخل الشهر",
                                style = MaterialTheme.typography.labelSmall,
                                color = Slate400
                            )
                            Text(
                                text = BudgetEngine.formatCurrency(monthlyIncome),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Emerald400
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "مصروفات الشهر",
                                style = MaterialTheme.typography.labelSmall,
                                color = Slate400
                            )
                            Text(
                                text = BudgetEngine.formatCurrency(monthlyExpenses),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Rose400
                            )
                        }
                    }
                }
            }
        }

        // AI Smart Insight Banner
        item {
            GlassCard(
                borderColor = Cyan400.copy(alpha = 0.35f),
                containerColor = Slate900.copy(alpha = 0.95f)
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = stringResource(R.string.smart_insight_title),
                        tint = Cyan400,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(20.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(R.string.smart_insight_title),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Cyan400
                        )
                        Text(
                            text = state.lastInsight,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Virtual Home Grid Header
        item {
            Column {
                Text(
                    text = stringResource(R.string.virtual_home_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.virtual_home_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate400
                )
            }
        }

        // 5 Interactive Room Cards Grid
        roomRows.forEach { rowRooms ->
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowRooms.forEach { room ->
                        val spent = BudgetEngine.calculateRoomSpent(state, room)
                        val cap = BudgetEngine.getCapLimit(state, room)
                        RoomGridCard(
                            room = room,
                            spent = spent,
                            cap = cap,
                            onClick = { onRoomClick(room) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Primary Turn-Based Game Action Buttons
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onAdvanceMonth,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Emerald500,
                        contentColor = Slate950
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("advance_month_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FastForward,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.advance_month_btn),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onTriggerChallenge,
                    border = BorderStroke(1.dp, Cyan400.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("trigger_challenge_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = Cyan400,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.trigger_challenge_btn),
                        style = MaterialTheme.typography.labelLarge,
                        color = Cyan400
                    )
                }
            }
        }
    }
}

@Composable
private fun RoomGridCard(
    room: RoomCategory,
    spent: Double,
    cap: Double,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isVault = room == RoomCategory.VAULT
    val status = if (isVault) CapStatus.SAFE else BudgetEngine.getCapStatus(spent, cap)

    val infiniteTransition = rememberInfiniteTransition(label = "room_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    val accentColor = when (status) {
        CapStatus.SAFE -> if (isVault) Cyan400 else Emerald400
        CapStatus.WARNING -> Amber400
        CapStatus.EXCEEDED -> Rose400
    }

    val borderColor = when (status) {
        CapStatus.SAFE -> accentColor.copy(alpha = 0.35f)
        CapStatus.WARNING -> Amber500.copy(alpha = pulseAlpha)
        CapStatus.EXCEEDED -> Rose500.copy(alpha = pulseAlpha)
    }

    val statusText = when {
        isVault -> "مدخرات"
        status == CapStatus.SAFE -> stringResource(R.string.status_safe)
        status == CapStatus.WARNING -> stringResource(R.string.status_warning)
        else -> stringResource(R.string.status_exceeded)
    }

    val ratio = if (cap > 0.0) (spent / cap).toFloat().coerceIn(0f, 1f) else 1f
    val pct = if (cap > 0.0) ((spent / cap) * 100).roundToInt() else 100

    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Slate900,
                        accentColor.copy(alpha = 0.08f)
                    )
                )
            )
            .border(1.4.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(14.dp)
            .testTag("room_card_${room.name}"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = accentColor.copy(alpha = 0.16f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = room.icon(),
                    contentDescription = room.titleAr,
                    tint = accentColor,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(22.dp)
                )
            }

            Surface(
                color = accentColor.copy(alpha = 0.15f),
                shape = RoundedCornerShape(50)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    if (status != CapStatus.SAFE) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }

        Column {
            Text(
                text = room.titleAr,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = room.subtitleAr,
                style = MaterialTheme.typography.bodySmall,
                color = Slate400,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            LinearProgressIndicator(
                progress = { ratio },
                color = accentColor,
                trackColor = Slate800,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(50))
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = BudgetEngine.formatCurrency(spent),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
                Text(
                    text = "$pct% / ${BudgetEngine.formatCurrency(cap)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate400
                )
            }
        }
    }
}
