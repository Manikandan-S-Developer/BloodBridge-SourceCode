package com.example.bloodbridge.ui

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bloodbridge.data.FirebaseRepository
import com.example.bloodbridge.model.BloodRequestData
import com.example.bloodbridge.model.DonorDetails
import com.example.bloodbridge.ui.theme.BloodBridgeTheme
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

enum class LoginStep {
    InputPhone,
    InputOtp,
    Registration,
    Dashboard
}

@Composable
fun LoginScreen(
    deepLinkRequest: com.example.bloodbridge.model.BloodRequestData? = null
) {
    var step by remember { mutableStateOf(LoginStep.InputPhone) }
    var phoneNumber by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf("") }
    var resendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var userBloodGroup by remember { mutableStateOf("") }
    
    Log.d("LoginScreen", "Current step: $step")

    val context = LocalContext.current
    val auth = remember { FirebaseAuth.getInstance() }
    val repository = remember { FirebaseRepository() }
    val scope = rememberCoroutineScope()

    // Auto-login check
    LaunchedEffect(Unit) {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            isLoading = true
            try {
                val details = repository.getDonorDetails(currentUser.uid)
                if (details != null) {
                    userBloodGroup = details.bloodGroup
                    step = LoginStep.Dashboard
                } else {
                    step = LoginStep.Registration
                }
            } catch (e: Exception) {
                // On error, stay on login screen
            }
            isLoading = false
        }
    }
    
    val activity = remember(context) {
        var c = context
        while (c is android.content.ContextWrapper) {
            if (c is Activity) break
            c = c.baseContext
        }
        c as? Activity
    }

    val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
            auth.signInWithCredential(credential).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    if (user != null) {
                        // Check if user exists in Firestore
                        scope.launch {
                             try {
                                 val details = repository.getDonorDetails(user.uid)
                                 if (details != null) {
                                     userBloodGroup = details.bloodGroup
                                     step = LoginStep.Dashboard
                                 } else {
                                     step = LoginStep.Registration
                                 }
                             } catch (e: Exception) {
                                  step = LoginStep.Registration
                             }
                             isLoading = false
                        }
                    }
                } else {
                    Toast.makeText(context, "Verification failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
                isLoading = false
            }
        }

        override fun onVerificationFailed(e: FirebaseException) {
            Log.e("PhoneAuth", "Verification failed: ${e.message}", e)
            Toast.makeText(context, "Verification failed: ${e.message}", Toast.LENGTH_LONG).show()
            isLoading = false
        }

        override fun onCodeSent(id: String, token: PhoneAuthProvider.ForceResendingToken) {
            Log.d("PhoneAuth", "Code sent: $id")
            verificationId = id
            resendToken = token
            step = LoginStep.InputOtp
            isLoading = false
            Toast.makeText(context, "OTP Sent to +91 $phoneNumber", Toast.LENGTH_SHORT).show()
        }
    }

    LoginScreenContent(
        step = step,
        phoneNumber = phoneNumber,
        onPhoneNumberChange = { phoneNumber = it },
        isLoading = isLoading,
        onSendOtp = {
            if (phoneNumber.length == 10) {
                // DEVELOPMENT BYPASS: If phone number is 650555xxxx, skip SMS
                if (phoneNumber.startsWith("650555")) {
                    verificationId = "debug_verification_id"
                    step = LoginStep.InputOtp
                    Toast.makeText(context, "Debug Mode: Use 123456 as OTP", Toast.LENGTH_LONG).show()
                } else {
                    isLoading = true
                    activity?.let {
                        val options = PhoneAuthOptions.newBuilder(auth)
                            .setPhoneNumber("+91$phoneNumber")
                            .setTimeout(60L, TimeUnit.SECONDS)
                            .setActivity(it)
                            .setCallbacks(callbacks)
                            .build()
                        PhoneAuthProvider.verifyPhoneNumber(options)
                    } ?: run {
                        isLoading = false
                        Toast.makeText(context, "Activity context not found", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(context, "Please enter a valid 10-digit number", Toast.LENGTH_SHORT).show()
            }
        },
        onVerify = { otp ->
            isLoading = true
            if (verificationId == "debug_verification_id") {
                // Bypass Firebase sign-in for debug testing
                // Note: This won't actually authenticate with Firebase, but will allow UI flow testing
                scope.launch {
                    step = LoginStep.Registration // Always go to registration for debug users to test the flow
                    isLoading = false
                }
            } else {
                val credential = PhoneAuthProvider.getCredential(verificationId, otp)
                auth.signInWithCredential(credential).addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val user = auth.currentUser
                        if (user != null) {
                            scope.launch {
                                try {
                                    val details = repository.getDonorDetails(user.uid)
                                    if (details != null) {
                                        userBloodGroup = details.bloodGroup
                                        step = LoginStep.Dashboard
                                    } else {
                                        step = LoginStep.Registration
                                    }
                                } catch (e: Exception) {
                                    step = LoginStep.Registration
                                }
                                isLoading = false
                            }
                        }
                    } else {
                        Toast.makeText(context, "Invalid OTP", Toast.LENGTH_SHORT).show()
                        isLoading = false
                    }
                }
            }
        },
        onResendOtp = {
            isLoading = true
            activity?.let {
                resendToken?.let { token ->
                    val options = PhoneAuthOptions.newBuilder(auth)
                        .setPhoneNumber("+91$phoneNumber")
                        .setTimeout(60L, TimeUnit.SECONDS)
                        .setActivity(it)
                        .setCallbacks(callbacks)
                        .setForceResendingToken(token)
                        .build()
                    PhoneAuthProvider.verifyPhoneNumber(options)
                } ?: run {
                    isLoading = false
                    Toast.makeText(context, "Resend token missing. Request again.", Toast.LENGTH_SHORT).show()
                }
            }
        },
        onRegistrationComplete = { details ->
            isLoading = true
            scope.launch {
                try {
                    repository.saveDonorDetails(details)
                    userBloodGroup = details.bloodGroup
                    isLoading = false
                    step = LoginStep.Dashboard
                } catch (e: Exception) {
                    isLoading = false
                    Toast.makeText(context, "Failed to save data: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        },
        userBloodGroup = userBloodGroup,
        onBack = { step = LoginStep.InputPhone },
        onLogout = {
            auth.signOut()
            step = LoginStep.InputPhone
            phoneNumber = ""
            verificationId = ""
            userBloodGroup = ""
        },
        deepLinkRequest = deepLinkRequest
    )
}

@Composable
fun LoginScreenContent(
    step: LoginStep,
    phoneNumber: String,
    onPhoneNumberChange: (String) -> Unit,
    isLoading: Boolean,
    onSendOtp: () -> Unit,
    onVerify: (String) -> Unit,
    onResendOtp: () -> Unit,
    onRegistrationComplete: (DonorDetails) -> Unit,
    userBloodGroup: String,
    onBack: () -> Unit,
    onLogout: () -> Unit,
    deepLinkRequest: com.example.bloodbridge.model.BloodRequestData? = null
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.systemBars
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

            when (step) {
                LoginStep.InputPhone -> {
                    LoginCardContainer {
                        PhoneInputContent(
                            phoneNumber = phoneNumber,
                            onPhoneNumberChange = onPhoneNumberChange,
                            isLoading = isLoading,
                            onSendOtp = onSendOtp
                        )
                    }
                }
                LoginStep.InputOtp -> {
                    LoginCardContainer {
                        OtpInputContent(
                            phoneNumber = phoneNumber,
                            isLoading = isLoading,
                            onVerify = onVerify,
                            onResendOtp = onResendOtp,
                            onBack = onBack
                        )
                    }
                }
                LoginStep.Registration -> {
                    DonorRegistrationScreen(
                        onComplete = onRegistrationComplete
                    )
                }
                LoginStep.Dashboard -> {
                    DashboardScreen(
                        userBloodGroup = userBloodGroup,
                        onLogout = onLogout,
                        initialRequest = deepLinkRequest
                    )
                }
            }
        }
    }
}

@Composable
fun BoxScope.LoginCardContainer(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier
            .align(Alignment.Center)
            .padding(24.dp)
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            content()
        }
    }
}

@Composable
fun ColumnScope.PhoneInputContent(
    phoneNumber: String,
    onPhoneNumberChange: (String) -> Unit,
    isLoading: Boolean = false,
    onSendOtp: () -> Unit
) {
    Text(
        text = "BloodBridge",
        style = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight.Bold,
            color = Color(0xFFE53935)
        )
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
        text = "Sign in to your account",
        style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray)
    )

    Spacer(modifier = Modifier.height(32.dp))

    Text(
        text = "Phone Number",
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        modifier = Modifier.align(Alignment.Start)
    )

    Spacer(modifier = Modifier.height(8.dp))

    Row(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = "+ 91",
            onValueChange = {},
            enabled = false,
            modifier = Modifier
                .width(80.dp)
                .height(56.dp),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = Color.Black,
                disabledBorderColor = Color.LightGray,
                disabledContainerColor = Color.Transparent
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.width(16.dp))

        OutlinedTextField(
            value = phoneNumber,
            onValueChange = {
                if (it.length <= 10 && it.all { char -> char.isDigit() }) onPhoneNumberChange(it)
            },
            placeholder = {
                Text(
                    "Enter phone number",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp)
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = "Phone Icon",
                    tint = Color.Gray
                )
            },
            modifier = Modifier
                .weight(1f)
                .height(56.dp),
            shape = RoundedCornerShape(8.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedBorderColor = Color(0xFFE53935),
                unfocusedBorderColor = Color.LightGray
            )
        )
    }

    Spacer(modifier = Modifier.height(16.dp))

    Text(
        text = "Enter your mobile number to receive an OTP for verification.",
        style = MaterialTheme.typography.bodySmall.copy(
            color = Color.Gray,
            lineHeight = 16.sp
        ),
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(24.dp))

    Button(
        onClick = onSendOtp,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFF44336)
        ),
        enabled = !isLoading,
        shape = RoundedCornerShape(8.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
        } else {
            Text(
                text = "Send OTP",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }

    Spacer(modifier = Modifier.height(24.dp))

    val annotatedString = buildAnnotatedString {
        append("Don't have an account? ")
        withStyle(style = SpanStyle(color = Color(0xFFE53935), fontWeight = FontWeight.Bold)) {
            append("Sign up")
        }
    }

    val context = LocalContext.current
    Text(
        text = annotatedString,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.clickable { 
            Toast.makeText(context, "Please enter your mobile number above to Register", Toast.LENGTH_SHORT).show()
        }
    )
}

@Composable
fun ColumnScope.OtpInputContent(
    phoneNumber: String,
    isLoading: Boolean = false,
    onVerify: (String) -> Unit,
    onResendOtp: () -> Unit,
    onBack: () -> Unit
) {
    var otpValue by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxWidth()) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.CenterStart)
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = Color.Gray
            )
        }
    }

    Text(
        text = "Verification Code",
        style = MaterialTheme.typography.headlineSmall.copy(
            fontWeight = FontWeight.Bold,
            color = Color(0xFF333333)
        )
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
        text = "We have sent the verification code to",
        style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray)
    )
    Text(
        text = "+91 $phoneNumber",
        style = MaterialTheme.typography.bodyMedium.copy(
            color = Color.Black,
            fontWeight = FontWeight.Bold
        )
    )

    Spacer(modifier = Modifier.height(32.dp))

    BasicTextField(
        value = otpValue,
        onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) otpValue = it },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        decorationBox = { innerTextField ->
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                repeat(6) { index ->
                    val char = when {
                        index >= otpValue.length -> ""
                        else -> otpValue[index].toString()
                    }
                    val isFocused = otpValue.length == index

                    Box(
                        modifier = Modifier
                            .width(45.dp)
                            .height(55.dp)
                            .padding(4.dp)
                            .background(
                                color = Color(0xFFF5F5F5),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .border(
                                width = if (isFocused) 2.dp else 1.dp,
                                color = if (isFocused) Color(0xFFE53935) else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = char,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            Box(Modifier.size(0.dp)) { innerTextField() }
        }
    )

    Spacer(modifier = Modifier.height(24.dp))

    Button(
        onClick = { onVerify(otpValue) },
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336)),
        shape = RoundedCornerShape(8.dp),
        enabled = otpValue.length == 6 && !isLoading
    ) {
        if (isLoading) {
            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
        } else {
            Text(
                text = "Verify",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Didn't receive code? ",
            style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray)
        )
        Text(
            text = "Resend Again",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = Color(0xFFE53935),
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier.clickable {
                if (!isLoading) onResendOtp()
            }
        )
    }
}

@Composable
fun SuccessScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Done,
            contentDescription = "Success",
            tint = Color(0xFF4CAF50),
            modifier = Modifier.size(100.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Verification Successful!",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Welcome to BloodBridge",
            style = MaterialTheme.typography.bodyLarge.copy(
                color = Color.Gray
            )
        )

        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = { /* Navigate to Dashboard */ },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Go to Dashboard")
        }
    }
}


@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    BloodBridgeTheme {
        LoginScreenContent(
            step = LoginStep.InputPhone,
            phoneNumber = "",
            onPhoneNumberChange = {},
            isLoading = false,
            onSendOtp = {},
            onVerify = {},
            onResendOtp = {},
            onRegistrationComplete = {},
            userBloodGroup = "O+",
            onBack = {},
            onLogout = {}
        )
    }
}