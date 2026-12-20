package com.example.data

import kotlinx.coroutines.flow.Flow

class LocalRepository(private val db: WildlifeDatabase) {
    private val tripDao = db.tripDao()
    private val tripTurnDao = db.tripTurnDao()
    private val submissionDao = db.photoSubmissionDao()
    private val commentDao = db.socialCommentDao()

    // Trips
    val allTrips: Flow<List<Trip>> = tripDao.getAllTrips()

    suspend fun getTripById(id: Int): Trip? = tripDao.getTripById(id)

    suspend fun insertTrip(trip: Trip): Long = tripDao.insertTrip(trip)

    suspend fun updateActiveTurn(tripId: Int, turnNumber: Int) = tripDao.updateActiveTurn(tripId, turnNumber)

    suspend fun deleteTrip(trip: Trip) = tripDao.deleteTrip(trip)

    // Turns
    fun getTurnsForTrip(tripId: Int): Flow<List<TripTurn>> = tripTurnDao.getTurnsForTrip(tripId)

    suspend fun insertTurn(turn: TripTurn) = tripTurnDao.insertTurn(turn)

    suspend fun insertTurns(turns: List<TripTurn>) = tripTurnDao.insertTurns(turns)

    suspend fun setTurnCompleted(turnId: Int, completed: Boolean) = tripTurnDao.setTurnCompleted(turnId, completed)

    // Submissions
    val allSubmissions: Flow<List<PhotoSubmission>> = submissionDao.getAllSubmissions()
    val topSubmissions: Flow<List<PhotoSubmission>> = submissionDao.getTopSubmissions()

    fun getSubmissionsForTrip(tripId: Int): Flow<List<PhotoSubmission>> = submissionDao.getSubmissionsForTrip(tripId)

    fun getSubmissionsForTurn(tripId: Int, turnNumber: Int): Flow<List<PhotoSubmission>> = 
        submissionDao.getSubmissionsForTurn(tripId, turnNumber)

    suspend fun insertSubmission(submission: PhotoSubmission): Long = submissionDao.insertSubmission(submission)

    suspend fun incrementLikes(id: Int) = submissionDao.incrementLikes(id)

    suspend fun updateSpeciesDetails(id: Int, details: String) = submissionDao.updateSpeciesDetails(id, details)

    // Comments
    fun getCommentsForSubmission(submissionId: Int): Flow<List<SocialComment>> = 
        commentDao.getCommentsForSubmission(submissionId)

    suspend fun insertComment(comment: SocialComment) = commentDao.insertComment(comment)
}
