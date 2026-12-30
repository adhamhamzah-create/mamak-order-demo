package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MamakDao {
    @Query("SELECT * FROM menu_items ORDER BY sortOrder ASC, id ASC")
    fun observeMenuItems(): Flow<List<MenuItemEntity>>

    @Query("SELECT COUNT(*) FROM menu_items")
    suspend fun getMenuCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenuItem(item: MenuItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenuItems(items: List<MenuItemEntity>)

    @Update
    suspend fun updateMenuItem(item: MenuItemEntity)

    @Delete
    suspend fun deleteMenuItem(item: MenuItemEntity)

    @Query("UPDATE menu_items SET isSoldOut = :isSoldOut WHERE id = :itemId")
    suspend fun setSoldOut(itemId: Long, isSoldOut: Boolean)

    @Query("DELETE FROM menu_items")
    suspend fun clearMenuItems()

    @Transaction
    @Query("SELECT * FROM orders ORDER BY createdAtMillis DESC, id DESC")
    fun observeOrdersWithLines(): Flow<List<OrderWithLines>>

    @Insert
    suspend fun insertOrder(order: OrderEntity): Long

    @Insert
    suspend fun insertOrderLines(lines: List<OrderLineEntity>)

    @Query("UPDATE orders SET statusKey = :statusKey WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: Long, statusKey: String)

    @Query("DELETE FROM order_lines")
    suspend fun clearOrderLines()

    @Query("DELETE FROM orders")
    suspend fun clearOrders()

    @Transaction
    suspend fun placeOrder(
        order: OrderEntity,
        lines: List<OrderLineEntity>,
    ): Long {
        val newOrderId = insertOrder(order)
        val stampedLines = lines.map { it.copy(orderId = newOrderId) }
        insertOrderLines(stampedLines)
        return newOrderId
    }

    @Transaction
    suspend fun resetDemoData(seedItems: List<MenuItemEntity>) {
        clearOrderLines()
        clearOrders()
        clearMenuItems()
        insertMenuItems(seedItems)
    }
}
