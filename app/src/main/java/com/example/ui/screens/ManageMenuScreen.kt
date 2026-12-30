package com.example.ui.screens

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.DemoSeedData
import com.example.data.MenuCategory
import com.example.data.MenuItemEntity
import com.example.data.formatRm
import com.example.data.parsePriceToCents
import com.example.ui.MamakUiState
import com.example.ui.i18n.MamakStrings
import com.example.ui.theme.MonoPriceStyle

@Composable
fun ManageMenuScreen(
    uiState: MamakUiState,
    strings: MamakStrings,
    onSaveMenuItem: (
        existingId: Long,
        nameEn: String,
        nameBm: String,
        priceCents: Long,
        category: MenuCategory,
        emoji: String,
        isSoldOut: Boolean,
    ) -> Unit,
    onToggleSoldOut: (MenuItemEntity) -> Unit,
    onDeleteMenuItem: (MenuItemEntity) -> Unit,
    onResetDemoData: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var filterCategory by remember { mutableStateOf<MenuCategory?>(null) }
    var editingItem by remember { mutableStateOf<MenuItemEntity?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var itemToDelete by remember { mutableStateOf<MenuItemEntity?>(null) }
    var showResetDialog by remember { mutableStateOf(false) }

    val displayedItems = if (filterCategory == null) {
        uiState.menuItems
    } else {
        uiState.menuItems.filter { it.category == filterCategory }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "manage_header") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = strings.manageTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = strings.manageSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = { showAddDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("manage_add_item_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.addItemBtn,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    OutlinedButton(
                        onClick = { showResetDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("manage_reset_demo_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = strings.resetDemoBtn,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        item(key = "manage_category_filters") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item(key = "filter_all") {
                    ManageFilterChip(
                        label = strings.allCategories,
                        selected = filterCategory == null,
                        onClick = { filterCategory = null },
                        testTag = "manage_filter_all",
                    )
                }
                items(MenuCategory.entries) { cat ->
                    ManageFilterChip(
                        label = strings.categoryLabel(cat),
                        selected = filterCategory == cat,
                        onClick = { filterCategory = cat },
                        testTag = "manage_filter_${cat.storageKey.lowercase()}",
                    )
                }
            }
        }

        items(
            items = displayedItems,
            key = { it.id },
        ) { item ->
            ManageMenuItemCard(
                item = item,
                strings = strings,
                onToggleSoldOut = { onToggleSoldOut(item) },
                onEdit = { editingItem = item },
                onDelete = { itemToDelete = item },
            )
        }
    }

    if (showAddDialog || editingItem != null) {
        MenuItemEditorDialog(
            initialItem = editingItem,
            strings = strings,
            onDismiss = {
                showAddDialog = false
                editingItem = null
            },
            onSave = { nameEn, nameBm, priceCents, category, emoji, isSoldOut ->
                onSaveMenuItem(
                    editingItem?.id ?: 0L,
                    nameEn,
                    nameBm,
                    priceCents,
                    category,
                    emoji,
                    isSoldOut,
                )
                showAddDialog = false
                editingItem = null
            },
        )
    }

    val pendingDelete = itemToDelete
    if (pendingDelete != null) {
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            title = { Text(strings.deleteDialogTitle) },
            text = { Text(strings.deleteDialogBody(pendingDelete.displayName(uiState.language))) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteMenuItem(pendingDelete)
                        itemToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                    modifier = Modifier.testTag("confirm_delete_btn"),
                ) {
                    Text(strings.confirmDeleteBtn)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { itemToDelete = null },
                    modifier = Modifier.testTag("cancel_delete_btn"),
                ) {
                    Text(strings.cancelBtn)
                }
            },
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(strings.resetDialogTitle) },
            text = { Text(strings.resetDialogBody) },
            confirmButton = {
                Button(
                    onClick = {
                        onResetDemoData()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                    modifier = Modifier.testTag("confirm_reset_btn"),
                ) {
                    Text(strings.confirmResetBtn)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetDialog = false },
                    modifier = Modifier.testTag("cancel_reset_btn"),
                ) {
                    Text(strings.cancelBtn)
                }
            },
        )
    }
}

@Composable
private fun ManageFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .border(
                width = 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(50),
            )
            .clickable(role = Role.Tab, onClick = onClick)
            .testTag(testTag),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(50),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            maxLines = 1,
        )
    }
}

@Composable
private fun ManageMenuItemCard(
    item: MenuItemEntity,
    strings: MamakStrings,
    onToggleSoldOut: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
            .testTag("manage_item_${item.id}"),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (item.isSoldOut) 0.65f else 1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = item.emoji, fontSize = 28.sp)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = item.nameEn,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "BM: ${item.nameBm}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = formatRm(item.priceCents),
                            style = MonoPriceStyle,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = strings.categoryLabel(item.category),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Switch(
                        checked = item.isSoldOut,
                        onCheckedChange = { onToggleSoldOut() },
                        modifier = Modifier.testTag("manage_soldout_switch_${item.id}"),
                    )
                    Text(
                        text = if (item.isSoldOut) strings.soldOutToggleLabel else strings.availableLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (item.isSoldOut) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("manage_edit_${item.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = strings.editCd,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("manage_delete_${item.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = strings.deleteCd,
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MenuItemEditorDialog(
    initialItem: MenuItemEntity?,
    strings: MamakStrings,
    onDismiss: () -> Unit,
    onSave: (
        nameEn: String,
        nameBm: String,
        priceCents: Long,
        category: MenuCategory,
        emoji: String,
        isSoldOut: Boolean,
    ) -> Unit,
) {
    var nameEn by remember { mutableStateOf(initialItem?.nameEn ?: "") }
    var nameBm by remember { mutableStateOf(initialItem?.nameBm ?: "") }
    var priceText by remember {
        mutableStateOf(
            if (initialItem != null) {
                val r = initialItem.priceCents / 100
                val s = (initialItem.priceCents % 100).toString().padStart(2, '0')
                "$r.$s"
            } else {
                ""
            },
        )
    }
    var selectedCategory by remember { mutableStateOf(initialItem?.category ?: MenuCategory.ROTI) }
    var emoji by remember { mutableStateOf(initialItem?.emoji ?: "🫓") }
    var isSoldOut by remember { mutableStateOf(initialItem?.isSoldOut ?: false) }

    var nameEnError by remember { mutableStateOf<String?>(null) }
    var nameBmError by remember { mutableStateOf<String?>(null) }
    var priceError by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = if (initialItem == null) strings.addDialogTitle else strings.editDialogTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                OutlinedTextField(
                    value = nameEn,
                    onValueChange = {
                        nameEn = it
                        nameEnError = null
                    },
                    label = { Text(strings.fieldNameEn) },
                    isError = nameEnError != null,
                    supportingText = nameEnError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_name_en_input"),
                )

                OutlinedTextField(
                    value = nameBm,
                    onValueChange = {
                        nameBm = it
                        nameBmError = null
                    },
                    label = { Text(strings.fieldNameBm) },
                    isError = nameBmError != null,
                    supportingText = nameBmError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_name_bm_input"),
                )

                OutlinedTextField(
                    value = priceText,
                    onValueChange = {
                        priceText = it
                        priceError = null
                    },
                    label = { Text(strings.fieldPriceRm) },
                    prefix = { Text("RM ") },
                    isError = priceError != null,
                    supportingText = priceError?.let { msg -> { Text(msg) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_price_input"),
                )

                Text(
                    text = strings.fieldCategory,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MenuCategory.entries.forEach { cat ->
                        val selected = selectedCategory == cat
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .clickable(role = Role.RadioButton) { selectedCategory = cat },
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = strings.categoryLabel(cat),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(text = emoji.ifBlank { "🍽️" }, fontSize = 28.sp)
                    }
                    OutlinedTextField(
                        value = emoji,
                        onValueChange = { if (it.length <= 4) emoji = it },
                        label = { Text(strings.fieldEmoji) },
                        placeholder = { Text(strings.fieldEmojiHint) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dialog_emoji_input"),
                    )
                }

                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 180.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    DemoSeedData.emojiChoices.forEach { choice ->
                        val isPicked = choice == emoji
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = if (isPicked) 2.dp else 1.dp,
                                    color = if (isPicked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .clickable(role = Role.Button) { emoji = choice },
                            color = if (isPicked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = choice, fontSize = 22.sp)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = strings.fieldSoldOut,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Switch(
                        checked = isSoldOut,
                        onCheckedChange = { isSoldOut = it },
                        modifier = Modifier.testTag("dialog_soldout_switch"),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("dialog_cancel_btn"),
                    ) {
                        Text(strings.cancelBtn)
                    }
                    Button(
                        onClick = {
                            val trimmedEn = nameEn.trim()
                            val trimmedBm = nameBm.trim()
                            val cents = parsePriceToCents(priceText)
                            nameEnError = if (trimmedEn.isEmpty()) strings.errNameEnRequired else null
                            nameBmError = if (trimmedBm.isEmpty()) strings.errNameBmRequired else null
                            priceError = if (cents == null || cents <= 0L) strings.errPriceInvalid else null

                            if (nameEnError == null && nameBmError == null && priceError == null && cents != null) {
                                onSave(
                                    trimmedEn,
                                    trimmedBm,
                                    cents,
                                    selectedCategory,
                                    emoji.trim().ifEmpty { "🍽️" },
                                    isSoldOut,
                                )
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("dialog_save_btn"),
                    ) {
                        Text(strings.saveBtn)
                    }
                }
            }
        }
    }
}
