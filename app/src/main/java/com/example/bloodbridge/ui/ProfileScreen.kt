package com.example.bloodbridge.ui


import android.widget.Toast
import androidx.compose.foundation.background
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
// Standard imports continue...
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bloodbridge.model.DonorDetails

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    userData: DonorDetails,
    onBack: () -> Unit,
    onSaveProfile: (DonorDetails) -> Unit,
    onLogout: () -> Unit
) {
    var name by remember { mutableStateOf(userData.name) }
    var age by remember { mutableStateOf(userData.age) }
    var weight by remember { mutableStateOf(userData.weight) }
    var location by remember { mutableStateOf(userData.location) }
    var bloodGroup by remember { mutableStateOf(userData.bloodGroup) }
    var email by remember { mutableStateOf(userData.email) }
    var isAvailable by remember { mutableStateOf(userData.isAvailable) }
    
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Profile", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Logout", tint = Color.Red)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color.Black
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFAFAFA))
                .padding(innerPadding)
                .verticalScroll(scrollState)
        ) {
            // Header Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier.size(100.dp),
                    shape = CircleShape,
                    color = Color(0xFFFFEBEE),
                    border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFFC62828))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (name.isNotEmpty()) name.first().toString() else "?",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFC62828)
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = name.ifEmpty { "Guest User" },
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = if (isAvailable) "Available to Donate" else "Currently Unavailable",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = if (isAvailable) Color(0xFF4CAF50) else Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Stats / Info Cards
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ProfileStatCard(
                    title = "Blood Group",
                    value = bloodGroup,
                    icon = Icons.Default.Bloodtype,
                    modifier = Modifier.weight(1f)
                )
                ProfileStatCard(
                    title = "Last Donation",
                    value = userData.lastDonationDate.ifEmpty { "Never" },
                    icon = Icons.Default.Event,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Form Fields
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Text(
                    "Personal Information",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                ProfileTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Full Name",
                    icon = Icons.Default.Person
                )
                
                ProfileTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = "Location (City)",
                    icon = Icons.Default.LocationOn
                )

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    ProfileTextField(
                        value = age,
                        onValueChange = { age = it },
                        label = "Age",
                        icon = Icons.Default.Cake,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileTextField(
                        value = weight,
                        onValueChange = { weight = it },
                        label = "Weight (kg)",
                        icon = Icons.Default.MonitorWeight,
                        modifier = Modifier.weight(1f)
                    )
                }
                
                ProfileTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "Email Address",
                    icon = Icons.Default.Email
                )
                
                var lastDonationDate by remember { mutableStateOf(userData.lastDonationDate) }
                ProfileTextField(
                    value = lastDonationDate,
                    onValueChange = { lastDonationDate = it },
                    label = "Last Donation (YYYY-MM-DD)",
                    icon = Icons.Default.DateRange
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Calculate Eligibility
                var daysSinceDonation by remember { mutableStateOf(0L) }
                var isEligible by remember { mutableStateOf(true) }

                LaunchedEffect(lastDonationDate) {
                    if (lastDonationDate.isNotEmpty() && lastDonationDate != "Never") {
                        try {
                            val formatter = DateTimeFormatter.ISO_LOCAL_DATE
                            val lastDate = LocalDate.parse(lastDonationDate, formatter)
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

                // Availability Switch
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Donor Availability",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        if (!isEligible) {
                             Text(
                                text = "You can donate again in ${90 - daysSinceDonation} days.",
                                style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFC62828), fontWeight = FontWeight.Bold)
                            )
                        } else {
                            Text(
                                text = "Make yourself visible to people looking for blood",
                                style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
                            )
                        }
                    }
                    Switch(
                        checked = isAvailable && isEligible,
                        onCheckedChange = { 
                            if (isEligible) isAvailable = it 
                        },
                        enabled = isEligible,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF4CAF50),
                            disabledCheckedTrackColor = Color.Gray,
                            disabledUncheckedTrackColor = Color.LightGray.copy(alpha = 0.4f)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        val updatedUser = userData.copy(
                            name = name,
                            age = age,
                            weight = weight,
                            location = location,
                            email = email,
                            bloodGroup = bloodGroup,
                            lastDonationDate = lastDonationDate, // Update date
                            isAvailable = isAvailable
                        )
                        onSaveProfile(updatedUser)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                ) {
                    Text("Save Changes", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                
                Spacer(modifier = Modifier.height(48.dp))
            }
        }
    }
}

@Composable
fun ProfileTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = Color.Gray) },
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFFC62828),
            unfocusedBorderColor = Color.LightGray,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
        ),
        singleLine = true
    )
}

@Composable
fun ProfileStatCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon, 
                contentDescription = null, 
                tint = Color(0xFFC62828),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}
