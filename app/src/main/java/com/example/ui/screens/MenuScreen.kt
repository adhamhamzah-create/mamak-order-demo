package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BakeryDining
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.RamenDining
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppLanguage
import com.example.data.MenuCategory
import com.example.data.MenuItemEntity
import com.example.data.OrderWithLines
import com.example.data.formatRm
import com.example.ui.MamakUiState
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.OrderProgressStepper
import com.example.ui.components.OrderStatusBadge
import com.example.ui.components.statusColorsFor
import com.example.ui.i18n.MamakStrings
import com.example.ui.theme.MonoPriceStyle

@Composable
fun MenuScreen(
    uiState: MamakUiState,
    strings: MamakStrings,
    onSelectCategory: (MenuCategory) -> Unit,
    onAddToCart: (MenuItemEntity) -> Unit,
    onIncrementCartItem: (Long) -> Unit,
    onDecrementCartItem: (Long) -> Unit,
    onViewCart: () -> Unit,
    onOpenOrderReceipt: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val categoryItems = uiState.menuItems.filter { it.category == uiState.selectedCategory }
    val cartQtyById = uiState.cartItems.associate { it.menuItemId to it.quantity }
    val trackedOrder = uiState.trackedOrder

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = if (uiState.cartCount > 0) 96.dp else 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "hero_banner") {
                MamakHeroBanner(strings = strings)
            }

            if (trackedOrder != null) {
                item(key = "tracked_order_${trackedOrder.order.id}") {
                    TrackedOrderStatusCard(
                        orderWithLines = trackedOrder,
                        strings = strings,
                        onClick = { onOpenOrderReceipt(trackedOrder.order.id) },
                    )
                }
            }

            item(key = "category_tabs") {
                CategoryTabRow(
                    selectedCategory = uiState.selectedCategory,
                    strings = strings,
                    onSelectCategory = onSelectCategory,
                )
            }

            if (categoryItems.isEmpty()) {
                item(key = "empty_category") {
                    EmptyStatePanel(
                        icon = Icons.Rounded.RestaurantMenu,
                        title = strings.emptyCategoryTitle,
                        body = strings.emptyCategoryBody,
                    )
                }
            } else {
                items(
                    items = categoryItems,
                    key = { it.id },
                ) { item ->
                    val qty = cartQtyById[item.id] ?: 0
                    MenuItemCard(
                        item = item,
                        language = uiState.language,
                        strings = strings,
                        quantityInCart = qty,
                        onAdd = { onAddToCart(item) },
                        onIncrement = { onIncrementCartItem(item.id) },
                        onDecrement = { onDecrementCartItem(item.id) },
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = uiState.cartCount > 0,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            FloatingCartBar(
                itemCount = uiState.cartCount,
                totalCents = uiState.cartTotalCents,
                strings = strings,
                onClick = onViewCart,
            )
        }
    }
}

@Composable
private fun MamakHeroBanner(strings: MamakStrings) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_mamak_hero)
    } else {
        null
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 7.8f),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF2B180D),
        tonalElevation = 2.dp,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = R.drawable.img_mamak_hero,
                contentDescription = strings.heroGreeting,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0.0f to Color(0xE81F1108),
                                0.52f to Color(0xB825140A),
                                1.0f to Color(0x1A25140A),
                            ),
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth(0.62f)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    color = Color(0xFFDF6F18),
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = strings.demoBadge,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                        maxLines = 1,
                    )
                }
                Text(
                    text = strings.heroGreeting,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFFFFF8F0),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = strings.heroCaption,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFF3DEC9),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun TrackedOrderStatusCard(
    orderWithLines: OrderWithLines,
    strings: MamakStrings,
    onClick: () -> Unit,
) {
    val order = orderWithLines.order
    val statusColors = statusColorsFor(order.status)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, statusColors.content.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .testTag("tracked_order_card"),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.currentOrderBannerTitle(order.orderNumber),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${strings.diningLabel(order.diningMode, order.tableNumber)} • ${strings.currentOrderTapHint}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(8.dp))
                OrderStatusBadge(status = order.status, strings = strings)
            }
            OrderProgressStepper(currentStatus = order.status, strings = strings)
        }
    }
}

@Composable
private fun CategoryTabRow(
    selectedCategory: MenuCategory,
    strings: MamakStrings,
    onSelectCategory: (MenuCategory) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        MenuCategory.entries.forEach { category ->
            val selected = category == selectedCategory
            val bg by animateColorAsState(
                targetValue = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLowest
                },
                label = "catBg",
            )
            val fg by animateColorAsState(
                targetValue = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                label = "catFg",
            )
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(16.dp))
                    .border(
                        width = 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        shape = RoundedCornerShape(16.dp),
                    )
                    .clickable(role = Role.Tab) { onSelectCategory(category) }
                    .testTag("category_tab_${category.storageKey.lowercase()}"),
                color = bg,
                shape = RoundedCornerShape(16.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = categoryIcon(category),
                        contentDescription = null,
                        tint = fg,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = strings.categoryLabel(category),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                        ),
                        color = fg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

private fun categoryIcon(category: MenuCategory): ImageVector = when (category) {
    MenuCategory.ROTI -> Icons.Rounded.BakeryDining
    MenuCategory.RICE_NOODLES -> Icons.Rounded.RamenDining
    MenuCategory.DRINKS -> Icons.Rounded.LocalCafe
}

@Composable
private fun MenuItemCard(
    item: MenuItemEntity,
    language: AppLanguage,
    strings: MamakStrings,
    quantityInCart: Int,
    onAdd: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
) {
    val primaryName = item.displayName(language)
    val secondaryName = if (language == AppLanguage.BM) item.nameEn else item.nameBm
    val showSecondary = !secondaryName.equals(primaryName, ignoreCase = true)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (item.isSoldOut) 0.62f else 1f)
            .clip(RoundedCornerShape(20.dp))
            .border(
                width = 1.dp,
                color = if (quantityInCart > 0 && !item.isSoldOut) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                },
                shape = RoundedCornerShape(20.dp),
            )
            .clickable(enabled = !item.isSoldOut, role = Role.Button, onClick = onAdd)
            .testTag("menu_item_card_${item.id}"),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(20.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = item.emoji,
                    fontSize = 32.sp,
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = primaryName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (showSecondary) {
                    Text(
                        text = secondaryName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = formatRm(item.priceCents),
                        style = MonoPriceStyle,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    if (item.isSoldOut) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = strings.soldOutBadge,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }

            if (item.isSoldOut) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(
                        text = strings.soldOutBadge,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                }
            } else if (quantityInCart > 0) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(50),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(role = Role.Button, onClick = onDecrement)
                                .testTag("menu_dec_${item.id}"),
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
                            text = quantityInCart.toString(),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(role = Role.Button, onClick = onIncrement)
                                .testTag("menu_inc_${item.id}"),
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
            } else {
                Button(
                    onClick = onAdd,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("add_item_btn_${item.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = strings.addButton,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingCartBar(
    itemCount: Int,
    totalCents: Long,
    strings: MamakStrings,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .testTag("floating_cart_bar"),
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 6.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.ShoppingBag,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = strings.viewCartCta(itemCount),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = formatRm(totalCents),
                    style = MonoPriceStyle.copy(color = MaterialTheme.colorScheme.onPrimary),
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
