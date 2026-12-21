package com.greencare.ui.navigation

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.greencare.ui.components.GreenCareLogo
import com.greencare.ui.screens.AddEditPlantScreen
import com.greencare.ui.screens.CareCalendarScreen
import com.greencare.ui.screens.DashboardScreen
import com.greencare.ui.screens.ObservationHistoryScreen
import com.greencare.ui.screens.PlantCollectionScreen
import com.greencare.ui.screens.PlantDetailScreen
import com.greencare.ui.screens.PlantIdentificationScreen
import com.greencare.ui.screens.ProblemManagementScreen
import com.greencare.ui.screens.SpeciesSearchScreen
import com.greencare.ui.theme.CreamBackground
import com.greencare.ui.theme.ForestGreen
import com.greencare.ui.theme.InkPrimary
import com.greencare.ui.theme.InkSecondary
import com.greencare.ui.theme.LeafLight
import com.greencare.ui.theme.PureWhite
import com.greencare.ui.theme.SageHighlight
import com.greencare.ui.viewmodel.BotanicalSearchViewModel
import com.greencare.ui.viewmodel.CareScheduleViewModel
import com.greencare.ui.viewmodel.DashboardSummary
import com.greencare.ui.viewmodel.GreenCareViewModelFactory
import com.greencare.ui.viewmodel.IdentificationViewModel
import com.greencare.ui.viewmodel.ObservationViewModel
import com.greencare.ui.viewmodel.PersonalGardenViewModel
import com.greencare.ui.viewmodel.ProblemViewModel
import kotlinx.coroutines.launch

private data class NavDestination(val route: String, val label: String, val icon: ImageVector)

private val drawerDestinations = listOf(
    NavDestination(GreenCareRoutes.DASHBOARD, "Accueil", Icons.Rounded.Home),
    NavDestination(GreenCareRoutes.COLLECTION, "Ma collection", Icons.Rounded.LocalFlorist),
    NavDestination(GreenCareRoutes.CALENDAR, "Calendrier d'entretien", Icons.Rounded.CalendarMonth),
    NavDestination(GreenCareRoutes.SPECIES_SEARCH, "Rechercher une espèce", Icons.Rounded.Search),
    NavDestination(GreenCareRoutes.IDENTIFY, "Identifier une plante", Icons.Rounded.CameraAlt),
    NavDestination(GreenCareRoutes.OBSERVATIONS, "Observations", Icons.Rounded.HistoryEdu),
    NavDestination(GreenCareRoutes.PROBLEMS, "Problèmes", Icons.Rounded.WarningAmber)
)

private val bottomNavItems = listOf(
    NavDestination(GreenCareRoutes.DASHBOARD, "Accueil", Icons.Outlined.Home),
    NavDestination(GreenCareRoutes.COLLECTION, "Plantes", Icons.Outlined.Spa),
    NavDestination(GreenCareRoutes.IDENTIFY, "Scanner", Icons.Rounded.CenterFocusStrong),
    NavDestination(GreenCareRoutes.CALENDAR, "Agenda", Icons.Outlined.CalendarMonth),
    NavDestination(GreenCareRoutes.observationsRoute(), "Journal", Icons.AutoMirrored.Outlined.MenuBook)
)

/** Navigation principale de GreenCare entre les 9 écrans de l'application. */
@Composable
fun GreenCareNavHost() {
    val context = LocalContext.current
    val factory = remember(context) {
        GreenCareViewModelFactory(context.applicationContext as Application)
    }

    val gardenViewModel: PersonalGardenViewModel = viewModel(factory = factory)
    val searchViewModel: BotanicalSearchViewModel = viewModel(factory = factory)
    val identificationViewModel: IdentificationViewModel = viewModel(factory = factory)
    val careViewModel: CareScheduleViewModel = viewModel(factory = factory)
    val observationViewModel: ObservationViewModel = viewModel(factory = factory)
    val problemViewModel: ProblemViewModel = viewModel(factory = factory)

    val navController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val summary by gardenViewModel.dashboardSummary.collectAsStateWithLifecycle()

    val openDrawer: () -> Unit = { scope.launch { drawerState.open() } }
    val navigateFromDrawer: (String) -> Unit = { target ->
        val cleanTarget = when (target) {
            GreenCareRoutes.OBSERVATIONS -> GreenCareRoutes.observationsRoute(-1L)
            GreenCareRoutes.PROBLEMS -> GreenCareRoutes.problemsRoute(-1L)
            else -> target
        }
        scope.launch { drawerState.close() }
        navController.navigate(cleanTarget) {
            popUpTo(GreenCareRoutes.DASHBOARD) { inclusive = (cleanTarget == GreenCareRoutes.DASHBOARD) }
            launchSingleTop = true
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            GreenCareDrawerContent(
                currentRoute = currentRoute,
                summary = summary,
                onSelect = navigateFromDrawer
            )
        }
    ) {
        Scaffold(
            containerColor = CreamBackground,
            bottomBar = {
                if (bottomNavItems.any { it.route.substringBefore("?") == currentRoute?.substringBefore("?") }) {
                    GreenCareBottomBar(currentRoute = currentRoute) { route ->
                        navController.navigate(route) {
                            popUpTo(GreenCareRoutes.DASHBOARD) { saveState = true }
                            launchSingleTop = true
                            restoreState = route != GreenCareRoutes.DASHBOARD
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = GreenCareRoutes.DASHBOARD,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
            ) {
                composable(GreenCareRoutes.DASHBOARD) {
                    DashboardScreen(
                        gardenViewModel = gardenViewModel,
                        careViewModel = careViewModel,
                        onOpenDrawer = openDrawer,
                        onOpenIdentify = { navController.navigate(GreenCareRoutes.IDENTIFY) },
                        onOpenCalendar = { navController.navigate(GreenCareRoutes.CALENDAR) },
                        onOpenCollection = { navController.navigate(GreenCareRoutes.COLLECTION) },
                        onOpenDetail = { id -> navController.navigate(GreenCareRoutes.plantDetailRoute(id)) },
                        onOpenProblems = { navController.navigate(GreenCareRoutes.problemsRoute(-1L)) }
                    )
                }

                composable(GreenCareRoutes.COLLECTION) {
                    PlantCollectionScreen(
                        gardenViewModel = gardenViewModel,
                        onBack = { navController.popBackStack() },
                        onAddPlant = {
                            gardenViewModel.clearPrefill()
                            navController.navigate(GreenCareRoutes.plantFormRoute(-1L))
                        },
                        onEditPlant = { id -> navController.navigate(GreenCareRoutes.plantFormRoute(id)) },
                        onOpenDetail = { id -> navController.navigate(GreenCareRoutes.plantDetailRoute(id)) }
                    )
                }

                composable(
                    route = GreenCareRoutes.PLANT_FORM,
                    arguments = listOf(navArgument("plantId") { type = NavType.LongType; defaultValue = -1L })
                ) { entry ->
                    AddEditPlantScreen(
                        plantId = entry.arguments?.getLong("plantId") ?: -1L,
                        gardenViewModel = gardenViewModel,
                        onBack = { navController.popBackStack() },
                        onSaved = { savedId ->
                            navController.popBackStack()
                            navController.navigate(GreenCareRoutes.plantDetailRoute(savedId)) {
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(
                    route = GreenCareRoutes.PLANT_DETAIL,
                    arguments = listOf(navArgument("plantId") { type = NavType.LongType })
                ) { entry ->
                    PlantDetailScreen(
                        plantId = entry.arguments?.getLong("plantId") ?: -1L,
                        gardenViewModel = gardenViewModel,
                        onBack = { navController.popBackStack() },
                        onEditPlant = { id -> navController.navigate(GreenCareRoutes.plantFormRoute(id)) },
                        onOpenObservationsForPlant = { id -> navController.navigate(GreenCareRoutes.observationsRoute(id)) },
                        onOpenProblemsForPlant = { id -> navController.navigate(GreenCareRoutes.problemsRoute(id)) },
                        onOpenCalendar = { navController.navigate(GreenCareRoutes.CALENDAR) }
                    )
                }

                composable(GreenCareRoutes.SPECIES_SEARCH) {
                    SpeciesSearchScreen(
                        searchViewModel = searchViewModel,
                        onBack = { navController.popBackStack() },
                        onAddSpeciesToCollection = { species ->
                            gardenViewModel.setPrefillFromSpecies(species, null)
                            navController.navigate(GreenCareRoutes.plantFormRoute(-1L))
                        }
                    )
                }

                composable(GreenCareRoutes.IDENTIFY) {
                    PlantIdentificationScreen(
                        identificationViewModel = identificationViewModel,
                        onBack = { navController.popBackStack() },
                        onAddIdentifiedPlant = { species, photoUri ->
                            gardenViewModel.setPrefillFromSpecies(species, photoUri)
                            navController.navigate(GreenCareRoutes.plantFormRoute(-1L))
                        }
                    )
                }

                composable(GreenCareRoutes.CALENDAR) {
                    CareCalendarScreen(careViewModel = careViewModel, onOpenDrawer = openDrawer)
                }

                composable(
                    route = GreenCareRoutes.OBSERVATIONS,
                    arguments = listOf(navArgument("plantId") { type = NavType.LongType; defaultValue = -1L })
                ) { entry ->
                    ObservationHistoryScreen(
                        initialPlantId = entry.arguments?.getLong("plantId") ?: -1L,
                        observationViewModel = observationViewModel,
                        onOpenDrawer = openDrawer
                    )
                }

                composable(
                    route = GreenCareRoutes.PROBLEMS,
                    arguments = listOf(navArgument("plantId") { type = NavType.LongType; defaultValue = -1L })
                ) { entry ->
                    ProblemManagementScreen(
                        initialPlantId = entry.arguments?.getLong("plantId") ?: -1L,
                        problemViewModel = problemViewModel,
                        onOpenDrawer = openDrawer
                    )
                }
            }
        }
    }
}

@Composable
private fun GreenCareDrawerContent(
    currentRoute: String?,
    summary: DashboardSummary,
    onSelect: (String) -> Unit
) {
    ModalDrawerSheet(drawerContainerColor = CreamBackground) {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ForestGreen)
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
                GreenCareLogo(
                    Modifier
                        .background(CreamBackground, RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .width(194.dp)
                        .height(42.dp)
                )
                Text(
                    "Gestion des plantes et du jardinage",
                    color = LeafLight,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Text(
                "Plantes : ${summary.totalPlants}  ·  Observations : ${summary.totalObservations}",
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                color = ForestGreen,
                fontWeight = FontWeight.Medium
            )
            drawerDestinations.forEach { dest ->
                val selected = currentRoute?.substringBefore("?") == dest.route.substringBefore("?")
                NavigationDrawerItem(
                    label = { Text(dest.label, fontWeight = FontWeight.Medium) },
                    selected = selected,
                    onClick = { onSelect(dest.route) },
                    icon = { Icon(dest.icon, contentDescription = null) },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = SageHighlight,
                        selectedIconColor = ForestGreen,
                        selectedTextColor = InkPrimary,
                        unselectedIconColor = ForestGreen,
                        unselectedTextColor = InkPrimary
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun GreenCareBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    NavigationBar(containerColor = PureWhite, tonalElevation = 0.dp) {
        bottomNavItems.forEach { item ->
            val selected = currentRoute?.substringBefore("?") == item.route.substringBefore("?")
            NavigationBarItem(
                selected = selected,
                onClick = { if (!selected) onNavigate(item.route) },
                icon = {
                    if (item.route == GreenCareRoutes.IDENTIFY) {
                        Box(
                            Modifier.size(46.dp).background(ForestGreen, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(item.icon, null, tint = PureWhite, modifier = Modifier.size(27.dp))
                        }
                    } else {
                        Icon(item.icon, contentDescription = null)
                    }
                },
                label = {
                    Text(
                        item.label,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ForestGreen,
                    selectedTextColor = ForestGreen,
                    indicatorColor = Color.Transparent,
                    unselectedIconColor = InkSecondary,
                    unselectedTextColor = InkSecondary
                )
            )
        }
    }
}
