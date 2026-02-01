package com.example.bloodbridge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.bloodbridge.ui.LoginScreen
import com.example.bloodbridge.ui.theme.BloodBridgeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Handle Deep Link
        val deepLinkRequest = if (intent.getBooleanExtra("IS_DEEP_LINK", false)) {
            com.example.bloodbridge.model.BloodRequestData(
                 bloodGroup = intent.getStringExtra("BLOOD_GROUP") ?: "",
                 hospital = intent.getStringExtra("HOSPITAL") ?: "",
                 location = intent.getStringExtra("LOCATION") ?: "",
                 patientName = intent.getStringExtra("MESSAGE") ?: "Patient", // Using message as name/desc fallback
                 contact = "Emergency",
                 reason = intent.getStringExtra("URGENCY") ?: "Urgent",
                 units = "1"
            )
        } else {
            null
        }

        setContent {
            BloodBridgeTheme {
                LoginScreen(deepLinkRequest = deepLinkRequest)
            }
        }
    }
}