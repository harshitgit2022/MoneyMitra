package com.example.moneymitra.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.moneymitra.R
import com.example.moneymitra.viewmodel.DashboardViewModel
import kotlinx.coroutines.delay
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    onLoginClicked: () -> Unit,
    isLoggedIn: Boolean,
    viewModel: DashboardViewModel = hiltViewModel(),
    showBackButton: Boolean = false
) {
    // Collect state with default values to avoid crashes
    val income by viewModel.income.collectAsState()
    val expenses by viewModel.expenses.collectAsState()
    val vmIsLoggedIn by viewModel.isLoggedIn.collectAsState()

    // Use the actual login state from ViewModel
    val actualIsLoggedIn = vmIsLoggedIn

    var isVisible by remember { mutableStateOf(false) }
    val savings = income - expenses
    val savingsPercentage = if (income > 0) ((savings.toFloat() / income) * 100).toInt() else 0

    // Sample AI suggestions - make them dynamic based on actual data
    val aiSuggestions = listOf(
        if (actualIsLoggedIn && expenses > 0) "Consider reducing mobile recharge by ₹200/month" else "Login to see personalized suggestions",
        if (actualIsLoggedIn && income > 0) "You can save ₹500 on entertainment expenses" else "Track your expenses for better insights",
        if (actualIsLoggedIn) "Great job! You're saving ${savingsPercentage}% of your income" else "Start tracking to see your savings rate",
        "Try the 50-30-20 rule for better budgeting"
    )

    // Sample expense categories - show only when logged in and has data
    val expenseCategories = if (actualIsLoggedIn && expenses > 0) {
        listOf(
            ExpenseCategory("Shopping", minOf(expenses / 2, 40), Icons.Default.ShoppingCart, Color(0xFFFECEA8)),
            ExpenseCategory("Food", minOf(expenses / 3, 30), Icons.Default.Person, Color(0xFFFF6B6B))
        )
    } else {
        emptyList()
    }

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
                        Color(0xFF667eea),
                        Color(0xFF764ba2),
                        Color(0xFFF5F7FA)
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
                        if (actualIsLoggedIn) "Dashboard" else "Welcome to MoneyMitra",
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
                    if (actualIsLoggedIn) {
                        IconButton(
                            onClick = {
                                navController.navigate("input")
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Profile",
                                tint = Color.White
                            )
                        }
                        IconButton(
                            onClick = {
                                // Handle settings or logout
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Settings",
                                tint = Color.White
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Header Section
                item {
                    AnimatedVisibility(
                        visible = isVisible,
                        enter = slideInVertically(
                            initialOffsetY = { -it },
                            animationSpec = tween(600)
                        ) + fadeIn(animationSpec = tween(600))
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White.copy(alpha = 0.95f)
                            ),
                            shape = RoundedCornerShape(20.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = if (actualIsLoggedIn) "Welcome Back!" else "Welcome!",
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color(0xFF2C3E50)
                                    )
                                    Text(
                                        text = if (actualIsLoggedIn) "Here's your financial summary" else "Login to see your financial data",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.Gray
                                    )
                                }

                                if (!actualIsLoggedIn) {
                                    Button(
                                        onClick = onLoginClicked,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF667eea)
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Lock,
                                                contentDescription = "Login",
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Login")
                                        }
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF667eea)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = "Profile",
                                            tint = Color.White,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Financial Overview Cards
                item {
                    AnimatedVisibility(
                        visible = isVisible,
                        enter = slideInVertically(
                            initialOffsetY = { it },
                            animationSpec = tween(800, delayMillis = 400)
                        ) + fadeIn(animationSpec = tween(800, delayMillis = 400))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Income Card
                            FinancialCard(
                                title = "Income",
                                amount = income,
                                icon = painterResource(id = R.drawable.privacy),
                                color = Color(0xFF4CAF50),
                                modifier = Modifier.weight(1f),
                                isLoggedIn = actualIsLoggedIn
                            )

                            // Expenses Card
                            FinancialCard(
                                title = "Expenses",
                                amount = expenses,
                                icon = painterResource(id = R.drawable.wallet),
                                color = Color(0xFFFF5722),
                                modifier = Modifier.weight(1f),
                                isLoggedIn = actualIsLoggedIn
                            )
                        }
                    }
                }

                // Savings Card
                item {
                    AnimatedVisibility(
                        visible = isVisible,
                        enter = slideInHorizontally(
                            initialOffsetX = { -it },
                            animationSpec = tween(800, delayMillis = 600)
                        ) + fadeIn(animationSpec = tween(800, delayMillis = 600))
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = if (savings >= 0) Color(0xFF4CAF50) else Color(0xFFFF5722)
                            ),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = if (actualIsLoggedIn) {
                                            if (savings >= 0) "Total Savings" else "Deficit"
                                        } else "Login to Track Savings",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                    Text(
                                        text = if (actualIsLoggedIn) "₹${abs(savings)}" else "₹0",
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color.White
                                    )
                                    Text(
                                        text = if (actualIsLoggedIn) "${savingsPercentage}% of income" else "Start tracking today",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.8f)
                                    )
                                }

                                Icon(
                                    imageVector = if (actualIsLoggedIn) {
                                        if (savings >= 0) Icons.Default.ThumbUp else Icons.Default.Warning
                                    } else Icons.Default.Lock,
                                    contentDescription = "Savings",
                                    modifier = Modifier.size(48.dp),
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }

                // Expense Categories - only show if logged in and has expenses
                if (expenseCategories.isNotEmpty()) {
                    item {
                        AnimatedVisibility(
                            visible = isVisible,
                            enter = slideInVertically(
                                initialOffsetY = { it },
                                animationSpec = tween(800, delayMillis = 800)
                            ) + fadeIn(animationSpec = tween(800, delayMillis = 800))
                        ) {
                            Column {
                                Text(
                                    text = "Expense Breakdown",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color.White,
                                    modifier = Modifier.padding(bottom = 16.dp)
                                )

                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(expenseCategories) { category ->
                                        ExpenseCategoryCard(category = category)
                                    }
                                }
                            }
                        }
                    }
                }

                // AI Suggestions
                item {
                    AnimatedVisibility(
                        visible = isVisible,
                        enter = slideInVertically(
                            initialOffsetY = { it },
                            animationSpec = tween(800, delayMillis = 1000)
                        ) + fadeIn(animationSpec = tween(800, delayMillis = 1000))
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            shape = RoundedCornerShape(20.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                        contentDescription = "AI Insights",
                                        modifier = Modifier.size(32.dp),
                                        tint = Color(0xFF4D75DA)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "AI Financial Insights",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color(0xFF2C3E50)
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                aiSuggestions.forEachIndexed { index, suggestion ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = Color(0xFFF8F9FA)
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = when (index) {
                                                    0 -> if (actualIsLoggedIn) Icons.Default.Refresh else Icons.Default.Lock
                                                    1 -> if (actualIsLoggedIn) Icons.Default.Home else Icons.Default.Info
                                                    2 -> if (actualIsLoggedIn) Icons.Default.ThumbUp else Icons.Default.ThumbUp
                                                    else -> Icons.Default.AccountBox
                                                },
                                                contentDescription = "Suggestion",
                                                modifier = Modifier.size(20.dp),
                                                tint = Color(0xFF667eea)
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                text = suggestion,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = Color(0xFF2C3E50)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick Actions
                item {
                    AnimatedVisibility(
                        visible = isVisible,
                        enter = slideInVertically(
                            initialOffsetY = { it },
                            animationSpec = tween(800, delayMillis = 1200)
                        ) + fadeIn(animationSpec = tween(800, delayMillis = 1200))
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            shape = RoundedCornerShape(20.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp)
                            ) {
                                Text(
                                    text = "Quick Actions",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color(0xFF2C3E50),
                                    modifier = Modifier.padding(bottom = 16.dp)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    QuickActionButton(
                                        icon = Icons.Default.Add,
                                        title = "Add Expense",
                                        color = Color(0xFFFF6B6B),
                                        onClick = { navController.navigate("expense") },
                                        modifier = Modifier.weight(1f),
                                        enabled = actualIsLoggedIn
                                    )

                                    QuickActionButton(
                                        icon = Icons.Default.Info,
                                        title = "Update Profile",
                                        color = Color(0xFF4CAF50),
                                        onClick = { navController.navigate("input") },
                                        modifier = Modifier.weight(1f),
                                        enabled = true
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FinancialCard(
    title: String,
    amount: Int,
    icon: Painter,
    color: Color,
    modifier: Modifier = Modifier,
    isLoggedIn: Boolean = true
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (isLoggedIn) color else color.copy(alpha = 0.6f)
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                painter = icon,
                contentDescription = title,
                modifier = Modifier.size(32.dp),
                tint = Color.White.copy(alpha = if (isLoggedIn) 1f else 0.7f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = if (isLoggedIn) 0.9f else 0.7f),
                textAlign = TextAlign.Center
            )

            Text(
                text = if (isLoggedIn) "₹$amount" else "₹--",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White.copy(alpha = if (isLoggedIn) 1f else 0.7f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ExpenseCategoryCard(category: ExpenseCategory) {
    Card(
        modifier = Modifier.width(120.dp),
        colors = CardDefaults.cardColors(
            containerColor = category.color.copy(alpha = 0.1f)
        ),
        shape = RoundedCornerShape(16.dp),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = category.icon,
                contentDescription = category.name,
                modifier = Modifier.size(24.dp),
                tint = category.color
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = category.name,
                style = MaterialTheme.typography.bodySmall,
                color = category.color,
                textAlign = TextAlign.Center
            )

            Text(
                text = "₹${category.amount}",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = category.color,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun QuickActionButton(
    icon: ImageVector,
    title: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val safeClick: () -> Unit = if (enabled) {
        onClick
    } else {
        {}
    }

    Card(
        onClick = safeClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = if (enabled) 0.1f else 0.05f)
        ),
        shape = RoundedCornerShape(12.dp),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier.size(24.dp),
                tint = color.copy(alpha = if (enabled) 1f else 0.5f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF2C3E50).copy(alpha = if (enabled) 1f else 0.5f),
                textAlign = TextAlign.Center
            )
        }
    }
}

data class ExpenseCategory(
    val name: String,
    val amount: Int,
    val icon: ImageVector,
    val color: Color
)