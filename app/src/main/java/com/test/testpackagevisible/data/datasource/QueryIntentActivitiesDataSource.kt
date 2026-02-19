package com.test.testpackagevisible.data.datasource

import android.content.pm.PackageManager
import androidx.core.graphics.drawable.toBitmap
import com.test.testpackagevisible.AppInfo
import com.test.testpackagevisible.LogManager
import io.github.alexwithdev.packagevisible.PackageVisible
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class QueryIntentActivitiesDataSource(
  private val packageManager: PackageManager
) {
  private val packageVisible = PackageVisible(packageManager)

  suspend fun getInstalledApps(): List<AppInfo> = withContext(Dispatchers.IO) {
    LogManager.logDebug("QueryIntentActivitiesDataSource: 开始通过多维度 Intent 查询获取应用信息")

    val applicationInfoList = packageVisible.getInstalledApplications(PackageManager.GET_META_DATA)

    LogManager.logDebug("QueryIntentActivitiesDataSource: 去重后共 ${applicationInfoList.size} 个应用，开始转换")

    val apps = applicationInfoList.mapNotNull { appInfo ->
      try {
        AppInfo(
          appName = appInfo.loadLabel(packageManager).toString(),
          packageName = appInfo.packageName,
          icon = appInfo.loadIcon(packageManager)?.toBitmap(width = 48, height = 48)
        )
      } catch (e: Exception) {
        LogManager.logError("QueryIntentActivitiesDataSource: 转换应用信息失败 - ${appInfo.packageName}: ${e.message}")
        null
      }
    }

    LogManager.logInfo("QueryIntentActivitiesDataSource: 转换完成，共 ${apps.size} 个应用")
    apps
  }
}

