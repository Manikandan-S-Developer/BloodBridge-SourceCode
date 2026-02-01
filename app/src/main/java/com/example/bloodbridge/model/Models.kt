package com.example.bloodbridge.model

data class BloodRequestData(
    val patientName: String = "",
    val bloodGroup: String = "",
    val units: String = "",
    val hospital: String = "",
    val location: String = "",
    val contact: String = "",
    val reason: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isSos: Boolean = false
)

data class DonorDetails(
    val name: String = "",
    val age: String = "",
    val weight: String = "",
    val lastDonationDate: String = "",
    val email: String = "",
    val bloodGroup: String = "",
    val aadharNumber: String = "",
    val address: String = "",
    val location: String = "",
    val isAvailable: Boolean = true
)

data class NotificationData(
    val userId: String = "", // The donor receiving the notification
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val requestId: String = "",
    val type: String = "REQUEST", // "REQUEST" or "SOS"
    // Extra details for Rich Notification
    val bloodGroup: String = "",
    val hospital: String = "",
    val location: String = ""
)
