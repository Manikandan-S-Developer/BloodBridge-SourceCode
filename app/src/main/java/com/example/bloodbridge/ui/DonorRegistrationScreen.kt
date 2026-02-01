package com.example.bloodbridge.ui

import com.example.bloodbridge.model.DonorDetails

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.example.bloodbridge.ui.theme.BloodBridgeTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonorRegistrationScreen(
    onComplete: (DonorDetails) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var lastDonationDate by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var bloodGroup by remember { mutableStateOf("") }
    var aadharNumber by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }

    val bloodGroups = listOf("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-")
    var expanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Donor Registration",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE53935)
                        )
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color.White)
        ) {
            BackgroundPattern(
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFFFFEAEA)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Section Header: Personal Info
                RegistrationSectionHeader(title = "Personal Information", icon = Icons.Default.Person)
                
                RegistrationTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Full Name",
                    icon = Icons.Default.Person
                )

                Row(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.weight(1f)) {
                        RegistrationTextField(
                            value = age,
                            onValueChange = { if (it.all { c -> c.isDigit() }) age = it },
                            label = "Age",
                            icon = Icons.Default.DateRange,
                            keyboardType = KeyboardType.Number
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        RegistrationTextField(
                            value = weight,
                            onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) weight = it },
                            label = "Weight (kg)",
                            icon = Icons.Default.Info,
                            keyboardType = KeyboardType.Decimal
                        )
                    }
                }

                RegistrationTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "Email Address",
                    icon = Icons.Default.Email,
                    keyboardType = KeyboardType.Email
                )

                RegistrationTextField(
                    value = aadharNumber,
                    onValueChange = { if (it.length <= 12 && it.all { c -> c.isDigit() }) aadharNumber = it },
                    label = "Aadhar Card Number",
                    icon = Icons.Default.CreditCard,
                    keyboardType = KeyboardType.Number
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Section Header: Health Info
                RegistrationSectionHeader(title = "Health Information", icon = Icons.Default.Favorite)

                // Blood Group Dropdown
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = bloodGroup,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Blood Group") },
                        leadingIcon = { Icon(Icons.Default.WaterDrop, contentDescription = null, tint = Color(0xFFE53935)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFE53935),
                            unfocusedBorderColor = Color.LightGray
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        bloodGroups.forEach { group ->
                            DropdownMenuItem(
                                text = { Text(group) },
                                onClick = {
                                    bloodGroup = group
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                RegistrationTextField(
                    value = lastDonationDate,
                    onValueChange = { lastDonationDate = it },
                    label = "Last Donation Date (Optional)",
                    placeholder = "DD/MM/YYYY",
                    icon = Icons.Default.CalendarToday
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Section Header: Address & Location
                RegistrationSectionHeader(title = "Location Details", icon = Icons.Default.LocationOn)

                RegistrationTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = "Permanent Address",
                    icon = Icons.Default.Home,
                    singleLine = false,
                    minLines = 3
                )

                RegistrationTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = "Current Location / City",
                    icon = Icons.Default.Place
                )

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        onComplete(
                            DonorDetails(
                                name, age, weight, lastDonationDate, email, bloodGroup, aadharNumber, address, location
                            )
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE53935)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "Register as Donor",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                }

                Spacer(modifier = Modifier.height(48.dp))
            }
        }
    }
}



@Preview(showBackground = true)
@Composable
fun DonorRegistrationPreview() {
    BloodBridgeTheme {
        DonorRegistrationScreen(onComplete = {})
    }
}
