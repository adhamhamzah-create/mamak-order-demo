package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.CartItem
import com.example.data.DiningMode
import com.example.data.MamakDatabase
import com.example.data.MamakRepository
import com.example.data.MenuCategory
import com.example.data.MenuItemEntity
import com.example.data.OrderEntity
import com.example.data.OrderStatus
import com.example.data.OrderWithLines
import com.example.ui.i18n.stringsFor
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MamakTab {
    MENU,
    CART,
    KITCHEN,
    MANAGE,
}

enum class CartSubTab {
    CART,
    RECEIPTS,
}

enum class KitchenFilter {
    ACTIVE,
    ALL,
    COMPLETED,
}

data class MamakUiState(
    val language: AppLanguage = AppLanguage.EN,
    val currentTab: MamakTab = MamakTab.MENU,
    val selectedCategory: MenuCategory = MenuCategory.ROTI,
    val cartSubTab: CartSubTab = CartSubTab.CART,
    val kitchenFilter: KitchenFilter = KitchenFilter.ACTIVE,
    val menuItems: List<MenuItemEntity> = emptyList(),
    val orders: List<OrderWithLines> = emptyList(),
    val cartItems: List<CartItem> = emptyList(),
    val soldOutCartIds: Set<Long> = emptySet(),
    val diningMode: DiningMode = DiningMode.DINE_IN,
    val tableNumber: Int = 1,
    val orderNote: String = "",
    val trackedOrderId: Long? = null,
    val highlightedOrderId: Long? = null,
    val isReady: Boolean = false,
) {
    val cartCount: Int
        get() = cartItems.sumOf { it.quantity }

    val cartTotalCents: Long
        get() = cartItems.sumOf { it.lineTotalCents }

    val hasSoldOutInCart: Boolean
        get() = cartItems.any { it.menuItemId in soldOutCartIds }

    val activeOrdersCount: Int
        get() = orders.count { it.order.status != OrderStatus.COMPLETED }

    val trackedOrder: OrderWithLines?
        get() = orders.firstOrNull { it.order.id == trackedOrderId }
            ?: orders.firstOrNull()
}

class MamakViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: MamakRepository = MamakRepository(
        context = application,
        dao = MamakDatabase.getInstance(application).mamakDao(),
    )

    private val languageFlow = MutableStateFlow(repository.getSavedLanguage())
    private val currentTabFlow = MutableStateFlow(MamakTab.MENU)
    private val selectedCategoryFlow = MutableStateFlow(MenuCategory.ROTI)
    private val cartSubTabFlow = MutableStateFlow(CartSubTab.CART)
    private val kitchenFilterFlow = MutableStateFlow(KitchenFilter.ACTIVE)
    private val rawCartFlow = MutableStateFlow<List<CartItem>>(emptyList())
    private val diningModeFlow = MutableStateFlow(DiningMode.DINE_IN)
    private val tableNumberFlow = MutableStateFlow(1)
    private val orderNoteFlow = MutableStateFlow("")
    private val trackedOrderIdFlow = MutableStateFlow(repository.getLastTrackedOrderId())
    private val highlightedOrderIdFlow = MutableStateFlow<Long?>(null)
    private val isReadyFlow = MutableStateFlow(false)

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val navigationStateFlow = combine(
        languageFlow,
        currentTabFlow,
        selectedCategoryFlow,
        cartSubTabFlow,
        kitchenFilterFlow,
    ) { lang, tab, cat, cartSub, kFilter ->
        NavSnapshot(lang, tab, cat, cartSub, kFilter)
    }

    private val checkoutStateFlow = combine(
        rawCartFlow,
        diningModeFlow,
        tableNumberFlow,
        orderNoteFlow,
        trackedOrderIdFlow,
    ) { cart, mode, table, note, trackedId ->
        CheckoutSnapshot(cart, mode, table, note, trackedId)
    }

    val uiState: StateFlow<MamakUiState> = combine(
        navigationStateFlow,
        checkoutStateFlow,
        repository.menuItems,
        repository.ordersWithLines,
        combine(highlightedOrderIdFlow, isReadyFlow) { h, r -> h to r },
    ) { nav, checkout, menuItems, orders, highlightAndReady ->
        val menuById = menuItems.associateBy { it.id }
        val syncedCart = checkout.cart.mapNotNull { cartItem ->
            val liveItem = menuById[cartItem.menuItemId] ?: return@mapNotNull null
            cartItem.copy(
                nameEn = liveItem.nameEn,
                nameBm = liveItem.nameBm,
                emoji = liveItem.emoji,
                unitPriceCents = liveItem.priceCents,
            )
        }
        val soldOutIds = menuItems.filter { it.isSoldOut }.map { it.id }.toSet()
        MamakUiState(
            language = nav.language,
            currentTab = nav.tab,
            selectedCategory = nav.category,
            cartSubTab = nav.cartSubTab,
            kitchenFilter = nav.kitchenFilter,
            menuItems = menuItems,
            orders = orders,
            cartItems = syncedCart,
            soldOutCartIds = soldOutIds,
            diningMode = checkout.diningMode,
            tableNumber = checkout.tableNumber,
            orderNote = checkout.orderNote,
            trackedOrderId = checkout.trackedOrderId,
            highlightedOrderId = highlightAndReady.first,
            isReady = highlightAndReady.second,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MamakUiState(language = repository.getSavedLanguage()),
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            isReadyFlow.value = true
        }
    }

    fun toggleLanguage() {
        val next = if (languageFlow.value == AppLanguage.EN) AppLanguage.BM else AppLanguage.EN
        languageFlow.value = next
        repository.saveLanguage(next)
    }

    fun setLanguage(language: AppLanguage) {
        if (languageFlow.value != language) {
            languageFlow.value = language
            repository.saveLanguage(language)
        }
    }

    fun selectTab(tab: MamakTab) {
        currentTabFlow.value = tab
    }

    fun selectCategory(category: MenuCategory) {
        selectedCategoryFlow.value = category
    }

    fun selectCartSubTab(subTab: CartSubTab) {
        cartSubTabFlow.value = subTab
    }

    fun selectKitchenFilter(filter: KitchenFilter) {
        kitchenFilterFlow.value = filter
    }

    fun openTrackedOrderReceipt(orderId: Long) {
        highlightedOrderIdFlow.value = orderId
        trackedOrderIdFlow.value = orderId
        repository.saveLastTrackedOrderId(orderId)
        cartSubTabFlow.value = CartSubTab.RECEIPTS
        currentTabFlow.value = MamakTab.CART
    }

    fun addToCart(item: MenuItemEntity) {
        if (item.isSoldOut) return
        val current = rawCartFlow.value.toMutableList()
        val existingIdx = current.indexOfFirst { it.menuItemId == item.id }
        if (existingIdx >= 0) {
            val existing = current[existingIdx]
            current[existingIdx] = existing.copy(quantity = existing.quantity + 1)
        } else {
            current.add(
                CartItem(
                    menuItemId = item.id,
                    nameEn = item.nameEn,
                    nameBm = item.nameBm,
                    emoji = item.emoji,
                    unitPriceCents = item.priceCents,
                    quantity = 1,
                ),
            )
        }
        rawCartFlow.value = current
        val s = stringsFor(languageFlow.value)
        _messages.tryEmit(s.addedToCart(item.displayName(languageFlow.value)))
    }

    fun decrementCartItem(menuItemId: Long) {
        val current = rawCartFlow.value.toMutableList()
        val idx = current.indexOfFirst { it.menuItemId == menuItemId }
        if (idx < 0) return
        val item = current[idx]
        if (item.quantity <= 1) {
            current.removeAt(idx)
        } else {
            current[idx] = item.copy(quantity = item.quantity - 1)
        }
        rawCartFlow.value = current
    }

    fun incrementCartItem(menuItemId: Long) {
        val current = rawCartFlow.value.toMutableList()
        val idx = current.indexOfFirst { it.menuItemId == menuItemId }
        if (idx < 0) return
        val item = current[idx]
        current[idx] = item.copy(quantity = item.quantity + 1)
        rawCartFlow.value = current
    }

    fun removeCartItem(menuItemId: Long) {
        rawCartFlow.value = rawCartFlow.value.filterNot { it.menuItemId == menuItemId }
    }

    fun updateCartItemNote(menuItemId: Long, note: String) {
        rawCartFlow.value = rawCartFlow.value.map {
            if (it.menuItemId == menuItemId) it.copy(note = note) else it
        }
    }

    fun clearCart() {
        rawCartFlow.value = emptyList()
        orderNoteFlow.value = ""
    }

    fun setDiningMode(mode: DiningMode) {
        diningModeFlow.value = mode
    }

    fun setTableNumber(table: Int) {
        tableNumberFlow.value = table.coerceIn(1, 30)
    }

    fun updateOrderNote(note: String) {
        orderNoteFlow.value = note
    }

    fun placeOrder() {
        val snapshot = uiState.value
        val s = stringsFor(snapshot.language)
        if (snapshot.cartItems.isEmpty()) return
        if (snapshot.hasSoldOutInCart) {
            _messages.tryEmit(s.soldOutCheckoutWarning)
            return
        }
        viewModelScope.launch {
            val (orderId, orderNo) = repository.placeOrder(
                diningMode = snapshot.diningMode,
                tableNumber = if (snapshot.diningMode == DiningMode.DINE_IN) snapshot.tableNumber else null,
                cartItems = snapshot.cartItems,
                orderNote = snapshot.orderNote,
            )
            rawCartFlow.value = emptyList()
            orderNoteFlow.value = ""
            trackedOrderIdFlow.value = orderId
            highlightedOrderIdFlow.value = orderId
            cartSubTabFlow.value = CartSubTab.RECEIPTS
            _messages.tryEmit(s.orderPlacedToast(orderNo))
        }
    }

    fun advanceOrderStatus(order: OrderEntity) {
        viewModelScope.launch {
            repository.advanceOrderStatus(order)
        }
    }

    fun saveMenuItem(
        existingId: Long,
        nameEn: String,
        nameBm: String,
        priceCents: Long,
        category: MenuCategory,
        emoji: String,
        isSoldOut: Boolean,
    ) {
        val nextSortOrder = if (existingId == 0L) {
            (uiState.value.menuItems.maxOfOrNull { it.sortOrder } ?: 0) + 1
        } else {
            uiState.value.menuItems.firstOrNull { it.id == existingId }?.sortOrder ?: 0
        }
        val entity = MenuItemEntity(
            id = existingId,
            nameEn = nameEn.trim(),
            nameBm = nameBm.trim(),
            priceCents = priceCents,
            categoryKey = category.storageKey,
            emoji = emoji.trim().ifEmpty { "🍽️" },
            isSoldOut = isSoldOut,
            sortOrder = nextSortOrder,
        )
        viewModelScope.launch {
            repository.saveMenuItem(entity)
            _messages.tryEmit(stringsFor(languageFlow.value).itemSavedToast)
        }
    }

    fun toggleSoldOut(item: MenuItemEntity) {
        viewModelScope.launch {
            repository.setSoldOut(item.id, !item.isSoldOut)
        }
    }

    fun deleteMenuItem(item: MenuItemEntity) {
        viewModelScope.launch {
            repository.deleteMenuItem(item)
            rawCartFlow.value = rawCartFlow.value.filterNot { it.menuItemId == item.id }
            _messages.tryEmit(stringsFor(languageFlow.value).itemDeletedToast)
        }
    }

    fun resetDemoData() {
        viewModelScope.launch {
            repository.resetDemoData()
            rawCartFlow.value = emptyList()
            orderNoteFlow.value = ""
            trackedOrderIdFlow.value = null
            highlightedOrderIdFlow.value = null
            tableNumberFlow.value = 1
            diningModeFlow.value = DiningMode.DINE_IN
            cartSubTabFlow.value = CartSubTab.CART
            _messages.tryEmit(stringsFor(languageFlow.value).demoResetToast)
        }
    }

    private data class NavSnapshot(
        val language: AppLanguage,
        val tab: MamakTab,
        val category: MenuCategory,
        val cartSubTab: CartSubTab,
        val kitchenFilter: KitchenFilter,
    )

    private data class CheckoutSnapshot(
        val cart: List<CartItem>,
        val diningMode: DiningMode,
        val tableNumber: Int,
        val orderNote: String,
        val trackedOrderId: Long?,
    )
}
