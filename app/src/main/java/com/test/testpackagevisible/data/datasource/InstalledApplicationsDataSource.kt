package com.test.testpackagevisible.data.datasource

import android.content.pm.PackageManager
import android.os.Build
import androidx.core.graphics.drawable.toBitmap
import com.test.testpackagevisible.AppInfo
import com.test.testpackagevisible.LogManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class InstalledApplicationsDataSource(
  private val packageManager: PackageManager
) {
  suspend fun getInstalledApps(): List<AppInfo> = withContext(Dispatchers.IO) {
    LogManager.logDebug("DataSource: 开始从 PackageManager 获取应用信息")

    val infos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      packageManager.getInstalledApplications(
        PackageManager.ApplicationInfoFlags.of(PackageManager.GET_META_DATA.toLong())
      )
    } else {
      packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
    }

    LogManager.logDebug("DataSource: 获取到 ${infos.size} 个应用，开始转换")

    val apps = infos.map { appInfo ->
      val iconBitmap = try {
        appInfo.loadIcon(packageManager).toBitmap(width = 48, height = 48)
      } catch (e: Exception) {
        LogManager.logError("DataSource: 加载应用图标失败 - ${appInfo.packageName}: ${e.message}")
        null
      }

      AppInfo(
        appName = appInfo.loadLabel(packageManager).toString(),
        packageName = appInfo.packageName,
        icon = iconBitmap
      )
    }

    LogManager.logInfo("DataSource: 应用信息转换完成，共 ${apps.size} 个应用")
    apps
  }
}


