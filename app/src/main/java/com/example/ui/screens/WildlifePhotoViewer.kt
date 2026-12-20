package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun WildlifePhotoViewer(
    species: String,
    modifier: Modifier = Modifier
) {
    val spec = species.lowercase()
    
    // Choose theme colors based on species to give custom mood/atmosphere
    val colors = when {
        spec.contains("egret") || spec.contains("heron") -> {
            listOf(Color(0xFF0F3A40), Color(0xFF1D5A64), Color(0xFF389EA6))
        }
        spec.contains("alligator") || spec.contains("gator") -> {
            listOf(Color(0xFF0D2818), Color(0xFF144D24), Color(0xFF358641))
        }
        spec.contains("eagle") -> {
            listOf(Color(0xFF5E2E00), Color(0xFF904F00), Color(0xFFF7A072))
        }
        spec.contains("kingfisher") -> {
            listOf(Color(0xFF003049), Color(0xFF005F73), Color(0xFF0A9396))
        }
        spec.contains("deer") -> {
            listOf(Color(0xFF2E1A11), Color(0xFF5C3D2E), Color(0xFF865D36))
        }
        else -> {
            listOf(Color(0xFF1F1235), Color(0xFF371E5F), Color(0xFF5E399B))
        }
    }

    val icon: ImageVector = when {
        spec.contains("egret") || spec.contains("heron") -> Icons.Default.FilterHdr
        spec.contains("alligator") || spec.contains("gator") -> Icons.Default.Water
        spec.contains("eagle") -> Icons.Default.Thermostat // Represents sky thermal breeze
        spec.contains("kingfisher") -> Icons.Default.Waves
        spec.contains("deer") -> Icons.Default.Forest
        else -> Icons.Default.CameraAlt
    }

    val speciesNick = when {
        spec.contains("egret") -> "Great Egret Sighting"
        spec.contains("alligator") || spec.contains("gator") -> "Alligator Bayou Sighting"
        spec.contains("eagle") -> "High Nest Flight Sighting"
        spec.contains("kingfisher") -> "Pond Sighting"
        spec.contains("deer") -> "Meadow Forager"
        else -> "Wildlife Sighting"
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(colors))
            .testTag("wildlife_photo_viewer")
    ) {
        // Procedural background detail with Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Draw sun/moon
            drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = 120.dp.toPx(),
                center = Offset(width * 0.85f, height * 0.25f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = 65.dp.toPx(),
                center = Offset(width * 0.85f, height * 0.25f)
            )

            // Draw landscape wave layers
            val brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.4f))
            )
            drawRect(
                brush = brush,
                size = size
            )
        }

        // Focal art icon and text overlay
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "RAW",
                            tint = SunsetAmber,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "LENS RAW",
                            color = SoftCream,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }

                // Sighting badge
                Text(
                    text = "No. ${species.length * 13 % 100 + 1}",
                    color = SoftCream.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = speciesNick.uppercase(),
                        color = SoftCream,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "WildLens Photo Crew Core",
                        color = SoftCream.copy(alpha = 0.6f),
                        fontSize = 11.sp
                    )
                }

                Icon(
                    imageVector = icon,
                    contentDescription = "Species Symbol",
                    tint = SoftCream.copy(alpha = 0.35f),
                    modifier = Modifier.size(54.dp)
                )
            }
        }
    }
}

@Composable
fun TripBannerGenerator(
    bannerType: String,
    modifier: Modifier = Modifier
) {
    val colors = when (bannerType) {
        "marsh_banner" -> listOf(Color(0xFF1B4332), Color(0xFF2D6A4F), Color(0xFF40916C))
        "alpine_banner" -> listOf(Color(0xFF1A1F2C), Color(0xFF2C3E50), Color(0xFF34495E))
        "coastal_banner" -> listOf(Color(0xFF0F3A40), Color(0xFF104F55), Color(0xFF32746D))
        "savanna_banner" -> listOf(Color(0xFF5E4200), Color(0xFF7D5C00), Color(0xFFA67C00))
        else -> listOf(Color(0xFF0F1110), Color(0xFF1E2320), Color(0xFF2B342F))
    }

    val icon = when (bannerType) {
        "marsh_banner" -> Icons.Default.Water
        "alpine_banner" -> Icons.Default.Landscape
        "coastal_banner" -> Icons.Default.Waves
        "savanna_banner" -> Icons.Default.Forest
        else -> Icons.Default.Terrain
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp)
            .background(Brush.verticalGradient(colors))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Mountain peak lines
            drawCircle(
                color = Color.White.copy(alpha = 0.04f),
                radius = 160.dp.toPx(),
                center = Offset(w * 0.1f, h * 0.7f)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "WILDLIFE EXPEDITION",
                        color = SoftCream,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "ACTIVE TRIP ALBUM",
                    color = SoftCream,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp
                )
            }

            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SoftCream.copy(alpha = 0.2f),
                modifier = Modifier.size(56.dp)
            )
        }
    }
}
