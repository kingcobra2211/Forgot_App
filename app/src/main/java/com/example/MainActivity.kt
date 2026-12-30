package com.example

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Build
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.ads.AdsManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import com.example.ui.update.AppVersionScreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.detail.MemoryDetailScreen
import com.example.ui.home.HomeScreen
import com.example.ui.profile.ClassificationMemoriesScreen
import com.example.ui.profile.SettingsScreen
import com.example.ui.remember.RememberScreen
import com.example.ui.reminders.RemindersScreen
import com.example.ui.search.SearchScreen
import com.example.ui.theme.AppTypography
import com.example.ui.theme.ForgotTheme
import com.example.ui.theme.ThemeRegistry
import com.example.ui.theme.ThemesScreen
import com.example.ui.utils.CategoryRegistry
import com.example.ui.utils.LanguageUtils
import com.example.ui.utils.LocalResponsiveMetrics
import com.example.ui.utils.ProvideResponsiveMetrics
import com.example.ui.viewmodel.MemoryViewModel

class MainActivity : ComponentActivity() {
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MemoryViewModel = viewModel()
            val updateViewModel: com.example.ui.viewmodel.UpdateViewModel = viewModel()
            val themeKey by viewModel.themeKey.collectAsState()
            val language by viewModel.language.collectAsState()

            ForgotTheme(themeKey = themeKey) {
                val activeTheme = ThemeRegistry.resolve(themeKey)
                SideEffect {
                    val useDarkSystemBarIcons = !activeTheme.isDark
                    WindowInsetsControllerCompat(window, window.decorView).apply {
                        isAppearanceLightStatusBars = useDarkSystemBarIcons
                        isAppearanceLightNavigationBars = useDarkSystemBarIcons
                    }
                }
                ProvideResponsiveMetrics {
                    MainAppCoordinator(
                        viewModel = viewModel,
                        updateViewModel = updateViewModel,
                        language = language
                    )
                }
            }
        }
    }
}

@Composable
fun MainAppCoordinator(
    viewModel: MemoryViewModel,
    updateViewModel: com.example.ui.viewmodel.UpdateViewModel,
    language: String
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val metrics = LocalResponsiveMetrics.current
    val isCompact = metrics.widthSizeClass == com.example.ui.utils.AppWindowWidthClass.Compact

    var showQuickAddDialog by remember { mutableStateOf(false) }
    var notificationPromptPending by remember { mutableStateOf(false) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { notificationPromptPending = false }

    var isSplashActive by remember { mutableStateOf(true) }

    var pendingMemoryId by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(1800)
        isSplashActive = false
    }

    LaunchedEffect(Unit) {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPromptPending = true
            notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel(
                "forgot_memory_reminders",
                "Memory reminders",
                android.app.NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for memory and medicine reminders"
                enableVibration(true)
                enableLights(true)
                setShowBadge(true)
            }
            context.getSystemService(android.app.NotificationManager::class.java)?.createNotificationChannel(channel)
        }

        val activity = context as? ComponentActivity
        val targetMemoryId = activity?.intent?.getIntExtra(com.example.data.repository.ReminderReceiver.EXTRA_MEMORY_ID, 0) ?: 0
        if (targetMemoryId != 0) {
            activity?.intent?.removeExtra(com.example.data.repository.ReminderReceiver.EXTRA_MEMORY_ID)
            pendingMemoryId = targetMemoryId
        }
    }

    LaunchedEffect(isSplashActive, notificationPromptPending) {
        if (!isSplashActive && !notificationPromptPending) {
            (context as? ComponentActivity)?.let(AdsManager::start)
        }
    }

    LaunchedEffect(pendingMemoryId, isSplashActive) {
        val id = pendingMemoryId
        if (id != null && !isSplashActive) {
            kotlinx.coroutines.delay(150)
            try {
                if (navController.currentDestination != null) {
                    navController.navigate("detail?memoryId=$id")
                    pendingMemoryId = null
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    val isUpdateAvailable by updateViewModel.isUpdateAvailable.collectAsState()
    var isNotificationBannerDismissed by remember { mutableStateOf(false) }

    // ... (rest of the setup logic remains same)
    val createDocumentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.performExportBackup(uri)
        }
    }

    val openDocumentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.performImportBackup(uri)
        }
    }

    val activeMemories by viewModel.activeMemories.collectAsState()
    val categoryUsageCounts: Map<String, Int> = remember(activeMemories) {
        activeMemories.groupBy { it.memory.category }.mapValues { it.value.size }
    }
    val sortedCategories = remember(categoryUsageCounts) {
        CategoryRegistry.categories.sortedByDescending { categoryUsageCounts[it.name] ?: 0 }
    }

    if (isSplashActive) {
        SplashScreen()
    } else {
        Row(modifier = Modifier.fillMaxSize()) {
        // 1. Adaptive Navigation Rail for non-compact screens
        if (!isCompact && currentRoute in listOf("home", "search", "reminders", "settings")) {
            NavigationRail(
                modifier = Modifier.fillMaxHeight(),
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                header = {
                    FloatingActionButton(
                        onClick = { showQuickAddDialog = true },
                        elevation = FloatingActionButtonDefaults.bottomAppBarFabElevation()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add")
                    }
                }
            ) {
                Spacer(Modifier.weight(1f))
                NavigationRailItem(
                    selected = currentRoute == "home",
                    onClick = { navController.navigate("home") { popUpTo("home") { inclusive = false } } },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text(LanguageUtils.getString("home_tab", language)) }
                )
                NavigationRailItem(
                    selected = currentRoute == "search",
                    onClick = { navController.navigate("search") { popUpTo("home") } },
                    icon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    label = { Text(LanguageUtils.getString("search_tab", language)) }
                )
                NavigationRailItem(
                    selected = currentRoute == "reminders",
                    onClick = { navController.navigate("reminders") { popUpTo("home") } },
                    icon = { Icon(Icons.Default.Notifications, contentDescription = "Reminders") },
                    label = { Text(LanguageUtils.getString("reminders_tab", language)) }
                )
                NavigationRailItem(
                    selected = currentRoute == "settings",
                    onClick = { navController.navigate("settings") { popUpTo("home") } },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text(LanguageUtils.getString("settings_tab", language)) }
                )
                Spacer(Modifier.weight(1f))
            }
        }

        Scaffold(
            modifier = Modifier.weight(1f),
            bottomBar = {
                val isPrimaryScreen = currentRoute in listOf("home", "search", "reminders", "settings")
                if (isPrimaryScreen && isCompact) {
                    val navBg = MaterialTheme.colorScheme.surface
                    val navBorder = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                    val navActive = MaterialTheme.colorScheme.primary
                    val navOnActive = MaterialTheme.colorScheme.onPrimary
                    val navInactive = MaterialTheme.colorScheme.onSurfaceVariant
                    NavigationBar(
                        modifier = Modifier
                            .testTag("app_bottom_navigation")
                            .border(BorderStroke(1.dp, navBorder)),
                        tonalElevation = 0.dp,
                        containerColor = navBg,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        windowInsets = NavigationBarDefaults.windowInsets
                    ) {
                        // Home
                        NavigationBarItem(
                            selected = currentRoute == "home",
                            onClick = { navController.navigate("home") { popUpTo("home") { inclusive = false } } },
                            icon = { Icon(imageVector = Icons.Default.Home, contentDescription = "Home", tint = if (currentRoute == "home") navActive else navInactive) },
                            label = {
                                Text(
                                    text = LanguageUtils.getString("home_tab", language),
                                    style = AppTypography.navLabel,
                                    fontWeight = if (currentRoute == "home") FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (currentRoute == "home") navActive else navInactive,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            alwaysShowLabel = true,
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = navActive.copy(alpha = 0.15f)
                            )
                        )

                        // Search
                        NavigationBarItem(
                            selected = currentRoute == "search",
                            onClick = { navController.navigate("search") { popUpTo("home") } },
                            icon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = if (currentRoute == "search") navActive else navInactive) },
                            label = {
                                Text(
                                    text = LanguageUtils.getString("search_tab", language),
                                    style = AppTypography.navLabel,
                                    fontWeight = if (currentRoute == "search") FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (currentRoute == "search") navActive else navInactive,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            alwaysShowLabel = true,
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = navActive.copy(alpha = 0.15f)
                            )
                        )

                        // Quick Add (Centered accent FAB aligned with siblings)
                        NavigationBarItem(
                            selected = false,
                            onClick = { showQuickAddDialog = true },
                            icon = {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(navActive),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Quick Add",
                                        tint = navOnActive,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = "Add",
                                    style = AppTypography.navLabel,
                                    fontWeight = FontWeight.Black,
                                    color = navActive,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            alwaysShowLabel = true,
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = Color.Transparent
                            )
                        )

                        // Reminders
                        NavigationBarItem(
                            selected = currentRoute == "reminders",
                            onClick = { navController.navigate("reminders") { popUpTo("home") } },
                            icon = { Icon(imageVector = Icons.Default.Notifications, contentDescription = "Reminders", tint = if (currentRoute == "reminders") navActive else navInactive) },
                            label = {
                                Text(
                                    text = if (language == "telugu") LanguageUtils.getString("reminders_tab", language) else "Alerts",
                                    style = AppTypography.navLabel,
                                    fontWeight = if (currentRoute == "reminders") FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (currentRoute == "reminders") navActive else navInactive,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            alwaysShowLabel = true,
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = navActive.copy(alpha = 0.15f)
                            )
                        )

                        // Settings
                        NavigationBarItem(
                            selected = currentRoute == "settings",
                            onClick = { navController.navigate("settings") { popUpTo("home") } },
                            icon = { Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings", tint = if (currentRoute == "settings") navActive else navInactive) },
                            label = {
                                Text(
                                    text = LanguageUtils.getString("settings_tab", language),
                                    style = AppTypography.navLabel,
                                    fontWeight = if (currentRoute == "settings") FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (currentRoute == "settings") navActive else navInactive,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            alwaysShowLabel = true,
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = navActive.copy(alpha = 0.15f)
                            )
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
                NavHost(
                    navController = navController,
                    startDestination = "home",
                    modifier = Modifier.fillMaxSize()
                ) {
            composable("home") {
                HomeScreen(
                    viewModel = viewModel,
                    onNavigateToRemember = { id, category ->
                        val route = if (id != null) "detail?memoryId=$id" else "remember?category=$category"
                        navController.navigate(route)
                    },
                    onNavigateToDetail = { id ->
                        navController.navigate("detail?memoryId=$id")
                    },
                    onNavigateToSearch = { navController.navigate("search") },
                    onNavigateToReminders = { navController.navigate("reminders") }
                )
            }

            composable("search") {
                SearchScreen(
                    viewModel = viewModel,
                    onNavigateToRemember = { id, category ->
                        val route = if (id != null) "detail?memoryId=$id" else "remember?category=$category"
                        navController.navigate(route)
                    }
                )
            }

            composable("reminders") {
                RemindersScreen(
                    viewModel = viewModel,
                    onNavigateToRemember = { id, category ->
                        val route = if (id != null) "detail?memoryId=$id" else "remember?category=$category"
                        navController.navigate(route)
                    }
                )
            }

            composable("themes") {
                val activeThemeKey by viewModel.themeKey.collectAsState()
                ThemesScreen(
                    currentThemeKey = activeThemeKey,
                    onSelectTheme = { key -> viewModel.updateTheme(key) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable("settings") {
                SettingsScreen(
                    viewModel = viewModel,
                    updateViewModel = updateViewModel,
                    onNavigateToRemember = { id, category ->
                        val route = if (id != null) "detail?memoryId=$id" else "remember?category=$category"
                        navController.navigate(route)
                    },
                    onNavigateToAppVersion = { navController.navigate("app_version") },
                    onNavigateToThemes = { navController.navigate("themes") },
                    onNavigateToClassification = { name ->
                        navController.navigate("classification?category=${Uri.encode(name)}")
                    },
                    onExportBackup = {
                        val fileName = "Forgot_App_Backup_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.json"
                        createDocumentLauncher.launch(fileName)
                    },
                    onImportBackup = {
                        openDocumentLauncher.launch(arrayOf("application/json"))
                    }
                )
            }

            composable("profile") {
                SettingsScreen(
                    viewModel = viewModel,
                    updateViewModel = updateViewModel,
                    onNavigateToRemember = { id, category ->
                        val route = if (id != null) "detail?memoryId=$id" else "remember?category=$category"
                        navController.navigate(route)
                    },
                    onNavigateToAppVersion = { navController.navigate("app_version") },
                    onNavigateToThemes = { navController.navigate("themes") },
                    onNavigateToClassification = { name ->
                        navController.navigate("classification?category=${Uri.encode(name)}")
                    },
                    onExportBackup = {
                        val fileName = "Forgot_App_Backup_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.json"
                        createDocumentLauncher.launch(fileName)
                    },
                    onImportBackup = {
                        openDocumentLauncher.launch(arrayOf("application/json"))
                    }
                )
            }

            composable(
                route = "classification?category={category}",
                arguments = listOf(navArgument("category") { type = NavType.StringType })
            ) { backStackEntry ->
                val category = backStackEntry.arguments?.getString("category") ?: MemoryViewModel.INSTANT_CAPTURE_CLASSIFICATION
                ClassificationMemoriesScreen(
                    classification = category,
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToDetail = { id -> navController.navigate("detail?memoryId=$id") }
                )
            }

            composable("app_version") {
                AppVersionScreen(
                    viewModel = updateViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = "detail?memoryId={memoryId}",
                arguments = listOf(navArgument("memoryId") { type = NavType.IntType })
            ) { backStackEntry ->
                val memoryId = backStackEntry.arguments?.getInt("memoryId") ?: return@composable
                MemoryDetailScreen(
                    memoryId = memoryId,
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onEditMemory = { id -> navController.navigate("remember?memoryId=$id") }
                )
            }

            composable(
                route = "remember?memoryId={memoryId}&category={category}",
                arguments = listOf(
                    navArgument("memoryId") {
                        type = NavType.IntType
                        defaultValue = 0
                    },
                    navArgument("category") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val memoryId = backStackEntry.arguments?.getInt("memoryId")?.takeIf { it != 0 }
                val category = backStackEntry.arguments?.getString("category")

                RememberScreen(
                    viewModel = viewModel,
                    memoryId = memoryId,
                    initialCategory = category,
                    onSaveComplete = {
                        navController.popBackStack()
                    },
                    onCancel = {
                        navController.popBackStack()
                    }
                )
            }
        }

                // STITCH TOP UPDATE NOTIFICATION OVERLAY
                val isPrimaryScreen = currentRoute in listOf("home", "search", "reminders", "settings")
                androidx.compose.animation.AnimatedVisibility(
                    visible = isUpdateAvailable && !isNotificationBannerDismissed && isPrimaryScreen,
                    enter = androidx.compose.animation.slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                    exit = androidx.compose.animation.slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFF1E2024),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color(0xFF00F0FF)),
                        shadowElevation = 8.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF00F0FF).copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SystemUpdate,
                                        contentDescription = "Update",
                                        tint = Color(0xFF00F0FF),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "New version released",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "A newer version of the app is available.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF8E918F)
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Button(
                                    onClick = { navController.navigate("app_version") },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00F0FF))
                                ) {
                                    Text("Update", fontWeight = FontWeight.Black, color = Color(0xFF002022), fontSize = 12.sp)
                                }

                                IconButton(
                                    onClick = { isNotificationBannerDismissed = true },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Dismiss",
                                        tint = Color(0xFF8E918F),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

    // 100% STITCH QUICK ADD BOTTOM/MODAL SHEET
    if (showQuickAddDialog) {
        Dialog(onDismissRequest = { showQuickAddDialog = false }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .testTag("quick_add_dialog"),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Drag handle pill
                    Box(
                        modifier = Modifier
                            .width(36.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    )

                    // Header Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = LanguageUtils.getString("quick_add", language),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = "NEW MEMORY",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.8.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = { showQuickAddDialog = false },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        }
                    }

                    Text(
                        text = "Select classification layer to capture into vault:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(310.dp)
                    ) {
                        items(CategoryRegistry.categories) { catItem ->
                            Surface(
                                onClick = {
                                    showQuickAddDialog = false
                                    navController.navigate("remember?category=${catItem.name}")
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(95.dp)
                                    .testTag("quick_add_category_${catItem.name.lowercase()}"),
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(catItem.color.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = catItem.icon,
                                            contentDescription = catItem.name,
                                            tint = catItem.color,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = LanguageUtils.getString(catItem.name, language),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = catItem.subtitle,
                                        fontSize = 8.sp,
                                        color = Color(0xFF8E918F),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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
    }
}

@Composable
fun SplashScreen() {
    var startAnimation by remember { mutableStateOf(false) }
    val alphaAnim by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 800)
    )
    val scaleAnim by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.82f,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 800)
    )

    LaunchedEffect(Unit) {
        startAnimation = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.graphicsLayer(
                alpha = alphaAnim,
                scaleX = scaleAnim,
                scaleY = scaleAnim
            )
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_app_logo),
                contentDescription = "Forgot App Logo",
                modifier = Modifier
                    .size(130.dp)
                    .clip(CircleShape)
                    .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), CircleShape)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Forgot",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Save it once. Forget nothing.",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
            )
        }
    }
}
