package com.example.miapp

import com.example.miapp.data.db.AppointmentDao
import com.example.miapp.data.db.AppointmentItemDao
import com.example.miapp.data.db.AppointmentEntity
import com.example.miapp.data.db.AppointmentItemEntity
import com.example.miapp.data.repo.AppointmentRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import org.mockito.kotlin.*

@OptIn(ExperimentalCoroutinesApi::class)
class AppointmentRepositoryTest {

    @Test
    fun `createWithItems lanza error si hay conflicto de horario`() = runTest {
        val apptDao = mock<AppointmentDao>()
        val itemDao = mock<AppointmentItemDao>()
        val repo = AppointmentRepository(apptDao, itemDao)

        val userId = 7L
        val scheduledAt = 1234567890L
        val items = listOf(1L to 8000, 2L to 12000)

        whenever(apptDao.countConflicts(userId, scheduledAt)).thenReturn(1)

        try {
            repo.createWithItems(
                userId = userId,
                scheduledAt = scheduledAt,
                items = items,
                locationType = "SHOP",
                address = null
            )
            fail("Debió lanzar excepción por conflicto")
        } catch (_: Exception) {
            // OK
        }

        verify(apptDao, never()).insert(any())
        verify(itemDao, never()).insertAll(any())
    }

    @Test
    fun `createWithItems happy path inserta header e items con total correcto`() = runTest {
        val apptDao = mock<AppointmentDao>()
        val itemDao = mock<AppointmentItemDao>()
        val repo = AppointmentRepository(apptDao, itemDao)

        val userId = 2L
        val scheduledAt = 111L
        val items = listOf(10L to 8000, 20L to 12000) // total 20000

        whenever(apptDao.countConflicts(userId, scheduledAt)).thenReturn(0)
        whenever(apptDao.insert(any())).thenReturn(99L) // id generado para la reserva

        val apptId = repo.createWithItems(
            userId = userId,
            scheduledAt = scheduledAt,
            items = items,
            locationType = "SHOP",
            address = null
        )

        assertEquals(99L, apptId)

        // Verifica header insertado con total = 20000
        verify(apptDao).insert(check<AppointmentEntity> {
            assertEquals(userId, it.userId)
            assertEquals(scheduledAt, it.scheduledAt)
            assertEquals(20000, it.price)
            assertEquals("SHOP", it.locationType)
        })

        // Verifica items insertados
        verify(itemDao).insertAll(check<List<AppointmentItemEntity>> {
            assertEquals(2, it.size)
            assertTrue(it.all { row -> row.appointmentId == 99L })
            // precios conservados
            val prices = it.map { row -> row.price }.sorted()
            assertEquals(listOf(8000, 12000), prices)
        })
    }
}