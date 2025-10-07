package com.example.miapp.data.db

import androidx.room.*

/**
 Tabla de usuarios.
 email único
 passwordHash
 address/phone
 */
@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val passwordHash: String = "",
    val address: String? = null,
    val phone: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)


@Entity(
    tableName = "services",
    indices = [Index(value = ["name"], unique = true)]
)
data class ServiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String? = null,
    val basePrice: Int,
    val durationMin: Int
)


@Entity(
    tableName = "appointments",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["serviceId"]),
        Index(value = ["scheduledAt"]),
        Index(value = ["status"]),
        Index(value = ["userId", "scheduledAt"], unique = true)
    ]
)
data class AppointmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val serviceId: Long,               // legacy (no usar para mostrar si ya lees los items)
    val scheduledAt: Long,
    val status: String = "PENDING",    // PENDING | CONFIRMED | COMPLETED | CANCELED
    val locationType: String = "SHOP", // SHOP | HOME
    val address: String? = null,       // requerido si HOME
    val price: Int,                    // total (suma de items)
    val createdAt: Long = System.currentTimeMillis()
)


@Entity(
    tableName = "appointment_items",
    indices = [
        Index(value = ["appointmentId"]),
        Index(value = ["serviceId"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = AppointmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["appointmentId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ServiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["serviceId"],
            onDelete = ForeignKey.RESTRICT
        )
    ]
)
data class AppointmentItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val appointmentId: Long,
    val serviceId: Long,
    val price: Int
)
