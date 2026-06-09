package com.example.jobportal.db

import android.content.Context
import androidx.room.*

// ─── Entity ───────────────────────────────────────────────────────────────────
/**
 * Demonstrates: Room library to store and fetch data from the database (Cycle-2)
 */
@Entity(tableName = "applications")
data class ApplicationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val jobId: Int,
    val jobTitle: String,
    val company: String,
    val applicantName: String,
    val email: String,
    val phone: String,
    val experience: String,
    val jobMode: String,
    val skills: String,
    val willingToRelocate: Boolean,
    val availableDate: String,
    val appliedAt: Long = System.currentTimeMillis()
)

// ─── DAO ──────────────────────────────────────────────────────────────────────
@Dao
interface ApplicationDao {
    @Insert
    suspend fun insert(application: ApplicationEntity)

    @Query("SELECT * FROM applications ORDER BY appliedAt DESC")
    suspend fun getAll(): List<ApplicationEntity>

    @Query("SELECT COUNT(*) FROM applications WHERE jobId = :jobId")
    suspend fun countByJobId(jobId: Int): Int

    @Delete
    suspend fun delete(application: ApplicationEntity)
}

// ─── Database ─────────────────────────────────────────────────────────────────
@Database(entities = [ApplicationEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun applicationDao(): ApplicationDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "job_portal_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
