package app.recentes

import android.accessibilityservice.AccessibilityService
import android.app.usage.UsageStatsManager
import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class RecentesService : AccessibilityService() {

    private lateinit var windowManager: WindowManager
    private var floatingView: View? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            accessibilityButtonController?.registerAccessibilityButtonCallback(
                object : android.accessibilityservice.AccessibilityButtonController.AccessibilityButtonCallback() {
                    override fun onClicked(controller: android.accessibilityservice.AccessibilityButtonController) {
                        mostrarPainelRecentes()
                    }
                }
            )
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {}

    fun mostrarPainelRecentes() {
        if (floatingView != null) {
            removerJanela()
            return
        }

        val inflater = LayoutInflater.from(this)
        floatingView = inflater.inflate(R.layout.dialog_recentes, null)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )

        params.gravity = Gravity.CENTER

        val btnFechar = floatingView?.findViewById<Button>(R.id.btnFechar)
        btnFechar?.setOnClickListener {
            removerJanela()
        }

        carregarAppsRecentes()
        windowManager.addView(floatingView, params)
    }

    private fun carregarAppsRecentes() {
        val usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val endTime = System.currentTimeMillis()
        val beginTime = endTime - 1000 * 60 * 60 * 24

        val stats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY, beginTime, endTime
        )

        val sortedStats = stats
            .filter { it.packageName != packageName && packageManager.getLaunchIntentForPackage(it.packageName) != null }
            .sortedByDescending { it.lastTimeUsed }
            .distinctBy { it.packageName }
            .take(6)

        val container = floatingView?.findViewById<LinearLayout>(R.id.containerApps)
        container?.removeAllViews()

        for (stat in sortedStats) {
            val pkg = stat.packageName
            val appInfo = packageManager.getApplicationInfo(pkg, 0)
            val appName = packageManager.getApplicationLabel(appInfo).toString()
            val appIcon = packageManager.getApplicationIcon(appInfo)

            val itemRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(24, 24, 24, 24)
                setOnClickListener {
                    val launchIntent = packageManager.getLaunchIntentForPackage(pkg)
                    if (launchIntent != null) {
                        startActivity(launchIntent)
                        removerJanela()
                    }
                }
            }

            val iconView = ImageView(this).apply {
                setImageDrawable(appIcon)
                layoutParams = LinearLayout.LayoutParams(96, 96).apply {
                    marginEnd = 24
                }
            }

            val textView = TextView(this).apply {
                text = appName
                textSize = 16f
                setTextColor(android.graphics.Color.BLACK)
            }

            itemRow.addView(iconView)
            itemRow.addView(textView)
            container?.addView(itemRow)
        }
    }

    private fun removerJanela() {
        if (floatingView != null) {
            windowManager.removeView(floatingView)
            floatingView = null
        }
    }
}package app.recentes

import android.accessibilityservice.AccessibilityService
import android.app.usage.UsageStatsManager
import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class RecentesService : AccessibilityService() {

    private lateinit var windowManager: WindowManager
    private var floatingView: View? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            accessibilityButtonController?.registerAccessibilityButtonCallback(
                object : android.accessibilityservice.AccessibilityButtonController.AccessibilityButtonCallback() {
                    override fun onClicked(controller: android.accessibilityservice.AccessibilityButtonController) {
                        mostrarPainelRecentes()
                    }
                }
            )
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {}

    fun mostrarPainelRecentes() {
        if (floatingView != null) {
            removerJanela()
            return
        }

        val inflater = LayoutInflater.from(this)
        floatingView = inflater.inflate(R.layout.dialog_recentes, null)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )

        params.gravity = Gravity.CENTER

        val btnFechar = floatingView?.findViewById<Button>(R.id.btnFechar)
        btnFechar?.setOnClickListener {
            removerJanela()
        }

        carregarAppsRecentes()
        windowManager.addView(floatingView, params)
    }

    private fun carregarAppsRecentes() {
        val usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val endTime = System.currentTimeMillis()
        val beginTime = endTime - 1000 * 60 * 60 * 24

        val stats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY, beginTime, endTime
        )

        val sortedStats = stats
            .filter { it.packageName != packageName && packageManager.getLaunchIntentForPackage(it.packageName) != null }
            .sortedByDescending { it.lastTimeUsed }
            .distinctBy { it.packageName }
            .take(6)

        val container = floatingView?.findViewById<LinearLayout>(R.id.containerApps)
        container?.removeAllViews()

        for (stat in sortedStats) {
            val pkg = stat.packageName
            val appInfo = packageManager.getApplicationInfo(pkg, 0)
            val appName = packageManager.getApplicationLabel(appInfo).toString()
            val appIcon = packageManager.getApplicationIcon(appInfo)

            val itemRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(24, 24, 24, 24)
                setOnClickListener {
                    val launchIntent = packageManager.getLaunchIntentForPackage(pkg)
                    if (launchIntent != null) {
                        startActivity(launchIntent)
                        removerJanela()
                    }
                }
            }

            val iconView = ImageView(this).apply {
                setImageDrawable(appIcon)
                layoutParams = LinearLayout.LayoutParams(96, 96).apply {
                    marginEnd = 24
                }
            }

            val textView = TextView(this).apply {
                text = appName
                textSize = 16f
                setTextColor(android.graphics.Color.BLACK)
            }

            itemRow.addView(iconView)
            itemRow.addView(textView)
            container?.addView(itemRow)
        }
    }

    private fun removerJanela() {
        if (floatingView != null) {
            windowManager.removeView(floatingView)
            floatingView = null
        }
    }
}
