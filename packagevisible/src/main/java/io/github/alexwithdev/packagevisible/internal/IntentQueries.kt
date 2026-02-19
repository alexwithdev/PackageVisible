package io.github.alexwithdev.packagevisible.internal

import android.content.Intent
import android.net.Uri

/**
 * 构建所有用于多维度查询的 Intent 列表（共 21 类）。
 * 覆盖：桌面入口 / Web协议 / 媒体查看 / 分享 / 通讯 / 文件选取 / 搜索 / 联系人日历
 *
 * 另外维护 [knownPackageNames]：通过 Intent 查询通常无法覆盖的
 * 系统级/无桌面图标 App，需要直接通过包名查询。
 */
internal object IntentQueries {

  /**
   * 已知的、Intent 查询难以覆盖的包名列表。
   * 这些包名已在库的 AndroidManifest.xml `<queries>` 中声明，
   * 由 [io.github.alexwithdev.packagevisible.PackageVisible.getInstalledApplications]
   * 通过 `getApplicationInfo()` 补充查询并合并去重。
   */
  val knownPackageNames: List<String> = listOf(
    // ── 系统 Provider（无 launcher activity）─────────────────────────────
    "com.android.providers.downloads",      // 下载管理器
    "com.android.providers.media",          // 媒体存储
    "com.android.providers.contacts",       // 联系人 Provider
    "com.android.providers.calendar",       // 日历 Provider
    "com.android.providers.telephony",      // 短信/彩信 Provider

    // ── 常见系统 App ──────────────────────────────────────────────────────
    "com.android.settings",                 // 系统设置
    "com.android.vending",                  // Google Play 商店
    "com.google.android.gms",               // Google Play 服务
    "com.google.android.gsf",               // Google 服务框架
    "com.android.phone",                    // 电话/拨号（AOSP）
    "com.google.android.dialer",            // Google 拨号

    // ── 相机 ──────────────────────────────────────────────────────────────
    "com.android.camera2",                  // AOSP 相机
    "com.android.camera",                   // AOSP 相机（旧版）

    // ── 通讯 ──────────────────────────────────────────────────────────────
    "com.android.mms",                      // AOSP 短信
    "com.google.android.apps.messaging",    // Google Messages

    // ── 联系人 / 日历 ─────────────────────────────────────────────────────
    "com.android.contacts",                 // AOSP 联系人
    "com.google.android.contacts",          // Google 联系人
    "com.android.calendar",                 // AOSP 日历
    "com.google.android.calendar",          // Google 日历

    // ── 相册 ──────────────────────────────────────────────────────────────
    "com.android.gallery3d",                // AOSP 图库
    "com.google.android.apps.photos",       // Google 相册

    // ── 输入法 ────────────────────────────────────────────────────────────
    "com.google.android.inputmethod.latin", // Gboard
    "com.android.inputmethod.latin",        // AOSP 键盘

    // ── 无障碍 / 系统 UI ──────────────────────────────────────────────────
    "com.android.systemui",                 // 系统 UI
    "com.android.launcher3",                // AOSP Launcher
    "com.google.android.apps.nexuslauncher" // Pixel Launcher
  )

  fun buildAll(): List<Intent> = buildList {

    // ── 1. CATEGORY_LAUNCHER（桌面图标入口） ──────────────────────────────
    add(Intent(Intent.ACTION_MAIN).apply {
      addCategory(Intent.CATEGORY_LAUNCHER)
    })

    // ── 2. CATEGORY_LEANBACK_LAUNCHER（Android TV） ──────────────────────
    add(Intent(Intent.ACTION_MAIN).apply {
      addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
    })

    // ── 3-6. ACTION_VIEW + Scheme（Web / Protocol） ───────────────────────
    listOf("http", "https", "market", "geo").forEach { scheme ->
      add(Intent(Intent.ACTION_VIEW).apply {
        data = Uri.parse("$scheme://")
      })
    }

    // ── 7-11. ACTION_VIEW + MIME（媒体查看）──────────────────────────────
    listOf("image/*", "video/*", "audio/*", "application/pdf", "text/plain").forEach { mime ->
      add(Intent(Intent.ACTION_VIEW).apply {
        type = mime
      })
    }

    // ── 12-13. 分享 ───────────────────────────────────────────────────────
    listOf(Intent.ACTION_SEND, Intent.ACTION_SEND_MULTIPLE).forEach { action ->
      add(Intent(action).apply {
        type = "*/*"
      })
    }

    // ── 14-16. ACTION_SENDTO + Scheme（通讯）─────────────────────────────
    listOf("mailto", "smsto", "tel").forEach { scheme ->
      add(Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("$scheme:")
      })
    }

    // ── 17. ACTION_GET_CONTENT（文件/内容选取）────────────────────────────
    add(Intent(Intent.ACTION_GET_CONTENT).apply {
      type = "*/*"
    })

    // ── 18. ACTION_OPEN_DOCUMENT（SAF 文件 App）──────────────────────────
    add(Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
      type = "*/*"
    })

    // ── 19. ACTION_WEB_SEARCH（搜索引擎 / 浏览器）───────────────────────
    add(Intent(Intent.ACTION_WEB_SEARCH))

    // ── 20-21. 联系人 / 日历（无桌面图标但注册了 EDIT/INSERT）────────────
    listOf(Intent.ACTION_EDIT, Intent.ACTION_INSERT).forEach { action ->
      add(Intent(action).apply {
        type = "vnd.android.cursor.item/*"
      })
    }
  }
}
