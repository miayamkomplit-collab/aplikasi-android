package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.SimulationRepository
import com.example.ui.AppDestination
import com.example.ui.PlannerViewModel
import com.example.ui.PlannerViewModelFactory
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.PlannerScreen
import com.example.ui.theme.DeepCoralText
import com.example.ui.theme.RencanakanMasaDepanTheme
import com.example.ui.theme.SoftPeachContainer

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext)
        val repository = SimulationRepository(database.simulationDao())
        val viewModelFactory = PlannerViewModelFactory(repository)

        setContent {
            RencanakanMasaDepanTheme {
                val viewModel: PlannerViewModel = viewModel(factory = viewModelFactory)
                RencanakanMasaDepanApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun RencanakanMasaDepanApp(viewModel: PlannerViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val savedSimulations by viewModel.savedSimulations.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearSnackbar()
        }
    }

    BackHandler(enabled = uiState.currentDestination != AppDestination.PLANNER) {
        viewModel.onDestinationSelected(AppDestination.PLANNER)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp,
                        modifier = Modifier.navigationBarsPadding()
                    ) {
                        NavigationBarItem(
                            selected = uiState.currentDestination == AppDestination.PLANNER,
                            onClick = { viewModel.onDestinationSelected(AppDestination.PLANNER) },
                            icon = {
                                Icon(
                                    imageVector = if (uiState.currentDestination == AppDestination.PLANNER) {
                                        Icons.Rounded.Calculate
                                    } else {
                                        Icons.Outlined.Calculate
                                    },
                                    contentDescription = stringResource(R.string.nav_planner)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_planner)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = DeepCoralText,
                                selectedTextColor = DeepCoralText,
                                indicatorColor = SoftPeachContainer
                            ),
                            modifier = Modifier.testTag("nav_planner")
                        )

                        NavigationBarItem(
                            selected = uiState.currentDestination == AppDestination.HISTORY,
                            onClick = { viewModel.onDestinationSelected(AppDestination.HISTORY) },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (savedSimulations.isNotEmpty()) {
                                            Badge {
                                                Text("${savedSimulations.size}")
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (uiState.currentDestination == AppDestination.HISTORY) {
                                            Icons.Rounded.History
                                        } else {
                                            Icons.Outlined.History
                                        },
                                        contentDescription = stringResource(R.string.nav_history)
                                    )
                                }
                            },
                            label = { Text(stringResource(R.string.nav_history)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = DeepCoralText,
                                selectedTextColor = DeepCoralText,
                                indicatorColor = SoftPeachContainer
                            ),
                            modifier = Modifier.testTag("nav_history")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        NavigationRailItem(
                            selected = uiState.currentDestination == AppDestination.PLANNER,
                            onClick = { viewModel.onDestinationSelected(AppDestination.PLANNER) },
                            icon = {
                                Icon(
                                    imageVector = if (uiState.currentDestination == AppDestination.PLANNER) {
                                        Icons.Rounded.Calculate
                                    } else {
                                        Icons.Outlined.Calculate
                                    },
                                    contentDescription = stringResource(R.string.nav_planner)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_planner)) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = DeepCoralText,
                                selectedTextColor = DeepCoralText,
                                indicatorColor = SoftPeachContainer
                            ),
                            modifier = Modifier.testTag("nav_planner")
                        )
                        NavigationRailItem(
                            selected = uiState.currentDestination == AppDestination.HISTORY,
                            onClick = { viewModel.onDestinationSelected(AppDestination.HISTORY) },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (savedSimulations.isNotEmpty()) {
                                            Badge {
                                                Text("${savedSimulations.size}")
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (uiState.currentDestination == AppDestination.HISTORY) {
                                            Icons.Rounded.History
                                        } else {
                                            Icons.Outlined.History
                                        },
                                        contentDescription = stringResource(R.string.nav_history)
                                    )
                                }
                            },
                            label = { Text(stringResource(R.string.nav_history)) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = DeepCoralText,
                                selectedTextColor = DeepCoralText,
                                indicatorColor = SoftPeachContainer
                            ),
                            modifier = Modifier.testTag("nav_history")
                        )
                    }
                }

                when (uiState.currentDestination) {
                    AppDestination.PLANNER -> {
                        PlannerScreen(
                            uiState = uiState,
                            onHusbandSalaryChange = viewModel::onHusbandSalaryChange,
                            onWifeSalaryChange = viewModel::onWifeSalaryChange,
                            onSelectChildOption = viewModel::onSelectChildOption,
                            onSelectCityTier = viewModel::onSelectCityTier,
                            onCalculateClick = viewModel::calculatePlan,
                            onTogglePhase = viewModel::togglePhaseExpanded,
                            onMonthlySavingsChange = viewModel::onMonthlySavingsChange,
                            onApplySavingsPercentage = viewModel::applySavingsPercentageOfSalary,
                            onSelectReturnOption = viewModel::onSelectReturnOption,
                            onSelectMilestone = viewModel::onSelectMilestone,
                            onSaveSimulation = viewModel::saveCurrentSimulation,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    AppDestination.HISTORY -> {
                        HistoryScreen(
                            simulations = savedSimulations,
                            onLoadSimulation = viewModel::loadSimulation,
                            onDeleteSimulation = viewModel::deleteSimulation,
                            onNavigateToPlanner = { viewModel.onDestinationSelected(AppDestination.PLANNER) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
