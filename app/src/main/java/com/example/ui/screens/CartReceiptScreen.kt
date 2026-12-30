package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.TakeoutDining
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.CartItem
import com.example.data.DiningMode
import com.example.data.OrderWithLines
import com.example.data.formatOrderDate
import com.example.data.formatOrderTime
import com.example.data.formatRm
import com.example.ui.CartSubTab
import com.example.ui.MamakUiState
import com.example.ui.components.DashedReceiptDivider
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.OrderProgressStepper
import com.example.ui.components.OrderStatusBadge
import com.example.ui.i18n.MamakStrings
import com.example.ui.theme.MonoPriceStyle
import com.example.ui.theme.MonoReceiptStyle

@Composable
fun CartReceiptScreen(
    uiState: MamakUiState,
    strings: MamakStrings,
    onSelectSubTab: (CartSubTab) -> Unit,
    onBrowseMenu: () -> Unit,
    onIncrementCartItem: (Long) -> Unit,
    onDecrementCartItem: (Long) -> Unit,
    onRemoveCartItem: (Long) -> Unit,
    onUpdateCartItemNote: (Long, String) -> Unit,
    onSetDiningMode: (DiningMode) -> Unit,
    onSetTableNumber: (Int) -> Unit,
    onUpdateOrderNote: (String) -> Unit,
    onClearCart: () -> Unit,
    onPlaceOrder: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        CartSubTabSwitcher(
            selected = uiState.cartSubTab,
            cartCount = uiState.cartCount,
            receiptCount = uiState.orders.size,
            strings = strings,
            onSelect = onSelectSubTab,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        )

        when (uiState.cartSubTab) {
            CartSubTab.CART -> CurrentCartContent(
                uiState = uiState,
                strings = strings,
                onBrowseMenu = onBrowseMenu,
                onIncrementCartItem = onIncrementCartItem,
                onDecrementCartItem = onDecrementCartItem,
                onRemoveCartItem = onRemoveCartItem,
                onUpdateCartItemNote = onUpdateCartItemNote,
                onSetDiningMode = onSetDiningMode,
                onSetTableNumber = onSetTableNumber,
                onUpdateOrderNote = onUpdateOrderNote,
                onClearCart = onClearCart,
                onPlaceOrder = onPlaceOrder,
            )
            CartSubTab.RECEIPTS -> ReceiptsHistoryContent(
                orders = uiState.orders,
                language = uiState.language,
                highlightedOrderId = uiState.highlightedOrderId,
                strings = strings,
                onBrowseMenu = onBrowseMenu,
            )
        }
    }
}

@Composable
private fun CartSubTabSwitcher(
    selected: CartSubTab,
    cartCount: Int,
    receiptCount: Int,
    strings: MamakStrings,
    onSelect: (CartSubTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(16.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            listOf(
                Triple(CartSubTab.CART, strings.cartTabCurrent, cartCount),
                Triple(CartSubTab.RECEIPTS, strings.cartTabReceipts, receiptCount),
            ).forEach { (tab, label, count) ->
                val isSelected = tab == selected
                val bg by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.surfaceContainerLowest else Color.Transparent,
                    label = "subTabBg",
                )
                val fg by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    label = "subTabFg",
                )
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(role = Role.Tab) { onSelect(tab) }
                        .testTag("cart_subtab_${tab.name.lowercase()}"),
                    color = bg,
                    shape = RoundedCornerShape(12.dp),
                    shadowElevation = if (isSelected) 1.dp else 0.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = fg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (count > 0) {
                            Spacer(Modifier.width(6.dp))
                            Surface(
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
                                shape = RoundedCornerShape(50),
                            ) {
                                Text(
                                    text = count.toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CurrentCartContent(
    uiState: MamakUiState,
    strings: MamakStrings,
    onBrowseMenu: () -> Unit,
    onIncrementCartItem: (Long) -> Unit,
    onDecrementCartItem: (Long) -> Unit,
    onRemoveCartItem: (Long) -> Unit,
    onUpdateCartItemNote: (Long, String) -> Unit,
    onSetDiningMode: (DiningMode) -> Unit,
    onSetTableNumber: (Int) -> Unit,
    onUpdateOrderNote: (String) -> Unit,
    onClearCart: () -> Unit,
    onPlaceOrder: () -> Unit,
) {
    if (uiState.cartItems.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            EmptyStatePanel(
                icon = Icons.Rounded.ShoppingCart,
                title = strings.cartEmptyTitle,
                body = strings.cartEmptyBody,
                action = {
                    Button(
                        onClick = onBrowseMenu,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("browse_menu_btn"),
                    ) {
                        Text(strings.browseMenuBtn)
                    }
                },
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "cart_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.itemsCount(uiState.cartCount),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                TextButton(
                    onClick = onClearCart,
                    modifier = Modifier.testTag("clear_cart_btn"),
                ) {
                    Text(
                        text = strings.clearCartBtn,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }

        items(
            items = uiState.cartItems,
            key = { it.menuItemId },
        ) { item ->
            val isSoldOut = item.menuItemId in uiState.soldOutCartIds
            CartItemCard(
                item = item,
                language = uiState.language,
                strings = strings,
                isSoldOut = isSoldOut,
                onIncrement = { onIncrementCartItem(item.menuItemId) },
                onDecrement = { onDecrementCartItem(item.menuItemId) },
                onRemove = { onRemoveCartItem(item.menuItemId) },
                onNoteChange = { onUpdateCartItemNote(item.menuItemId, it) },
            )
        }

        item(key = "dining_mode_card") {
            DiningOptionCard(
                diningMode = uiState.diningMode,
                tableNumber = uiState.tableNumber,
                strings = strings,
                onSetDiningMode = onSetDiningMode,
                onSetTableNumber = onSetTableNumber,
            )
        }

        item(key = "order_note_card") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shape = RoundedCornerShape(20.dp),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = strings.orderNoteLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    OutlinedTextField(
                        value = uiState.orderNote,
                        onValueChange = onUpdateOrderNote,
                        placeholder = { Text(strings.orderNotePlaceholder) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("order_note_input"),
                    )
                }
            }
        }

        if (uiState.hasSoldOutInCart) {
            item(key = "sold_out_warning") {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                        )
                        Text(
                            text = strings.soldOutCheckoutWarning,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    }
                }
            }
        }

        item(key = "checkout_summary") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shape = RoundedCornerShape(20.dp),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = strings.subtotalLabel,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = formatRm(uiState.cartTotalCents),
                            style = MonoPriceStyle,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    DashedReceiptDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = strings.totalLabel,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = formatRm(uiState.cartTotalCents),
                            style = MonoPriceStyle.copy(fontSize = 22.sp),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Button(
                        onClick = onPlaceOrder,
                        enabled = !uiState.hasSoldOutInCart,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("place_order_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingBag,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${strings.placeOrderBtn} • ${formatRm(uiState.cartTotalCents)}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CartItemCard(
    item: CartItem,
    language: AppLanguage,
    strings: MamakStrings,
    isSoldOut: Boolean,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit,
    onNoteChange: (String) -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (isSoldOut) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(20.dp),
            ),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = item.emoji, fontSize = 26.sp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.displayName(language),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${formatRm(item.unitPriceCents)} × ${item.quantity} = ${formatRm(item.lineTotalCents)}",
                        style = MonoReceiptStyle,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    if (isSoldOut) {
                        Text(
                            text = strings.soldOutBadge,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.testTag("cart_remove_${item.menuItemId}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = strings.removeItemCd,
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(50),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(role = Role.Button, onClick = onDecrement)
                                .testTag("cart_dec_${item.menuItemId}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = strings.decreaseQtyCd,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Text(
                            text = item.quantity.toString(),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(role = Role.Button, onClick = onIncrement)
                                .testTag("cart_inc_${item.menuItemId}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = strings.increaseQtyCd,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
                Text(
                    text = formatRm(item.lineTotalCents),
                    style = MonoPriceStyle,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            OutlinedTextField(
                value = item.note,
                onValueChange = onNoteChange,
                label = { Text(strings.itemNoteLabel) },
                placeholder = { Text(strings.itemNotePlaceholder) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cart_note_${item.menuItemId}"),
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                strings.quickNoteChips.forEach { preset ->
                    val alreadyAdded = item.note.contains(preset, ignoreCase = true)
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .border(
                                width = 1.dp,
                                color = if (alreadyAdded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(50),
                            )
                            .clickable(role = Role.Button) {
                                val updated = if (alreadyAdded) {
                                    item.note
                                        .split(",")
                                        .map { it.trim() }
                                        .filter { it.isNotEmpty() && !it.equals(preset, ignoreCase = true) }
                                        .joinToString(", ")
                                } else {
                                    if (item.note.isBlank()) preset else "${item.note.trim()}, $preset"
                                }
                                onNoteChange(updated)
                            },
                        color = if (alreadyAdded) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = preset,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (alreadyAdded) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DiningOptionCard(
    diningMode: DiningMode,
    tableNumber: Int,
    strings: MamakStrings,
    onSetDiningMode: (DiningMode) -> Unit,
    onSetTableNumber: (Int) -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = strings.diningModeLabel,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                DiningOptionButton(
                    selected = diningMode == DiningMode.DINE_IN,
                    label = strings.dineIn,
                    icon = Icons.Rounded.Restaurant,
                    onClick = { onSetDiningMode(DiningMode.DINE_IN) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dining_mode_dine_in"),
                )
                DiningOptionButton(
                    selected = diningMode == DiningMode.TAKEAWAY,
                    label = strings.takeaway,
                    icon = Icons.Rounded.TakeoutDining,
                    onClick = { onSetDiningMode(DiningMode.TAKEAWAY) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dining_mode_takeaway"),
                )
            }

            if (diningMode == DiningMode.DINE_IN) {
                Text(
                    text = strings.selectTableLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items((1..12).toList()) { table ->
                        val isSelected = table == tableNumber
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(14.dp),
                                )
                                .clickable(role = Role.RadioButton) { onSetTableNumber(table) }
                                .testTag("table_chip_$table"),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = table.toString(),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiningOptionButton(
    selected: Boolean,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        label = "diningBg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
        label = "diningFg",
    )
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(14.dp),
            )
            .clickable(role = Role.RadioButton, onClick = onClick),
        color = bg,
        shape = RoundedCornerShape(14.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ReceiptsHistoryContent(
    orders: List<OrderWithLines>,
    language: AppLanguage,
    highlightedOrderId: Long?,
    strings: MamakStrings,
    onBrowseMenu: () -> Unit,
) {
    if (orders.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            EmptyStatePanel(
                icon = Icons.Rounded.ReceiptLong,
                title = strings.receiptsEmptyTitle,
                body = strings.receiptsEmptyBody,
                action = {
                    OutlinedButton(
                        onClick = onBrowseMenu,
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text(strings.browseMenuBtn)
                    }
                },
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        items(
            items = orders,
            key = { it.order.id },
        ) { orderWithLines ->
            ReceiptCard(
                orderWithLines = orderWithLines,
                language = language,
                strings = strings,
                isLatest = orderWithLines.order.id == highlightedOrderId || orderWithLines == orders.first(),
            )
        }
    }
}

@Composable
private fun ReceiptCard(
    orderWithLines: OrderWithLines,
    language: AppLanguage,
    strings: MamakStrings,
    isLatest: Boolean,
) {
    val order = orderWithLines.order
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isLatest) 1.5.dp else 1.dp,
                color = if (isLatest) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(20.dp),
            )
            .testTag("receipt_card_${order.orderNumber}"),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(20.dp),
        tonalElevation = if (isLatest) 2.dp else 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = strings.receiptTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    if (isLatest) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = strings.latestBadge,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Text(
                    text = strings.receiptSubtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            DashedReceiptDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "${strings.receiptOrderNo}: ${order.orderNumber}",
                        style = MonoPriceStyle,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${formatOrderDate(order.createdAtMillis)} • ${formatOrderTime(order.createdAtMillis)}",
                        style = MonoReceiptStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "${strings.receiptDining}: ${strings.diningLabel(order.diningMode, order.tableNumber)}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                OrderStatusBadge(status = order.status, strings = strings)
            }

            OrderProgressStepper(currentStatus = order.status, strings = strings)

            DashedReceiptDivider()

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                orderWithLines.lines.forEach { line ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Text(
                                text = "${line.quantity}× ${line.emojiSnapshot} ${line.displayName(language)}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = formatRm(line.lineTotalCents),
                                style = MonoReceiptStyle.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            if (line.note.isNotBlank()) {
                                Text(
                                    text = "${strings.kitchenNotePrefix}${line.note}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f),
                                )
                            } else {
                                Spacer(Modifier.weight(1f))
                            }
                            Text(
                                text = "@ ${formatRm(line.unitPriceCentsSnapshot)}",
                                style = MonoReceiptStyle.copy(fontSize = 11.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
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
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }

            DashedReceiptDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.totalLabel,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = formatRm(order.totalCents),
                    style = MonoPriceStyle.copy(fontSize = 19.sp),
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(13.dp),
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = strings.receiptFrozenNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
