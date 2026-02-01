package com.example.bloodbridge.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bloodbridge.ui.theme.BloodBridgeTheme
import android.content.Intent
import android.net.Uri

class BloodRequestDetailsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val requestId = intent.getStringExtra("REQUEST_ID") ?: ""
        val bloodGroup = intent.getStringExtra("BLOOD_GROUP") ?: "Unknown"
        val hospital = intent.getStringExtra("HOSPITAL") ?: "Unknown Location"
        val location = intent.getStringExtra("LOCATION") ?: ""
        val urgency = intent.getStringExtra("URGENCY") ?: "Normal"
        val message = intent.getStringExtra("MESSAGE") ?: ""

        setContent {
            BloodBridgeTheme {
                RequestDetailsScreen(
                    requestId = requestId,
                    bloodGroup = bloodGroup,
                    hospital = hospital,
                    location = location,
                    urgency = urgency,
                    message = message,
                    onBack = { finish() },
                    onDonate = {
                        Toast.makeText(this, "Thank you! The requester has been notified.", Toast.LENGTH_LONG).show()
                        finish()
                    },
                    onUnavailable = {
                        finish()
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestDetailsScreen(
    requestId: String,
    bloodGroup: String,
    hospital: String,
    location: String,
    urgency: String,
    message: String,
    onBack: () -> Unit,
    onDonate: () -> Unit,
    onUnavailable: () -> Unit
) {
    val isEmergency = urgency.contains("SOS", ignoreCase = true) || urgency.contains("Emergency", ignoreCase = true)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Request Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (isEmergency) Color(0xFFFFEBEE) else Color.White,
                    titleContentColor = if (isEmergency) Color(0xFFC62828) else Color.Black
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            
            // Header Card
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isEmergency) Color(0xFFFFEBEE) else Color(0xFFE3F2FD)
                ),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isEmergency) {
                        Icon(Icons.Default.Warning, contentDescription = "Emergency", tint = Color.Red, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("URGENT REQUIREMENT", color = Color.Red, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                    } else {
                        Text("Blood Needed", color = Color(0xFF1565C0), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = bloodGroup,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFC62828)
                    )
                    Text("Blood Group Required", color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Details
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                DetailRow("Hospital", hospital)
                DetailRow("Location", location)
                DetailRow("Message", message)
            }

            Spacer(modifier = Modifier.weight(1f))

            // Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = onUnavailable,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Gray)
                ) {
                    Text("Not Available")
                }
                
                Button(
                    onClick = onDonate,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                ) {
                    Text("I Can Donate")
                }
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = Color.Gray)
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        HorizontalDivider(modifier = Modifier.padding(top = 8.dp), color = Color(0xFFEEEEEE))
    }
}
