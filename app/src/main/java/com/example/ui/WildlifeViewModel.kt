package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class WildlifeViewModel(application: Application) : AndroidViewModel(application) {
    private val TAG = "WildlifeViewModel"
    private val repository: LocalRepository

    // Screen State Coordinators
    private val _selectedTripId = MutableStateFlow<Int?>(null)
    val selectedTripId: StateFlow<Int?> = _selectedTripId.asStateFlow()

    private val _selectedSubmissionId = MutableStateFlow<Int?>(null)
    val selectedSubmissionId: StateFlow<Int?> = _selectedSubmissionId.asStateFlow()

    // Loading & AI Status Flags
    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    private val _aiResult = MutableStateFlow<String?>(null)
    val aiResult: StateFlow<String?> = _aiResult.asStateFlow()

    init {
        val database = WildlifeDatabase.getDatabase(application)
        repository = LocalRepository(database)

        // Seed data in background if empty
        viewModelScope.launch {
            repository.allTrips.first().let { trips ->
                if (trips.isEmpty()) {
                    seedDatabase()
                }
            }
        }
    }

    // Expose flows directly from repository
    val trips: StateFlow<List<Trip>> = repository.allTrips
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val topSocialPhotos: StateFlow<List<PhotoSubmission>> = repository.topSubmissions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allGlobalPhotos: StateFlow<List<PhotoSubmission>> = repository.allSubmissions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Safe dynamic query for current trip detail
    val currentTrip: StateFlow<Trip?> = _selectedTripId
        .flatMapLatest { id ->
            if (id == null) flowOf<Trip?>(null)
            else flow {
                emit(repository.getTripById(id))
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val currentTripTurns: StateFlow<List<TripTurn>> = _selectedTripId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList())
            else repository.getTurnsForTrip(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentTripPhotos: StateFlow<List<PhotoSubmission>> = _selectedTripId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList())
            else repository.getSubmissionsForTrip(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentSelectedSubmission: StateFlow<PhotoSubmission?> = _selectedSubmissionId
        .flatMapLatest { subId ->
            if (subId == null) flowOf(null)
            else allGlobalPhotos.map { list -> list.find { it.id == subId } }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val currentSelectedSubmissionComments: StateFlow<List<SocialComment>> = _selectedSubmissionId
        .flatMapLatest { subId ->
            if (subId == null) flowOf(emptyList())
            else repository.getCommentsForSubmission(subId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Set Navigation Contexts
    fun selectTrip(tripId: Int?) {
        _selectedTripId.value = tripId
        _selectedSubmissionId.value = null // Reset submission context
    }

    fun selectSubmission(submissionId: Int?) {
        _selectedSubmissionId.value = submissionId
    }

    // Business Actions
    fun createTrip(title: String, location: String, date: String, description: String, creator: String) {
        viewModelScope.launch {
            val trip = Trip(
                title = title,
                location = location,
                date = date,
                description = description,
                creatorName = creator,
                coverImage = getRandomCoverAsset()
            )
            val tripId = repository.insertTrip(trip).toInt()

            // Automatically create 3 standard turns for custom trips so photographers have turns!
            val turns = listOf(
                TripTurn(
                    tripId = tripId,
                    turnNumber = 1,
                    timeLabel = "06:00 AM",
                    checkpointName = "Base Camp Trailhead",
                    objective = "Capture bird calls and nesting behaviors in soft morning hues.",
                    leaderName = creator
                ),
                TripTurn(
                    tripId = tripId,
                    turnNumber = 2,
                    timeLabel = "09:30 AM",
                    checkpointName = "River Bend Lagoon",
                    objective = "Spot aquatic, cold-blooded fauna and canopy flight details.",
                    leaderName = creator
                ),
                TripTurn(
                    tripId = tripId,
                    turnNumber = 3,
                    timeLabel = "02:00 PM",
                    checkpointName = "High Ridge Overlook",
                    objective = "Focus on scenic herd crossings and apex raptor wing stretches.",
                    leaderName = creator
                )
            )
            repository.insertTurns(turns)
        }
    }

    fun addTurnToTrip(tripId: Int, timeLabel: String, checkpoint: String, objective: String, leader: String) {
        viewModelScope.launch {
            // Get current max turn number from existing turns
            repository.allTrips.first().find { it.id == tripId }?.let { trip ->
                val turn = TripTurn(
                    tripId = tripId,
                    turnNumber = trip.activeTurn + 1, // incremental
                    timeLabel = timeLabel,
                    checkpointName = checkpoint,
                    objective = objective,
                    leaderName = leader
                )
                repository.insertTurn(turn)
            }
        }
    }

    fun advanceTripTurn(tripId: Int, targetTurn: Int) {
        viewModelScope.launch {
            repository.updateActiveTurn(tripId, targetTurn)
        }
    }

    fun completeTurn(turnId: Int, completed: Boolean) {
        viewModelScope.launch {
            repository.setTurnCompleted(turnId, completed)
        }
    }

    /**
     * Submits a photographer's photo!
     * Triggers Gemini API asynchronously in the background to provide real-time species analysis.
     */
    fun submitPhoto(
        tripId: Int,
        turnNumber: Int,
        photographer: String,
        title: String,
        imagePath: String,
        caption: String,
        speciesTagged: String,
        gear: String,
        shutter: String,
        aperture: String,
        iso: String
    ) {
        viewModelScope.launch {
            _isAnalyzing.value = true
            _aiResult.value = null

            // 1. Store the initial submission with fallback scientific notes while waiting for Gemini
            val initialDetails = "Analyzing species metrics using Gemini AI..."
            val submission = PhotoSubmission(
                tripId = tripId,
                turnNumber = turnNumber,
                photographerName = photographer,
                title = title,
                imagePath = imagePath,
                caption = caption,
                speciesTagged = speciesTagged,
                speciesDetails = initialDetails,
                cameraGear = gear,
                shutterSpeed = shutter,
                aperture = aperture,
                iso = iso
            )
            val subId = repository.insertSubmission(submission).toInt()

            // 2. Query Gemini API for high-level ecological, species identification details
            viewModelScope.launch {
                try {
                    val analysis = GeminiClient.analyzeSighting(
                        species = speciesTagged,
                        caption = caption,
                        gear = gear,
                        cameraSettings = "$shutter, $aperture, ISO $iso"
                    )
                    repository.updateSpeciesDetails(subId, analysis)
                    _aiResult.value = "Gemini Analysis complete!"
                } catch (e: Exception) {
                    Log.e(TAG, "Failed species analysis: ${e.message}")
                } finally {
                    _isAnalyzing.value = false
                }
            }
        }
    }

    fun likeSubmission(id: Int) {
        viewModelScope.launch {
            repository.incrementLikes(id)
        }
    }

    fun addComment(submissionId: Int, author: String, text: String) {
        viewModelScope.launch {
            val comment = SocialComment(
                submissionId = submissionId,
                authorName = author,
                authorAvatar = getAuthorAvatar(author),
                text = text
            )
            repository.insertComment(comment)
        }
    }

    // Helper utilities
    private fun getRandomCoverAsset(): String {
        val assets = listOf("marsh_banner", "alpine_banner", "coastal_banner", "savanna_banner")
        return assets.random()
    }

    private fun getAuthorAvatar(name: String): String {
        val initials = name.split(" ").mapNotNull { it.firstOrNull() }.joinToString("").take(2)
        return initials.uppercase()
    }

    /**
     * Seeds the database with beautiful default data on first launch
     */
    private suspend fun seedDatabase() {
        Log.d(TAG, "Seeding database with premium wildlife photography crew albums...")

        // Seed Trip 1
        val t1Id = repository.insertTrip(
            Trip(
                title = "Everglades Wet Prairie Walk",
                location = "Everglades National Park, FL",
                date = "2026-05-24",
                description = "Dawn hike looking for nesting egrets, American alligators, and rare wetland flora. Quiet steps and long focal lengths highly recommended.",
                creatorName = "Marcus Finch",
                coverImage = "marsh_banner",
                activeTurn = 2
            )
        ).toInt()

        val turns1 = listOf(
            TripTurn(
                tripId = t1Id,
                turnNumber = 1,
                timeLabel = "06:00 AM",
                checkpointName = "Cypress Slough Trail",
                objective = "Catch soft mist rising with early breeding songbirds.",
                leaderName = "Marcus Finch",
                completed = true
            ),
            TripTurn(
                tripId = t1Id,
                turnNumber = 2,
                timeLabel = "08:30 AM",
                checkpointName = "Anhinga Lagoon Boardwalk",
                objective = "Focus on cold-blooded reptiles digesting early morning sun.",
                leaderName = "Sarah Chen",
                completed = false
            ),
            TripTurn(
                tripId = t1Id,
                turnNumber = 3,
                timeLabel = "11:15 AM",
                checkpointName = "Eco Pond Overlook",
                objective = "Waders and high birds taking shelter from peak midday glare.",
                leaderName = "Alex Carter",
                completed = false
            )
        )
        repository.insertTurns(turns1)

        val sub1Id = repository.insertSubmission(
            PhotoSubmission(
                tripId = t1Id,
                turnNumber = 1,
                photographerName = "Marcus Finch",
                title = "Great Egret in Mist",
                imagePath = "egret",
                caption = "Caught this beauty just as the morning dawn fog was rising behind the swamp water. Feather-sharp focus!",
                speciesTagged = "Great Egret (Ardea alba)",
                speciesDetails = "**Taxon Note:** *Ardea alba* (Family Ardeidae)\n\n" +
                        "**Behavior:** Great Egrets hunt with explosive, lightning-fast neck strikes, spearing minnows, frogs, and grasshoppers. They nest colonially in tall tree canopies.\n\n" +
                        "**Photographer's Tip:** Under-expose by -0.3 or -0.7 EV. White plumage is highly prone to blowing out in bright morning light. Focus on the eye and catch the yellow dual-iris.",
                cameraGear = "Sony Alpha 1 + 600mm f/4 GM OSS",
                shutterSpeed = "1/1600s",
                aperture = "f/4.0",
                iso = "400",
                likesCount = 42
            )
        ).toInt()

        repository.insertComment(
            SocialComment(
                submissionId = sub1Id,
                authorName = "Sarah Chen",
                authorAvatar = "SC",
                text = "The soft misty background is simply phenomenal. Cuts out all background noise!"
            )
        )
        repository.insertComment(
            SocialComment(
                submissionId = sub1Id,
                authorName = "Derrick West",
                authorAvatar = "DW",
                text = "Perfect white plumage management. Egrets are so easy to overexpose in high light!"
            )
        )

        val sub2Id = repository.insertSubmission(
            PhotoSubmission(
                tripId = t1Id,
                turnNumber = 2,
                photographerName = "Sarah Chen",
                title = "Boardwalk Basking",
                imagePath = "gator",
                caption = "An 11-foot giant chilling literal inches from our boardwalk railing. Photographers took meticulous turns getting close-ups.",
                speciesTagged = "American Alligator",
                speciesDetails = "**Taxon Note:** *Alligator mississippiensis* (Family Alligatoridae)\n\n" +
                        "**Behavior:** American Alligators are apex freshwater predators, keeping swamp ecosystems balanced. They are ectothermic and regulate body temperature by basking on marsh banks during early daylight.\n\n" +
                        "**Photographer's Tip:** Shoot from a low, safe vantage point (like a boardwalk fence) to capture reflection depth. A telephoto lens (600mm) is ideal. High speed shutter is recommended if they snap water.",
                cameraGear = "Canon EOS R5 + EF 400mm f/2.8L IS USM",
                shutterSpeed = "1/800s",
                aperture = "f/5.6",
                iso = "200",
                likesCount = 31
            )
        ).toInt()

        repository.insertComment(
            SocialComment(
                submissionId = sub2Id,
                authorName = "Marcus Finch",
                authorAvatar = "MF",
                text = "Incredible texture on those scales! Focus is razor sharp on the eye."
            )
        )

        // Seed Trip 2
        val t2Id = repository.insertTrip(
            Trip(
                title = "Teton Cascade Wilderness Walk",
                location = "Grand Teton Range, WY",
                date = "2026-05-22",
                description = "Scenic mountain walk along Jackson Hole wetlands. Target wildlife: Bald eagles nesting, moose foraging, and white-tailed deer ticks.",
                creatorName = "Diana Prince",
                coverImage = "alpine_banner",
                activeTurn = 1
            )
        ).toInt()

        val turns2 = listOf(
            TripTurn(
                tripId = t2Id,
                turnNumber = 1,
                timeLabel = "05:45 AM",
                checkpointName = "Schwabacher Landing",
                objective = "Capture mountain range mirroring with mist-layered river beds.",
                leaderName = "Diana Prince",
                completed = true
            ),
            TripTurn(
                tripId = t2Id,
                turnNumber = 2,
                timeLabel = "08:30 AM",
                checkpointName = "Snake River Oxbow Bend",
                objective = "Trek riverbank willows to spot feeding moose bulls.",
                leaderName = "Derrick West",
                completed = false
            )
        )
        repository.insertTurns(turns2)

        val sub3Id = repository.insertSubmission(
            PhotoSubmission(
                tripId = t2Id,
                turnNumber = 1,
                photographerName = "Diana Prince",
                title = "Creek Majesty",
                imagePath = "eagle",
                caption = "A nesting bald eagle banking at high speed over the mirror marshes. The lighting was pure gold.",
                speciesTagged = "Bald Eagle",
                speciesDetails = "**Taxon Note:** *Haliaeetus leucocephalus* (Family Accipitridae)\n\n" +
                        "**Behavior:** Bald Eagles build the largest tree-nests of any animal. They soar on warm thermal currents, utilizing binocular vision with 4x human resolution to lock onto surface fish.\n\n" +
                        "**Photographer's Tip:** Use shutter priority mode (at least 1/2000s) to freeze high-velocity wing expansions. Frame against blue and white cloud gradients for majestic contrast.",
                cameraGear = "Nikon Z9 + NIKKOR Z 800mm f/6.3 VR S",
                shutterSpeed = "1/2500s",
                aperture = "f/6.3",
                iso = "640",
                likesCount = 57
            )
        ).toInt()

        repository.insertComment(
            SocialComment(
                submissionId = sub3Id,
                authorName = "Marcus Finch",
                authorAvatar = "MF",
                text = "Absolute perfection check! 1/2500s was the right choice. No motion blur whatsoever."
            )
        )
    }
}
