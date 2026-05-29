package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.RealEstateViewModel
import com.example.ui.theme.BrandPrimary

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val vm: RealEstateViewModel = viewModel()
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "auth"
                ) {
                    // Auth Flow (Welcome -> Login -> Register -> OTP -> Main)
                    composable("auth") {
                        AuthScreens(
                            viewModel = vm,
                            onAuthSuccess = {
                                navController.navigate("main") {
                                    popUpTo("auth") { inclusive = true }
                                }
                            }
                        )
                    }

                    // Main App Scaffold Navigation (Bottom Bar Tabs)
                    composable("main") {
                        MainAppScaffold(
                            viewModel = vm,
                            onNavigateToDetail = { propertyId ->
                                navController.navigate("property_detail/$propertyId")
                            },
                            onNavigateToChatDetail = { partnerId ->
                                navController.navigate("chat_detail/$partnerId")
                            },
                            onLogout = {
                                navController.navigate("auth") {
                                    popUpTo("main") { inclusive = true }
                                }
                            }
                        )
                    }

                    // Property Details subscreen (arguments parsed)
                    composable(
                        route = "property_detail/{propertyId}",
                        arguments = listOf(navArgument("propertyId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val propertyId = backStackEntry.arguments?.getLong("propertyId") ?: 0L
                        PropertyDetailScreen(
                            viewModel = vm,
                            propertyId = propertyId,
                            onBack = { navController.popBackStack() },
                            onStartChat = { partnerId ->
                                vm.startChatWith(partnerId)
                                navController.navigate("chat_detail/$partnerId")
                            }
                        )
                    }

                    // Chat detail message dashboard subscreen
                    composable(
                        route = "chat_detail/{partnerId}",
                        arguments = listOf(navArgument("partnerId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val partnerId = backStackEntry.arguments?.getLong("partnerId") ?: 0L
                        ChatDetailScreen(
                            viewModel = vm,
                            partnerId = partnerId,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}

// Inner tab-scaffold coordinating Bottom navigation items and Admin states
@Composable
fun MainAppScaffold(
    viewModel: RealEstateViewModel,
    onNavigateToDetail: (Long) -> Unit,
    onNavigateToChatDetail: (Long) -> Unit,
    onLogout: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    var selectedTab by remember { mutableStateOf(0) }

    // Conditional Tabs listing based on Role (Admins see administrative tools)
    val tabs = remember(currentUser) {
        if (currentUser?.role == "Admin") {
            listOf("Home", "Saved", "Post Ad", "Inbox", "Admin Panel", "Profile")
        } else {
            listOf("Home", "Saved", "Post Ad", "Inbox", "Profile")
        }
    }

    // Ensure selectedTab is within index range of current tabs on role or logout updates
    LaunchedEffect(tabs) {
        if (selectedTab >= tabs.size) {
            selectedTab = 0
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                windowInsets = WindowInsets.navigationBars,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                tabs.forEachIndexed { index, tabTitle ->
                    val selected = selectedTab == index
                    NavigationBarItem(
                        selected = selected,
                        onClick = { selectedTab = index },
                        label = { Text(tabTitle, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        icon = {
                            Icon(
                                imageVector = when (tabTitle) {
                                    "Home" -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
                                    "Saved" -> if (selected) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder
                                    "Post Ad" -> if (selected) Icons.Filled.AddCircle else Icons.Outlined.AddCircleOutline
                                    "Inbox" -> if (selected) Icons.Filled.Mail else Icons.Outlined.MailOutline
                                    "Admin Panel" -> if (selected) Icons.Filled.Assessment else Icons.Outlined.Assessment
                                    else -> if (selected) Icons.Filled.AccountCircle else Icons.Outlined.AccountCircle
                                },
                                contentDescription = tabTitle
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BrandPrimary,
                            selectedTextColor = BrandPrimary,
                            indicatorColor = BrandPrimary.copy(alpha = 0.12f)
                        ),
                        modifier = Modifier.testTag("nav_tab_${tabTitle.lowercase().replace(" ", "_")}")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val currentTab = tabs.getOrNull(selectedTab) ?: "Home"
            when (currentTab) {
                "Home" -> HomeScreen(
                    viewModel = viewModel,
                    onNavigateToPropertyDetail = onNavigateToDetail
                )
                "Saved" -> FavoritesScreen(
                    viewModel = viewModel,
                    onNavigateToPropertyDetail = onNavigateToDetail
                )
                "Post Ad" -> AddListingScreen(
                    viewModel = viewModel,
                    onSuccess = { selectedTab = 0 } // return home on success
                )
                "Inbox" -> ChatListScreen(
                    viewModel = viewModel,
                    onNavigateToChatDetail = onNavigateToChatDetail
                )
                "Admin Panel" -> AdminScreen(
                    viewModel = viewModel
                )
                else -> ProfileScreen(
                    viewModel = viewModel,
                    onLogout = onLogout
                )
            }
        }
    }
}
