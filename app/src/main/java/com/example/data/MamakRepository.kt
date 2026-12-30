package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow

class MamakRepository(
    context: Context,
    private val dao: MamakDao,
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    val menuItems: Flow<List<MenuItemEntity>> = dao.observeMenuItems()
    val ordersWithLines: Flow<List<OrderWithLines>> = dao.observeOrdersWithLines()

    fun getSavedLanguage(): AppLanguage {
        val code = prefs.getString(KEY_LANGUAGE, AppLanguage.EN.code)
        return AppLanguage.entries.firstOrNull { it.code == code } ?: AppLanguage.EN
    }

    fun saveLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
    }

    fun getLastTrackedOrderId(): Long? {
        val value = prefs.getLong(KEY_LAST_ORDER_ID, -1L)
        return if (value > 0L) value else null
    }

    fun saveLastTrackedOrderId(orderId: Long?) {
        val editor = prefs.edit()
        if (orderId == null) editor.remove(KEY_LAST_ORDER_ID) else editor.putLong(KEY_LAST_ORDER_ID, orderId)
        editor.apply()
    }

    suspend fun ensureSeeded() {
        val isInitialized = prefs.getBoolean(KEY_INITIALIZED, false)
        if (!isInitialized && dao.getMenuCount() == 0) {
            dao.insertMenuItems(DemoSeedData.defaultMenuItems)
            prefs.edit().putBoolean(KEY_INITIALIZED, true).apply()
        } else if (!isInitialized) {
            prefs.edit().putBoolean(KEY_INITIALIZED, true).apply()
        }
    }

    suspend fun saveMenuItem(item: MenuItemEntity) {
        if (item.id == 0L) {
            dao.insertMenuItem(item)
        } else {
            dao.updateMenuItem(item)
        }
    }

    suspend fun deleteMenuItem(item: MenuItemEntity) {
        dao.deleteMenuItem(item)
    }

    suspend fun setSoldOut(itemId: Long, isSoldOut: Boolean) {
        dao.setSoldOut(itemId, isSoldOut)
    }

    suspend fun placeOrder(
        diningMode: DiningMode,
        tableNumber: Int?,
        cartItems: List<CartItem>,
        orderNote: String,
    ): Pair<Long, String> {
        val seq = prefs.getInt(KEY_ORDER_SEQ, 0) + 1
        prefs.edit().putInt(KEY_ORDER_SEQ, seq).apply()
        val orderNumber = "M-${seq.toString().padStart(3, '0')}"
        val totalCents = cartItems.sumOf { it.lineTotalCents }
        val order = OrderEntity(
            orderNumber = orderNumber,
            createdAtMillis = System.currentTimeMillis(),
            diningModeKey = diningMode.storageKey,
            tableNumber = if (diningMode == DiningMode.DINE_IN) tableNumber ?: 1 else null,
            statusKey = OrderStatus.NEW.storageKey,
            totalCents = totalCents,
            orderNote = orderNote.trim(),
        )
        val lines = cartItems.map { item ->
            OrderLineEntity(
                orderId = 0L,
                originalItemId = item.menuItemId,
                nameEnSnapshot = item.nameEn,
                nameBmSnapshot = item.nameBm,
                emojiSnapshot = item.emoji,
                unitPriceCentsSnapshot = item.unitPriceCents,
                quantity = item.quantity,
                note = item.note.trim(),
            )
        }
        val orderId = dao.placeOrder(order, lines)
        saveLastTrackedOrderId(orderId)
        return orderId to orderNumber
    }

    suspend fun advanceOrderStatus(order: OrderEntity) {
        val next = order.status.nextStatus() ?: return
        dao.updateOrderStatus(order.id, next.storageKey)
    }

    suspend fun resetDemoData() {
        dao.resetDemoData(DemoSeedData.defaultMenuItems)
        prefs.edit()
            .putInt(KEY_ORDER_SEQ, 0)
            .remove(KEY_LAST_ORDER_ID)
            .putBoolean(KEY_INITIALIZED, true)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "mamak_demo_prefs"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_ORDER_SEQ = "order_seq"
        private const val KEY_LAST_ORDER_ID = "last_order_id"
        private const val KEY_INITIALIZED = "initialized"
    }
}
