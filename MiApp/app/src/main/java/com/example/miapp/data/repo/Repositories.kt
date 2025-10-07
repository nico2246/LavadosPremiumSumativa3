package com.example.miapp.data.repo

import com.example.miapp.data.db.*
import kotlinx.coroutines.flow.Flow
import java.security.MessageDigest

/* ===========================
 *  Usuarios
 * =========================== */
class UserRepository(private val dao: UserDao) {

    /** Registro con contraseña (hash SHA-256). */
    suspend fun register(name: String, email: String, rawPassword: String): Long =
        dao.insert(
            UserEntity(
                name = name.trim(),
                email = email.trim(),
                passwordHash = hash(rawPassword)
            )
        )

    /** Solo para pruebas: registro sin contraseña (no usar en prod). */
    suspend fun register(name: String, email: String): Long =
        dao.insert(UserEntity(name = name.trim(), email = email.trim(), passwordHash = ""))

    suspend fun findByEmail(email: String) = dao.findByEmail(email.trim())
    suspend fun getById(id: Long) = dao.getById(id)

    /**
     * Verifica login. Si el usuario tiene passwordHash vacío (legado), fija la nueva en el primer login.
     */
    suspend fun verifyLogin(email: String, rawPassword: String): UserEntity? {
        val user = dao.findByEmail(email.trim()) ?: return null
        val incoming = hash(rawPassword)
        return if (user.passwordHash.isEmpty()) {
            val updated = user.copy(passwordHash = incoming)
            dao.update(updated)
            updated
        } else if (user.passwordHash == incoming) {
            user
        } else {
            null
        }
    }

    /** Actualiza dirección y teléfono (ambos opcionales). */
    suspend fun updateContact(userId: Long, address: String?, phone: String?) {
        val u = dao.getById(userId) ?: error("Usuario no encontrado")
        val adr = address?.trim()?.ifEmpty { null }
        val ph = phone?.trim()?.ifEmpty { null }
        dao.update(u.copy(address = adr, phone = ph))
    }

    /** Cambia contraseña. Si no tenía, permite setear sin old. Devuelve true si se aplicó. */
    suspend fun changePassword(userId: Long, old: String?, new: String): Boolean {
        val u = dao.getById(userId) ?: return false
        require(new.length >= 8) { "La contraseña nueva debe tener al menos 8 caracteres." }
        val newHash = hash(new)
        return if (u.passwordHash.isEmpty()) {
            dao.update(u.copy(passwordHash = newHash))
            true
        } else {
            val ok = (old != null && hash(old) == u.passwordHash)
            if (!ok) return false
            dao.update(u.copy(passwordHash = newHash))
            true
        }
    }

    private fun hash(text: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val bytes = md.digest(text.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}

/* ===========================
 *  Servicios
 * =========================== */
class ServiceRepository(private val dao: ServiceDao) {
    fun listAll(): Flow<List<ServiceEntity>> = dao.listAll()
    suspend fun getById(id: Long) = dao.getById(id)
}

/* ===========================
 *  Reservas (Cabecera + Detalle)
 * =========================== */
class AppointmentRepository(
    private val dao: AppointmentDao,
    private val itemDao: AppointmentItemDao
) {
    /** Crea una reserva con múltiples servicios (items). */
    suspend fun createWithItems(
        userId: Long,
        scheduledAt: Long,
        items: List<Pair<Long, Int>>, // (serviceId, price)
        locationType: String = "SHOP",
        address: String? = null
    ): Long {
        require(items.isNotEmpty()) { "Selecciona al menos un servicio." }

        val total = items.sumOf { it.second }
        // Evita doble reserva de mismo usuario y misma hora
        val conflicts = dao.countConflicts(userId, scheduledAt)
        if (conflicts > 0) error("La fecha/hora ya está ocupada.")

        // 1) Insert cabecera
        val apptId = dao.insert(
            AppointmentEntity(
                userId = userId,
                serviceId = items.first().first, // legacy
                scheduledAt = scheduledAt,
                locationType = locationType,
                address = address,
                price = total
            )
        )

        // 2) Insert detalle
        val toInsert = items.map { (serviceId, price) ->
            AppointmentItemEntity(
                appointmentId = apptId,
                serviceId = serviceId,
                price = price
            )
        }
        itemDao.insertAll(toInsert)

        return apptId
    }

    fun listByUser(userId: Long): Flow<List<AppointmentEntity>> = dao.listByUser(userId)

    /** "Elimina": cambia estado a CANCELED. */
    suspend fun cancel(id: Long) = dao.updateStatus(id, "CANCELED")

    suspend fun complete(id: Long) = dao.updateStatus(id, "COMPLETED")
}

/* ===========================
 *  Repositorio de Ítems (para leer detalle)
 * =========================== */
class AppointmentItemRepository(private val dao: AppointmentItemDao) {
    suspend fun listByAppointment(appointmentId: Long): List<AppointmentItemEntity> =
        dao.listByAppointment(appointmentId)
}