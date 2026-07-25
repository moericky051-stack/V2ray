package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.model.VpnStatus
import com.example.ui.V2RayViewModel
import com.example.ui.screens.*
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.V2RayVpnTheme
import com.example.vpn.V2RayVpnManager

class MainActivity : ComponentActivity() {

    private val viewModel: V2RayViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val userSettings by viewModel.userSettings.collectAsState()

            V2RayVpnTheme(darkTheme = userSettings.isDarkMode) {
                MainAppNavHost(viewModel = viewModel)
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 999 && resultCode == RESULT_OK) {
            viewModel.selectedServer.value?.let { server ->
                V2RayVpnManager.startVpn(this, server)
            }
        }
    }
}

@Composable
fun MainAppNavHost(viewModel: V2RayViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "splash",
        modifier = Modifier.fillMaxSize()
    ) {
        composable("splash") {
            SplashScreen(
                onSplashFinished = {
                    navController.navigate("onboarding") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            )
        }

        composable("onboarding") {
            OnboardingScreen(
                onOnboardingFinished = {
                    navController.navigate("login") {
                        popUpTo("onboarding") { inclusive = true }
                    }
                }
            )
        }

        composable("login") {
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = {
                    navController.navigate("main") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("main") {
            MainContainerScreen(
                viewModel = viewModel,
                onNavigateToImport = { navController.navigate("import") },
                onNavigateToProfile = { navController.navigate("profile") },
                onNavigateToAbout = { navController.navigate("about") },
                onNavigateToPrivacy = { navController.navigate("privacy") },
                onNavigateToTerms = { navController.navigate("terms") }
            )
        }

        composable("import") {
            ImportConfigScreen(
                viewModel = viewModel,
                onBackPress = { navController.popBackStack() }
            )
        }

        composable("profile") {
            ProfileScreen(
                viewModel = viewModel,
                onBackPress = { navController.popBackStack() }
            )
        }

        composable("about") {
            AboutScreen(
                onBackPress = { navController.popBackStack() }
            )
        }

        composable("privacy") {
            PrivacyPolicyScreen(
                onBackPress = { navController.popBackStack() }
            )
        }

        composable("terms") {
            TermsScreen(
                onBackPress = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun MainContainerScreen(
    viewModel: V2RayViewModel,
    onNavigateToImport: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateToPrivacy: () -> Unit,
    onNavigateToTerms: () -> Unit
) {
    var selectedBottomTab by remember { mutableIntStateOf(0) }

    val bottomNavItems = listOf(
        Triple("Home", Icons.Default.Shield, 0),
        Triple("Servers", Icons.Default.Dns, 1),
        Triple("Subs", Icons.Default.RssFeed, 2),
        Triple("Favorites", Icons.Default.Star, 3),
        Triple("Settings", Icons.Default.Settings, 4)
    )

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = NeonCyan,
                tonalElevation = 8.dp
            ) {
                bottomNavItems.forEach { (title, icon, index) ->
                    val isSelected = selectedBottomTab == index
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { selectedBottomTab = index },
                        icon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = title,
                                tint = if (isSelected) NeonCyan else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        label = {
                            Text(
                                text = title,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) NeonCyan else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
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
            when (selectedBottomTab) {
                0 -> HomeScreen(
                    viewModel = viewModel,
                    onNavigateToServerList = { selectedBottomTab = 1 },
                    onNavigateToImport = onNavigateToImport,
                    onNavigateToSettings = { selectedBottomTab = 4 }
                )
                1 -> ServerListScreen(
                    viewModel = viewModel,
                    onServerSelected = { selectedBottomTab = 0 },
                    onBackPress = { selectedBottomTab = 0 }
                )
                2 -> SubscriptionScreen(
                    viewModel = viewModel,
                    onNavigateToImport = onNavigateToImport,
                    onBackPress = { selectedBottomTab = 0 }
                )
                3 -> FavoritesScreen(
                    viewModel = viewModel,
                    onServerSelected = { selectedBottomTab = 0 },
                    onBackPress = { selectedBottomTab = 0 }
                )
                4 -> SettingsScreen(
                    viewModel = viewModel,
                    onNavigateToProfile = onNavigateToProfile,
                    onNavigateToAbout = onNavigateToAbout,
                    onNavigateToPrivacy = onNavigateToPrivacy,
                    onNavigateToTerms = onNavigateToTerms,
                    onBackPress = { selectedBottomTab = 0 }
                )
            }
        }
    }
}
