package org.opennest.nido.runtime.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import org.opennest.nido.runtime.coordinator.RecoveryReason

/**
 * Ripartenza dopo il riavvio del telefono o l'aggiornamento di Nido (RFC-005 §8.2). Entrambi gli eventi ammettono l'avvio
 * del servizio `connectedDevice` dal background (§5). `BOOT_COMPLETED` arriva solo dopo il primo sblocco (AND-021) e, da
 * Android 15, anche quando l'app esce da un arresto forzato: non prova che il telefono si sia riavviato.
 */
class RestartReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val reason = when (intent?.action) {
            Intent.ACTION_BOOT_COMPLETED -> RecoveryReason.BOOT_COMPLETED
            Intent.ACTION_MY_PACKAGE_REPLACED -> RecoveryReason.PACKAGE_REPLACED
            else -> return
        }
        val result: PendingResult? = goAsync()
        (context.applicationContext as MonitoringHostProvider).monitoringHost.onRestart(reason) { result?.finish() }
    }
}
