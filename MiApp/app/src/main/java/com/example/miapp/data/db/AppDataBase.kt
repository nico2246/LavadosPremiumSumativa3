package com.example.miapp.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase


@Database(
    entities = [
        UserEntity::class,
        ServiceEntity::class,
        AppointmentEntity::class,
        AppointmentItemEntity::class
    ],
    version = 4,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun serviceDao(): ServiceDao
    abstract fun appointmentDao(): AppointmentDao
    abstract fun appointmentItemDao(): AppointmentItemDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        // 1 -> 2: passwordHash
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE users ADD COLUMN passwordHash TEXT NOT NULL DEFAULT ''")
            }
        }

        // 2 -> 3: tabla de ítems de reserva
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS appointment_items (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        appointmentId INTEGER NOT NULL,
                        serviceId INTEGER NOT NULL,
                        price INTEGER NOT NULL,
                        FOREIGN KEY(appointmentId) REFERENCES appointments(id) ON DELETE CASCADE,
                        FOREIGN KEY(serviceId) REFERENCES services(id) ON DELETE RESTRICT
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_appointment_items_appointmentId ON appointment_items(appointmentId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_appointment_items_serviceId ON appointment_items(serviceId)")
            }
        }

        // 3 -> 4: address/phone
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE users ADD COLUMN address TEXT")
                db.execSQL("ALTER TABLE users ADD COLUMN phone TEXT")
            }
        }

        fun getInstance(ctx: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    ctx,
                    AppDatabase::class.java,
                    "lavados.db"
                )

                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Seed del catálogo de servicios
                            db.execSQL("""
                                INSERT INTO services (id, name, description, basePrice, durationMin)
                                VALUES
                                (NULL,'Lavado Express','Exterior rápido',8000,40),
                                (NULL,'Lavado Completo','Exterior + Interior',12000,60),
                                (NULL,'Encerado Premium','Protección de pintura',18000,90)
                            """.trimIndent())
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}