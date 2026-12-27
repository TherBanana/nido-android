package org.opennest.nido

import android.content.Context
import org.opennest.core.api.DeviceId
import org.opennest.nido.runtime.recovery.writeDurably
import java.io.File
import java.io.IOException
import java.io.StringWriter
import java.util.Properties

/**
 * Ciò che un sensore vero conserverebbe mentre il telefono è spento: peso, distanza e contatore. Senza, dopo una ripartenza
 * il sensore finto era sempre vicino e il Core scartava le sue letture come vecchie (`OBSOLETE_SEQUENCE`).
 *
 * Solo per il simulatore: Nido non legge mai da qui lo stato della seduta. Fa I/O: da usare fuori dal main thread.
 */
internal class SimulatorMemory(context: Context, private val diagnostics: (String) -> Unit) {
    private val file = File(context.noBackupFilesDir, "simulator")

    /** File assente o illeggibile: sensore non ancora mosso. */
    private val saved = Properties().apply {
        try {
            file.reader().use(::load)
        } catch (_: IOException) {
            clear()
        } catch (_: IllegalArgumentException) {
            clear()
        }
    }

    /**
     * Stato e contatore iniziale per un nuovo processo. Il contatore salta di un blocco a ogni avvio: così supera quello
     * raggiunto prima senza salvarlo a ogni lettura.
     */
    fun start(id: DeviceId): Pair<SimulatedState, Long> {
        // Un valore impossibile vale come assente: non deve impedire a Nido di partire.
        val previous = saved.getProperty(key(id, "sequence"))?.toLongOrNull()?.takeIf { it in 0..LAST_SEQUENCE } ?: 0
        val sequence = previous + SEQUENCE_BLOCK
        saved.setProperty(key(id, "sequence"), sequence.toString())
        write()
        val state = SimulatedState(
            loaded = saved.getProperty(key(id, "loaded"))?.toBooleanStrictOrNull(),
            inRange = saved.getProperty(key(id, "inRange"))?.toBooleanStrictOrNull() ?: true,
        )
        return state to sequence
    }

    fun save(id: DeviceId, state: SimulatedState) {
        state.loaded?.let { saved.setProperty(key(id, "loaded"), it.toString()) }
        saved.setProperty(key(id, "inRange"), state.inRange.toString())
        write()
    }

    private fun key(id: DeviceId, name: String) = "${id.value}.$name"

    /** Un salvataggio fallito riguarda solo la prossima ripartenza del simulatore. */
    private fun write() {
        try {
            writeDurably(file, StringWriter().also { saved.store(it, null) }.toString())
        } catch (e: IOException) {
            // Il comando vale per questo processo, ma una prova di riavvio partirebbe da uno stato vecchio.
            diagnostics("SimulatorNotSaved(${e.javaClass.simpleName})")
        }
    }

    private companion object {
        /** Più delle letture di un processo (una ogni 5 s per 58 giorni); il protocollo finto ammette oltre 4000 avvii. */
        const val SEQUENCE_BLOCK = 1_000_000L

        /** Oltre, due blocchi non starebbero nei 32 bit del protocollo finto. */
        const val LAST_SEQUENCE = 0xFFFF_FFFFL - 2 * SEQUENCE_BLOCK
    }
}
