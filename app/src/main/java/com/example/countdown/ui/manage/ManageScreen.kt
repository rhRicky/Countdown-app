package com.example.countdown.ui.manage

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import com.example.countdown.R
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.countdown.data.CountdownItem
import com.example.countdown.data.calculateDaysLeft
import com.example.countdown.ui.CountdownViewModel
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageScreen(
    onBackClick: () -> Unit,
    viewModel: CountdownViewModel = viewModel()
) {
    val items by viewModel.items.collectAsState()
    val context = LocalContext.current
    var showDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<CountdownItem?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let { exportToUri(context, items, it) }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { importFromUri(context, it, viewModel) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("管理倒数日") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
Icon(
    painter = painterResource(id = R.drawable.ic_calendar_month),
    contentDescription = "返回"
)
                    }
                },
                actions = {
                    IconButton(onClick = { exportLauncher.launch("countdowns_backup.json") }) {
Icon(
    painter = painterResource(id = R.drawable.ic_download),
    contentDescription = "导出"
)
                    }
                    IconButton(onClick = { importLauncher.launch(arrayOf("application/json")) }) {
Icon(
    painter = painterResource(id = R.drawable.ic_upload),
    contentDescription = "导入"
)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editingItem = null; showDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
Icon(
    painter = painterResource(id = R.drawable.ic_add),
    contentDescription = "添加"
)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { padding ->
        if (items.isEmpty()) {
            EmptyManageState(padding = padding)
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items.size, key = { items[it].id }) { index ->
                    val item = items[index]
                    ManageItemRow(
                        item = item,
                        onEdit = { editingItem = item; showDialog = true },
                        onDelete = { viewModel.save(items.filter { it.id != item.id }) }
                    )
                }
            }
        }
    }

    if (showDialog) {
        AddOrEditDialog(
            item = editingItem,
            onDismiss = { showDialog = false; editingItem = null },
            onConfirm = { newItem ->
                val list = if (editingItem == null) items + newItem
                else items.map { if (it.id == newItem.id) newItem else it }
                viewModel.save(list)
                showDialog = false
                editingItem = null
            }
        )
    }
}

@Composable
fun EmptyManageState(padding: PaddingValues) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
Icon(
    painter = painterResource(id = R.drawable.ic_calendar_month),
    contentDescription = "",
    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
    modifier = Modifier.size(64.dp)
)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "暂无倒数日",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "点击右上角 + 号添加第一个倒数日",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ManageItemRow(item: CountdownItem, onEdit: () -> Unit, onDelete: () -> Unit) {
    val daysLeft = calculateDaysLeft(item.targetDate)
    val cardColor = Color(item.color)
    val isPast = daysLeft < 0
    val absDays = abs(daysLeft)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, cardColor.copy(alpha = 0.15f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .background(cardColor)
                    .clip(RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (daysLeft >= 0) "还有 $absDays 天" else "已过去 $absDays 天",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isPast) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onEdit) {
Icon(
    painter = painterResource(id = R.drawable.ic_edit),
    contentDescription = "编辑",
    tint = MaterialTheme.colorScheme.onSurfaceVariant
)
            }
            Spacer(modifier = Modifier.width(4.dp))
            IconButton(onClick = onDelete) {
Icon(
    painter = painterResource(id = R.drawable.ic_delete),
    contentDescription = "删除",
    tint = MaterialTheme.colorScheme.error
)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddOrEditDialog(
    item: CountdownItem? = null,
    onDismiss: () -> Unit,
    onConfirm: (CountdownItem) -> Unit
) {
    var title by remember { mutableStateOf(item?.title ?: "") }
    var targetDate by remember { mutableStateOf(item?.targetDate ?: System.currentTimeMillis()) }
    val colors = remember { listOf(
        0xFF2196F3.toInt(), 0xFF4CAF50.toInt(), 0xFFFF9800.toInt(),
        0xFFE91E63.toInt(), 0xFF9C27B0.toInt(), 0xFF00BCD4.toInt(), 0xFFFF5722.toInt()
    ) }
    var selectedColor by remember { mutableStateOf(item?.color ?: colors[0]) }
    var showDatePicker by remember { mutableStateOf(false) }
    val dateFormat = remember { java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (item == null) "添加倒数日" else "编辑倒数日") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("标题") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("日期: ${dateFormat.format(java.util.Date(targetDate))}")
                        Icon(
                            painter = painterResource(id = R.drawable.ic_calendar_month),
                            contentDescription = ""
                        )
                    }
                }
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("选择颜色", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        colors.forEach { color ->
                            val c = Color(color)
                            val isSelected = color == selectedColor
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(c)
                                    .then(
                                        if (isSelected) Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, RoundedCornerShape(16.dp))
                                        else Modifier
                                    )
                                    .clickable { selectedColor = color }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val newItem = item?.copy(title = title.trim(), targetDate = targetDate, color = selectedColor)
                        ?: CountdownItem(
                            title = title.trim(),
                            targetDate = targetDate,
                            color = selectedColor
                        )
                    onConfirm(newItem)
                },
                enabled = title.isNotBlank()
            ) { Text("保存") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )

    if (showDatePicker) {
        SimpleDatePickerDialog(
            initialDate = targetDate,
            onDateSelected = { targetDate = it; showDatePicker = false },
            onDismiss = { showDatePicker = false }
        )
    }
}

@Composable
fun SimpleDatePickerDialog(
    initialDate: Long,
    onDateSelected: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val calendar = remember { java.util.Calendar.getInstance().apply { timeInMillis = initialDate } }
    var year by remember { mutableStateOf(calendar.get(java.util.Calendar.YEAR).toString()) }
    var month by remember { mutableStateOf((calendar.get(java.util.Calendar.MONTH) + 1).toString()) }
    var day by remember { mutableStateOf(calendar.get(java.util.Calendar.DAY_OF_MONTH).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("选择日期") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = year,
                    onValueChange = { year = it.filter { c -> c.isDigit() }.take(4) },
                    label = { Text("年") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = month,
                    onValueChange = { month = it.filter { c -> c.isDigit() }.take(2) },
                    label = { Text("月") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = day,
                    onValueChange = { day = it.filter { c -> c.isDigit() }.take(2) },
                    label = { Text("日") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val y = year.toIntOrNull() ?: 2025
                    val m = (month.toIntOrNull() ?: 1).coerceIn(1, 12)
                    val d = (day.toIntOrNull() ?: 1).coerceIn(1, 31)
                    val cal = java.util.Calendar.getInstance()
                    cal.set(y, m - 1, d, 0, 0, 0)
                    cal.set(java.util.Calendar.MILLISECOND, 0)
                    onDateSelected(cal.timeInMillis)
                }
            ) { Text("确定") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

private fun exportToUri(context: Context, items: List<CountdownItem>, uri: Uri) {
    try {
        val json = Json.encodeToString(items)
        context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray(java.nio.charset.StandardCharsets.UTF_8)) }
    } catch (e: Exception) { e.printStackTrace() }
}

private fun importFromUri(context: Context, uri: Uri, viewModel: CountdownViewModel) {
    try {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            val text = stream.readBytes().toString(java.nio.charset.StandardCharsets.UTF_8)
            val imported = Json.decodeFromString<List<CountdownItem>>(text)
            viewModel.save(imported)
        }
    } catch (e: Exception) { e.printStackTrace() }
}