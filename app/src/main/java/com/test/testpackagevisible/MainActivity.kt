package com.test.testpackagevisible

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.test.testpackagevisible.data.datasource.DataSourceType
import com.test.testpackagevisible.di.AppContainer
import com.test.testpackagevisible.domain.model.AppError
import com.test.testpackagevisible.domain.model.Result
import com.test.testpackagevisible.domain.usecase.GetInstalledAppsUseCase
import com.test.testpackagevisible.ui.theme.TestPackageVisibleTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  private lateinit var appContainer: AppContainer

  @OptIn(ExperimentalMaterial3Api::class)
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // 初始化依赖容器
    appContainer = AppContainer(packageManager)

    // 启动自动日志捕获
    LogCatcher.startCapturing(packageName)

    // 记录应用启动日志
    LogManager.logInfo("应用启动")

    setContent {
      TestPackageVisibleTheme {
        var showLogSheet by remember { mutableStateOf(false) }

        Scaffold(
          modifier = Modifier.fillMaxSize(),
          topBar = {
            TopAppBar(
              title = { Text("已安装应用列表") },
              colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
              )
            )
          },
          floatingActionButton = {
            FloatingActionButton(
              onClick = {
                showLogSheet = true
                LogManager.logDebug("打开日志面板")
              }
            ) {
              Icon(
                imageVector = Icons.Default.Menu,
                contentDescription = "查看日志"
              )
            }
          }
        ) { innerPadding ->
          AppListScreen(
            useCase = appContainer.getInstalledAppsUseCase,
            packageManager = packageManager,
            modifier = Modifier.padding(innerPadding)
          )
        }

        // 显示日志底部弹窗
        if (showLogSheet) {
          LogBottomSheet(
            onDismiss = {
              showLogSheet = false
              LogManager.logDebug("关闭日志面板")
            }
          )
        }
      }
    }
  }

  override fun onDestroy() {
    super.onDestroy()
    // 停止日志捕获
    LogCatcher.stopCapturing()
  }
}

@Composable
fun AppListScreen(
  useCase: GetInstalledAppsUseCase,
  packageManager: PackageManager,
  modifier: Modifier = Modifier
) {
  var appList by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
  var isLoading by remember { mutableStateOf(true) }
  var errorMessage by remember { mutableStateOf<String?>(null) }
  var selectedDataSource by remember { mutableStateOf(com.test.testpackagevisible.data.datasource.DataSourceType.APPLICATIONS) }

  val scope = rememberCoroutineScope()

  fun loadApps() {
    isLoading = true
    scope.launch {
      LogManager.logInfo("开始加载已安装应用列表，数据源: $selectedDataSource")

      // 使用 useCase 获取应用列表
      when (val result = useCase(selectedDataSource)) {
        is Result.Success -> {
          appList = result.data
          isLoading = false
          errorMessage = null
          LogManager.logInfo("应用列表加载完成，共 ${result.data.size} 个应用")
        }

        is Result.Error -> {
          isLoading = false
          errorMessage = when (result.error) {
            is AppError.PermissionError -> "权限错误：无法访问应用列表"
            is AppError.SystemError -> "系统错误：${result.error.message}"
            is AppError.UnknownError -> "未知错误：${result.error.throwable.message}"
          }
          LogManager.logError("加载应用列表失败: $errorMessage")
        }
      }
    }
  }

  LaunchedEffect(selectedDataSource) {
    loadApps()
  }

  Box(modifier = modifier.fillMaxSize()) {
    Column(modifier = Modifier.fillMaxSize()) {
      // 数据源选择区域
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .padding(8.dp)
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Text(
            text = "选择数据源",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp)
          )

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            DataSourceType.entries.forEach { dataSource ->
              FilterChip(
                selected = selectedDataSource == dataSource,
                onClick = {
                  selectedDataSource = dataSource
                  LogManager.logDebug("切换数据源为: $dataSource")
                },
                label = {
                  Text(
                    text = when (dataSource) {
                      DataSourceType.APPLICATIONS -> "InstalledApplications"
                      DataSourceType.QUERIES -> "QueryIntentActivities"
                    }
                  )
                }
              )
            }
          }
        }
      }

      // 应用列表显示区域
      Box(modifier = Modifier
        .fillMaxSize()
        .weight(1f)) {
        when {
          isLoading -> {
            CircularProgressIndicator(
              modifier = Modifier.align(Alignment.Center)
            )
          }

          errorMessage != null -> {
            Text(
              text = errorMessage!!,
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.error,
              modifier = Modifier
                .align(Alignment.Center)
                .padding(16.dp)
            )
          }

          else -> {
            LazyColumn(
              modifier = Modifier.fillMaxSize(),
              contentPadding = PaddingValues(vertical = 8.dp)
            ) {
              item {
                Text(
                  text = "共 ${appList.size} 个应用",
                  style = MaterialTheme.typography.titleMedium,
                  modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                  color = MaterialTheme.colorScheme.primary
                )
              }

              items(appList) { app ->
                AppListItem(app = app)
                HorizontalDivider()
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun AppListItem(app: AppInfo) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    // 显示图标或灰色占位
    if (app.icon != null) {
      Image(
        bitmap = app.icon.asImageBitmap(),
        contentDescription = app.appName,
        modifier = Modifier.size(48.dp)
      )
    } else {
      Surface(
        modifier = Modifier.size(48.dp),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant
      ) {
        // 灰色占位
      }
    }

    Spacer(modifier = Modifier.width(16.dp))

    Column(
      modifier = Modifier.weight(1f)
    ) {
      Text(
        text = app.appName,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = app.packageName,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
  }
}