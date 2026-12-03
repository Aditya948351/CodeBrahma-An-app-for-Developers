package com.example.codebrahma.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.codebrahma.R
import com.example.codebrahma.data.model.UserProfile
import com.example.codebrahma.ui.compiler.PythonRunnerScreen
import com.example.codebrahma.ui.components.WebToolScreen
import com.example.codebrahma.ui.home.HomeScreen
import com.example.codebrahma.ui.news.TechNewsScreen
import com.example.codebrahma.ui.productivity.BookmarksScreen
import com.example.codebrahma.ui.productivity.TasksScreen
import com.example.codebrahma.ui.profile.ProfileScreen
import com.example.codebrahma.ui.settings.SettingsScreen
import com.example.codebrahma.ui.snippets.SnippetsScreen
import kotlinx.coroutines.launch

private data class NavItem(
    val screen: Screen,
    val icon: ImageVector,
    val label: String
)

private val BOTTOM_NAV_ITEMS = listOf(
    NavItem(Screen.Home, Icons.Default.Home, "Home"),
    NavItem(Screen.Snippets, Icons.Default.Code, "Snippets"),
    NavItem(Screen.PythonRunner, Icons.Default.PlayArrow, "Run"),
    NavItem(Screen.AIDebugAssistant, Icons.Default.SmartToy, "AI Bot"),
    NavItem(Screen.Profile, Icons.Default.Person, "Profile")
)

private val DRAWER_ITEMS = listOf(
    NavItem(Screen.Tasks, Icons.Default.CheckCircle, "Tasks & Reminders"),
    NavItem(Screen.Bookmarks, Icons.Default.Bookmark, "Bookmarks"),
    NavItem(Screen.TechNews, Icons.Default.Newspaper, "Developer Insights"),
    NavItem(Screen.LearningPaths, Icons.Default.Route, "AI Learning Paths"),
    NavItem(Screen.CodeOptimizer, Icons.Default.Speed, "Code Optimizer"),
    NavItem(Screen.CodeScanner, Icons.Default.DocumentScanner, "Code Scanner (OCR)"),
    NavItem(Screen.Settings, Icons.Default.Settings, "Settings")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(
    userProfile: UserProfile?,
    onRefreshProfile: () -> Unit,
    onSignOut: () -> Unit
) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    fun navigateTo(screen: Screen) {
        navController.navigate(screen.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AsyncImage(
                        model = userProfile?.photoUrl,
                        contentDescription = "Profile Picture",
                        placeholder = painterResource(id = R.drawable.github),
                        error = painterResource(id = R.drawable.github),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = userProfile?.name?.ifBlank { "CodeBrahma" } ?: "CodeBrahma",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (!userProfile?.email.isNullOrBlank()) {
                        Text(
                            text = userProfile?.email.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                HorizontalDivider()
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 8.dp)
                ) {
                    DRAWER_ITEMS.forEach { item ->
                        NavigationDrawerItem(
                            label = { Text(item.label) },
                            selected = currentRoute == item.screen.route,
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            onClick = {
                                scope.launch { drawerState.close() }
                                navigateTo(item.screen)
                            },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("CodeBrahma", fontWeight = FontWeight.SemiBold) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Open menu")
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    BOTTOM_NAV_ITEMS.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.screen.route,
                            onClick = { navigateTo(item.screen) },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                composable(Screen.Home.route) {
                    HomeScreen(userProfile = userProfile, onNavigate = ::navigateTo)
                }
                composable(Screen.Snippets.route) {
                    SnippetsScreen()
                }
                composable(Screen.PythonRunner.route) {
                    PythonRunnerScreen()
                }
                composable(Screen.AIDebugAssistant.route) {
                    WebToolScreen(
                        url = "https://adityabot.ccbp.tech",
                        title = "AI Debug Assistant"
                    )
                }
                composable(Screen.Profile.route) {
                    ProfileScreen(
                        userProfile = userProfile,
                        onRefreshProfile = onRefreshProfile,
                        onSignOut = onSignOut
                    )
                }
                composable(Screen.Tasks.route) {
                    TasksScreen()
                }
                composable(Screen.Bookmarks.route) {
                    BookmarksScreen()
                }
                composable(Screen.TechNews.route) {
                    TechNewsScreen()
                }
                composable(Screen.LearningPaths.route) {
                    WebToolScreen(
                        url = "https://roadmapk.ccbp.tech",
                        title = "AI Learning Paths"
                    )
                }
                composable(Screen.CodeOptimizer.route) {
                    WebToolScreen(
                        url = "https://apis-qgxq.onrender.com/",
                        title = "Code Optimizer"
                    )
                }
                composable(Screen.CodeScanner.route) {
                    WebToolScreen(
                        url = "https://ocr-varun.netlify.app/",
                        title = "Code Scanner"
                    )
                }
                composable(Screen.Settings.route) {
                    SettingsScreen(onSignOut = onSignOut)
                }
            }
        }
    }
}
