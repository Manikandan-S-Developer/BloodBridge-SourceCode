package com.example.bloodbridge.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Bloodtype
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bloodbridge.data.FirebaseRepository
import com.example.bloodbridge.model.BloodRequestData
import com.example.bloodbridge.model.DonorDetails

@Composable
fun HomeScreen(
    userData: DonorDetails?,
    onNavigateToDonate: () -> Unit,
    onNavigateToRequest: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onUpdateProfile: (DonorDetails) -> Unit
) {
    val scrollState = rememberScrollState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAFAFA))
            .verticalScroll(scrollState)
    ) {
        // Top Header
        HomeHeader(userData, onNavigateToProfile, onUpdateProfile)

        Spacer(modifier = Modifier.height(16.dp))

        // Hero Banner
        HeroBanner(onNavigateToDonate)

        Spacer(modifier = Modifier.height(24.dp))

        // Quick Actions Grid
        QuickActionsGrid(onNavigateToDonate, onNavigateToRequest)

        Spacer(modifier = Modifier.height(24.dp))

        // Educational Section
        CompatibilitySection()

        Spacer(modifier = Modifier.height(100.dp)) // Bottom padding
    }
}

@Composable
fun HomeHeader(userData: DonorDetails?, onProfileClick: () -> Unit, onUpdateProfile: (DonorDetails) -> Unit) {


    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Hello, ${userData?.name?.split(" ")?.firstOrNull() ?: "Guest"}",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.LocationOn, 
                        contentDescription = null, 
                        tint = Color.Gray, 
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = userData?.location?.ifEmpty { "Unknown Location" } ?: "Select Location",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray)
                    )
                }
            }

            IconButton(
                onClick = onProfileClick,
                modifier = Modifier
                    .size(48.dp)
                    .background(Color(0xFFF5F5F5), CircleShape)
            ) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = "Profile",
                    tint = Color.Black
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Availability Switch
        // Calculate Eligibility for Home Screen Display
        var daysSinceDonation by remember { mutableStateOf(0L) }
        var isEligible by remember { mutableStateOf(true) }

        LaunchedEffect(userData?.lastDonationDate) {
            if (userData?.lastDonationDate != null && userData.lastDonationDate.isNotEmpty() && userData.lastDonationDate != "Never") {
                try {
                    val formatter = DateTimeFormatter.ISO_LOCAL_DATE
                    val lastDate = LocalDate.parse(userData.lastDonationDate, formatter)
                    val today = LocalDate.now()
                    daysSinceDonation = ChronoUnit.DAYS.between(lastDate, today)
                    isEligible = daysSinceDonation >= 90
                } catch (e: Exception) {
                    isEligible = true 
                }
            } else {
                isEligible = true
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (userData?.isAvailable == true && isEligible) Icons.Default.CheckCircle else Icons.Default.Cancel,
                    contentDescription = null,
                    tint = if (userData?.isAvailable == true && isEligible) Color(0xFF4CAF50) else Color(0xFFE57373)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = if (userData?.isAvailable == true && isEligible) "Available to Donate" else "Unavailable",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    
                    if (!isEligible) {
                         Text(
                            text = "Next donation in ${90 - daysSinceDonation} days",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFC62828), fontWeight = FontWeight.Bold)
                        )
                    } else {
                        Text(
                            text = if (userData?.isAvailable == true) "You are visible to receivers" else "You are hidden from receivers",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
            Switch(
                checked = userData?.isAvailable == true && isEligible,
                onCheckedChange = { isChecked ->
                    if (userData != null && isEligible) {
                        onUpdateProfile(userData.copy(isAvailable = isChecked))
                    }
                },
                enabled = isEligible,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Color(0xFF4CAF50),
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = Color(0xFFE0E0E0),
                    disabledCheckedTrackColor = Color.Gray,
                    disabledUncheckedTrackColor = Color.LightGray.copy(alpha = 0.4f)
                )
            )
        }
    }
}



@Composable
fun HeroBanner(onDonateClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .height(160.dp)
            .clickable { onDonateClick() },
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFFD32F2F), Color(0xFFEF5350))
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Donate Blood\nSave Lives",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 22.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onDonateClick,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text("Donate Now", color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold)
                    }
                }
                
                // Decorative icon
                Icon(
                    Icons.Outlined.Bloodtype,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.size(80.dp)
                )
            }
        }
    }
}

@Composable
fun QuickActionsGrid(onDonate: () -> Unit, onRequest: () -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 24.dp)) {
        Text(
            "Quick Actions",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            QuickActionCard(
                title = "Find Blood Requests",
                icon = Icons.Outlined.Search,
                color = Color(0xFFE3F2FD),
                iconColor = Color(0xFF1976D2),
                modifier = Modifier.weight(1f),
                onClick = onDonate
            )
            QuickActionCard(
                title = "Request Blood",
                icon = Icons.Outlined.Bloodtype,
                color = Color(0xFFFFEBEE),
                iconColor = Color(0xFFC62828),
                modifier = Modifier.weight(1f),
                onClick = onRequest
            )
        }
    }
}

@Composable
fun QuickActionCard(
    title: String,
    icon: ImageVector,
    color: Color,
    iconColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(100.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        elevation = CardDefaults.cardElevation(0.dp) // Flat look
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                color = Color.White,
                shape = CircleShape,
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(18.dp))
                }
            }
            Text(
                title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.Black
            )
        }
    }
}

@Composable
fun CompatibilitySection() {
    Column(modifier = Modifier.padding(horizontal = 24.dp)) {
        Text(
            "Did You Know?",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFFFFA000))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "Compatibility Fact",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "O- is the universal donor, meaning it can be given to anyone. AB+ is the universal recipient.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray)
                )
            }
        }
    }
}
