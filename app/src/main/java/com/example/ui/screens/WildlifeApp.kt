package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.WildlifeViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WildlifeApp(
    viewModel: WildlifeViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var currentTab by remember { mutableStateOf("trips") }

    // Live Room Streams
    val tripsList by viewModel.trips.collectAsStateWithLifecycle()
    val globalPhotos by viewModel.allGlobalPhotos.collectAsStateWithLifecycle()
    val topSocialPhotos by viewModel.topSocialPhotos.collectAsStateWithLifecycle()

    val selectedTripId by viewModel.selectedTripId.collectAsStateWithLifecycle()
    val currentTripDetail by viewModel.currentTrip.collectAsStateWithLifecycle()
    val currentTripTurns by viewModel.currentTripTurns.collectAsStateWithLifecycle()
    val currentTripPhotos by viewModel.currentTripPhotos.collectAsStateWithLifecycle()

    val selectedSubmissionId by viewModel.selectedSubmissionId.collectAsStateWithLifecycle()
    val currentSubmissionDetail by viewModel.currentSelectedSubmission.collectAsStateWithLifecycle()
    val currentSubmissionComments by viewModel.currentSelectedSubmissionComments.collectAsStateWithLifecycle()

    // Dialog state controllers
    var showCreateTripDialog by remember { mutableStateOf(false) }
    var showSubmitSightingDialog by remember { mutableStateOf(false) }

    // Loading overlay
    val isAnalyzing by viewModel.isAnalyzing.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("app_root_scaffold"),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (selectedTripId == null && selectedSubmissionId == null) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    NavigationBarItem(
                        selected = currentTab == "trips",
                        onClick = { currentTab = "trips" },
                        icon = { Icon(Icons.Default.Landscape, contentDescription = "Trips") },
                        label = { Text("Wild Walks") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SageGreen,
                            indicatorColor = DeepForestGreen.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.testTag("bottom_tab_trips")
                    )

                    NavigationBarItem(
                        selected = currentTab == "showcase",
                        onClick = { currentTab = "showcase" },
                        icon = { Icon(Icons.Default.PhotoLibrary, contentDescription = "Showcase") },
                        label = { Text("Crew Showcase") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SageGreen,
                            indicatorColor = DeepForestGreen.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.testTag("bottom_tab_showcase")
                    )

                    NavigationBarItem(
                        selected = currentTab == "spotter",
                        onClick = { currentTab = "spotter" },
                        icon = { Icon(Icons.Default.Biotech, contentDescription = "Spotter") },
                        label = { Text("AI Spotter") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SageGreen,
                            indicatorColor = DeepForestGreen.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.testTag("bottom_tab_spotter")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Main Route Hierarchy
            AnimatedContent(
                targetState = Triple(selectedTripId, selectedSubmissionId, currentTab),
                transitionSpec = {
                    fadeIn(animationSpec = spring()) togetherWith fadeOut(animationSpec = spring())
                },
                label = "ScreenTransitions"
            ) { stateTriple ->
                val (tripId, submissionId, tab) = stateTriple

                when {
                    submissionId != null -> {
                        // 1. Photo Submission Details Screen
                        SubmissionDetailScreen(
                            submission = currentSubmissionDetail,
                            comments = currentSubmissionComments,
                            onBack = { viewModel.selectSubmission(null) },
                            onLike = { viewModel.likeSubmission(submissionId) },
                            onAddComment = { author, comment ->
                                viewModel.addComment(submissionId, author, comment)
                            }
                        )
                    }
                    tripId != null -> {
                        // 2. Trip/Walkboard details page
                        TripDetailScreen(
                            trip = currentTripDetail,
                            turns = currentTripTurns,
                            photos = currentTripPhotos,
                            onBack = { viewModel.selectTrip(null) },
                            onAdvanceTurn = { tid, target -> viewModel.advanceTripTurn(tid, target) },
                            onCompleteTurn = { turnId, comp -> viewModel.completeTurn(turnId, comp) },
                            onSubmitSightingClick = { showSubmitSightingDialog = true },
                            onPhotoClick = { subId -> viewModel.selectSubmission(subId) }
                        )
                    }
                    else -> {
                        // 3. Tab screens
                        when (tab) {
                            "trips" -> TripsTab(
                                trips = tripsList,
                                onCreateTripClick = { showCreateTripDialog = true },
                                onTripClick = { tid -> viewModel.selectTrip(tid) }
                            )
                            "showcase" -> ShowcaseTab(
                                photos = globalPhotos,
                                onPhotoClick = { subId -> viewModel.selectSubmission(subId) }
                            )
                            "spotter" -> AiSpotterTab(
                                photos = globalPhotos,
                                onPhotoClick = { subId -> viewModel.selectSubmission(subId) }
                            )
                        }
                    }
                }
            }

            // Global species tagging / analyzing overlay indicator
            if (isAnalyzing) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.65f))
                        .clickable(enabled = false) {},
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CharcoalSlate),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.padding(32.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CircularProgressIndicator(color = SageGreen)
                            Text(
                                text = "Gemini Species Classifier",
                                color = SoftCream,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                text = "Analyzing submission photo, cross-referencing camera tags, and compiling biological taxonomic field notes...",
                                color = SoftCream.copy(alpha = 0.7f),
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }

    // CREATE TRIP DIALOG
    if (showCreateTripDialog) {
        CreateTripDialog(
            onDismiss = { showCreateTripDialog = false },
            onConfirm = { title, loc, desc, initiator, dateText ->
                viewModel.createTrip(title, loc, dateText, desc, initiator)
                showCreateTripDialog = false
                Toast.makeText(context, "New Wildlife Walk created with 3 turns!", Toast.LENGTH_LONG).show()
            }
        )
    }

    // SUBMIT PHOTO SIGHTING DIALOG
    if (showSubmitSightingDialog && currentTripDetail != null) {
        SubmitSightingDialog(
            activeTurn = currentTripDetail?.activeTurn ?: 1,
            onDismiss = { showSubmitSightingDialog = false },
            onConfirm = { sTitle, sCategory, sPhotographer, sCaption, sGear, sShutter, sAperture, sIso ->
                viewModel.submitPhoto(
                    tripId = currentTripDetail!!.id,
                    turnNumber = currentTripDetail!!.activeTurn,
                    photographer = sPhotographer,
                    title = sTitle,
                    imagePath = sCategory.lowercase(),
                    caption = sCaption,
                    speciesTagged = sCategory,
                    gear = sGear,
                    shutter = sShutter,
                    aperture = sAperture,
                    iso = sIso
                )
                showSubmitSightingDialog = false
                Toast.makeText(context, "Sighting logged into turn ${currentTripDetail!!.activeTurn}! Querying Gemini...", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

// ======================== SCREEN SUBCOMPONS ========================

@Composable
fun TripsTab(
    trips: List<Trip>,
    onCreateTripClick: () -> Unit,
    onTripClick: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Photographer Walks",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Browse or start collaborative crew walks",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    fontSize = 12.sp
                )
            }

            Button(
                onClick = onCreateTripClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SageGreen,
                    contentColor = PureObsidian
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("create_trip_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create Trip", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Start Walk", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (trips.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Terrain,
                        contentDescription = "No Walks",
                        tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        text = "No Expedition Albums active.",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Click 'Start Walk' above to initialize a crew.",
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(trips) { trip ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onTripClick(trip.id) }
                            .testTag("trip_item_${trip.id}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column {
                            // Atmospheric header
                            TripBannerGenerator(bannerType = trip.coverImage)

                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = SunsetAmber,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = trip.location,
                                            color = SunsetAmber,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }

                                    Text(
                                        text = trip.date,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = trip.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = trip.description,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                // Footer Status tags
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .background(SageGreen.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "Turn ${trip.activeTurn} Active",
                                                color = SageGreen,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Box(
                                            modifier = Modifier
                                                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.1f), RoundedCornerShape(6.dp))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "Initiator: ${trip.creatorName}",
                                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                                fontSize = 11.sp
                                            )
                                        }
                                    }

                                    Icon(
                                        imageVector = Icons.Default.DoubleArrow,
                                        contentDescription = "Open Album Walkboard",
                                        tint = SageGreen,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ShowcaseTab(
    photos: List<PhotoSubmission>,
    onPhotoClick: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = "Showcase Stream",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Social photography stream submitted by crew members",
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (photos.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No sightings photographs uploaded yet.", color = SoftCream.copy(alpha = 0.5f))
            }
        } else {
            LazyHorizontalGridOrVertical(photos = photos, onPhotoClick = onPhotoClick)
        }
    }
}

@Composable
fun LazyHorizontalGridOrVertical(
    photos: List<PhotoSubmission>,
    onPhotoClick: (Int) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 160.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(photos) { photo ->
            Card(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onPhotoClick(photo.id) }
                    .testTag("submission_photo_item_${photo.id}"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Column {
                    // Custom procedural photo canvas
                    WildlifePhotoViewer(species = photo.speciesTagged, modifier = Modifier.height(130.dp))

                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = photo.speciesTagged,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = SunsetAmber,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = "Likes",
                                    tint = ErrantRed,
                                    modifier = Modifier.size(10.dp)
                                )
                                Text(
                                    text = photo.likesCount.toString(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = photo.title,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        Text(
                            text = "by ${photo.photographerName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            maxLines = 1,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AiSpotterTab(
    photos: List<PhotoSubmission>,
    onPhotoClick: (Int) -> Unit
) {
    // Group photos uniquely by species
    val groupedSpecies = remember(photos) {
        photos.groupBy { it.speciesTagged.split("(").first().trim() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = "Crew AI Taxon Logger",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onBackground
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = SunsetAmber, modifier = Modifier.size(14.dp))
                Text(
                    text = "Consolidating spotted ecosystems with taxonomic tracking",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (groupedSpecies.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No species logged yet. Log sightings into active turns!", color = SoftCream.copy(alpha = 0.5f))
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                groupedSpecies.forEach { (speciesName, sightings) ->
                    val sample = sightings.first()
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = speciesName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = SageGreen
                                        )
                                        Text(
                                            text = "Sightings on Walks: ${sightings.size}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .background(SunsetAmber.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "Active Record",
                                            color = SunsetAmber,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Render beautiful scientific taxonomy field note from Gemini
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color.Black.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = sample.speciesDetails,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                                        lineHeight = 15.sp
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = "Captures by crew:",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    sightings.forEach { sigh ->
                                        Box(
                                            modifier = Modifier
                                                .size(54.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { onPhotoClick(sigh.id) }
                                        ) {
                                            WildlifePhotoViewer(species = sigh.speciesTagged)
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(Color.Black.copy(alpha = 0.2f)),
                                                contentAlignment = Alignment.BottomCenter
                                            ) {
                                                Text(
                                                    text = sigh.photographerName.split(" ").first(),
                                                    color = Color.White,
                                                    fontSize = 8.sp,
                                                    maxLines = 1,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(bottom = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ======================== DETAIL SCREENS ========================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubmissionDetailScreen(
    submission: PhotoSubmission?,
    comments: List<SocialComment>,
    onBack: () -> Unit,
    onLike: () -> Unit,
    onAddComment: (String, String) -> Unit
) {
    if (submission == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val context = LocalContext.current
    var authorInput by remember { mutableStateOf("") }
    var textInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surface, CircleShape)
                        .testTag("detail_back_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = SageGreen)
                }

                Column {
                    Text(
                        text = "Sighting Profile",
                        fontWeight = FontWeight.Black,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Trip turn photos list and enthusiast share space",
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Beautiful Card Wrapper
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    WildlifePhotoViewer(species = submission.speciesTagged, modifier = Modifier.height(220.dp))

                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = submission.speciesTagged,
                                color = SunsetAmber,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )

                            // Quick share copy
                            IconButton(onClick = {
                                Toast.makeText(context, "Sighting link copied! Shared with enthusiasts.", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Default.Share, contentDescription = "Share", tint = SageGreen, modifier = Modifier.size(18.dp))
                            }
                        }

                        Text(
                            text = submission.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "\"${submission.caption}\"",
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Camera Specs flow tag
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Camera, contentDescription = "Gear", tint = SageGreen, modifier = Modifier.size(16.dp))
                            Text(
                                text = submission.cameraGear,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = SageGreen
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // EXIF Tags row
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ExifTag(label = "Shutter", value = submission.shutterSpeed)
                            ExifTag(label = "Aperture", value = submission.aperture)
                            ExifTag(label = "ISO", value = submission.iso)
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(8.dp))

                        // Dynamic social liking mechanism
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = onLike,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ErrantRed.copy(alpha = 0.15f),
                                    contentColor = ErrantRed
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("action_like_button")
                            ) {
                                Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("${submission.likesCount} Enthusiasts Liked", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }

        // TAXON NOTE FROM GEMINI
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI Action",
                            tint = SunsetAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "GEMINI SCIENCE FIELD NOTES",
                            color = SunsetAmber,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = submission.speciesDetails,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        fontFamily = FontFamily.SansSerif
                    )
                }
            }
        }

        // SOCIAL DISCUSSION SEGMENT
        item {
            Text(
                text = "Ecosystem Comments (${comments.size})",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (comments.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Be the first scientist/enthusiast to comment!",
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(comments) { comment ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(SageGreen, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = comment.authorAvatar,
                            color = PureObsidian,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(CharcoalSlate.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = comment.authorName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = SunsetAmber
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = comment.text,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }
        }

        // COMMENT ADD BLOCK
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Add Enthusiast Feedback", fontWeight = FontWeight.Bold, fontSize = 13.sp)

                    OutlinedTextField(
                        value = authorInput,
                        onValueChange = { authorInput = it },
                        label = { Text("Photographer Handle / Name") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("comment_author_input"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = textInput,
                        onValueChange = { textInput = it },
                        label = { Text("What do you think of this capture?") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("comment_text_input"),
                        maxLines = 3
                    )

                    Button(
                        onClick = {
                            if (authorInput.isNotBlank() && textInput.isNotBlank()) {
                                onAddComment(authorInput, textInput)
                                authorInput = ""
                                textInput = ""
                                Toast.makeText(context, "Feedback registered!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SageGreen, contentColor = PureObsidian),
                        modifier = Modifier
                            .align(Alignment.End)
                            .testTag("submit_comment_btn")
                    ) {
                        Text("Post comment", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun TripDetailScreen(
    trip: Trip?,
    turns: List<TripTurn>,
    photos: List<PhotoSubmission>,
    onBack: () -> Unit,
    onAdvanceTurn: (Int, Int) -> Unit,
    onCompleteTurn: (Int, Boolean) -> Unit,
    onSubmitSightingClick: () -> Unit,
    onPhotoClick: (Int) -> Unit
) {
    if (trip == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Navigation Header
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surface, CircleShape)
                        .testTag("trip_back_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = SageGreen)
                }

                Column {
                    Text(
                        text = "Trip Album Walkboard",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${trip.location} • ${trip.date}",
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Cover Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    TripBannerGenerator(bannerType = trip.coverImage)

                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Hiking, contentDescription = null, tint = SunsetAmber, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Initiated by ${trip.creatorName}",
                                fontWeight = FontWeight.Bold,
                                color = SunsetAmber,
                                fontSize = 12.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = trip.title,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = trip.description,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        // TURNS CHRONOLOGY TRACKER
        item {
            Text(
                text = "Chronological Expedition Turns",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(turns) { turn ->
            val isActive = turn.turnNumber == trip.activeTurn
            val colorBorder = if (isActive) SageGreen else Color.Transparent

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isActive) DeepForestGreen.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("turn_card_${turn.turnNumber}")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(
                                        if (isActive) SageGreen else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = turn.turnNumber.toString(),
                                    color = if (isActive) PureObsidian else MaterialTheme.colorScheme.onBackground,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Column {
                                Text(
                                    text = turn.checkpointName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "Scheduled Time: ${turn.timeLabel} • Guide: ${turn.leaderName}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                                )
                            }
                        }

                        // Sighting state badges
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (turn.completed) {
                                Box(
                                    modifier = Modifier
                                        .background(SageGreen.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("Done", color = SageGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            if (isActive) {
                                Box(
                                    modifier = Modifier
                                        .background(SunsetAmber.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("ACTIVE NOW", color = SunsetAmber, fontSize = 10.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Objective: ${turn.objective}",
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Crew controls for Turn advancement
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (!turn.completed) {
                                TextButton(
                                    onClick = { onCompleteTurn(turn.id, true) },
                                    colors = ButtonDefaults.textButtonColors(contentColor = SageGreen)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Complete", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                TextButton(
                                    onClick = { onCompleteTurn(turn.id, false) },
                                    colors = ButtonDefaults.textButtonColors(contentColor = ErrantRed)
                                ) {
                                    Text("Reopen Turn", fontSize = 11.sp)
                                }
                            }
                        }

                        if (!isActive && !turn.completed && turn.turnNumber > trip.activeTurn) {
                            Button(
                                onClick = { onAdvanceTurn(trip.id, turn.turnNumber) },
                                colors = ButtonDefaults.buttonColors(containerColor = SageGreen, contentColor = PureObsidian),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                            ) {
                                Text("Shift to Turn ${turn.turnNumber}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // PHOTO UPLOAD SUBMISSIONS UNDER THIS TRIP
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Expedition Submissions (${photos.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Button(
                    onClick = onSubmitSightingClick,
                    colors = ButtonDefaults.buttonColors(containerColor = SunsetAmber, contentColor = PureObsidian),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("sighting_submit_trigger_btn")
                ) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Log Sighting", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }

        if (photos.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No photographs submitted for this walk yet.",
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            item {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 400.dp)
                ) {
                    items(photos) { ph ->
                        Card(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onPhotoClick(ph.id) },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column {
                                WildlifePhotoViewer(species = ph.speciesTagged, modifier = Modifier.height(100.dp))
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(
                                        text = ph.speciesTagged,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = SunsetAmber,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = ph.title,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "by ${ph.photographerName} • Turn ${ph.turnNumber}",
                                        fontSize = 9.sp,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExifTag(label: String, value: String) {
    Box(
        modifier = Modifier
            .background(DarkGreySurface, RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = "$label: $value",
            color = SoftCream.copy(alpha = 0.8f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

// ======================== MODAL DIALOGS ========================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTripDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var initiator by remember { mutableStateOf("") }
    var dateVal by remember { mutableStateOf("2026-05-24") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Start Crew Wildlife Walk", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Walk Title (e.g., Birding Dawn Hike)") },
                    modifier = Modifier.fillMaxWidth().testTag("dialog_trip_title"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Ecosystem / Location") },
                    modifier = Modifier.fillMaxWidth().testTag("dialog_trip_location"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Walk Goals & Target Fauna Description") },
                    modifier = Modifier.fillMaxWidth().testTag("dialog_trip_desc"),
                    maxLines = 3
                )

                OutlinedTextField(
                    value = initiator,
                    onValueChange = { initiator = it },
                    label = { Text("Crew Lead Sighting Dispatcher") },
                    modifier = Modifier.fillMaxWidth().testTag("dialog_trip_initiator"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = dateVal,
                    onValueChange = { dateVal = it },
                    label = { Text("Date (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth().testTag("dialog_trip_date"),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && location.isNotBlank() && initiator.isNotBlank()) {
                        onConfirm(title, location, description, initiator, dateVal)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SageGreen, contentColor = PureObsidian),
                modifier = Modifier.testTag("dialog_trip_confirm_btn")
            ) {
                Text("Launch Walk", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubmitSightingDialog(
    activeTurn: Int,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var photographer by remember { mutableStateOf("") }
    var caption by remember { mutableStateOf("") }
    
    // Choose species category
    val speciesOptions = listOf(
        "Great Egret",
        "American Alligator",
        "Peninsula Cooter",
        "Bald Eagle",
        "White-Tailed Deer",
        "Belted Kingfisher"
    )
    var selectedSpecies by remember { mutableStateOf(speciesOptions[0]) }
    var isDropdownExpanded by remember { mutableStateOf(false) }

    var cameraGear by remember { mutableStateOf("Canon R5 + 600mm Lens") }
    var shutter by remember { mutableStateOf("1/1600s") }
    var aperture by remember { mutableStateOf("f/4.0") }
    var iso by remember { mutableStateOf("400") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Turn $activeTurn Photo Sighting", fontWeight = FontWeight.Bold) },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Photograph Title") },
                        modifier = Modifier.fillMaxWidth().testTag("dialog_s_title"),
                        singleLine = true
                    )
                }

                item {
                    OutlinedTextField(
                        value = photographer,
                        onValueChange = { photographer = it },
                        label = { Text("Photographer Name") },
                        modifier = Modifier.fillMaxWidth().testTag("dialog_s_photographer"),
                        singleLine = true
                    )
                }

                item {
                    // Category Selection
                    Text("Select Spotted Species Category:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = selectedSpecies,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Species Class") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isDropdownExpanded = true }
                                .testTag("dialog_s_species_select"),
                            trailingIcon = {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        )
                        DropdownMenu(
                            expanded = isDropdownExpanded,
                            onDismissRequest = { isDropdownExpanded = false }
                        ) {
                            speciesOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        selectedSpecies = option
                                        isDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = caption,
                        onValueChange = { caption = it },
                        label = { Text("Caption describing behavior...") },
                        modifier = Modifier.fillMaxWidth().testTag("dialog_s_caption"),
                        maxLines = 2
                    )
                }

                item {
                    Text("Camera Equipment Tags (EXIF):", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                item {
                    OutlinedTextField(
                        value = cameraGear,
                        onValueChange = { cameraGear = it },
                        label = { Text("Camera Body & lens") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = shutter,
                            onValueChange = { shutter = it },
                            label = { Text("Shutter Speed") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = aperture,
                            onValueChange = { aperture = it },
                            label = { Text("Aperture") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = iso,
                        onValueChange = { iso = it },
                        label = { Text("ISO") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && photographer.isNotBlank() && caption.isNotBlank()) {
                        onConfirm(title, selectedSpecies, photographer, caption, cameraGear, shutter, aperture, iso)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SageGreen, contentColor = PureObsidian),
                modifier = Modifier.testTag("dialog_s_confirm_btn")
            ) {
                Text("Log Photo", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
