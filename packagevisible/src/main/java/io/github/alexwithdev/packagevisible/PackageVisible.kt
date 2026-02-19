package io.github.alexwithdev.packagevisible

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import io.github.alexwithdev.packagevisible.internal.IntentQueries
import io.github.alexwithdev.packagevisible.internal.ResultDeduplicator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 无需 QUERY_ALL_PACKAGES 权限的应用查询工具。
 *
 * 原理：通过多种 queryIntentActivities 组合（共 21 类 Intent），
 * 覆盖桌面入口、Web/协议、媒体、分享、通讯、文件选取、搜索、联系人/日历等场景，
 * 对结果按 packageName 去重后返回。
 *
 * 库的 AndroidManifest.xml 已通过 <queries> 声明所有必要的 Intent 可见性，
 * 宿主 App 无需额外配置，Manifest Merge 会自动处理。
 *
 * 用法：
 * ```kotlin
 * val pv = PackageVisible(context.packageManager)
 * val apps: List<ApplicationInfo> = pv.getInstalledApplications(0)
 * ```
 */
class PackageVisible(private val packageManager: PackageManager) {

  /**
   * 通过多维度 Intent 组合查询所有可见的已安装应用，去重后返回。
   *
   * @return 去重后的 [ApplicationInfo] 列表，调用方可按需调用
   *         [ApplicationInfo.loadLabel] / [ApplicationInfo.loadIcon] 加载元数据。
   */
  suspend fun getInstalledApplications(flags: Int): List<ApplicationInfo> =
    withContext(Dispatchers.IO) {
      // ── 1. 多维度 Intent 查询 ──────────────────────────────────────────
      val allResults = IntentQueries.buildAll().flatMap { intent ->
        runCatching {
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
              intent,
              PackageManager.ResolveInfoFlags.of(flags.toLong())
            )
          } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(intent, flags)
          }
        }.getOrElse { emptyList() }
      }
      val fromIntents = ResultDeduplicator.deduplicate(allResults)

      // ── 2. 已知包名补充查询（覆盖无 launcher 的系统 App / Provider）────
      val fromKnownPackages = IntentQueries.knownPackageNames.mapNotNull { name ->
        runCatching { packageManager.getApplicationInfo(name, 0) }.getOrNull()
      }

      // ── 3. 合并去重（Intent 结果优先，保持首次出现顺序）─────────────────
      val merged = LinkedHashMap<String, ApplicationInfo>()
      (fromIntents + fromKnownPackages).forEach { merged.putIfAbsent(it.packageName, it) }
      merged.values.toList()
    }

}
