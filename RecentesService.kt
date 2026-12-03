package app.recentes

accessibilityservice.AccessibilityService
content.Intent
graphics.PixelFormat
view.Gravity
view.LayoutInflater
view.View
view.WindowManager
widget.Button
widget.LinearLayout
widget.TextView
view.accessibility.AccessibilityEvent
app.usage.UsageStatsManager
content.Context
os.Build

class RecentesService : AccessibilityService() {

    private lateinit var windowManager: WindowManager
    private var floatingView: View? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Opcional: Monitorar eventos se necessário
    }

    override fun onInterrupt() {}

    // Método chamado para exibir o painel de recentes em formato de cards/janelas
    fun mostrarPainelRecentes() {
        if (floatingView != null) return // Evita duplicar janelas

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

        // Ação para fechar a janela ao tocar fora ou no botão de fechar
        val btnFechar = floatingView?.findViewById<Button>(R.id.btnFechar)
        btnFechar?.setOnClickListener {
            removerJanela()
        }

        // Carregar lista de apps recentes usando UsageStatsManager
        carregarAppsRecentes()

        windowManager.addView(floatingView, params)
    }

    private fun carregarAppsRecentes() {
        val usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val endTime = System.currentTimeMillis()
        val beginTime = endTime - 1000 * 60 * 60 * 24 // últimas 24 horas
        
        val stats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY, beginTime, endTime
        )

        // Ordena pelos mais recentemente acessados
        val sortedStats = stats.sortedByDescending { it.lastTimeUsed }.take(5)

        val container = floatingView?.findViewById<LinearLayout>(R.id.containerApps)
        container?.removeAllViews()

        for (stat in sortedStats) {
            val packageName = stat.packageName
            // Cria um card visual simulando a "janela" do app aberto
            val cardView = TextView(this).apply {
                text = "App: $packageName"
                textSize = 16f
                setPadding(32, 32, 32, 32)
                setOnClickListener {
                    val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
                    if (launchIntent != null) {
                        startActivity(launchIntent)
                        removerJanela()
                    }
                }
            }
            container?.addView(cardView)
        }
    }

    private fun removerJanela() {
        if (floatingView != null) {
            windowManager.removeView(floatingView)
            floatingView = null
        }
    }

    override fun onKeyEvent(event: android.view.KeyEvent?): Boolean {
        return super.onKeyEvent(event)
    }
}
