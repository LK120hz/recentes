package app.recentes

import android.Manifest
import android.app.Activity
import android.app.ActivityManager
import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.os.Process
import android.provider.Settings
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

/**
 * Tela simples de apps recentes. Lista os ultimos apps que foram para o primeiro plano
 * (via acesso de uso) e abre o que for tocado. Sem bibliotecas externas.
 */
class RecentesActivity : Activity() {

    private class Item(
        val pacote: String,
        val nome: CharSequence,
        val icone: Drawable,
        val intent: Intent
    )

    private var itens: List<Item> = emptyList()

    private lateinit var grade: GridLayout
    private lateinit var aviso: TextView
    private lateinit var botaoPermissao: Button
    private lateinit var botaoLimpar: Button

    private val match = ViewGroup.LayoutParams.MATCH_PARENT
    private val wrap = ViewGroup.LayoutParams.WRAP_CONTENT

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setBackgroundDrawable(ColorDrawable(0x99000000.toInt()))
        setContentView(montarTela())
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        atualizar()
    }

    // ---------------------------------------------------------------- interface

    private fun montarTela(): View {
        val raiz = FrameLayout(this)
        raiz.setOnClickListener { finish() }

        val painel = LinearLayout(this)
        painel.orientation = LinearLayout.VERTICAL
        painel.setPadding(dp(16), dp(16), dp(16), dp(16))
        painel.isClickable = true
        val raio = dp(20).toFloat()
        val fundo = GradientDrawable()
        fundo.setColor(0xFF202124.toInt())
        fundo.cornerRadii = floatArrayOf(raio, raio, raio, raio, 0f, 0f, 0f, 0f)
        painel.background = fundo

        val topo = LinearLayout(this)
        topo.orientation = LinearLayout.HORIZONTAL
        topo.gravity = Gravity.CENTER_VERTICAL

        val titulo = TextView(this)
        titulo.text = getString(R.string.titulo)
        titulo.setTextColor(Color.WHITE)
        titulo.textSize = 16f
        topo.addView(titulo, LinearLayout.LayoutParams(0, wrap, 1f))

        botaoLimpar = Button(this)
        botaoLimpar.text = getString(R.string.limpar)
        botaoLimpar.setOnClickListener { limpar() }
        topo.addView(botaoLimpar, LinearLayout.LayoutParams(wrap, wrap))
        painel.addView(topo, LinearLayout.LayoutParams(match, wrap))

        aviso = TextView(this)
        aviso.setTextColor(0xFFCCCCCC.toInt())
        aviso.setPadding(0, dp(12), 0, dp(12))
        aviso.visibility = View.GONE
        painel.addView(aviso, LinearLayout.LayoutParams(match, wrap))

        botaoPermissao = Button(this)
        botaoPermissao.text = getString(R.string.dar_permissao)
        botaoPermissao.visibility = View.GONE
        botaoPermissao.setOnClickListener {
            startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
            finish()
        }
        painel.addView(botaoPermissao, LinearLayout.LayoutParams(wrap, wrap))

        grade = GridLayout(this)
        grade.columnCount = COLUNAS
        painel.addView(grade, LinearLayout.LayoutParams(match, wrap))

        raiz.addView(painel, FrameLayout.LayoutParams(match, wrap, Gravity.BOTTOM))
        return raiz
    }

    private fun celula(item: Item): View {
        val c = LinearLayout(this)
        c.orientation = LinearLayout.VERTICAL
        c.gravity = Gravity.CENTER_HORIZONTAL
        c.setPadding(dp(4), dp(8), dp(4), dp(8))
        c.setOnClickListener { abrir(item) }

        val img = ImageView(this)
        img.setImageDrawable(item.icone)
        c.addView(img, LinearLayout.LayoutParams(dp(48), dp(48)))

        val txt = TextView(this)
        txt.text = item.nome
        txt.setTextColor(Color.WHITE)
        txt.textSize = 11f
        txt.maxLines = 1
        txt.ellipsize = TextUtils.TruncateAt.END
        txt.gravity = Gravity.CENTER
        c.addView(txt, LinearLayout.LayoutParams(match, wrap))

        val lp = GridLayout.LayoutParams(
            GridLayout.spec(GridLayout.UNDEFINED),
            GridLayout.spec(GridLayout.UNDEFINED, 1f)
        )
        lp.width = 0
        c.layoutParams = lp
        return c
    }

    // ---------------------------------------------------------------- logica

    private fun atualizar() {
        grade.removeAllViews()

        if (!temAcessoDeUso()) {
            aviso.text = getString(R.string.sem_permissao)
            aviso.visibility = View.VISIBLE
            botaoPermissao.visibility = View.VISIBLE
            botaoLimpar.visibility = View.GONE
            return
        }

        botaoPermissao.visibility = View.GONE
        botaoLimpar.visibility = View.VISIBLE

        itens = carregar()
        if (itens.isEmpty()) {
            aviso.text = getString(R.string.vazio)
            aviso.visibility = View.VISIBLE
            return
        }
        aviso.visibility = View.GONE
        for (item in itens) grade.addView(celula(item))
    }

    @Suppress("DEPRECATION")
    private fun temAcessoDeUso(): Boolean {
        val ops = getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val modo = if (Build.VERSION.SDK_INT >= 29) {
            ops.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), packageName)
        } else {
            ops.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), packageName)
        }
        if (modo == AppOpsManager.MODE_DEFAULT) {
            return checkCallingOrSelfPermission(Manifest.permission.PACKAGE_USAGE_STATS) ==
                PackageManager.PERMISSION_GRANTED
        }
        return modo == AppOpsManager.MODE_ALLOWED
    }

    private fun carregar(): List<Item> {
        val usm = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val agora = System.currentTimeMillis()
        val eventos = usm.queryEvents(agora - JANELA_MS, agora)

        val ultimo = HashMap<String, Long>()
        val e = UsageEvents.Event()
        while (eventos.hasNextEvent()) {
            eventos.getNextEvent(e)
            if (e.eventType == PRIMEIRO_PLANO) {
                val pkg = e.packageName ?: continue
                ultimo[pkg] = e.timeStamp
            }
        }

        val pm = packageManager
        val ignorar = HashSet<String>()
        ignorar.add(packageName)
        ignorar.add("com.android.systemui")
        val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        for (ri in pm.queryIntentActivities(home, 0)) ignorar.add(ri.activityInfo.packageName)

        val ordenados = ultimo.entries.sortedByDescending { it.value }
        val lista = ArrayList<Item>()
        for (entrada in ordenados) {
            val pkg = entrada.key
            if (pkg in ignorar) continue
            val intent = pm.getLaunchIntentForPackage(pkg) ?: continue
            try {
                val ai = pm.getApplicationInfo(pkg, 0)
                lista.add(Item(pkg, pm.getApplicationLabel(ai), pm.getApplicationIcon(ai), intent))
            } catch (ex: PackageManager.NameNotFoundException) {
                continue
            }
            if (lista.size >= MAXIMO) break
        }
        return lista
    }

    private fun abrir(item: Item) {
        try {
            startActivity(Intent(item.intent).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (ex: Exception) {
            Toast.makeText(this, R.string.erro_abrir, Toast.LENGTH_SHORT).show()
        }
        finish()
    }

    private fun limpar() {
        val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        for (item in itens) am.killBackgroundProcesses(item.pacote)
        finish()
    }

    private companion object {
        const val COLUNAS = 4
        const val MAXIMO = 12
        const val JANELA_MS = 12L * 60L * 60L * 1000L // ultimas 12 horas
        const val PRIMEIRO_PLANO = 1 // UsageEvents.Event.ACTIVITY_RESUMED / MOVE_TO_FOREGROUND
    }
}
