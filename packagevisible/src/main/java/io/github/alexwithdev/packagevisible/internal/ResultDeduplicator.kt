package io.github.alexwithdev.packagevisible.internal

import android.content.pm.ApplicationInfo
import android.content.pm.ResolveInfo

/**
 * 将多次 queryIntentActivities 的结果合并去重。
 * 以 packageName 为 key，保留首次出现的顺序（LinkedHashMap）。
 */
internal object ResultDeduplicator {

  fun deduplicate(results: List<ResolveInfo>): List<ApplicationInfo> {
    val seen = LinkedHashMap<String, ApplicationInfo>()
    for (info in results) {
      val appInfo = info.activityInfo?.applicationInfo ?: continue
      seen.putIfAbsent(appInfo.packageName, appInfo)
    }
    return seen.values.toList()
  }
}
