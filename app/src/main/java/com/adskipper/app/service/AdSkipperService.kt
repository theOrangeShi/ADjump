package com.adskipper.app.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Path
import android.graphics.Rect
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.preference.PreferenceManager

class AdSkipperService : AccessibilityService() {

    private lateinit var prefs: SharedPreferences
    private var isServiceEnabled = true
    private var lastClickTime = 0L
    private val clickInterval = 1000L // 防止重复点击的最小间隔(毫秒)
    private var lastEventTime = 0L
    private val eventInterval = 200L // 事件处理间隔

    // 常见的跳过广告按钮文本关键词(中英文) - 使用更精确的匹配
    private val skipKeywords = setOf(
        "跳过广告", "跳过此广告", "关闭广告", 
        "skip ad", "skip this ad", "close ad",
        "跳过 ", "skip "
    )
    
    // 单字符跳过标识（需要额外验证）
    private val skipSymbols = setOf("×", "✕")

    // 常见的跳过按钮的资源ID关键词
    private val skipResourceIds = setOf(
        "skip", "close", "ad_skip", "ad_close",
        "skip_button", "close_button", "skip_ad",
        "tv_skip", "btn_skip", "iv_close", "iv_skip"
    )

    // 需要忽略的系统应用包名
    private val ignoredPackages = setOf(
        "com.adskipper.app",
        "com.android.systemui",
        "android",
        // Google Launchers
        "com.google.android.apps.nexuslauncher",
        "com.android.launcher3",
        "com.google.android.googlequicksearchbox",
        // Samsung OneUI
        "com.sec.android.app.launcher",
        "com.sec.android.app.quickpanel",
        "com.samsung.android.app.galaxyfinder",
        "com.samsung.android.launcher",
        "com.sec.android.app.samsungapps",
        // MIUI
        "com.miui.home",
        // Huawei
        "com.huawei.android.launcher",
        // OPPO/Realme
        "com.oppo.launcher",
        "com.coloros.launcher",
        // Vivo
        "com.vivo.launcher",
        "com.bbk.launcher2",
        // OnePlus
        "com.oneplus.launcher",
        // System
        "com.android.settings",
        "com.android.packageinstaller",
        "com.google.android.packageinstaller"
    )

    override fun onCreate() {
        super.onCreate()
        prefs = PreferenceManager.getDefaultSharedPreferences(this)
        loadSettings()
        Log.d(TAG, "AdSkipperService created")
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d(TAG, "AdSkipperService connected")
        updateServiceStatus(this, true)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || !isServiceEnabled) return

        try {
            // 只处理窗口状态改变事件，忽略内容改变（避免过于频繁）
            if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
                return
            }

            // 防止过于频繁的处理
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastEventTime < eventInterval) {
                return
            }
            lastEventTime = currentTime

            // 获取当前应用包名
            val packageName = event.packageName?.toString()
            if (packageName.isNullOrEmpty()) {
                return
            }
            
            // 忽略自己的应用和系统launcher等应用
            if (ignoredPackages.contains(packageName)) {
                Log.d(TAG, "Ignored system app: $packageName")
                return
            }

            // 防止重复点击
            if (currentTime - lastClickTime < clickInterval) {
                return
            }

            // 记录正在处理的应用
            Log.d(TAG, "Processing app: $packageName")

            // 查找并点击跳过按钮
            val rootNode = rootInActiveWindow
            if (rootNode != null) {
                try {
                    if (findAndClickSkipButton(rootNode)) {
                        lastClickTime = currentTime
                        Log.i(TAG, "✓ Successfully clicked skip button in $packageName")
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error processing node in $packageName: ${e.message}")
                } finally {
                    try {
                        rootNode.recycle()
                    } catch (e: Exception) {
                        // Ignore recycle errors
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in onAccessibilityEvent: ${e.message}")
        }
    }

    /**
     * 查找并点击跳过按钮
     */
    private fun findAndClickSkipButton(rootNode: AccessibilityNodeInfo): Boolean {
        // 先尝试通过文本查找
        if (findAndClickByText(rootNode)) {
            return true
        }

        // 再尝试通过资源ID查找
        if (findAndClickByResourceId(rootNode)) {
            return true
        }

        // 递归查找所有可点击节点
        return traverseAndClick(rootNode)
    }

    /**
     * 通过文本查找跳过按钮
     */
    private fun findAndClickByText(rootNode: AccessibilityNodeInfo): Boolean {
        for (keyword in skipKeywords) {
            val nodes = rootNode.findAccessibilityNodeInfosByText(keyword)
            for (node in nodes) {
                if (isValidSkipButton(node) && performClick(node)) {
                    Log.i(TAG, "✓ Clicked via TEXT: \"$keyword\"")
                    nodes.forEach { it.recycle() }
                    return true
                }
            }
            nodes.forEach { it.recycle() }
        }
        return false
    }

    /**
     * 通过资源ID查找跳过按钮
     */
    private fun findAndClickByResourceId(rootNode: AccessibilityNodeInfo): Boolean {
        for (resourceId in skipResourceIds) {
            try {
                val nodes = rootNode.findAccessibilityNodeInfosByViewId(resourceId)
                for (node in nodes) {
                    if (isValidSkipButton(node) && performClick(node)) {
                        Log.i(TAG, "✓ Clicked via RESOURCE_ID: \"$resourceId\"")
                        nodes.forEach { it.recycle() }
                        return true
                    }
                }
                nodes.forEach { it.recycle() }
            } catch (e: Exception) {
                // 某些系统可能不支持通过不完整的ID查找
            }
        }
        return false
    }

    /**
     * 递归遍历节点树，查找可能的跳过按钮
     */
    private fun traverseAndClick(node: AccessibilityNodeInfo?): Boolean {
        if (node == null) return false

        // 检查当前节点是否是跳过按钮
        if (isValidSkipButton(node) && matchesSkipPattern(node)) {
            if (performClick(node)) {
                val text = node.text?.toString() ?: node.contentDescription?.toString() ?: "unknown"
                Log.i(TAG, "✓ Clicked via TRAVERSE: text=\"$text\"")
                return true
            }
        }

        // 递归检查子节点
        for (i in 0 until node.childCount) {
            val childNode = node.getChild(i)
            if (childNode != null) {
                if (traverseAndClick(childNode)) {
                    childNode.recycle()
                    return true
                }
                childNode.recycle()
            }
        }

        return false
    }

    /**
     * 判断节点是否是有效的跳过按钮
     */
    private fun isValidSkipButton(node: AccessibilityNodeInfo): Boolean {
        // 必须是可点击的
        if (!node.isClickable && !node.isEnabled) {
            return false
        }

        // 检查节点的位置(通常在屏幕右上角或右侧)
        val rect = Rect()
        node.getBoundsInScreen(rect)
        
        // 忽略太小的节点(可能不是按钮)
        if (rect.width() < 10 || rect.height() < 10) {
            return false
        }

        return true
    }

    /**
     * 判断节点是否匹配跳过按钮的模式
     */
    private fun matchesSkipPattern(node: AccessibilityNodeInfo): Boolean {
        // 检查文本
        val text = node.text?.toString()?.lowercase() ?: ""
        val contentDesc = node.contentDescription?.toString()?.lowercase() ?: ""
        val viewId = node.viewIdResourceName?.lowercase() ?: ""

        // 检查节点位置和大小 - 跳过按钮通常在右上角且不会太大
        val rect = Rect()
        node.getBoundsInScreen(rect)
        
        // 获取屏幕宽高
        val displayMetrics = resources.displayMetrics
        val screenWidth = displayMetrics.widthPixels
        val screenHeight = displayMetrics.heightPixels
        
        // 跳过按钮通常：
        // 1. 在屏幕右侧 (x > 屏幕宽度 * 0.6)
        // 2. 在屏幕上半部分 (y < 屏幕高度 * 0.4)
        // 3. 不会太大 (宽度和高度都 < 屏幕宽度 * 0.3)
        val isInRightArea = rect.right > screenWidth * 0.6
        val isInTopArea = rect.top < screenHeight * 0.4
        val isSmallEnough = rect.width() < screenWidth * 0.3 && rect.height() < screenHeight * 0.2
        
        if (!isInRightArea || !isInTopArea || !isSmallEnough) {
            return false
        }

        // 检查是否包含跳过关键词（精确匹配）
        for (keyword in skipKeywords) {
            val lowerKeyword = keyword.lowercase()
            if (text == lowerKeyword || text.contains(lowerKeyword) ||
                contentDesc == lowerKeyword || contentDesc.contains(lowerKeyword)) {
                return true
            }
        }
        
        // 检查单字符符号（需要更严格的位置验证）
        for (symbol in skipSymbols) {
            if ((text == symbol || contentDesc == symbol) && 
                rect.right > screenWidth * 0.8 && rect.top < screenHeight * 0.2) {
                return true
            }
        }
        
        // 检查资源ID
        for (resourceId in skipResourceIds) {
            if (viewId.contains(resourceId)) {
                return true
            }
        }

        return false
    }

    /**
     * 执行点击操作
     */
    private fun performClick(node: AccessibilityNodeInfo): Boolean {
        // 先尝试直接点击
        if (node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
            return true
        }

        // 如果直接点击失败,尝试点击父节点
        var parent = node.parent
        while (parent != null) {
            if (parent.isClickable && parent.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
                parent.recycle()
                return true
            }
            val nextParent = parent.parent
            parent.recycle()
            parent = nextParent
        }

        // 如果常规点击都失败,尝试使用手势点击
        return performGestureClick(node)
    }

    /**
     * 使用手势执行点击
     */
    private fun performGestureClick(node: AccessibilityNodeInfo): Boolean {
        val rect = Rect()
        node.getBoundsInScreen(rect)

        if (rect.isEmpty) return false

        val x = (rect.left + rect.right) / 2f
        val y = (rect.top + rect.bottom) / 2f

        val path = Path()
        path.moveTo(x, y)

        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 100))
            .build()

        return dispatchGesture(gesture, null, null)
    }

    override fun onInterrupt() {
        Log.d(TAG, "AdSkipperService interrupted")
    }

    override fun onDestroy() {
        super.onDestroy()
        updateServiceStatus(this, false)
        Log.d(TAG, "AdSkipperService destroyed")
    }

    private fun loadSettings() {
        isServiceEnabled = prefs.getBoolean("service_enabled", true)
    }

    companion object {
        private const val TAG = "AdSkipperService"
        private const val PREF_SERVICE_STATUS = "service_running"

        fun isServiceRunning(context: Context): Boolean {
            val prefs = PreferenceManager.getDefaultSharedPreferences(context)
            return prefs.getBoolean(PREF_SERVICE_STATUS, false)
        }

        fun updateServiceStatus(context: Context, isRunning: Boolean) {
            val prefs = PreferenceManager.getDefaultSharedPreferences(context)
            prefs.edit().putBoolean(PREF_SERVICE_STATUS, isRunning).apply()
        }
    }
}

