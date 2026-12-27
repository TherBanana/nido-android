package org.opennest.nido.runtime.delivery

import android.app.Application
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.opennest.core.api.TerminationCause
import org.opennest.nido.runtime.coordinator.NotificationChannelIds
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [31, 36])
class RestartNoticeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val manager = app.getSystemService(NotificationManager::class.java)

    @Test
    fun `it tells the recorded cause and what was resumed`() {
        manager.createNotificationChannel(
            NotificationChannel(NotificationChannelIds.WARNING, "w", NotificationManager.IMPORTANCE_DEFAULT),
        )
        fun shown(cause: TerminationCause, resumed: Resumption): Pair<String, String> {
            RestartNotice(app, android.R.drawable.ic_dialog_info).show(cause, resumed)
            val notification = shadowOf(manager).allNotifications.single()
            assertEquals(NotificationChannelIds.WARNING, notification.channelId)
            return notification.extras.getString(Notification.EXTRA_TITLE)!! to notification.extras.getString(Notification.EXTRA_TEXT)!!
        }
        val interrupted = "Durante l'interruzione Nido non controllava il seggiolino: verificalo."
        assertEquals("Monitoraggio sperimentale ripreso" to "Nido era stata arrestata. $interrupted", shown(TerminationCause.USER_REQUESTED, Resumption.FULL))
        assertEquals(
            "Monitoraggio sperimentale ripreso, con limitazioni" to "Nido è stata aggiornata. $interrupted",
            shown(TerminationCause.APP_UPDATED, Resumption.LIMITED),
        )
        assertEquals(
            "Alla ripartenza il monitoraggio non è ripreso" to
                "Il telefono è stato riavviato. Il monitoraggio non era operativo. Verifica il seggiolino e apri Nido.",
            shown(TerminationCause.DEVICE_REBOOT, Resumption.NONE),
        )
        assertEquals("Nido si era interrotta. $interrupted", shown(TerminationCause.CRASH, Resumption.FULL).second)
    }
}
