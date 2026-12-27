package org.opennest.nido.runtime.delivery

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import org.opennest.core.api.TerminationCause
import org.opennest.nido.runtime.coordinator.NotificationChannelIds

/** Che cosa risultava alla ripartenza. [LIMITED]: servizio attivo, ma con prontezza `DEGRADED`. */
enum class Resumption { FULL, LIMITED, NONE }

/**
 * Avviso di ripresa dopo un'interruzione (AND-016, RFC-005 §12). Descrive ciò che è successo alla ripartenza, non lo stato
 * attuale: quello è nella notifica del servizio e nell'app. Non riguarda un incidente, quindi non passa dall'engine.
 */
class RestartNotice(private val context: Context, private val icon: Int) {
    /** Una sola notifica: l'ultima ripartenza sostituisce la precedente. Se il canale è bloccato lo dice la prontezza. */
    fun show(cause: TerminationCause, resumed: Resumption) {
        val open = context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?.let { PendingIntent.getActivity(context, 0, it, PendingIntent.FLAG_IMMUTABLE) }
        val what = context.getString(
            when (cause) {
                TerminationCause.DEVICE_REBOOT -> R.string.nido_restart_reboot
                TerminationCause.APP_UPDATED -> R.string.nido_restart_update
                TerminationCause.USER_REQUESTED -> R.string.nido_restart_user
                else -> R.string.nido_restart_other
            },
        )
        val body = context.getString(
            if (resumed == Resumption.NONE) R.string.nido_restart_not_resumed else R.string.nido_restart_resumed, what,
        )
        val notification = Notification.Builder(context, NotificationChannelIds.WARNING)
            .setSmallIcon(icon)
            .setContentTitle(
                context.getString(
                    when (resumed) {
                        Resumption.FULL -> R.string.nido_restart_title_resumed
                        Resumption.LIMITED -> R.string.nido_restart_title_limited
                        Resumption.NONE -> R.string.nido_restart_title_not_resumed
                    },
                ),
            )
            .setContentText(body)
            .setStyle(Notification.BigTextStyle().bigText(body))
            .setSubText(context.getString(R.string.nido_alert_experimental))
            .setContentIntent(open)
            .setCategory(Notification.CATEGORY_STATUS)
            .setVisibility(Notification.VISIBILITY_PUBLIC) // nessun dato personale
            .setAutoCancel(true)
            .setShowWhen(true)
            .build()
        context.getSystemService(NotificationManager::class.java).notify(TAG, NOTIFICATION_ID, notification)
    }

    companion object {
        const val TAG: String = "restart"
        const val NOTIFICATION_ID: Int = 3
    }
}
