package com.example.huellario.navigation

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.example.huellario.data.model.UserDto
import com.example.huellario.data.remote.TokenManager
import com.example.huellario.ui.components.HuellarioBottomBar
import com.example.huellario.ui.components.tabForRoute
import com.example.huellario.ui.screens.assistant.AssistantScreen
import com.example.huellario.ui.screens.assistant.AssistantViewModel
import com.example.huellario.ui.screens.home.HomeScreen
import com.example.huellario.ui.screens.notifications.NotificationsScreen
import com.example.huellario.reminders.NotificationHistory
import com.example.huellario.reminders.PendingNotificationOpen
import com.example.huellario.ui.screens.login.LoginScreen
import com.example.huellario.ui.screens.pets.PetDetailScreen
import com.example.huellario.ui.screens.pets.PetFormScreen
import com.example.huellario.ui.screens.pets.PetsScreen
import com.example.huellario.ui.screens.profile.ProfileScreen
import com.example.huellario.ui.screens.register.RegisterScreen
import com.example.huellario.ui.screens.routines.RoutineCalendarScreen
import com.example.huellario.ui.screens.routines.RoutineFormScreen
import com.example.huellario.ui.screens.routines.RoutinesScreen
import com.example.huellario.ui.screens.settings.SettingsScreen
import com.example.huellario.ui.screens.splash.SplashScreen
import com.example.huellario.ui.theme.Huellario

/**
 * Navegación principal Huellario.
 * Splash → Login/Registro → pestañas (Inicio, Mascotas, Rutinas, Ajustes).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HuellarioNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as ComponentActivity
    var loggedUserName by rememberSaveable { mutableStateOf<String?>(null) }
    var loggedUserEmail by rememberSaveable { mutableStateOf<String?>(null) }
    var loggedUserId by rememberSaveable { mutableStateOf<Int?>(null) }
    val loggedUser: UserDto? = loggedUserName?.let { UserDto(id = loggedUserId, fullName = it, email = loggedUserEmail.orEmpty()) }

    fun setUser(user: UserDto?) {
        loggedUserName = user?.fullName
        loggedUserEmail = user?.email
        loggedUserId = user?.id
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    // Con el teclado abierto (p. ej. escribiendo al asistente) se oculta la barra para dar espacio
    val imeVisible = WindowInsets.isImeVisible
    val showBottomBar = tabForRoute(currentRoute) != null && !imeVisible

    val focusManager = LocalFocusManager.current

    // La barra SIEMPRE lleva a la pestaña: se limpia toda la pila y se deja Inicio abajo,
    // así el botón atrás desde cualquier pestaña vuelve a Inicio y nunca queda una pantalla "pegada".
    fun navigateToTab(route: String) {
        focusManager.clearFocus(force = true) // cierra el teclado si estaba abierto
        if (currentRoute == route) return // ya estás en la pantalla principal de esa pestaña
        navController.navigate(NavRoutes.HOME) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
        if (route != NavRoutes.HOME) {
            navController.navigate(route) { launchSingleTop = true }
        }
    }

    fun handleLogout() {
        TokenManager.getInstance(context).clearToken()
        NotificationHistory.clear()
        ViewModelProvider(activity)[AssistantViewModel::class.java].reset()
        setUser(null)
        navController.navigate(NavRoutes.LOGIN) {
            popUpTo(0) { inclusive = true }
        }
    }

    // Si se tocó una notificación del sistema se abre el historial, en cuanto haya sesión iniciada
    val openNotificationsRequested = PendingNotificationOpen.requested
    LaunchedEffect(currentRoute, openNotificationsRequested) {
        val loggedIn = currentRoute != null && currentRoute !in setOf(NavRoutes.SPLASH, NavRoutes.LOGIN, NavRoutes.REGISTER)
        if (openNotificationsRequested && loggedIn) {
            PendingNotificationOpen.requested = false
            navController.navigate(NavRoutes.NOTIFICATIONS) { launchSingleTop = true }
        }
    }

    Scaffold(
        containerColor = Huellario.colors.bg,
        bottomBar = {
            if (showBottomBar) {
                HuellarioBottomBar(
                    currentRoute = currentRoute,
                    onNavigateToRoute = { route ->
                        navigateToTab(route)
                    }
                )
            }
        },
        modifier = modifier
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavRoutes.SPLASH,
            modifier = Modifier.padding(if (showBottomBar) PaddingValues(bottom = innerPadding.calculateBottomPadding()) else PaddingValues())
        ) {
            composable(NavRoutes.SPLASH) {
                SplashScreen(
                    onFinished = {
                        navController.navigate(NavRoutes.LOGIN) {
                            popUpTo(NavRoutes.SPLASH) { inclusive = true }
                        }
                    }
                )
            }

            composable(NavRoutes.LOGIN) {
                LoginScreen(
                    onNavigateToRegister = { navController.navigate(NavRoutes.REGISTER) },
                    onLoginSuccess = { user ->
                        setUser(user)
                        navController.navigate(NavRoutes.HOME) {
                            popUpTo(NavRoutes.LOGIN) { inclusive = true }
                        }
                    }
                )
            }

            composable(NavRoutes.REGISTER) {
                RegisterScreen(
                    onNavigateToLogin = { navController.popBackStack() },
                    onRegisterSuccess = { user ->
                        setUser(user)
                        navController.navigate(NavRoutes.HOME) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable(NavRoutes.HOME) {
                HomeScreen(
                    user = loggedUser,
                    onNavigateToPets = { navigateToTab(NavRoutes.PETS) },
                    onNavigateToRoutines = { navigateToTab(NavRoutes.ROUTINES) },
                    onNavigateToProfile = { navController.navigate(NavRoutes.PROFILE) },
                    onNavigateToCalendar = { navController.navigate(NavRoutes.ROUTINE_CALENDAR) },
                    onOpenNotifications = { navController.navigate(NavRoutes.NOTIFICATIONS) { launchSingleTop = true } },
                    onAddPetClick = { navController.navigate(NavRoutes.petForm()) },
                    onAddRoutineClick = { navController.navigate(NavRoutes.routineForm()) },
                    onPetClick = { petId -> navController.navigate(NavRoutes.petDetail(petId)) }
                )
            }

            composable(NavRoutes.PETS) {
                PetsScreen(
                    onAddPetClick = { navController.navigate(NavRoutes.petForm()) },
                    onPetClick = { petId -> navController.navigate(NavRoutes.petDetail(petId)) },
                    onAddRoutineForPet = { petId -> navController.navigate(NavRoutes.routineForm(petId = petId)) }
                )
            }

            composable(
                route = NavRoutes.PET_DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { backStackEntry ->
                val petId = backStackEntry.arguments?.getInt("id") ?: 0
                PetDetailScreen(
                    petId = petId,
                    onNavigateBack = { navController.popBackStack() },
                    onEditPet = { id -> navController.navigate(NavRoutes.petForm(id)) },
                    onViewRoutines = { id -> navController.navigate(NavRoutes.routines(id)) },
                    onAskAssistant = { id -> navController.navigate(NavRoutes.assistant(id)) }
                )
            }

            // Asistente de mascotas (opcionalmente enfocado en una mascota)
            composable(
                route = NavRoutes.ASSISTANT,
                arguments = listOf(navArgument("petId") {
                    type = NavType.IntType
                    defaultValue = -1
                })
            ) { backStackEntry ->
                val petId = backStackEntry.arguments?.getInt("petId")?.takeIf { it != -1 }
                AssistantScreen(
                    initialPetId = petId,
                    // Como pestaña, la conversación se guarda aunque cambies de pestaña
                    viewModel = if (petId == null) viewModel(viewModelStoreOwner = activity) else viewModel(),
                    onNavigateBack = {
                        if (!navController.popBackStack()) navigateToTab(NavRoutes.HOME)
                    }
                )
            }

            composable(
                route = NavRoutes.PET_FORM,
                arguments = listOf(navArgument("id") {
                    type = NavType.IntType
                    defaultValue = -1
                })
            ) { backStackEntry ->
                val idArg = backStackEntry.arguments?.getInt("id")
                val petId = if (idArg == null || idArg == -1) null else idArg
                PetFormScreen(
                    petId = petId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // Rutinas generales (sin filtro de mascota)
            composable(NavRoutes.ROUTINES) {
                RoutinesScreen(
                    initialPetId = null,
                    onAddRoutineClick = { petId -> navController.navigate(NavRoutes.routineForm(petId = petId)) },
                    onEditRoutineClick = { routineId -> navController.navigate(NavRoutes.routineForm(id = routineId)) },
                    onViewCalendar = { navController.navigate(NavRoutes.ROUTINE_CALENDAR) }
                )
            }

            // Rutinas filtradas por mascota (desde el perfil de la mascota)
            composable(
                route = NavRoutes.ROUTINES_BY_PET,
                arguments = listOf(navArgument("petId") {
                    type = NavType.IntType
                    defaultValue = -1
                })
            ) { backStackEntry ->
                val petId = backStackEntry.arguments?.getInt("petId")?.takeIf { it != -1 }
                RoutinesScreen(
                    initialPetId = petId,
                    onAddRoutineClick = { pid -> navController.navigate(NavRoutes.routineForm(petId = pid)) },
                    onEditRoutineClick = { routineId -> navController.navigate(NavRoutes.routineForm(id = routineId)) },
                    onViewCalendar = { navController.navigate(NavRoutes.ROUTINE_CALENDAR) }
                )
            }

            composable(
                route = NavRoutes.ROUTINE_FORM,
                arguments = listOf(
                    navArgument("id") {
                        type = NavType.IntType
                        defaultValue = -1
                    },
                    navArgument("petId") {
                        type = NavType.IntType
                        defaultValue = -1
                    }
                )
            ) { backStackEntry ->
                val rId = backStackEntry.arguments?.getInt("id")
                val pId = backStackEntry.arguments?.getInt("petId")
                val routineId = if (rId == null || rId == -1) null else rId
                val defaultPetId = if (pId == null || pId == -1) null else pId
                RoutineFormScreen(
                    routineId = routineId,
                    defaultPetId = defaultPetId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(NavRoutes.NOTIFICATIONS) {
                NotificationsScreen(
                    onNavigateBack = {
                        if (!navController.popBackStack()) navigateToTab(NavRoutes.HOME)
                    }
                )
            }

            composable(NavRoutes.ROUTINE_CALENDAR) {
                RoutineCalendarScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(NavRoutes.SETTINGS) {
                SettingsScreen(
                    user = loggedUser,
                    onOpenProfile = { navController.navigate(NavRoutes.PROFILE) },
                    onOpenPets = { navigateToTab(NavRoutes.PETS) },
                    onOpenCalendar = { navController.navigate(NavRoutes.ROUTINE_CALENDAR) },
                    onLogout = { handleLogout() }
                )
            }

            composable(NavRoutes.PROFILE) {
                ProfileScreen(
                    user = loggedUser,
                    onProfileUpdated = { updatedUser -> setUser(updatedUser) },
                    onNavigateBack = {
                        if (!navController.popBackStack()) navigateToTab(NavRoutes.SETTINGS)
                    }
                )
            }
        }
    }
}
