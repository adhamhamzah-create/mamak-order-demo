package com.example.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Relation
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AppLanguage(val code: String, val label: String) {
    EN("en", "EN"),
    BM("bm", "BM"),
}

enum class MenuCategory(val storageKey: String) {
    ROTI("ROTI"),
    RICE_NOODLES("RICE_NOODLES"),
    DRINKS("DRINKS");

    companion object {
        fun fromKey(key: String): MenuCategory =
            entries.firstOrNull { it.storageKey == key } ?: ROTI
    }
}

enum class OrderStatus(val storageKey: String) {
    NEW("NEW"),
    PREPARING("PREPARING"),
    READY("READY"),
    COMPLETED("COMPLETED");

    fun nextStatus(): OrderStatus? = when (this) {
        NEW -> PREPARING
        PREPARING -> READY
        READY -> COMPLETED
        COMPLETED -> null
    }

    companion object {
        fun fromKey(key: String): OrderStatus =
            entries.firstOrNull { it.storageKey == key } ?: NEW
    }
}

enum class DiningMode(val storageKey: String) {
    DINE_IN("DINE_IN"),
    TAKEAWAY("TAKEAWAY");

    companion object {
        fun fromKey(key: String): DiningMode =
            entries.firstOrNull { it.storageKey == key } ?: DINE_IN
    }
}

@Entity(tableName = "menu_items")
data class MenuItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val nameEn: String,
    val nameBm: String,
    val priceCents: Long,
    val categoryKey: String,
    val emoji: String,
    val isSoldOut: Boolean = false,
    val sortOrder: Int = 0,
) {
    val category: MenuCategory
        get() = MenuCategory.fromKey(categoryKey)

    fun displayName(language: AppLanguage): String =
        if (language == AppLanguage.BM) nameBm else nameEn
}

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val orderNumber: String,
    val createdAtMillis: Long,
    val diningModeKey: String,
    val tableNumber: Int?,
    val statusKey: String,
    val totalCents: Long,
    val orderNote: String = "",
) {
    val diningMode: DiningMode
        get() = DiningMode.fromKey(diningModeKey)

    val status: OrderStatus
        get() = OrderStatus.fromKey(statusKey)
}

@Entity(tableName = "order_lines")
data class OrderLineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val orderId: Long,
    val originalItemId: Long,
    val nameEnSnapshot: String,
    val nameBmSnapshot: String,
    val emojiSnapshot: String,
    val unitPriceCentsSnapshot: Long,
    val quantity: Int,
    val note: String = "",
) {
    val lineTotalCents: Long
        get() = unitPriceCentsSnapshot * quantity

    fun displayName(language: AppLanguage): String =
        if (language == AppLanguage.BM) nameBmSnapshot else nameEnSnapshot
}

data class OrderWithLines(
    @Embedded val order: OrderEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "orderId",
    )
    val lines: List<OrderLineEntity>,
)

data class CartItem(
    val menuItemId: Long,
    val nameEn: String,
    val nameBm: String,
    val emoji: String,
    val unitPriceCents: Long,
    val quantity: Int,
    val note: String = "",
) {
    val lineTotalCents: Long
        get() = unitPriceCents * quantity

    fun displayName(language: AppLanguage): String =
        if (language == AppLanguage.BM) nameBm else nameEn
}

fun formatRm(cents: Long): String {
    val absCents = kotlin.math.abs(cents)
    val ringgit = absCents / 100
    val sen = absCents % 100
    val prefix = if (cents < 0) "-RM " else "RM "
    return "$prefix$ringgit.${sen.toString().padStart(2, '0')}"
}

fun parsePriceToCents(raw: String): Long? {
    val cleaned = raw.trim().replace(",", ".")
    if (cleaned.isEmpty()) return null
    val parsed = cleaned.toBigDecimalOrNull() ?: return null
    val cents = parsed.movePointRight(2)
    return runCatching { cents.setScale(0, java.math.RoundingMode.HALF_UP).longValueExact() }.getOrNull()
}

fun formatOrderDate(millis: Long): String {
    val fmt = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
    return fmt.format(Date(millis))
}

fun formatOrderTime(millis: Long): String {
    val fmt = SimpleDateFormat("h:mm a", Locale.ENGLISH)
    return fmt.format(Date(millis))
}

object DemoSeedData {
    val defaultMenuItems: List<MenuItemEntity> = listOf(
        MenuItemEntity(
            nameEn = "Roti Canai",
            nameBm = "Roti Canai",
            priceCents = 150L,
            categoryKey = MenuCategory.ROTI.storageKey,
            emoji = "🫓",
            isSoldOut = false,
            sortOrder = 1,
        ),
        MenuItemEntity(
            nameEn = "Roti Telur",
            nameBm = "Roti Telur",
            priceCents = 250L,
            categoryKey = MenuCategory.ROTI.storageKey,
            emoji = "🍳",
            isSoldOut = false,
            sortOrder = 2,
        ),
        MenuItemEntity(
            nameEn = "Roti Boom",
            nameBm = "Roti Bom",
            priceCents = 280L,
            categoryKey = MenuCategory.ROTI.storageKey,
            emoji = "🥐",
            isSoldOut = false,
            sortOrder = 3,
        ),
        MenuItemEntity(
            nameEn = "Nasi Lemak",
            nameBm = "Nasi Lemak",
            priceCents = 450L,
            categoryKey = MenuCategory.RICE_NOODLES.storageKey,
            emoji = "🍛",
            isSoldOut = false,
            sortOrder = 4,
        ),
        MenuItemEntity(
            nameEn = "Mee Goreng Mamak",
            nameBm = "Mee Goreng Mamak",
            priceCents = 650L,
            categoryKey = MenuCategory.RICE_NOODLES.storageKey,
            emoji = "🍜",
            isSoldOut = false,
            sortOrder = 5,
        ),
        MenuItemEntity(
            nameEn = "Maggi Goreng",
            nameBm = "Maggi Goreng",
            priceCents = 600L,
            categoryKey = MenuCategory.RICE_NOODLES.storageKey,
            emoji = "🍝",
            isSoldOut = false,
            sortOrder = 6,
        ),
        MenuItemEntity(
            nameEn = "Teh Tarik",
            nameBm = "Teh Tarik",
            priceCents = 220L,
            categoryKey = MenuCategory.DRINKS.storageKey,
            emoji = "☕",
            isSoldOut = false,
            sortOrder = 7,
        ),
        MenuItemEntity(
            nameEn = "Milo Ais",
            nameBm = "Milo Ais",
            priceCents = 350L,
            categoryKey = MenuCategory.DRINKS.storageKey,
            emoji = "🧋",
            isSoldOut = false,
            sortOrder = 8,
        ),
        MenuItemEntity(
            nameEn = "Sirap Limau",
            nameBm = "Sirap Limau",
            priceCents = 200L,
            categoryKey = MenuCategory.DRINKS.storageKey,
            emoji = "🍹",
            isSoldOut = false,
            sortOrder = 9,
        ),
    )

    val emojiChoices: List<String> = listOf(
        "🫓", "🍳", "🥐", "🥞", "🍞", "🧀",
        "🍛", "🍜", "🍝", "🍚", "🍲", "🍗",
        "☕", "🧋", "🍹", "🥤", "🍋", "🧊",
        "🌶️", "🥚", "🐟", "🍤", "🥗", "🍮",
    )
}
