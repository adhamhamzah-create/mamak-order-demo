package com.example.ui.screens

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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.OrderEntity
import com.example.data.OrderStatus
import com.example.data.OrderWithLines
import com.example.data.formatOrderTime
import com.example.data.formatRm
import com.example.ui.KitchenFilter
import com.example.ui.MamakUiState
import com.example.ui.components.DashedReceiptDivider
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.OrderStatusBadge
import com.example.ui.components.statusColorsFor
import com.example.ui.i18n.MamakStrings
import com.example.ui.theme.MonoPriceStyle
import com.example.ui.theme.PandanGreen
import com.example.ui.theme.PandanGreenSoft
import com.example.ui.theme.SambalRed
import com.example.ui.theme.SambalRedSoft
import com.example.ui.theme.TurmericGold
import com.example.ui.theme.TurmericGoldSoft

@Composable
fun KitchenScreen(
    uiState: MamakUiState,
    strings: MamakStrings,
    onSelectFilter: (KitchenFilter) -> Unit,
    onAdvanceOrder: (OrderEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val newCount = uiState.orders.count { it.order.status == OrderStatus.NEW }
    val prepCount = uiState.orders.count { it.order.status == OrderStatus.PREPARING }
    val readyCount = uiState.orders.count { it.order.status == OrderStatus.READY }

    val filteredOrders = when (uiState.kitchenFilter) {
        KitchenFilter.ACTIVE -> uiState.orders.filter { it.order.status != OrderStatus.COMPLETED }
        KitchenFilter.ALL -> uiState.orders
        KitchenFilter.COMPLETED -> uiState.orders.filter { it.order.status == OrderStatus.COMPLETED }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "kitchen_header") {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = strings.kitchenTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = strings.kitchenSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item(key = "kitchen_stats") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                KitchenStatTile(
                    label = strings.statNew,
                    count = newCount,
                    bgColor = SambalRedSoft,
                    accentColor = SambalRed,
                    modifier = Modifier.weight(1f),
                )
                KitchenStatTile(
                    label = strings.statPreparing,
                    count = prepCount,
                    bgColor = TurmericGoldSoft,
                    accentColor = TurmericGold,
                    modifier = Modifier.weight(1f),
                )
                KitchenStatTile(
                    label = strings.statReady,
                    count = readyCount,
                    bgColor = PandanGreenSoft,
                    accentColor = PandanGreen,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item(key = "kitchen_filters") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    KitchenFilter.ACTIVE to strings.filterActive,
                    KitchenFilter.ALL to strings.filterAll,
                    KitchenFilter.COMPLETED to strings.filterCompleted,
                ).forEach { (filter, label) ->
                    val selected = uiState.kitchenFilter == filter
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .border(
                                width = 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(50),
                            )
                            .clickable(role = Role.Tab) { onSelectFilter(filter) }
                            .testTag("kitchen_filter_${filter.name.lowercase()}"),
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest,
                        shape = RoundedCornerShape(50),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        if (filteredOrders.isEmpty()) {
            item(key = "kitchen_empty") {
                EmptyStatePanel(
                    icon = Icons.Rounded.Kitchen,
                    title = if (uiState.kitchenFilter == KitchenFilter.ACTIVE) {
                        strings.kitchenEmptyActiveTitle
                    } else {
                        strings.kitchenEmptyAllTitle
                    },
                    body = if (uiState.kitchenFilter == KitchenFilter.ACTIVE) {
                        strings.kitchenEmptyActiveBody
                    } else {
                        strings.kitchenEmptyAllBody
                    },
                )
            }
        } else {
            items(
                items = filteredOrders,
                key = { it.order.id },
            ) { orderWithLines ->
                KitchenTicketCard(
                    orderWithLines = orderWithLines,
                    language = uiState.language,
                    strings = strings,
                    onAdvance = { onAdvanceOrder(orderWithLines.order) },
                )
            }
        }
    }
}

@Composable
private fun KitchenStatTile(
    label: String,
    count: Int,
    bgColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = bgColor,
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = accentColor,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun KitchenTicketCard(
    orderWithLines: OrderWithLines,
    language: AppLanguage,
    strings: MamakStrings,
    onAdvance: () -> Unit,
) {
    val order = orderWithLines.order
    val statusColors = statusColorsFor(order.status)
    val nextAction = strings.nextActionLabel(order.status)

    val actionButtonColor = when (order.status) {
        OrderStatus.NEW -> TurmericGold
        OrderStatus.PREPARING -> PandanGreen
        OrderStatus.READY -> MaterialTheme.colorScheme.primary
        OrderStatus.COMPLETED -> MaterialTheme.colorScheme.surfaceContainerHighest
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.5.dp,
                color = statusColors.content.copy(alpha = 0.35f),
                shape = RoundedCornerShape(22.dp),
            )
            .testTag("kitchen_ticket_${order.orderNumber}"),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(22.dp),
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = order.orderNumber,
                            style = MonoPriceStyle.copy(fontSize = 20.sp),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = strings.diningLabel(order.diningMode, order.tableNumber),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "${formatOrderTime(order.createdAtMillis)} • ${formatRm(order.totalCents)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                OrderStatusBadge(status = order.status, strings = strings)
            }

            DashedReceiptDivider()

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                orderWithLines.lines.forEach { line ->
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "${line.quantity}×",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                            Text(
                                text = "${line.emojiSnapshot} ${line.displayName(language)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        if (line.note.isNotBlank()) {
                            Surface(
                                color = TurmericGoldSoft,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.padding(start = 40.dp),
                            ) {
                                Text(
                                    text = "${strings.kitchenNotePrefix}${line.note}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color(0xFF5A3100),
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }
            }

            if (order.orderNote.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "${strings.kitchenNotePrefix}${order.orderNote}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    )
                }
            }

            if (nextAction != null) {
                Button(
                    onClick = onAdvance,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = actionButtonColor,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("kitchen_advance_${order.orderNumber}"),
                ) {
                    Text(
                        text = nextAction,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                }
            } else {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = PandanGreen,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.orderDoneLabel,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
