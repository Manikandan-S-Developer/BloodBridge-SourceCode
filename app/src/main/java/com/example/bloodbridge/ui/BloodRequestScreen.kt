package com.example.bloodbridge.ui

import com.example.bloodbridge.model.BloodRequestData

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.example.bloodbridge.ui.theme.BloodBridgeTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BloodRequestForm(
    onDismiss: () -> Unit,
    onSubmit: (BloodRequestData) -> Unit
) {
    var patientName by remember { mutableStateOf("") }
    var bloodGroup by remember { mutableStateOf("") }
    var unitsRequired by remember { mutableStateOf("") }
    var hospitalName by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var contactNumber by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }

    val bloodGroups = listOf("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-")
    var expanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Request for Blood",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFC62828)
                    )
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            RegistrationTextField(
                value = patientName,
                onValueChange = { patientName = it },
                label = "Patient Name",
                icon = Icons.Default.Person
            )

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
                    label = { Text("Required Blood Group") },
                    leadingIcon = { Icon(Icons.Default.WaterDrop, contentDescription = null, tint = Color(0xFFC62828)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFC62828),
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

            RegistrationTextField(
                value = unitsRequired,
                onValueChange = { if (it.all { c -> c.isDigit() }) unitsRequired = it },
                label = "Units Required",
                icon = Icons.Default.Add,
                keyboardType = KeyboardType.Number
            )

            RegistrationTextField(
                value = hospitalName,
                onValueChange = { hospitalName = it },
                label = "Hospital Name & Address",
                icon = Icons.Default.LocalHospital
            )

            RegistrationTextField(
                value = location,
                onValueChange = { location = it },
                label = "Location / City",
                icon = Icons.Default.Place
            )

            RegistrationTextField(
                value = contactNumber,
                onValueChange = { if (it.all { c -> c.isDigit() }) contactNumber = it },
                label = "Attender Contact Number",
                icon = Icons.Default.Phone,
                keyboardType = KeyboardType.Phone
            )

            RegistrationTextField(
                value = reason,
                onValueChange = { reason = it },
                label = "Reason (e.g., Surgery, Emergency)",
                icon = Icons.Default.Info,
                singleLine = false,
                minLines = 3
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    onSubmit(
                        BloodRequestData(
                            patientName, bloodGroup, unitsRequired, hospitalName, location, contactNumber, reason
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Submit Request", fontWeight = FontWeight.Bold, color = Color.White)
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}



@Preview(showBackground = true)
@Composable
fun BloodRequestPreview() {
    BloodBridgeTheme {
        BloodRequestForm(onDismiss = {}, onSubmit = {})
    }
}
