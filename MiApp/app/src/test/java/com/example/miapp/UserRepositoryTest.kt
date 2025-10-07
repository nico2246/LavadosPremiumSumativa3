package com.example.miapp

import com.example.miapp.data.db.UserDao
import com.example.miapp.data.db.UserEntity
import com.example.miapp.data.repo.UserRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import org.mockito.kotlin.*



class UserRepositoryTest {

    @Test
    fun `verifyLogin fija password para usuario legacy (sin hash)`() = runTest {
        val dao = mock<UserDao>()
        val repo = UserRepository(dao)
        val email = "legacy@demo.com"

        whenever(dao.findByEmail(email)).thenReturn(
            UserEntity(id = 1, name = "Legacy", email = email, passwordHash = "")
        )

        val out = repo.verifyLogin(email, "NuevaClave123")

        assertNotNull(out)
        verify(dao).update(check {
            assertEquals(1, it.id)
            assertTrue(it.passwordHash.isNotEmpty())
        })
    }

    @Test
    fun `changePassword permite setear sin old cuando no tenía password`() = runTest {
        val dao = mock<UserDao>()
        val repo = UserRepository(dao)
        val userId = 10L

        whenever(dao.getById(userId)).thenReturn(
            UserEntity(id = userId, name = "Ana", email = "ana@demo.com", passwordHash = "")
        )

        val ok = repo.changePassword(userId, old = null, new = "Segura1234")

        assertTrue(ok)
        verify(dao).update(check {
            assertEquals(userId, it.id)
            assertTrue(it.passwordHash.isNotEmpty())
        })
    }

    @Test
    fun `updateContact normaliza blancos a null`() = runTest {
        val dao = mock<UserDao>()
        val repo = UserRepository(dao)
        val userId = 20L

        whenever(dao.getById(userId)).thenReturn(
            UserEntity(id = userId, name = "Caro", email = "c@d.com", passwordHash = "x")
        )

        repo.updateContact(userId, address = "   ", phone = "")

        verify(dao).update(check {
            assertNull(it.address)
            assertNull(it.phone)
        })
    }
}