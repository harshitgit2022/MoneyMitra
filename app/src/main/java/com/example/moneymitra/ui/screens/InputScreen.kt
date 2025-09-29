package com.example.moneymitra.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.moneymitra.viewmodel.InputViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputScreen(
    navController: NavController,
    viewModel: InputViewModel = hiltViewModel(),
    showBackButton: Boolean = true  // Add parameter to show/hide back button
) {
    var income by remember { mutableStateOf("") }
    var expenses by remember { mutableStateOf("") }
    var incomeSource by remember { mutableStateOf("") }
    var familySize by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var education by remember { mutableStateOf("") }

    var isVisible by remember { mutableStateOf(false) }
    var currentStep by remember { mutableStateOf(0) }
    var isLoading by remember { mutableStateOf(false) }

    val isSaving by viewModel.isSaving.collectAsState()
    val saveError by viewModel.saveError.collectAsState()

    LaunchedEffect(Unit) {
        delay(300)
        isVisible = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF2196F3),
                        Color(0xFF21CBF3),
                        Color(0xFFE3F2FD)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Top App Bar
            TopAppBar(
                title = {
                    Text(
                        "Profile Setup",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    if (showBackButton) {
                        @androidx.compose.runtime.Composable {
                            IconButton(
                                onClick = { navController.popBackStack() }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White
                                )
                            }
                        }
                    } else null
                },
                actions = {
                    TextButton(
                        onClick = {
                            isLoading = true
                            viewModel.saveData(0, 0) // Save defaults
                            navController.navigate("dashboard") {
                                popUpTo("input") { inclusive = true }
                            }
                        },
                        enabled = !isSaving && !isLoading
                    ) {
                        Text(
                            "Skip",
                            color = Color.White.copy(alpha = 0.9f),
                            fontWeight = FontWeight.Medium
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                // Header Section
                AnimatedVisibility(
                    visible = isVisible,
                    enter = slideInVertically(
                        initialOffsetY = { -it },
                        animationSpec = tween(600)
                    ) + fadeIn(animationSpec = tween(600))
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Card(
                            modifier = Modifier.size(80.dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White.copy(alpha = 0.9f)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "User Profile",
                                    modifier = Modifier.size(40.dp),
                                    tint = Color(0xFF2196F3)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Let's Get Started",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp
                            ),
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "Tell us about your financial profile",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.9f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Progress Indicator
                AnimatedVisibility(
                    visible = isVisible,
                    enter = fadeIn(animationSpec = tween(800, delayMillis = 400))
                ) {
                    LinearProgressIndicator(
                        progress = { (currentStep + 1) / 6f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.3f)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Form Section
                AnimatedVisibility(
                    visible = isVisible,
                    enter = slideInVertically(
                        initialOffsetY = { it },
                        animationSpec = tween(800, delayMillis = 600)
                    ) + fadeIn(animationSpec = tween(800, delayMillis = 600))
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            Text(
                                text = "Basic Information",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color(0xFF2196F3)
                            )

                            // Income Source
                            EnhancedTextField(
                                value = incomeSource,
                                onValueChange = {
                                    incomeSource = it
                                    currentStep = 0
                                },
                                label = "Income Source",
                                placeholder = "e.g., Job, Business, Freelance",
                                icon = Icons.Default.PlayArrow
                            )

                            // Family Size
                            EnhancedTextField(
                                value = familySize,
                                onValueChange = {
                                    familySize = it
                                    currentStep = 1
                                },
                                label = "Family Size",
                                placeholder = "Number of family members",
                                icon = Icons.Default.ShoppingCart,
                                keyboardType = KeyboardType.Number
                            )

                            // Location
                            EnhancedTextField(
                                value = location,
                                onValueChange = {
                                    location = it
                                    currentStep = 2
                                },
                                label = "Location",
                                placeholder = "Your city/state",
                                icon = Icons.Default.LocationOn
                            )

                            // Education
                            EnhancedTextField(
                                value = education,
                                onValueChange = {
                                    education = it
                                    currentStep = 3
                                },
                                label = "Education Level",
                                placeholder = "e.g., Graduate, Post Graduate",
                                icon = Icons.Default.Star
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Financial Details",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color(0xFF2196F3)
                            )

                            // Monthly Income
                            EnhancedTextField(
                                value = income,
                                onValueChange = {
                                    income = it
                                    currentStep = 4
                                },
                                label = "Monthly Income",
                                placeholder = "Enter your monthly income",
                                icon = Icons.Default.AccountBox,
                                keyboardType = KeyboardType.Number,
                                prefix = "₹"
                            )

                            // Monthly Expenses
                            EnhancedTextField(
                                value = expenses,
                                onValueChange = {
                                    expenses = it
                                    currentStep = 5
                                },
                                label = "Monthly Expenses",
                                placeholder = "Enter your monthly expenses",
                                icon = Icons.Default.Refresh,
                                keyboardType = KeyboardType.Number,
                                prefix = "₹"
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Show error if any
                            saveError?.let { error ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.errorContainer
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Warning,
                                            contentDescription = "Error",
                                            tint = MaterialTheme.colorScheme.onErrorContainer,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = error,
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                }
                            }

                            // Continue Button
                            Button(
                                onClick = {
                                    isLoading = true
                                    val incomeValue = income.toIntOrNull() ?: 0
                                    val expensesValue = expenses.toIntOrNull() ?: 0
                                    viewModel.saveData(incomeValue, expensesValue)
                                    navController.navigate("dashboard") {
                                        popUpTo("input") { inclusive = true }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF2196F3)
                                ),
                                shape = RoundedCornerShape(16.dp),
                                elevation = ButtonDefaults.buttonElevation(
                                    defaultElevation = 8.dp,
                                    pressedElevation = 4.dp
                                ),
                                enabled = !isSaving && !isLoading
                            ) {
                                if (isSaving || isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = Color.White
                                    )
                                } else {
                                    Row(
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Continue to Dashboard",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = "Continue",
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EnhancedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    icon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    prefix: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color(0xFF2196F3)
            )
        },
        prefix = prefix?.let { { Text(it) } },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF2196F3),
            focusedLabelColor = Color(0xFF2196F3),
            cursorColor = Color(0xFF2196F3)
        ),
        singleLine = true
    )
}