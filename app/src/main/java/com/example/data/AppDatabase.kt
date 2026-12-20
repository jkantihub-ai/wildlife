package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TripDao {
    @Query("SELECT * FROM trips ORDER BY date DESC, id DESC")
    fun getAllTrips(): Flow<List<Trip>>

    @Query("SELECT * FROM trips WHERE id = :id LIMIT 1")
    suspend fun getTripById(id: Int): Trip?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrip(trip: Trip): Long

    @Query("UPDATE trips SET activeTurn = :turnNumber WHERE id = :tripId")
    suspend fun updateActiveTurn(tripId: Int, turnNumber: Int)

    @Delete
    suspend fun deleteTrip(trip: Trip)
}

@Dao
interface TripTurnDao {
    @Query("SELECT * FROM trip_turns WHERE tripId = :tripId ORDER BY turnNumber ASC")
    fun getTurnsForTrip(tripId: Int): Flow<List<TripTurn>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTurn(turn: TripTurn)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTurns(turns: List<TripTurn>)

    @Query("UPDATE trip_turns SET completed = :completed WHERE id = :turnId")
    suspend fun setTurnCompleted(turnId: Int, completed: Boolean)
}

@Dao
interface PhotoSubmissionDao {
    @Query("SELECT * FROM submissions WHERE tripId = :tripId ORDER BY timestamp DESC")
    fun getSubmissionsForTrip(tripId: Int): Flow<List<PhotoSubmission>>

    @Query("SELECT * FROM submissions WHERE tripId = :tripId AND turnNumber = :turnNumber ORDER BY timestamp DESC")
    fun getSubmissionsForTurn(tripId: Int, turnNumber: Int): Flow<List<PhotoSubmission>>

    @Query("SELECT * FROM submissions ORDER BY likesCount DESC, timestamp DESC LIMIT 20")
    fun getTopSubmissions(): Flow<List<PhotoSubmission>>

    @Query("SELECT * FROM submissions ORDER BY timestamp DESC")
    fun getAllSubmissions(): Flow<List<PhotoSubmission>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubmission(submission: PhotoSubmission): Long

    @Query("UPDATE submissions SET likesCount = likesCount + 1 WHERE id = :id")
    suspend fun incrementLikes(id: Int)

    @Query("UPDATE submissions SET speciesDetails = :details WHERE id = :id")
    suspend fun updateSpeciesDetails(id: Int, details: String)
}

@Dao
interface SocialCommentDao {
    @Query("SELECT * FROM social_comments WHERE submissionId = :submissionId ORDER BY timestamp ASC")
    fun getCommentsForSubmission(submissionId: Int): Flow<List<SocialComment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: SocialComment)
}

@Database(
    entities = [Trip::class, TripTurn::class, PhotoSubmission::class, SocialComment::class],
    version = 1,
    exportSchema = false
)
abstract class WildlifeDatabase : RoomDatabase() {
    abstract fun tripDao(): TripDao
    abstract fun tripTurnDao(): TripTurnDao
    abstract fun photoSubmissionDao(): PhotoSubmissionDao
    abstract fun socialCommentDao(): SocialCommentDao

    companion object {
        @Volatile
        private var INSTANCE: WildlifeDatabase? = null

        fun getDatabase(context: Context): WildlifeDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WildlifeDatabase::class.java,
                    "wildlife_crew_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
