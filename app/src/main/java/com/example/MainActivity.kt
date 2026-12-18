package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Biotech
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ai.CropDoctorAiRepository
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocalAppStrings
import com.example.core.localization.WeatherLocalizer
import com.example.core.localization.stringsFor
import com.example.core.network.NetworkMonitor
import com.example.data.local.PreferencesManager
import com.example.data.model.DiseaseReport
import com.example.data.remote.attemptAutoSignIn
import com.example.data.remote.configureAppCheck
import com.example.data.remote.signOutUser
import com.example.data.repository.CropsLibraryDataMarathi
import com.example.data.repository.KrushiFirestoreRepository
import com.example.data.repository.SchemesCatalogDataMarathi
import com.example.data.repository.SeasonalGuidesDataMarathi
import com.example.data.repository.WeatherRepository
import com.example.ui.components.OfflineStatusBanner
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CropDetailScreen
import com.example.ui.screens.CropDoctorScreen
import com.example.ui.screens.FarmerRegistrationScreen
import com.example.ui.screens.FarmingGuideScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LanguageSelectionScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SavedReportDetailScreen
import com.example.ui.screens.SchemeDetailScreen
import com.example.ui.screens.SchemesScreen
import com.example.ui.screens.SeasonalGuideDetailScreen
import com.example.ui.screens.WeatherAlertsScreen
import com.example.ui.theme.KrushiSahayakTheme
import com.example.ui.viewmodel.CropDoctorViewModel
import com.example.ui.viewmodel.DataUiState
import com.example.ui.viewmodel.MainViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

private object Routes {
    const val HOME = "home"
    const val CROP_DOCTOR = "crop_doctor"
    const val SCHEMES = "schemes"
    const val FARMING_GUIDE_BASE = "farming_guide"
    const val FARMING_GUIDE = "farming_guide/{initialTab}"
    const val PROFILE = "profile"
    const val WEATHER = "weather"
    const val SCHEME_DETAIL = "scheme_detail/{schemeId}"
    const val SEASONAL_DETAIL = "seasonal_detail/{guideId}"
    const val CROP_DETAIL = "crop_detail/{cropId}"
    const val REPORT_DETAIL = "report_detail"
    const val EDIT_PROFILE = "edit_profile"

    fun farmingGuide(initialTab: Int = 0) = "$FARMING_GUIDE_BASE/$initialTab"
    fun schemeDetail(schemeId: String) = "scheme_detail/$schemeId"
    fun seasonalDetail(guideId: String) = "seasonal_detail/$guideId"
    fun cropDetail(cropId: String) = "crop_detail/$cropId"
}

private data class TopNavItem(
    val route: String,
    val matchPrefix: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Initialize Firebase App Check synchronously before any Firebase or ViewModel usage
        configureAppCheck(this, intent)

        setContent {
            KrushiSahayakRoot()
        }
    }
}

@Composable
private fun KrushiSahayakRoot() {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val scope = rememberCoroutineScope()
    val prefs = remember(appContext) { PreferencesManager(appContext) }
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val selectedLanguage by prefs.languageFlow.collectAsStateWithLifecycle(initialValue = AppLanguage.ENGLISH)
    val languageSelectedOnce by prefs.languageSelectedOnceFlow.collectAsStateWithLifecycle(initialValue = true)
    val darkMode by prefs.darkModeFlow.collectAsStateWithLifecycle(initialValue = false)
    val alertsEnabled by prefs.alertsEnabledFlow.collectAsStateWithLifecycle(initialValue = true)

    var showLanguageSelectorOverride by remember { mutableStateOf(false) }
    var currentUserUid by remember { mutableStateOf(Firebase.auth.currentUser?.uid) }
    var authChecked by remember { mutableStateOf(Firebase.auth.currentUser != null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUserUid = firebaseAuth.currentUser?.uid
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (Firebase.auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    currentUserUid = Firebase.auth.currentUser?.uid
                    authChecked = true
                },
                onUnauthenticated = {
                    authChecked = true
                },
                scope = scope
            )
        } else {
            authChecked = true
        }
    }

    val localizedStrings = remember(selectedLanguage) { stringsFor(selectedLanguage) }

    CompositionLocalProvider(LocalAppStrings provides localizedStrings) {
        KrushiSahayakTheme(
            darkTheme = darkMode,
            useDevanagari = selectedLanguage.isDevanagari
        ) {
            when {
                !languageSelectedOnce || showLanguageSelectorOverride -> {
                    LanguageSelectionScreen(
                        selectedLanguage = selectedLanguage,
                        onSelectLanguage = { lang ->
                            scope.launch { prefs.setLanguage(lang, markChosen = true) }
                        },
                        onContinue = {
                            scope.launch { prefs.setLanguage(selectedLanguage, markChosen = true) }
                            showLanguageSelectorOverride = false
                        }
                    )
                }

                !authChecked -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator()
                            Text(
                                text = localizedStrings.loadingLabel,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                currentUserUid == null -> {
                    AuthScreen(
                        selectedLanguage = selectedLanguage,
                        onChangeLanguageClick = { showLanguageSelectorOverride = true },
                        onAuthSuccess = {
                            currentUserUid = Firebase.auth.currentUser?.uid
                        }
                    )
                }

                else -> {
                    val uid = currentUserUid!!
                    key(uid) {
                        AuthenticatedKrushiShell(
                            uid = uid,
                            selectedLanguage = selectedLanguage,
                            darkMode = darkMode,
                            alertsEnabled = alertsEnabled,
                            onSignOut = {
                                signOutUser(
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onSignOutComplete = {
                                        currentUserUid = null
                                    }
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedKrushiShell(
    uid: String,
    selectedLanguage: AppLanguage,
    darkMode: Boolean,
    alertsEnabled: Boolean,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val strings = LocalAppStrings.current
    val snackbarHostState = remember { SnackbarHostState() }

    val mainViewModel: MainViewModel = viewModel(
        key = "main_$uid",
        factory = viewModelFactory {
            initializer {
                MainViewModel(
                    currentUserId = uid,
                    firestoreRepo = KrushiFirestoreRepository(appContext, Firebase.auth),
                    weatherRepo = WeatherRepository(),
                    prefs = PreferencesManager(appContext),
                    networkMonitor = NetworkMonitor(appContext)
                )
            }
        }
    )

    val cropDoctorViewModel: CropDoctorViewModel = viewModel(
        key = "crop_doc_$uid",
        factory = viewModelFactory {
            initializer {
                CropDoctorViewModel(
                    currentUserId = uid,
                    aiRepo = CropDoctorAiRepository(),
                    firestoreRepo = KrushiFirestoreRepository(appContext, Firebase.auth),
                    networkMonitor = NetworkMonitor(appContext)
                )
            }
        }
    )

    val profileState by mainViewModel.profileState.collectAsStateWithLifecycle()
    val weatherState by mainViewModel.weatherState.collectAsStateWithLifecycle()
    val schemes by mainViewModel.schemes.collectAsStateWithLifecycle()
    val savedSchemes by mainViewModel.savedSchemesState.collectAsStateWithLifecycle()
    val offlineSavedSchemes by mainViewModel.offlineCachedSchemes.collectAsStateWithLifecycle()
    val savedGuides by mainViewModel.savedGuidesState.collectAsStateWithLifecycle()
    val remoteReports by mainViewModel.diseaseReportsState.collectAsStateWithLifecycle()
    val offlineReports by mainViewModel.offlineReports.collectAsStateWithLifecycle()
    val isOnline by mainViewModel.isOnline.collectAsStateWithLifecycle()
    val actionMessage by mainViewModel.actionMessage.collectAsStateWithLifecycle()
    val isSavingProfile by mainViewModel.isSavingProfile.collectAsStateWithLifecycle()

    val selectedCrop by cropDoctorViewModel.selectedCrop.collectAsStateWithLifecycle()
    val selectedBitmap by cropDoctorViewModel.selectedBitmap.collectAsStateWithLifecycle()
    val analysisState by cropDoctorViewModel.analysisState.collectAsStateWithLifecycle()
    val statusBanner by cropDoctorViewModel.statusBanner.collectAsStateWithLifecycle()
    val pendingQueue by cropDoctorViewModel.pendingOfflineQueue.collectAsStateWithLifecycle()

    LaunchedEffect(selectedLanguage) {
        mainViewModel.activeLanguage = selectedLanguage
        cropDoctorViewModel.activeLanguage = selectedLanguage
    }

    val localizedSchemes = remember(selectedLanguage, schemes) {
        if (selectedLanguage == AppLanguage.MARATHI) {
            schemes.map { SchemesCatalogDataMarathi.localize(it) }
        } else {
            schemes
        }
    }
    val localizedSeasonalGuides = remember(selectedLanguage) {
        if (selectedLanguage == AppLanguage.MARATHI) {
            mainViewModel.seasonalGuides.map { SeasonalGuidesDataMarathi.localize(it) }
        } else {
            mainViewModel.seasonalGuides
        }
    }
    val localizedCrops = remember(selectedLanguage) {
        if (selectedLanguage == AppLanguage.MARATHI) {
            mainViewModel.cropsLibrary.map { CropsLibraryDataMarathi.localize(it) }
        } else {
            mainViewModel.cropsLibrary
        }
    }
    val localizedWeatherState = remember(selectedLanguage, weatherState) {
        when (val ws = weatherState) {
            is DataUiState.Success -> DataUiState.Success(WeatherLocalizer.localize(ws.data, selectedLanguage))
            else -> ws
        }
    }

    val effectiveReports = remember(remoteReports, offlineReports) {
        if (remoteReports.isNotEmpty()) remoteReports else offlineReports
    }
    val savedSchemeIds = remember(savedSchemes, offlineSavedSchemes) {
        if (savedSchemes.isNotEmpty()) savedSchemes.map { it.schemeId }.toSet()
        else offlineSavedSchemes.map { it.schemeId }.toSet()
    }
    val savedGuideIds = remember(savedGuides) {
        savedGuides.map { it.guideId }.toSet()
    }

    LaunchedEffect(actionMessage) {
        val msg = actionMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            mainViewModel.clearMessage()
        }
    }

    when (val pState = profileState) {
        is DataUiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator()
                    Text(strings.loadingLabel, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        is DataUiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.widthIn(max = 480.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = pState.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                        Button(
                            onClick = { mainViewModel.refreshCatalog() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(strings.retryButton)
                        }
                        OutlinedButton(
                            onClick = onSignOut,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(strings.signOutButton)
                        }
                    }
                }
            }
        }

        is DataUiState.Success -> {
            val profile = pState.data
            if (profile == null) {
                FarmerRegistrationScreen(
                    currentUserId = uid,
                    initialProfile = null,
                    selectedLanguage = selectedLanguage,
                    isSaving = isSavingProfile,
                    onSaveProfile = { newProfile ->
                        mainViewModel.saveFarmerProfile(newProfile, isNew = true)
                    },
                    onBack = null
                )
            } else {
                LaunchedEffect(profile.state, profile.district) {
                    mainViewModel.loadWeatherIfNeeded(profile.state, profile.district)
                }

                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                var selectedReportDetail by remember { mutableStateOf<DiseaseReport?>(null) }

                val navItems = remember(strings) {
                    listOf(
                        TopNavItem(
                            route = Routes.HOME,
                            matchPrefix = Routes.HOME,
                            label = strings.navHome,
                            selectedIcon = Icons.Filled.Home,
                            unselectedIcon = Icons.Outlined.Home,
                            testTag = "nav_home"
                        ),
                        TopNavItem(
                            route = Routes.CROP_DOCTOR,
                            matchPrefix = Routes.CROP_DOCTOR,
                            label = strings.navCropDoctor,
                            selectedIcon = Icons.Filled.Biotech,
                            unselectedIcon = Icons.Outlined.Biotech,
                            testTag = "nav_crop_doctor"
                        ),
                        TopNavItem(
                            route = Routes.SCHEMES,
                            matchPrefix = Routes.SCHEMES,
                            label = strings.navSchemes,
                            selectedIcon = Icons.Filled.AccountBalance,
                            unselectedIcon = Icons.Outlined.AccountBalance,
                            testTag = "nav_schemes"
                        ),
                        TopNavItem(
                            route = Routes.farmingGuide(0),
                            matchPrefix = Routes.FARMING_GUIDE_BASE,
                            label = strings.navGuide,
                            selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
                            unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
                            testTag = "nav_guide"
                        ),
                        TopNavItem(
                            route = Routes.PROFILE,
                            matchPrefix = Routes.PROFILE,
                            label = strings.navProfile,
                            selectedIcon = Icons.Filled.Person,
                            unselectedIcon = Icons.Outlined.Person,
                            testTag = "nav_profile"
                        )
                    )
                }

                val isTopLevelRoute = currentRoute == Routes.HOME ||
                    currentRoute == Routes.CROP_DOCTOR ||
                    currentRoute == Routes.SCHEMES ||
                    currentRoute?.startsWith(Routes.FARMING_GUIDE_BASE) == true ||
                    currentRoute == Routes.PROFILE

                fun navigateTopTab(route: String) {
                    navController.navigate(route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useNavRail = maxWidth >= 600.dp

                    Scaffold(
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        bottomBar = {
                            if (isTopLevelRoute && !useNavRail) {
                                NavigationBar {
                                    navItems.forEach { item ->
                                        val selected = currentRoute == item.route ||
                                            currentRoute.startsWith(item.matchPrefix)
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { navigateTopTab(item.route) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                    contentDescription = item.label
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = item.label,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            },
                                            modifier = Modifier.testTag(item.testTag)
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (isTopLevelRoute && useNavRail) {
                                NavigationRail(modifier = Modifier.fillMaxHeight()) {
                                    Spacer(Modifier.height(8.dp))
                                    navItems.forEach { item ->
                                        val selected = currentRoute == item.route ||
                                            currentRoute.startsWith(item.matchPrefix)
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { navigateTopTab(item.route) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                    contentDescription = item.label
                                                )
                                            },
                                            label = { Text(item.label, maxLines = 1) },
                                            modifier = Modifier.testTag(item.testTag)
                                        )
                                    }
                                }
                            }

                            Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                                OfflineStatusBanner(isOnline = isOnline)

                                NavHost(
                                    navController = navController,
                                    startDestination = Routes.HOME,
                                    modifier = Modifier.weight(1f).fillMaxWidth()
                                ) {
                                    composable(Routes.HOME) {
                                        HomeDashboardScreen(
                                            profile = profile,
                                            language = selectedLanguage,
                                            weatherState = localizedWeatherState,
                                            schemes = localizedSchemes,
                                            savedSchemes = savedSchemes,
                                            recentReports = effectiveReports,
                                            onOpenWeather = { navController.navigate(Routes.WEATHER) },
                                            onOpenCropDoctor = { navigateTopTab(Routes.CROP_DOCTOR) },
                                            onOpenSchemes = { navigateTopTab(Routes.SCHEMES) },
                                            onOpenSeasonalGuide = {
                                                navController.navigate(Routes.farmingGuide(0)) {
                                                    popUpTo(navController.graph.findStartDestination().id) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                }
                                            },
                                            onOpenCropLibrary = {
                                                navController.navigate(Routes.farmingGuide(1)) {
                                                    popUpTo(navController.graph.findStartDestination().id) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                }
                                            },
                                            onOpenSchemeDetail = { schemeId ->
                                                navController.navigate(Routes.schemeDetail(schemeId))
                                            },
                                            onOpenReportDetail = { report ->
                                                selectedReportDetail = report
                                                navController.navigate(Routes.REPORT_DETAIL)
                                            },
                                            onRefreshWeather = {
                                                mainViewModel.fetchWeather(profile.state, profile.district)
                                            }
                                        )
                                    }

                                    composable(Routes.CROP_DOCTOR) {
                                        CropDoctorScreen(
                                            selectedLanguage = selectedLanguage,
                                            selectedCrop = selectedCrop,
                                            selectedBitmap = selectedBitmap,
                                            analysisState = analysisState,
                                            savedReports = effectiveReports,
                                            pendingQueue = pendingQueue,
                                            statusBanner = statusBanner,
                                            onSelectCrop = { cropDoctorViewModel.selectCrop(it) },
                                            onPhotoPickedUri = { uri ->
                                                cropDoctorViewModel.onPhotoPickedFromUri(appContext, uri)
                                            },
                                            onPhotoCapturedBitmap = { bmp ->
                                                cropDoctorViewModel.onPhotoCapturedBitmap(appContext, bmp)
                                            },
                                            onAnalyzeClick = {
                                                cropDoctorViewModel.analyzeSelectedCrop(selectedLanguage)
                                            },
                                            onSaveReportClick = {
                                                cropDoctorViewModel.saveCurrentReport()
                                            },
                                            onResetClick = {
                                                cropDoctorViewModel.resetForNewScan()
                                            },
                                            onResumePending = { pending ->
                                                cropDoctorViewModel.resumePendingAnalysis(pending)
                                            },
                                            onOpenReportDetail = { report ->
                                                selectedReportDetail = report
                                                navController.navigate(Routes.REPORT_DETAIL)
                                            },
                                            onDeleteReport = { reportId ->
                                                cropDoctorViewModel.deleteSavedReport(reportId)
                                            },
                                            onClearBanner = {
                                                cropDoctorViewModel.clearBanner()
                                            }
                                        )
                                    }

                                    composable(Routes.SCHEMES) {
                                        SchemesScreen(
                                            selectedLanguage = selectedLanguage,
                                            farmerState = profile.state,
                                            schemes = localizedSchemes,
                                            savedSchemeIds = savedSchemeIds,
                                            onToggleSaveScheme = { scheme, currentlySaved ->
                                                val canonical = schemes.firstOrNull { it.id == scheme.id } ?: scheme
                                                mainViewModel.toggleSchemeBookmark(canonical, currentlySaved)
                                            },
                                            onOpenSchemeDetail = { scheme ->
                                                navController.navigate(Routes.schemeDetail(scheme.id))
                                            }
                                        )
                                    }

                                    composable(
                                        route = Routes.FARMING_GUIDE,
                                        arguments = listOf(
                                            navArgument("initialTab") {
                                                type = NavType.IntType
                                                defaultValue = 0
                                            }
                                        )
                                    ) { backStackEntry ->
                                        val tab = backStackEntry.arguments?.getInt("initialTab") ?: 0
                                        FarmingGuideScreen(
                                            selectedLanguage = selectedLanguage,
                                            farmerState = profile.state,
                                            farmerDistrict = profile.district,
                                            initialTab = tab,
                                            seasonalGuides = localizedSeasonalGuides,
                                            crops = localizedCrops,
                                            savedGuideIds = savedGuideIds,
                                            onOpenSeasonalGuide = { guide ->
                                                navController.navigate(Routes.seasonalDetail(guide.id))
                                            },
                                            onOpenCropDetail = { crop ->
                                                navController.navigate(Routes.cropDetail(crop.id))
                                            }
                                        )
                                    }

                                    composable(Routes.PROFILE) {
                                        ProfileScreen(
                                            profile = profile,
                                            selectedLanguage = selectedLanguage,
                                            darkMode = darkMode,
                                            alertsEnabled = alertsEnabled,
                                            savedSchemesCount = savedSchemeIds.size,
                                            reportsCount = effectiveReports.size,
                                            onEditProfile = { navController.navigate(Routes.EDIT_PROFILE) },
                                            onChangeLanguage = { lang -> mainViewModel.updateLanguage(lang) },
                                            onToggleDarkMode = { enabled -> mainViewModel.updateDarkMode(enabled) },
                                            onToggleAlerts = { enabled -> mainViewModel.updateAlertsEnabled(enabled) },
                                            onOpenSavedSchemes = { navigateTopTab(Routes.SCHEMES) },
                                            onOpenCropHistory = { navigateTopTab(Routes.CROP_DOCTOR) },
                                            onSignOut = onSignOut
                                        )
                                    }

                                    composable(Routes.WEATHER) {
                                        WeatherAlertsScreen(
                                            language = selectedLanguage,
                                            state = profile.state,
                                            district = profile.district,
                                            weatherState = localizedWeatherState,
                                            onBack = { navController.popBackStack() },
                                            onRefreshLocationWeather = { st, dist, lat, lon ->
                                                mainViewModel.fetchWeather(st, dist, lat, lon)
                                            }
                                        )
                                    }

                                    composable(
                                        route = Routes.SCHEME_DETAIL,
                                        arguments = listOf(navArgument("schemeId") { type = NavType.StringType })
                                    ) { backStackEntry ->
                                        val schemeId = backStackEntry.arguments?.getString("schemeId").orEmpty()
                                        val scheme = localizedSchemes.firstOrNull { it.id == schemeId } ?: localizedSchemes.first()
                                        val canonicalScheme = schemes.firstOrNull { it.id == schemeId } ?: schemes.first()
                                        val isSaved = scheme.id in savedSchemeIds
                                        SchemeDetailScreen(
                                            scheme = scheme,
                                            isSaved = isSaved,
                                            onToggleSave = { mainViewModel.toggleSchemeBookmark(canonicalScheme, isSaved) },
                                            onBack = { navController.popBackStack() }
                                        )
                                    }

                                    composable(
                                        route = Routes.SEASONAL_DETAIL,
                                        arguments = listOf(navArgument("guideId") { type = NavType.StringType })
                                    ) { backStackEntry ->
                                        val guideId = backStackEntry.arguments?.getString("guideId").orEmpty()
                                        val guide = localizedSeasonalGuides.firstOrNull { it.id == guideId }
                                            ?: localizedSeasonalGuides.first()
                                        val canonicalGuide = mainViewModel.seasonalGuides.firstOrNull { it.id == guideId }
                                            ?: mainViewModel.seasonalGuides.first()
                                        val isSaved = guide.id in savedGuideIds
                                        SeasonalGuideDetailScreen(
                                            guide = guide,
                                            isSaved = isSaved,
                                            onToggleSave = {
                                                mainViewModel.toggleGuideBookmark(
                                                    guideId = canonicalGuide.id,
                                                    guideType = "SEASONAL",
                                                    title = canonicalGuide.title,
                                                    currentlySaved = isSaved
                                                )
                                            },
                                            onViewed = {
                                                mainViewModel.markGuideViewed(
                                                    guideId = canonicalGuide.id,
                                                    guideType = "SEASONAL",
                                                    title = canonicalGuide.title,
                                                    summary = canonicalGuide.subtitle
                                                )
                                            },
                                            onBack = { navController.popBackStack() }
                                        )
                                    }

                                    composable(
                                        route = Routes.CROP_DETAIL,
                                        arguments = listOf(navArgument("cropId") { type = NavType.StringType })
                                    ) { backStackEntry ->
                                        val cropId = backStackEntry.arguments?.getString("cropId").orEmpty()
                                        val crop = localizedCrops.firstOrNull { it.id == cropId }
                                            ?: localizedCrops.first()
                                        val canonicalCrop = mainViewModel.cropsLibrary.firstOrNull { it.id == cropId }
                                            ?: mainViewModel.cropsLibrary.first()
                                        val isSaved = crop.id in savedGuideIds
                                        CropDetailScreen(
                                            crop = crop,
                                            isSaved = isSaved,
                                            onToggleSave = {
                                                mainViewModel.toggleGuideBookmark(
                                                    guideId = canonicalCrop.id,
                                                    guideType = "CROP",
                                                    title = canonicalCrop.name,
                                                    currentlySaved = isSaved
                                                )
                                            },
                                            onViewed = {
                                                mainViewModel.markGuideViewed(
                                                    guideId = canonicalCrop.id,
                                                    guideType = "CROP",
                                                    title = canonicalCrop.name,
                                                    summary = canonicalCrop.introduction
                                                )
                                            },
                                            onBack = { navController.popBackStack() }
                                        )
                                    }

                                    composable(Routes.REPORT_DETAIL) {
                                        val report = selectedReportDetail ?: effectiveReports.firstOrNull()
                                        if (report != null) {
                                            SavedReportDetailScreen(
                                                selectedLanguage = selectedLanguage,
                                                report = report,
                                                onBack = { navController.popBackStack() }
                                            )
                                        }
                                    }

                                    composable(Routes.EDIT_PROFILE) {
                                        FarmerRegistrationScreen(
                                            currentUserId = uid,
                                            initialProfile = profile,
                                            selectedLanguage = selectedLanguage,
                                            isSaving = isSavingProfile,
                                            onSaveProfile = { updated ->
                                                mainViewModel.saveFarmerProfile(
                                                    profile = updated,
                                                    isNew = false,
                                                    onSuccess = { navController.popBackStack() }
                                                )
                                            },
                                            onBack = { navController.popBackStack() }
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
