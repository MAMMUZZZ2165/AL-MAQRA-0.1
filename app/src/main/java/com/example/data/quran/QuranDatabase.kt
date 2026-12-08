package com.example.data.quran

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cached_surahs")
data class CachedSurahEntity(
    @PrimaryKey val number: Int,
    val arabicName: String,
    val englishName: String,
    val englishNameTranslation: String,
    val numberOfAyahs: Int,
    val revelationType: String
)

@Entity(
    tableName = "cached_ayahs",
    primaryKeys = ["surahNumber", "ayahNumber", "translationEdition"]
)
data class CachedAyahEntity(
    val surahNumber: Int,
    val ayahNumber: Int,
    val translationEdition: String,
    val globalNumber: Int,
    val uthmaniText: String,
    val translationText: String,
    val audioUrl: String,
    val juz: Int,
    val page: Int
)

@Entity(tableName = "offline_reading_progress")
data class OfflineReadingProgressEntity(
    @PrimaryKey val userId: String,
    val lastReadSurah: Int = 1,
    val lastReadAyah: Int = 1,
    val lastReadSurahName: String = "Al-Fatihah",
    val todayReadingMinutes: Long = 0L,
    val totalReadingMinutes: Long = 0L,
    val streakDays: Long = 1L,
    val pendingSyncMinutes: Long = 0L,
    val hasUnsyncedChanges: Boolean = false,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "offline_recent_reads")
data class OfflineRecentReadEntity(
    @PrimaryKey val surahNumber: Int,
    val surahName: String,
    val arabicName: String,
    val lastAyahNumber: Int,
    val totalAyahs: Int,
    val lastReadAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "offline_juz_progress")
data class OfflineJuzProgressEntity(
    @PrimaryKey val juzNumber: Int,
    val status: String = "not_started",
    val completionPercent: Long = 0L,
    val memorizedSurahsCount: Long = 0L,
    val teacherNotes: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Dao
interface QuranDao {
    @Query("SELECT * FROM cached_surahs ORDER BY number ASC")
    fun observeSurahs(): Flow<List<CachedSurahEntity>>

    @Query("SELECT COUNT(*) FROM cached_surahs")
    suspend fun getSurahCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSurahs(surahs: List<CachedSurahEntity>)

    @Query(
        "SELECT * FROM cached_ayahs WHERE surahNumber = :surahNumber AND translationEdition = :edition ORDER BY ayahNumber ASC"
    )
    suspend fun getAyahs(surahNumber: Int, edition: String): List<CachedAyahEntity>

    @Query(
        "SELECT * FROM cached_ayahs WHERE surahNumber = :surahNumber AND translationEdition = (SELECT translationEdition FROM cached_ayahs WHERE surahNumber = :surahNumber LIMIT 1) ORDER BY ayahNumber ASC"
    )
    suspend fun getAnyCachedAyahsForSurah(surahNumber: Int): List<CachedAyahEntity>

    @Query("SELECT DISTINCT surahNumber FROM cached_ayahs ORDER BY surahNumber ASC")
    fun observeCachedSurahNumbers(): Flow<List<Int>>

    @Query("SELECT COUNT(*) FROM cached_ayahs")
    fun observeCachedAyahCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAyahs(ayahs: List<CachedAyahEntity>)

    @Query("DELETE FROM cached_ayahs WHERE surahNumber = :surahNumber")
    suspend fun deleteCachedSurahAyahs(surahNumber: Int)

    @Query("DELETE FROM cached_ayahs")
    suspend fun clearAllCachedAyahs()

    // Offline reading progress & recent reads
    @Query("SELECT * FROM offline_reading_progress WHERE userId = :userId LIMIT 1")
    fun observeOfflineProgress(userId: String): Flow<OfflineReadingProgressEntity?>

    @Query("SELECT * FROM offline_reading_progress WHERE userId = :userId LIMIT 1")
    suspend fun getOfflineProgressOnce(userId: String): OfflineReadingProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOfflineProgress(progress: OfflineReadingProgressEntity)

    @Query("SELECT * FROM offline_recent_reads ORDER BY lastReadAtMillis DESC LIMIT 12")
    fun observeRecentReads(): Flow<List<OfflineRecentReadEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecentRead(entry: OfflineRecentReadEntity)

    @Query("SELECT * FROM offline_juz_progress ORDER BY juzNumber ASC")
    fun observeOfflineJuzProgress(): Flow<List<OfflineJuzProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOfflineJuzProgress(items: List<OfflineJuzProgressEntity>)
}

@Database(
    entities = [
        CachedSurahEntity::class,
        CachedAyahEntity::class,
        OfflineReadingProgressEntity::class,
        OfflineRecentReadEntity::class,
        OfflineJuzProgressEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class QuranDatabase : RoomDatabase() {
    abstract fun quranDao(): QuranDao

    companion object {
        @Volatile
        private var INSTANCE: QuranDatabase? = null

        fun getInstance(context: Context): QuranDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    QuranDatabase::class.java,
                    "al_maqra_quran_cache.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
