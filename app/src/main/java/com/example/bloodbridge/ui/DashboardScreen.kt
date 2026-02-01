package com.example.bloodbridge.ui

import android.util.Log
import com.example.bloodbridge.data.FirebaseRepository
import com.example.bloodbridge.model.BloodRequestData
import com.example.bloodbridge.model.DonorDetails // IMPORT
import com.example.bloodbridge.model.NotificationData // IMPORT
import android.content.Intent
import android.net.Uri
import kotlinx.coroutines.launch
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.example.bloodbridge.ui.theme.BloodBridgeTheme
import androidx.compose.ui.draw.scale
import androidx.compose.animation.core.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    userBloodGroup: String,
    onLogout: () -> Unit,
    initialRequest: com.example.bloodbridge.model.BloodRequestData? = null
) {
    var selectedTab by remember { mutableStateOf(0) }
    var selectedBottomNav by remember { mutableStateOf(1) }
    val context = LocalContext.current
    val repository = remember { FirebaseRepository() }
    val scope = rememberCoroutineScope()

    // State for Features

    var showNotificationsDialog by remember { mutableStateOf(false) }
    var notifications by remember { mutableStateOf<List<NotificationData>>(emptyList()) }
    var previousNotificationCount by remember { mutableStateOf(0) }
    
    // Fetch Notifications
    LaunchedEffect(Unit) {
        repository.getNotifications().collect { newNotifications ->
             // If we have more notifications than before, show a system alert for the top one
             if (newNotifications.size > previousNotificationCount && newNotifications.isNotEmpty()) {
                 val latest = newNotifications.first() // Assuming sorted by desc timestamp
                 // Only notify if it's reasonably recent (e.g. within last minute) to avoid blast on startup
                 if (System.currentTimeMillis() - latest.timestamp < 60000) {
                     val title = if (latest.type == "SOS") "URGENT: ${latest.bloodGroup} Needed" else "Blood Request: ${latest.bloodGroup}"
                     com.example.bloodbridge.util.NotificationHelper.showDetailedNotification(
                         context,
                         title,
                         latest.message,
                         latest
                     )
                 }
             }
             previousNotificationCount = newNotifications.size
             notifications = newNotifications
        }
    }

    var requests by remember { mutableStateOf<List<BloodRequest>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var selectedRequest by remember { mutableStateOf<BloodRequest?>(
        initialRequest?.let { 
             BloodRequest(
                name = it.patientName,
                units = it.units.toIntOrNull() ?: 1,
                bloodGroup = it.bloodGroup,
                address = it.location,
                distance = 0,
                date = "Urgent",
                contact = it.contact,
                reason = it.reason,
                hospital = it.hospital
             )
        }
    ) }

    // Fetch requests from Firestore in real-time
    // Fetch requests from Firestore in real-time
    // Fetch requests from Firestore in real-time
    var currentUserDetails by remember { mutableStateOf<DonorDetails?>(null) }
    
    // Fetch Current User Details to filter by location
    LaunchedEffect(Unit) {
        val uid = repository.getCurrentUserId()
        if (uid != null) {
            val details = repository.getDonorDetails(uid)
            currentUserDetails = details
        }
    }

    LaunchedEffect(selectedTab, currentUserDetails) {
        isLoading = true
        // If tab 0: filter by blood group. We will apply location filter client-side.
        val firestoreFilter = if (selectedTab == 0 && userBloodGroup.isNotEmpty()) userBloodGroup else null
        
        repository.getBloodRequests(firestoreFilter).collect { list ->
            var filteredList = list
            
            // Apply Client-Side Location Filter if Tab 0 is selected
            if (selectedTab == 0 && currentUserDetails != null) {
                val userCity = currentUserDetails?.location ?: ""
                if (userCity.isNotEmpty()) {
                    filteredList = list.filter { 
                        it.location.contains(userCity, ignoreCase = true) || 
                        it.hospital.contains(userCity, ignoreCase = true)
                    }
                }
            }
            
            // Filter out own blood group if Tab 1 (Other Blood Groups) is selected
            if (selectedTab == 1 && userBloodGroup.isNotEmpty()) {
                filteredList = filteredList.filter { it.bloodGroup != userBloodGroup }
            }
            
            val uiRequests = filteredList.map { doc ->
                BloodRequest(
                    name = doc.patientName,
                    units = doc.units.toIntOrNull() ?: 1,
                    bloodGroup = doc.bloodGroup,
                    address = doc.location,
                    distance = (1..10).random(),
                    date = "Today",
                    contact = doc.contact,
                    reason = doc.reason,
                    hospital = doc.hospital
                )
            }
            requests = uiRequests
            isLoading = false
        }
    }

    // Initialize Notification Channel
    LaunchedEffect(Unit) {
        com.example.bloodbridge.util.NotificationHelper.createNotificationChannel(context)
    }

    // Permission State for Notifications (Android 13+)
    var hasNotificationPermission by remember {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            mutableStateOf(
                androidx.core.content.ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            )
        } else {
            mutableStateOf(true)
        }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission(),
        onResult = { isGranted: Boolean ->
            hasNotificationPermission = isGranted
        }
    )

    LaunchedEffect(Unit) {
        if (!hasNotificationPermission && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            launcher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    fun seedSampleData() {
        isLoading = true
        val sampleRequests = listOf(
            BloodRequestData("John Doe", "O+", "2", "Apollo Hospital", "Coimbatore", "9876543210", "Emergency Surgery"),
            BloodRequestData("Jane Smith", "A+", "1", "Ganga Hospital", "Coimbatore", "9876543211", "Accident"),
            BloodRequestData("Rahul Verma", "B-", "3", "KMCH Hospital", "Coimbatore", "9876543212", "Blood Loss")
        )

        var count = 0

        scope.launch {
            sampleRequests.forEach { req ->
                try {
                    repository.submitBloodRequest(req)
                    count++
                } catch (e: Exception) {
                   // Ignore
                }
            }
            isLoading = false
            Toast.makeText(context, "Sample data stored successfully!", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("BloodBridge", color = Color(0xFFC62828), fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                actions = {
                    IconButton(onClick = { showNotificationsDialog = true }) {
                        BadgedBox(
                            badge = {
                                if (notifications.isNotEmpty()) {
                                    Badge { Text(notifications.size.toString()) }
                                }
                            }
                        ) {
                            Icon(Icons.Outlined.Notifications, contentDescription = "Notifications")
                        }
                    }
                }
            )
        },

        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedBottomNav == 0,
                    onClick = { selectedBottomNav = 0 },
                    icon = { Icon(Icons.Outlined.Home, contentDescription = "Home") },
                    label = { Text("Home") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFFC62828),
                        unselectedIconColor = Color.Gray,
                        indicatorColor = Color.Transparent
                    )
                )
                NavigationBarItem(
                    selected = selectedBottomNav == 1,
                    onClick = { selectedBottomNav = 1 },
                    icon = { Icon(Icons.Default.Bloodtype, contentDescription = "Donate") },
                    label = { Text("Donate") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFFC62828),
                        unselectedIconColor = Color.Gray,
                        indicatorColor = Color.Transparent
                    )
                )
                NavigationBarItem(
                    selected = selectedBottomNav == 2,
                    onClick = { selectedBottomNav = 2 },
                    icon = { Icon(Icons.Outlined.WaterDrop, contentDescription = "Request") },
                    label = { Text("Request for Blood") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFFC62828),
                        unselectedIconColor = Color.Gray,
                        indicatorColor = Color.Transparent
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedBottomNav) {
                1 -> { // Donate / Receivers List
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFF5F5F5))
                    ) {
                        // Tab Switcher
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFE0E0E0))
                                .padding(4.dp)
                        ) {
                            TabButton(
                                text = "Your Blood Group",
                                isSelected = selectedTab == 0,
                                modifier = Modifier.weight(1f),
                                onClick = { selectedTab = 0 }
                            )
                            TabButton(
                                text = "Other Blood Groups",
                                isSelected = selectedTab == 1,
                                modifier = Modifier.weight(1f),
                                onClick = { selectedTab = 1 }
                            )
                        }



                        if (isLoading) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = Color(0xFFC62828))
                            }
                        } else if (requests.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        Icons.Default.Inbox,
                                        contentDescription = null,
                                        modifier = Modifier.size(64.dp),
                                        tint = Color.Gray
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text("No requests found in database", color = Color.Gray)
                                    Spacer(modifier = Modifier.height(24.dp))
                                    Button(
                                        onClick = { seedSampleData() },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                                    ) {
                                        Text("Seed Sample Data")
                                    }
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                items(requests) { request ->
                                    BloodRequestCard(
                                        request = request,
                                        onClick = { selectedRequest = request },
                                        onNavigate = {
                                            val query = if (request.hospital.isNotEmpty()) "${request.hospital}, ${request.address}" else request.address
                                            val uri = "geo:0,0?q=" + Uri.encode(query)
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
                                            intent.setPackage("com.google.android.apps.maps")
                                            try {
                                                context.startActivity(intent)
                                            } catch (e: Exception) {
                                                // Fallback if Google Maps is not installed
                                                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
                                                try {
                                                    context.startActivity(browserIntent)
                                                } catch(e2: Exception) {
                                                    Toast.makeText(context, "No map application found", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
                2 -> { // Request for Blood
                    BloodRequestForm(
                        onDismiss = { selectedBottomNav = 1 },
                        onSubmit = { data ->
                            isLoading = true
                            scope.launch {
                                try {
                                    val count = repository.submitBloodRequest(data)
                                    isLoading = false
                                    val message = if (count > 0) {
                                        "Blood request submitted! Notified $count donors in ${data.location}"
                                    } else {
                                        "Blood request submitted! No matching donors found in ${data.location}"
                                    }
                                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                                    selectedBottomNav = 1
                                } catch (e: Exception) {
                                    isLoading = false
                                    Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    )
                }
                3 -> { // Profile Screen
                    if (currentUserDetails != null) {
                        ProfileScreen(
                            userData = currentUserDetails!!,
                            onBack = { selectedBottomNav = 0 },
                            onSaveProfile = { updatedDetails ->
                                scope.launch {
                                    try {
                                        repository.saveDonorDetails(updatedDetails)
                                        currentUserDetails = updatedDetails
                                        Toast.makeText(context, "Profile Updated Successfully", Toast.LENGTH_SHORT).show()
                                        selectedBottomNav = 0 // Navigate back to home
                                    } catch(e: Exception) {
                                        Toast.makeText(context, "Failed to update profile", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            onLogout = onLogout
                        )
                    } else {
                        // Fallback/Loading
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                }
                else -> {
                    HomeScreen(
                        userData = currentUserDetails,
                        onNavigateToDonate = { selectedBottomNav = 1 },
                        onNavigateToRequest = { selectedBottomNav = 2 },
                        onNavigateToProfile = { selectedBottomNav = 3 },
                        onUpdateProfile = { updatedDetails ->
                            scope.launch {
                                try {
                                    repository.saveDonorDetails(updatedDetails)
                                    currentUserDetails = updatedDetails 
                                } catch(e: Exception) {}
                            }
                        }
                    )
                }
            }
        }
    }

    if (showNotificationsDialog) {
        val sosNotifications = notifications.filter { it.type == "SOS" }
        val regNotifications = notifications.filter { it.type != "SOS" }

        AlertDialog(
            onDismissRequest = { showNotificationsDialog = false },
            title = { Text("Notifications") },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 400.dp)) {
                    if (notifications.isEmpty()) {
                        item { Text("No notifications yet.") }
                    }
                    if (sosNotifications.isNotEmpty()) {
                        item { Text("Emergency Alerts", color = Color.Red, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 8.dp)) }
                        items(sosNotifications) { notif ->
                            NotificationItem(notif) {
                                showNotificationsDialog = false
                                selectedRequest = BloodRequest(
                                    name = "Emergency Patient",
                                    units = if (notif.type == "SOS") 1 else 1,
                                    bloodGroup = notif.bloodGroup,
                                    address = notif.location,
                                    distance = 0,
                                    date = "Urgent",
                                    contact = "Emergency",
                                    reason = notif.message,
                                    hospital = notif.hospital
                                )
                            }
                            HorizontalDivider()
                        }
                    }
                    if (regNotifications.isNotEmpty()) {
                        item { Text("Requests", fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 8.dp)) }
                        items(regNotifications) { notif ->
                            NotificationItem(notif) {
                                showNotificationsDialog = false
                                selectedRequest = BloodRequest(
                                    name = notif.message, // Fallback as we might not have full name in notif
                                    units = 1,
                                    bloodGroup = notif.bloodGroup,
                                    address = notif.location,
                                    distance = 0,
                                    date = "Urgent",
                                    contact = "",
                                    reason = notif.message,
                                    hospital = notif.hospital
                                )
                            }
                            HorizontalDivider()
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotificationsDialog = false }) { Text("Close") }
            }
        )
    }



    if (selectedRequest != null) {
        BloodRequestDetailDialog(
            request = selectedRequest!!,
            onDismiss = { selectedRequest = null }
        )
    }
}

@Composable
fun NotificationItem(notification: NotificationData, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp) // Increased padding for better touch target
    ) {
        Text(notification.message, style = MaterialTheme.typography.bodyMedium)
        Text(
            java.text.SimpleDateFormat("MMM dd, HH:mm", java.util.Locale.getDefault()).format(java.util.Date(notification.timestamp)),
            style = MaterialTheme.typography.bodySmall, color = Color.Gray
        )
    }
}


@Composable
fun BloodRequestDetailDialog(
    request: BloodRequest,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            val context = LocalContext.current
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = {
                        val query = if (request.hospital.isNotEmpty()) "${request.hospital}, ${request.address}" else request.address
                        val uri = "geo:0,0?q=" + android.net.Uri.encode(query)
                        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(uri))
                        intent.setPackage("com.google.android.apps.maps")
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            val browserIntent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(uri))
                            try {
                                context.startActivity(browserIntent)
                            } catch (e2: Exception) {
                                Toast.makeText(context, "No map application found", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                ) {
                    Icon(Icons.Default.Navigation, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Navigate")
                }
                
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                    modifier = Modifier.weight(1f).padding(start = 8.dp)
                ) {
                    Text("Close")
                }
            }
        },
        title = {
            Column {
                Text(
                    text = "Request Details",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                )
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider()
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                DetailItem(Icons.Default.Person, "Patient Name", request.name)
                DetailItem(Icons.Default.WaterDrop, "Blood Group", request.bloodGroup)
                DetailItem(Icons.Default.Add, "Units Required", "${request.units} Units")
                DetailItem(Icons.Default.LocalHospital, "Hospital", request.hospital)
                DetailItem(Icons.Default.Place, "Location", request.address)
                DetailItem(Icons.Default.Phone, "Contact", request.contact)
                DetailItem(Icons.Default.Info, "Reason", request.reason)
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun DetailItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFFC62828),
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
            )
            Text(
                text = value.ifEmpty { "N/A" },
                style = MaterialTheme.typography.bodyLarge.copy(color = Color.Black)
            )
        }
    }
}


@Composable
fun TabButton(
    text: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (isSelected) Color(0xFFC62828) else Color.Transparent)
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (isSelected) Color.White else Color.Gray,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            fontSize = 14.sp
        )
    }
}

@Composable
fun BloodRequestCard(
    request: BloodRequest,
    onClick: () -> Unit,
    onNavigate: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            // Blood Group Icon
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFC62828)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.WaterDrop,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        request.bloodGroup,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = request.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "${request.units} Units (Blood)",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.Black)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = request.address,
                    style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray),
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Distance ${request.distance} kms",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFFC62828),
                        fontWeight = FontWeight.Medium
                    )
                )
                Text(
                    text = request.date,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        modifier = Modifier.size(36.dp),
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 2.dp
                    ) {
                        IconButton(onClick = onNavigate) {
                            Icon(Icons.Default.Navigation, contentDescription = "Navigate", tint = Color(0xFF00ACC1), modifier = Modifier.size(20.dp))
                        }
                    }
                    Surface(
                        modifier = Modifier.size(36.dp),
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 2.dp
                    ) {
                        IconButton(onClick = { /* Share */ }) {
                            Icon(Icons.Default.Share, contentDescription = "Share", tint = Color(0xFFFF8F00), modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color.LightGray,
                modifier = Modifier.align(Alignment.CenterVertically)
            )
        }
    }
}

data class BloodRequest(
    val name: String,
    val units: Int,
    val bloodGroup: String,
    val address: String,
    val distance: Int,
    val date: String,
    val contact: String = "",
    val reason: String = "",
    val hospital: String = ""
)

val dummyRequests = listOf(
    BloodRequest("Alamelumangai", 1, "O+", "Ganga Hospital, Mettupalayam Road, Saibaba Colony, Coimbatore, Tamil Nadu, India", 3, "Thursday, Jan 22", "9876543210", "Surgery", "Ganga Hospital"),
    BloodRequest("Rajesh Kumar", 2, "A+", "KMCH, Avinashi Road, Civil Aerodrome Post, Coimbatore, Tamil Nadu, India", 5, "Friday, Jan 23", "9876543211", "Accident", "KMCH"),
    BloodRequest("Priya Dharshini", 1, "B+", "Ramakrishna Hospital, Sarojini Naidu Rd, Coimbatore, Tamil Nadu, India", 2, "Wednesday, Jan 21", "9876543212", "Emergency", "Ramakrishna Hospital")
)

@Preview(showBackground = true)
@Composable
fun DashboardPreview() {
    BloodBridgeTheme {
        DashboardScreen(userBloodGroup = "O+", onLogout = {})
    }
}
