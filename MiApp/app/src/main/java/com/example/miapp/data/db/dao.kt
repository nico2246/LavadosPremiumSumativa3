package com.example.miapp.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow


@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserEntity): Long

    @Update
    suspend fun update(user: UserEntity) // necesario para actualizar password / contacto

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun findByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getById(id: Long): UserEntity?
}


@Dao
interface ServiceDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(items: List<ServiceEntity>)

    @Query("SELECT * FROM services ORDER BY name ASC")
    fun listAll(): Flow<List<ServiceEntity>>

    @Query("SELECT * FROM services WHERE id = :id")
    suspend fun getById(id: Long): ServiceEntity?
}


@Dao
interface AppointmentDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(appt: AppointmentEntity): Long

    @Query("""
        SELECT * FROM appointments
        WHERE userId = :userId
        ORDER BY scheduledAt DESC
    """)
    fun listByUser(userId: Long): Flow<List<AppointmentEntity>>

    @Query("""
        SELECT COUNT(*) FROM appointments
        WHERE userId = :userId
          AND scheduledAt = :scheduledAt
          AND status IN ('PENDING','CONFIRMED')
    """)
    suspend fun countConflicts(userId: Long, scheduledAt: Long): Int

    @Query("""
        UPDATE appointments
        SET status = :newStatus
        WHERE id = :id
    """)
    suspend fun updateStatus(id: Long, newStatus: String): Int
}


@Dao
interface AppointmentItemDao {
    @Insert
    suspend fun insertAll(items: List<AppointmentItemEntity>)

    @Query("SELECT * FROM appointment_items WHERE appointmentId = :appointmentId")
    suspend fun listByAppointment(appointmentId: Long): List<AppointmentItemEntity>
}