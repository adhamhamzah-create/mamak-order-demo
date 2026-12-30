package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Kitchen
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.CartSubTab
import com.example.ui.MamakTab
import com.example.ui.MamakUiState
import com.example.ui.MamakViewModel
import com.example.ui.components.DemoInfoBanner
import com.example.ui.components.LanguageTogglePill
import com.example.ui.i18n.MamakStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.CartReceiptScreen
import com.example.ui.screens.KitchenScreen
import com.example.ui.screens.ManageMenuScreen
import com.example.ui.screens.MenuScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MamakDemoApp()
            }
        }
    }
}

private data class NavDestination(
    val tab: MamakTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val badgeCount: Int = 0,
)

@Composable
fun MamakDemoApp(
    viewModel: MamakViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = stringsFor(uiState.language)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    // Handle back button from secondary tabs back to Menu
    BackHandler(enabled = uiState.currentTab != MamakTab.MENU) {
        viewModel.selectTab(MamakTab.MENU)
    }

    val destinations = listOf(
        NavDestination(
            tab = MamakTab.MENU,
            label = strings.navMenu,
            selectedIcon = Icons.Rounded.RestaurantMenu,
            unselectedIcon = Icons.Outlined.RestaurantMenu,
        ),
        NavDestination(
            tab = MamakTab.CART,
            label = strings.navCart,
            selectedIcon = Icons.Rounded.ShoppingCart,
            unselectedIcon = Icons.Outlined.ShoppingCart,
            badgeCount = uiState.cartCount,
        ),
        NavDestination(
            tab = MamakTab.KITCHEN,
            label = strings.navKitchen,
            selectedIcon = Icons.Rounded.Kitchen,
            unselectedIcon = Icons.Outlined.Kitchen,
            badgeCount = uiState.activeOrdersCount,
        ),
        NavDestination(
            tab = MamakTab.MANAGE,
            label = strings.navManage,
            selectedIcon = Icons.Rounded.EditNote,
            unselectedIcon = Icons.Outlined.EditNote,
        ),
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val useRail = maxWidth >= 600.dp

        if (useRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            ) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxHeight(),
                ) {
                    Spacer(Modifier.size(12.dp))
                    destinations.forEach { dest ->
                        val selected = uiState.currentTab == dest.tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = {
                                if (dest.tab == MamakTab.CART && uiState.cartCount == 0 && uiState.orders.isNotEmpty()) {
                                    viewModel.selectCartSubTab(CartSubTab.RECEIPTS)
                                }
                                viewModel.selectTab(dest.tab)
                            },
                            icon = { NavIconWithBadge(dest, selected) },
                            label = { Text(dest.label, maxLines = 1) },
                            modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}"),
                        )
                    }
                }
                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    topBar = {
                        MamakTopBar(
                            uiState = uiState,
                            strings = strings,
                            onSelectLanguage = viewModel::setLanguage,
                        )
                    },
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        MamakTabContent(
                            uiState = uiState,
                            strings = strings,
                            viewModel = viewModel,
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 760.dp),
                        )
                    }
                }
            }
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                topBar = {
                    MamakTopBar(
                        uiState = uiState,
                        strings = strings,
                        onSelectLanguage = viewModel::setLanguage,
                    )
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 2.dp,
                    ) {
                        destinations.forEach { dest ->
                            val selected = uiState.currentTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (dest.tab == MamakTab.CART && uiState.cartCount == 0 && uiState.orders.isNotEmpty()) {
                                        viewModel.selectCartSubTab(CartSubTab.RECEIPTS)
                                    }
                                    viewModel.selectTab(dest.tab)
                                },
                                icon = { NavIconWithBadge(dest, selected) },
                                label = {
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        ),
                                        maxLines = 1,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}"),
                            )
                        }
                    }
                },
                snackbarHost = { SnackbarHost(snackbarHostState) },
            ) { innerPadding ->
                MamakTabContent(
                    uiState = uiState,
                    strings = strings,
                    viewModel = viewModel,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                )
            }
        }
    }
}

@Composable
private fun NavIconWithBadge(dest: NavDestination, selected: Boolean) {
    val icon = if (selected) dest.selectedIcon else dest.unselectedIcon
    if (dest.badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Text(
                        text = if (dest.badgeCount > 99) "99+" else dest.badgeCount.toString(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    )
                }
            },
        ) {
            Icon(imageVector = icon, contentDescription = dest.label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = dest.label)
    }
}

@Composable
private fun MamakTopBar(
    uiState: MamakUiState,
    strings: MamakStrings,
    onSelectLanguage: (com.example.data.AppLanguage) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.background,
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(text = "☕", fontSize = 21.sp)
                    }
                    Column {
                        Text(
                            text = strings.appTitle,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = strings.stallSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                LanguageTogglePill(
                    currentLanguage = uiState.language,
                    onSelect = onSelectLanguage,
                )
            }
            DemoInfoBanner(text = strings.demoNotice)
        }
    }
}

@Composable
private fun MamakTabContent(
    uiState: MamakUiState,
    strings: MamakStrings,
    viewModel: MamakViewModel,
    modifier: Modifier = Modifier,
) {
    Crossfade(
        targetState = uiState.currentTab,
        label = "tabCrossfade",
        modifier = modifier,
    ) { tab ->
        when (tab) {
            MamakTab.MENU -> MenuScreen(
                uiState = uiState,
                strings = strings,
                onSelectCategory = viewModel::selectCategory,
                onAddToCart = viewModel::addToCart,
                onIncrementCartItem = viewModel::incrementCartItem,
                onDecrementCartItem = viewModel::decrementCartItem,
                onViewCart = {
                    viewModel.selectCartSubTab(CartSubTab.CART)
                    viewModel.selectTab(MamakTab.CART)
                },
                onOpenOrderReceipt = viewModel::openTrackedOrderReceipt,
            )

            MamakTab.CART -> CartReceiptScreen(
                uiState = uiState,
                strings = strings,
                onSelectSubTab = viewModel::selectCartSubTab,
                onBrowseMenu = { viewModel.selectTab(MamakTab.MENU) },
                onIncrementCartItem = viewModel::incrementCartItem,
                onDecrementCartItem = viewModel::decrementCartItem,
                onRemoveCartItem = viewModel::removeCartItem,
                onUpdateCartItemNote = viewModel::updateCartItemNote,
                onSetDiningMode = viewModel::setDiningMode,
                onSetTableNumber = viewModel::setTableNumber,
                onUpdateOrderNote = viewModel::updateOrderNote,
                onClearCart = viewModel::clearCart,
                onPlaceOrder = viewModel::placeOrder,
            )

            MamakTab.KITCHEN -> KitchenScreen(
                uiState = uiState,
                strings = strings,
                onSelectFilter = viewModel::selectKitchenFilter,
                onAdvanceOrder = viewModel::advanceOrderStatus,
            )

            MamakTab.MANAGE -> ManageMenuScreen(
                uiState = uiState,
                strings = strings,
                onSaveMenuItem = viewModel::saveMenuItem,
                onToggleSoldOut = viewModel::toggleSoldOut,
                onDeleteMenuItem = viewModel::deleteMenuItem,
                onResetDemoData = viewModel::resetDemoData,
            )
        }
    }
}
