package com.example.data.local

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
import androidx.room.Transaction
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "saved_documents")
data class SavedDocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val docType: String,
    val content: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "completed_scenarios")
data class CompletedScenarioEntity(
    @PrimaryKey val scenarioId: String,
    val bestScore: Int,
    val totalTurns: Int,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "checklist_progress")
data class ChecklistProgressEntity(
    @PrimaryKey val itemKey: String,
    val isChecked: Boolean,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bookmarked_phrases")
data class BookmarkedPhraseEntity(
    @PrimaryKey val phraseId: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "completed_drills")
data class CompletedDrillEntity(
    @PrimaryKey val drillId: String,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "mastered_vocab")
data class MasteredVocabEntity(
    @PrimaryKey val vocabId: String,
    val masteredAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "mastered_sentences")
data class MasteredSentenceEntity(
    @PrimaryKey val sentenceId: String,
    val masteredAt: Long = System.currentTimeMillis()
)

@Dao
interface SiteEngDao {
    // Saved Documents & Notes
    @Query("SELECT * FROM saved_documents ORDER BY updatedAt DESC")
    fun observeSavedDocuments(): Flow<List<SavedDocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDocument(document: SavedDocumentEntity): Long

    @Query("DELETE FROM saved_documents WHERE id = :id")
    suspend fun deleteDocument(id: Long)

    // Completed Roleplay Scenarios
    @Query("SELECT * FROM completed_scenarios ORDER BY completedAt DESC")
    fun observeCompletedScenarios(): Flow<List<CompletedScenarioEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCompletedScenario(scenario: CompletedScenarioEntity)

    // Checklist Progress
    @Query("SELECT * FROM checklist_progress")
    fun observeChecklistProgress(): Flow<List<ChecklistProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChecklistItem(item: ChecklistProgressEntity)

    @Query("DELETE FROM checklist_progress WHERE itemKey LIKE :prefix || '%'")
    suspend fun resetChecklistGroup(prefix: String)

    // Bookmarked Phrases
    @Query("SELECT phraseId FROM bookmarked_phrases ORDER BY savedAt DESC")
    fun observeBookmarkedPhraseIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addBookmark(bookmark: BookmarkedPhraseEntity)

    @Query("DELETE FROM bookmarked_phrases WHERE phraseId = :phraseId")
    suspend fun removeBookmark(phraseId: String)

    // Completed Daily Drills
    @Query("SELECT drillId FROM completed_drills")
    fun observeCompletedDrillIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markDrillCompleted(drill: CompletedDrillEntity)

    // 1-Year Course Mastered Vocabulary
    @Query("SELECT vocabId FROM mastered_vocab")
    fun observeMasteredVocabIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markVocabMastered(item: MasteredVocabEntity)

    @Query("DELETE FROM mastered_vocab WHERE vocabId = :vocabId")
    suspend fun unmarkVocabMastered(vocabId: String)

    // 1-Year Course Mastered Key Site Sentences
    @Query("SELECT sentenceId FROM mastered_sentences")
    fun observeMasteredSentenceIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markSentenceMastered(item: MasteredSentenceEntity)

    @Query("DELETE FROM mastered_sentences WHERE sentenceId = :sentenceId")
    suspend fun unmarkSentenceMastered(sentenceId: String)

    // Snapshot & Atomic Restore Support for Backup/Restore
    @Query("SELECT * FROM saved_documents ORDER BY updatedAt DESC")
    suspend fun getAllSavedDocumentsOnce(): List<SavedDocumentEntity>

    @Query("SELECT * FROM completed_scenarios ORDER BY completedAt DESC")
    suspend fun getAllCompletedScenariosOnce(): List<CompletedScenarioEntity>

    @Query("SELECT * FROM checklist_progress")
    suspend fun getAllChecklistProgressOnce(): List<ChecklistProgressEntity>

    @Query("SELECT * FROM bookmarked_phrases ORDER BY savedAt DESC")
    suspend fun getAllBookmarkedPhrasesOnce(): List<BookmarkedPhraseEntity>

    @Query("SELECT * FROM completed_drills")
    suspend fun getAllCompletedDrillsOnce(): List<CompletedDrillEntity>

    @Query("SELECT * FROM mastered_vocab")
    suspend fun getAllMasteredVocabOnce(): List<MasteredVocabEntity>

    @Query("SELECT * FROM mastered_sentences")
    suspend fun getAllMasteredSentencesOnce(): List<MasteredSentenceEntity>

    @Query("DELETE FROM saved_documents")
    suspend fun clearSavedDocuments()

    @Query("DELETE FROM completed_scenarios")
    suspend fun clearCompletedScenarios()

    @Query("DELETE FROM checklist_progress")
    suspend fun clearChecklistProgress()

    @Query("DELETE FROM bookmarked_phrases")
    suspend fun clearBookmarkedPhrases()

    @Query("DELETE FROM completed_drills")
    suspend fun clearCompletedDrills()

    @Query("DELETE FROM mastered_vocab")
    suspend fun clearMasteredVocab()

    @Query("DELETE FROM mastered_sentences")
    suspend fun clearMasteredSentences()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedDocuments(items: List<SavedDocumentEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletedScenarios(items: List<CompletedScenarioEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChecklistProgress(items: List<ChecklistProgressEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmarkedPhrases(items: List<BookmarkedPhraseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletedDrills(items: List<CompletedDrillEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMasteredVocab(items: List<MasteredVocabEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMasteredSentences(items: List<MasteredSentenceEntity>)

    @Transaction
    suspend fun replaceAllUserData(
        savedDocuments: List<SavedDocumentEntity>,
        completedScenarios: List<CompletedScenarioEntity>,
        checklistProgress: List<ChecklistProgressEntity>,
        bookmarkedPhrases: List<BookmarkedPhraseEntity>,
        completedDrills: List<CompletedDrillEntity>,
        masteredVocab: List<MasteredVocabEntity>,
        masteredSentences: List<MasteredSentenceEntity>
    ) {
        clearSavedDocuments()
        clearCompletedScenarios()
        clearChecklistProgress()
        clearBookmarkedPhrases()
        clearCompletedDrills()
        clearMasteredVocab()
        clearMasteredSentences()
        if (savedDocuments.isNotEmpty()) insertSavedDocuments(savedDocuments)
        if (completedScenarios.isNotEmpty()) insertCompletedScenarios(completedScenarios)
        if (checklistProgress.isNotEmpty()) insertChecklistProgress(checklistProgress)
        if (bookmarkedPhrases.isNotEmpty()) insertBookmarkedPhrases(bookmarkedPhrases)
        if (completedDrills.isNotEmpty()) insertCompletedDrills(completedDrills)
        if (masteredVocab.isNotEmpty()) insertMasteredVocab(masteredVocab)
        if (masteredSentences.isNotEmpty()) insertMasteredSentences(masteredSentences)
    }
}

@Database(
    entities = [
        SavedDocumentEntity::class,
        CompletedScenarioEntity::class,
        ChecklistProgressEntity::class,
        BookmarkedPhraseEntity::class,
        CompletedDrillEntity::class,
        MasteredVocabEntity::class,
        MasteredSentenceEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class SiteEngDatabase : RoomDatabase() {
    abstract fun siteEngDao(): SiteEngDao

    companion object {
        @Volatile
        private var INSTANCE: SiteEngDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `mastered_vocab` (`vocabId` TEXT NOT NULL, `masteredAt` INTEGER NOT NULL, PRIMARY KEY(`vocabId`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `mastered_sentences` (`sentenceId` TEXT NOT NULL, `masteredAt` INTEGER NOT NULL, PRIMARY KEY(`sentenceId`))"
                )
            }
        }

        fun getInstance(context: Context): SiteEngDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SiteEngDatabase::class.java,
                    "siteeng_local.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
