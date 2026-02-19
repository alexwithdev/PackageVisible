package com.test.testpackagevisible

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogBottomSheet(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    // 添加日志源切换
    var logSource by remember { mutableStateOf("auto") } // "auto" 或 "manual"

    val logs by if (logSource == "auto") {
        LogCatcher.logs.collectAsState()
    } else {
        LogManager.logs.collectAsState()
    }

    var searchText by remember { mutableStateOf("") }
    var selectedLevel by remember { mutableStateOf<LogLevel?>(null) }
    var autoScroll by remember { mutableStateOf(true) }
    val dateFormat = remember { SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault()) }

    val filteredLogs = remember(logs, searchText, selectedLevel) {
        logs.filter { log ->
            val matchesSearch = searchText.isEmpty() ||
                log.message.contains(searchText, ignoreCase = true)
            val matchesLevel = selectedLevel == null || log.level == selectedLevel
            matchesSearch && matchesLevel
        }
    }

    val listState = rememberLazyListState()

    // 自动滚动到最新日志
    LaunchedEffect(logs.size, autoScroll) {
        if (logs.isNotEmpty() && autoScroll) {
            listState.animateScrollToItem(0)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxHeight(1f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            // 标题
            Text(
                text = "应用日志",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // 添加日志源选择
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = logSource == "auto",
                    onClick = { logSource = "auto" },
                    label = { Text("自动捕获") }
                )
                FilterChip(
                    selected = logSource == "manual",
                    onClick = { logSource = "manual" },
                    label = { Text("手动日志") }
                )

                Spacer(modifier = Modifier.weight(1f))

                // 自动滚动开关
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "自动滚动",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Switch(
                        checked = autoScroll,
                        onCheckedChange = { autoScroll = it },
                        modifier = Modifier.height(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 搜索框
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                label = { Text("搜索日志") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 日志级别过滤器
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedLevel == null,
                    onClick = { selectedLevel = null },
                    label = { Text("全部") }
                )
                FilterChip(
                    selected = selectedLevel == LogLevel.INFO,
                    onClick = { selectedLevel = LogLevel.INFO },
                    label = { Text("INFO") }
                )
                FilterChip(
                    selected = selectedLevel == LogLevel.DEBUG,
                    onClick = { selectedLevel = LogLevel.DEBUG },
                    label = { Text("DEBUG") }
                )
                FilterChip(
                    selected = selectedLevel == LogLevel.ERROR,
                    onClick = { selectedLevel = LogLevel.ERROR },
                    label = { Text("ERROR") }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 操作按钮行
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 清空日志按钮
                OutlinedButton(
                    onClick = {
                        if (logSource == "auto") {
                            LogCatcher.clearLogs()
                        } else {
                            LogManager.clearLogs()
                        }
                        Toast.makeText(context, "日志已清空", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Clear, contentDescription = "清空")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("清空")
                }

                // 复制到剪贴板按钮
                OutlinedButton(
                    onClick = {
                        copyLogsToClipboard(context, logSource)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("复制")
                }

                // 分享按钮
                OutlinedButton(
                    onClick = {
                        shareLogs(context, logSource)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Share, contentDescription = "分享")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("分享")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 日志数量提示
            Text(
                text = "共 ${filteredLogs.size} 条日志",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            // 日志列表
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                reverseLayout = true,
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(filteredLogs.reversed()) { log ->
                    LogEntryItem(
                        log = log,
                        dateFormat = dateFormat
                    )
                }
            }
        }
    }
}

@Composable
fun LogEntryItem(
    log: LogEntry,
    dateFormat: SimpleDateFormat
) {
    val colorScheme = MaterialTheme.colorScheme

    // 根据主题自动适配的颜色
    val levelColor = when (log.level) {
        LogLevel.INFO -> Color(0xFF2196F3) // 蓝色
        LogLevel.DEBUG -> Color(0xFF4CAF50) // 绿色
        LogLevel.ERROR -> Color(0xFFF44336) // 红色
    }

    // 使用 Material3 的 surfaceVariant 来自动适配深浅主题
    val backgroundColor = colorScheme.surfaceVariant.copy(
        alpha = when (log.level) {
            LogLevel.INFO -> 0.3f
            LogLevel.DEBUG -> 0.25f
            LogLevel.ERROR -> 0.35f
        }
    )

    val textColor = colorScheme.onSurface

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            // 时间戳
            Text(
                text = dateFormat.format(Date(log.timestamp)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(80.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            // 级别标签
            Surface(
                color = levelColor,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.width(50.dp)
            ) {
                Text(
                    text = log.level.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // 日志消息
            Text(
                text = log.message,
                style = MaterialTheme.typography.bodyMedium,
                color = textColor,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

private fun copyLogsToClipboard(context: Context, logSource: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val logsText = if (logSource == "auto") {
        LogCatcher.exportLogsAsText()
    } else {
        LogManager.exportLogsAsText()
    }
    val clip = ClipData.newPlainText("应用日志", logsText)
    clipboard.setPrimaryClip(clip)
    Toast.makeText(context, "日志已复制到剪贴板", Toast.LENGTH_SHORT).show()
}

private fun shareLogs(context: Context, logSource: String) {
    val logsText = if (logSource == "auto") {
        LogCatcher.exportLogsAsText()
    } else {
        LogManager.exportLogsAsText()
    }
    val dateFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
    val fileName = "logs_${dateFormat.format(Date())}.txt"

    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, logsText)
        putExtra(Intent.EXTRA_TITLE, fileName)
        type = "text/plain"
    }

    val shareIntent = Intent.createChooser(sendIntent, "分享日志")
    context.startActivity(shareIntent)
}
