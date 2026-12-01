package com.example.hertrail

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.hertrail.ui.screens.HikeDetailScreen
import com.example.hertrail.ui.screens.HikeFormScreen
import com.example.hertrail.ui.screens.HikesScreen
import com.example.hertrail.ui.screens.StatsScreen
import com.example.hertrail.ui.screens.TrailDetailScreen
import com.example.hertrail.ui.screens.TrailFormScreen
import com.example.hertrail.ui.screens.TrailsScreen
import com.example.hertrail.ui.screens.WelcomeScreen
import com.example.hertrail.ui.screens.WeatherScreen
import com.example.hertrail.repository.WeatherRepository
import com.example.hertrail.viewmodel.WeatherViewModel
import com.example.hertrail.ui.theme.HerTrailTheme

object Destinations {
    const val WELCOME = "welcome"
    const val TRAILS = "trails"
    const val TRAIL_DETAIL = "trail/{id}"
    const val TRAIL_FORM = "trail-form/{id}"
    const val HIKES = "hikes"
    const val HIKE_DETAIL = "hike/{id}"
    const val HIKE_FORM = "hike-form/{hikeId}/{trailId}"
    const val STATS = "stats"
    const val WEATHER = "weather"

    fun trail(id: Long) = "trail/$id"
    fun trailForm(id: Long = -1L) = "trail-form/$id"
    fun hike(id: Long) = "hike/$id"
    fun hikeForm(hikeId: Long = -1L, trailId: Long = -1L) = "hike-form/$hikeId/$trailId"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as HerTrailApplication
        setContent {
            HerTrailTheme {
                val vm: com.example.hertrail.viewmodel.HerTrailViewModel =
                    viewModel(factory = com.example.hertrail.viewmodel.HerTrailViewModel.Factory(app.repository))
                HerTrailApp(vm, app.weatherRepository)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HerTrailApp(vm: com.example.hertrail.viewmodel.HerTrailViewModel, weatherRepository: WeatherRepository) {
    val nav = rememberNavController()
    val state by vm.uiState.collectAsStateWithLifecycle()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route ?: Destinations.WELCOME
    val isWelcome = route == Destinations.WELCOME
    val isRoot = route in listOf(Destinations.TRAILS, Destinations.HIKES, Destinations.STATS, Destinations.WEATHER)

    val title = when (route) {
        Destinations.TRAILS -> "Explore Trails"
        Destinations.TRAIL_DETAIL -> "Trail Details"
        Destinations.TRAIL_FORM -> "Trail Editor"
        Destinations.HIKES -> "My Hikes"
        Destinations.HIKE_DETAIL -> "Hike Preparation"
        Destinations.HIKE_FORM -> "Hike Planner"
        Destinations.STATS -> "My Progress"
        Destinations.WEATHER -> "Almaty Weather"
        else -> "HerTrail"
    }

    Scaffold(
        topBar = {
            if (!isWelcome) TopAppBar(
                title = { Text(title, style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    if (!isRoot) TextButton(onClick = { nav.navigateUp() }) { Text("← Back") }
                }
            )
        },
        bottomBar = {
            if (!isWelcome) {
                val tabs = listOf(
                    Triple(Destinations.TRAILS, "🥾", "Trails"),
                    Triple(Destinations.HIKES, "🌸", "My Hikes"),
                    Triple(Destinations.STATS, "📊", "Progress"),
                    Triple(Destinations.WEATHER, "🌤️", "Weather")
                )
                NavigationBar {
                    tabs.forEach { (destination, symbol, label) ->
                        val selected = when (destination) {
                            Destinations.TRAILS -> route == Destinations.TRAILS || route.startsWith("trail/") || route.startsWith("trail-form/")
                            Destinations.HIKES -> route == Destinations.HIKES || route.startsWith("hike/") || route.startsWith("hike-form/")
                            Destinations.STATS -> route == Destinations.STATS
                            Destinations.WEATHER -> route == Destinations.WEATHER
                            else -> false
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                nav.navigate(destination) {
                                    popUpTo(Destinations.TRAILS) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Text(symbol) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }
    ) { insets ->
        if (state.loading && !isWelcome) {
            Column(
                modifier = Modifier.fillMaxSize().padding(insets),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) { CircularProgressIndicator() }
        } else {
            NavHost(
                navController = nav,
                startDestination = Destinations.WELCOME,
                modifier = Modifier.padding(insets)
            ) {
                composable(Destinations.WELCOME) {
                    WelcomeScreen(onExplore = { nav.navigate(Destinations.TRAILS) })
                }
                composable(Destinations.TRAILS) {
                    TrailsScreen(
                        trails = state.trails,
                        onOpen = { nav.navigate(Destinations.trail(it)) },
                        onAdd = { nav.navigate(Destinations.trailForm()) },
                        onPlan = { nav.navigate(Destinations.hikeForm(trailId = it)) }
                    )
                }
                composable(
                    Destinations.TRAIL_DETAIL,
                    arguments = listOf(navArgument("id") { type = NavType.LongType })
                ) { backStack ->
                    val trail = state.trails.firstOrNull { it.id == backStack.arguments?.getLong("id") }
                    TrailDetailScreen(
                        trail = trail,
                        onEdit = { nav.navigate(Destinations.trailForm(it)) },
                        onPlan = { nav.navigate(Destinations.hikeForm(trailId = it)) },
                        onDelete = { t -> vm.deleteTrail(t) { nav.navigateUp() } }
                    )
                }
                composable(
                    Destinations.TRAIL_FORM,
                    arguments = listOf(navArgument("id") { type = NavType.LongType })
                ) { backStack ->
                    val id = backStack.arguments?.getLong("id") ?: -1L
                    TrailFormScreen(
                        trail = state.trails.firstOrNull { it.id == id },
                        isEditing = id != -1L,
                        onSave = { existingId, name, location, difficulty, distance, duration, description ->
                            vm.saveTrail(existingId, name, location, difficulty, distance, duration, description) {
                                nav.navigateUp()
                            }
                        }
                    )
                }
                composable(Destinations.HIKES) {
                    HikesScreen(
                        hikes = state.hikes,
                        trails = state.trails,
                        onOpen = { nav.navigate(Destinations.hike(it)) },
                        onAdd = { nav.navigate(Destinations.hikeForm()) },
                        onAddTrail = { nav.navigate(Destinations.trailForm()) }
                    )
                }
                composable(
                    Destinations.HIKE_DETAIL,
                    arguments = listOf(navArgument("id") { type = NavType.LongType })
                ) { backStack ->
                    val hike = state.hikes.firstOrNull { it.id == backStack.arguments?.getLong("id") }
                    HikeDetailScreen(
                        hike = hike,
                        trail = state.trails.firstOrNull { it.id == hike?.trailId },
                        onEdit = { nav.navigate(Destinations.hikeForm(hikeId = it)) },
                        onDelete = { h -> vm.deleteHike(h) { nav.navigateUp() } },
                        onCheck = vm::setPreparation,
                        onReady = vm::markReady,
                        onComplete = vm::markCompleted
                    )
                }
                composable(
                    Destinations.HIKE_FORM,
                    arguments = listOf(
                        navArgument("hikeId") { type = NavType.LongType },
                        navArgument("trailId") { type = NavType.LongType }
                    )
                ) { backStack ->
                    val hikeId = backStack.arguments?.getLong("hikeId") ?: -1L
                    val trailId = backStack.arguments?.getLong("trailId") ?: -1L
                    HikeFormScreen(
                        trails = state.trails,
                        hike = state.hikes.firstOrNull { it.id == hikeId },
                        isEditing = hikeId != -1L,
                        suggestedTrailId = trailId,
                        onSave = { existing, chosenId, date, notes ->
                            vm.saveHike(existing, chosenId, date, notes) { nav.navigateUp() }
                        },
                        onAddTrail = { nav.navigate(Destinations.trailForm()) }
                    )
                }
                composable(Destinations.STATS) {
                    StatsScreen(
                        state = state,
                        onOpenHike = { nav.navigate(Destinations.hike(it)) }
                    )
                }
                composable(Destinations.WEATHER) {
                    val weatherVm: WeatherViewModel = viewModel(
                        factory = WeatherViewModel.Factory(weatherRepository)
                    )
                    val weatherState by weatherVm.uiState.collectAsStateWithLifecycle()
                    WeatherScreen(state = weatherState, onRefresh = weatherVm::refresh)
                }
            }
        }
    }
}
