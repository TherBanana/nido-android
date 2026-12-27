package org.opennest.nido

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.opennest.adapters.simulator.SimulatedDevice
import org.opennest.core.api.DeviceId
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class)
class SimulatorMemoryTest {
    private val context: Application = ApplicationProvider.getApplicationContext()
    private val file = File(context.noBackupFilesDir, "simulator")
    private val id = DeviceId("dev1")
    private val problems = mutableListOf<String>()

    private fun memory() = SimulatorMemory(context, problems::add)

    @Test
    fun `state is kept and the counter only grows`() {
        val memory = memory()
        val (state, first) = memory.start(id)
        assertEquals("mai mosso: il peso non è noto", SimulatedState(loaded = null, inRange = true), state)
        val moved = SimulatedState(loaded = true, inRange = false)
        memory.save(id, moved)
        val (kept, second) = memory().start(id)
        assertEquals(moved, kept)
        assertTrue(second > first)
        assertEquals(SimulatedState(), memory().start(DeviceId("dev2")).first)
        assertEquals(emptyList<String>(), problems)
    }

    /** Un file rovinato non deve impedire l'avvio, né diventare «seduta vuota». */
    @Test
    fun `a damaged file is a sensor never moved`() {
        val damaged = listOf("", "\\uZZZZ", "dev1.loaded=forse\ndev1.inRange=\ndev1.sequence=x") +
            listOf(-1L, 0xFFFF_FFFFL, Long.MAX_VALUE).map { "dev1.sequence=$it" }
        for (text in damaged) {
            file.writeText(text)
            val (state, sequence) = memory().start(id)
            assertEquals(text, SimulatedState(), state)
            val _ = SimulatedDevice(SimulationPolicy.pad, startSequence = sequence) // rifiuta un contatore impossibile
        }
    }

    @Test
    fun `a failed save is reported`() {
        assertTrue(File(file.path + ".tmp").mkdirs())
        memory().save(id, SimulatedState(loaded = true))
        assertEquals(listOf("SimulatorNotSaved(FileNotFoundException)"), problems)
    }
}
