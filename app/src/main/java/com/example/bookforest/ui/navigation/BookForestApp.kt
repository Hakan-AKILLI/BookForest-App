package com.example.bookforest.ui.navigation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.bookforest.ui.screens.FocusScreen
import com.example.bookforest.ui.screens.ForestScreen
import com.example.bookforest.ui.screens.FriendsScreen
import com.example.bookforest.ui.screens.LibraryScreen
import com.example.bookforest.ui.screens.LoginScreen
import com.example.bookforest.ui.screens.StatsScreen
import com.example.bookforest.ui.theme.CreamBackground
import com.example.bookforest.ui.theme.ForestGreen
import com.example.bookforest.ui.theme.ForestMintContainer
import com.example.bookforest.ui.theme.SoftBeige
import com.example.bookforest.ui.theme.SurfaceWhite
import com.example.bookforest.ui.theme.TextSecondary
import com.example.bookforest.ui.viewmodel.BookForestViewModel

enum class AppTab(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    LIBRARY("library", "Kitaplığım", Icons.AutoMirrored.Rounded.MenuBook),
    FOCUS("focus", "Odaklan", Icons.Rounded.Timer),
    FOREST("forest", "Ormanım", Icons.Rounded.Park),
    FRIENDS("friends", "Arkadaşlar", Icons.Rounded.Group),
    STATS("stats", "İstatistikler", Icons.Rounded.BarChart)
}

@Composable
fun BookForestApp(viewModel: BookForestViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = {}
    )

    LaunchedEffect(uiState.social.isLoggedIn) {
        if (uiState.social.isLoggedIn && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    if (!uiState.social.isLoggedIn) {
        LoginScreen(
            socialState = uiState.social,
            onSignIn = viewModel::signIn,
            onSignUp = viewModel::signUp,
            onClearError = viewModel::clearSocialMessages
        )
        return
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: AppTab.LIBRARY.route

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = CreamBackground,
        bottomBar = {
            BookForestBottomBar(
                currentRoute = currentRoute,
                onSelectTab = { tab -> navigateToTab(tab.route) }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppTab.LIBRARY.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(AppTab.LIBRARY.route) {
                LibraryScreen(
                    uiState = uiState,
                    onAddManualBook = viewModel::addManualBook,
                    onUpdateBook = viewModel::updateBook,
                    onDeleteBook = viewModel::deleteBook,
                    onSearchQueryChange = viewModel::onSearchQueryChange,
                    onSearchBooks = { viewModel.searchBooks() },
                    onClearSearch = viewModel::clearSearch,
                    onFocusWithBook = { bookId ->
                        viewModel.selectFocusBook(bookId)
                        navigateToTab(AppTab.FOCUS.route)
                    }
                )
            }

            composable(AppTab.FOCUS.route) {
                FocusScreen(
                    uiState = uiState,
                    onSelectBook = viewModel::selectFocusBook,
                    onSelectDuration = viewModel::selectDuration,
                    onStartOrResume = viewModel::startOrResumeTimer,
                    onPause = viewModel::pauseTimer,
                    onAbandon = viewModel::abandonSession,
                    onCompleteSession = { pages ->
                        viewModel.completeSessionAndPlantTree(pages)
                        navigateToTab(AppTab.FOREST.route)
                    },
                    onDismissCompleteDialog = viewModel::dismissCompleteDialog,
                    onNavigateToLibrary = { navigateToTab(AppTab.LIBRARY.route) }
                )
            }

            composable(AppTab.FOREST.route) {
                ForestScreen(
                    uiState = uiState,
                    onDismissLevelUpMessage = viewModel::clearLevelUpMessage
                )
            }

            composable(AppTab.FRIENDS.route) {
                FriendsScreen(
                    socialState = uiState.social,
                    onSendFriendRequest = viewModel::sendFriendRequest,
                    onAcceptRequest = viewModel::acceptFriendRequest,
                    onRejectRequest = viewModel::removeFriendship,
                    onNudgeFriend = viewModel::nudgeFriend,
                    onSignOut = viewModel::signOut,
                    onClearMessages = viewModel::clearSocialMessages
                )
            }

            composable(AppTab.STATS.route) {
                StatsScreen(uiState = uiState)
            }
        }
    }
}

@Composable
private fun BookForestBottomBar(
    currentRoute: String,
    onSelectTab: (AppTab) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceWhite
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(thickness = 1.dp, color = SoftBeige)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppTab.entries.forEach { tab ->
                    val isSelected = currentRoute == tab.route
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) ForestMintContainer else Color.Transparent)
                            .clickable { onSelectTab(tab) }
                            .padding(vertical = 8.dp, horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (isSelected) ForestGreen else TextSecondary,
                            modifier = Modifier.size(21.dp)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = tab.label,
                            color = if (isSelected) ForestGreen else TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
