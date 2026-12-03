package app.recentes

import android.accessibilityservice.AccessibilityButtonController
import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

/**
 * Servico de acessibilidade minimo: so registra o botao de acessibilidade da barra de
 * navegacao e abre a tela de apps recentes quando ele e tocado. Nao le a tela.
 */
class RecentesService : AccessibilityService() {

    private var controlador: AccessibilityButtonController? = null

    private val retorno = object : AccessibilityButtonController.AccessibilityButtonCallback() {
        override fun onClicked(controller: AccessibilityButtonController) {
            abrirRecentes()
        }

        override fun onAvailabilityChanged(controller: AccessibilityButtonController, available: Boolean) {
            // nada a fazer
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        controlador = accessibilityButtonController
        controlador?.registerAccessibilityButtonCallback(retorno)
    }

    override fun onUnbind(intent: Intent?): Boolean {
        controlador?.unregisterAccessibilityButtonCallback(retorno)
        controlador = null
        return super.onUnbind(intent)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // nao usamos eventos
    }

    override fun onInterrupt() {
        // nada a fazer
    }

    private fun abrirRecentes() {
        val intent = Intent(this, RecentesActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
    }
}
