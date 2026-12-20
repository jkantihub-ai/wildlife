package com.example.data

import androidx.room.*
import androidx.annotation.Keep

@Keep
@Entity(tableName = "trips")
data class Trip(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val location: String,
    val date: String,
    val description: String,
    val creatorName: String,
    val coverImage: String, // Pre-defined asset or custom path
    val activeTurn: Int = 1,
    val timestamp: Long = System.currentTimeMillis()
)

@Keep
@Entity(tableName = "trip_turns")
data class TripTurn(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tripId: Int,
    val turnNumber: Int,
    val timeLabel: String,         // e.g. "06:30 AM"
    val checkpointName: String,    // e.g. "Cypress Marsh Lookout"
    val objective: String,         // e.g. "Spot nesting egrets and early activity"
    val leaderName: String,        // Sighting leader/turn router
    val completed: Boolean = false
)

@Keep
@Entity(tableName = "submissions")
data class PhotoSubmission(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tripId: Int,
    val turnNumber: Int,
    val photographerName: String,
    val title: String,
    val imagePath: String,         // Predefined gallery identifier or file path
    val caption: String,
    val speciesTagged: String,     // Tagged species name
    val speciesDetails: String,    // AI-generated taxonomic notes and facts
    val cameraGear: String,        // Camera equipment used
    val shutterSpeed: String,      // e.g., "1/1600s"
    val aperture: String,          // e.g., "f/4"
    val iso: String,               // e.g., "800"
    val likesCount: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

@Keep
@Entity(tableName = "social_comments")
data class SocialComment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val submissionId: Int,
    val authorName: String,
    val authorAvatar: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)
