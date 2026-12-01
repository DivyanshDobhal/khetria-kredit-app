package com.kshetrakredit.app.ui.screens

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kshetrakredit.app.ui.theme.PrimaryYellow
import com.kshetrakredit.app.ui.theme.SecondaryOrange

@Composable
fun AuthScreen(
    isHindi: Boolean,
    isDarkTheme: Boolean,
    isLoading: Boolean,
    authError: String?,
    onToggleLanguage: () -> Unit,
    onToggleTheme: () -> Unit,
    onClearError: () -> Unit,
    onLogin: (email: String, password: String) -> Unit,
    onRegister: (name: String, email: String, password: String, role: String, phone: String?) -> Unit
) {
    var isRegisterMode by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var selectedRole by remember { mutableStateOf("BORROWER") }
    var localError by remember { mutableStateOf<String?>(null) }

    val displayedError = localError ?: authError

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Yellow Brick Hero Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(colors = listOf(PrimaryYellow, SecondaryOrange))
                )
                .padding(horizontal = 20.dp, vertical = 28.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isHindi) "क्षेत्र क्रेडिट" else "Kshetra Kredit",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1E2022)
                    )
                    Row {
                        TextButton(onClick = onToggleLanguage) {
                            Text(
                                text = if (isHindi) "EN" else "हिंदी",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E2022)
                            )
                        }
                        IconButton(onClick = onToggleTheme) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Theme",
                                tint = Color(0xFF1E2022)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isHindi) {
                        "ग्रामीण और सामुदायिक P2P ऋण मंच"
                    } else {
                        "Peer-to-Peer Community Lending in INR"
                    },
                    fontSize = 14.sp,
                    color = Color(0xFF2B2E31),
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Mode Switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !isRegisterMode,
                    onClick = {
                        isRegisterMode = false
                        localError = null
                        onClearError()
                    },
                    label = {
                        Text(
                            text = if (isHindi) "लॉगिन करें" else "Sign In",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryYellow,
                        selectedLabelColor = Color(0xFF1E2022)
                    )
                )
                FilterChip(
                    selected = isRegisterMode,
                    onClick = {
                        isRegisterMode = true
                        localError = null
                        onClearError()
                    },
                    label = {
                        Text(
                            text = if (isHindi) "नया खाता बनाएं" else "Create Account",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryYellow,
                        selectedLabelColor = Color(0xFF1E2022)
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isRegisterMode) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        localError = null
                        onClearError()
                    },
                    label = { Text(if (isHindi) "पूरा नाम" else "Full Name") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (isHindi) "अपनी भूमिका चुनें" else "Select Account Role",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilterChip(
                        selected = selectedRole == "BORROWER",
                        onClick = { selectedRole = "BORROWER" },
                        label = {
                            Text(if (isHindi) "उधारकर्ता (Borrower)" else "Borrower")
                        },
                        leadingIcon = { Icon(Icons.Default.Agriculture, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryYellow,
                            selectedLabelColor = Color(0xFF1E2022)
                        )
                    )
                    FilterChip(
                        selected = selectedRole == "LENDER",
                        onClick = { selectedRole = "LENDER" },
                        label = {
                            Text(if (isHindi) "निवेशक (Lender)" else "Lender")
                        },
                        leadingIcon = { Icon(Icons.Default.AccountBalance, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryYellow,
                            selectedLabelColor = Color(0xFF1E2022)
                        )
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    localError = null
                    onClearError()
                },
                label = { Text(if (isHindi) "ईमेल पता" else "Email Address") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            if (isRegisterMode) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(if (isHindi) "फ़ोन नंबर (वैकल्पिक)" else "Phone Number (Optional)") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    localError = null
                    onClearError()
                },
                label = { Text(if (isHindi) "पासवर्ड" else "Password") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "Toggle password visibility"
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            if (!displayedError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = displayedError,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    val trimmedEmail = email.trim()
                    when {
                        isRegisterMode && name.trim().isEmpty() -> {
                            localError = if (isHindi) "कृपया पूरा नाम दर्ज करें" else "Please enter your full name."
                        }
                        !trimmedEmail.contains("@") || !trimmedEmail.contains(".") -> {
                            localError = if (isHindi) "कृपया मान्य ईमेल दर्ज करें" else "Please enter a valid email address."
                        }
                        password.length < 6 -> {
                            localError = if (isHindi) "पासवर्ड कम से कम 6 अक्षरों का होना चाहिए" else "Password must be at least 6 characters."
                        }
                        isRegisterMode -> {
                            onRegister(name, trimmedEmail, password, selectedRole, phone)
                        }
                        else -> {
                            onLogin(trimmedEmail, password)
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryYellow,
                    contentColor = Color(0xFF1E2022)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = Color(0xFF1E2022)
                    )
                } else {
                    Text(
                        text = if (isRegisterMode) {
                            if (isHindi) "खाता बनाएं" else "Create Account"
                        } else {
                            if (isHindi) "लॉगिन करें" else "Sign In"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}
