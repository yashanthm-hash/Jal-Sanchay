package com.example.raincollector.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.raincollector.data.repository.RainRepository
import com.example.raincollector.ui.screens.dashboard.DashboardScreen
import com.example.raincollector.ui.screens.history.HistoryScreen
import com.example.raincollector.ui.screens.setup.SetupScreen
import com.example.raincollector.ui.screens.setup.SetupViewModel
import com.example.raincollector.ui.screens.tips.TipsScreen

@Composable
fun NavGraph(
    repository: RainRepository,
    startDestination: Destination
) {
    val backStack = rememberNavBackStack(startDestination)

    NavDisplay(
        backStack = backStack,
        onBack = { 
            if (backStack.size > 1) {
                backStack.removeAt(backStack.size - 1)
            }
        },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = { key ->
            when (key) {
                is Destination.Setup -> NavEntry(key) {
                    val viewModel: SetupViewModel = viewModel {
                        SetupViewModel(repository)
                    }
                    SetupScreen(
                        roofArea = viewModel.roofArea,
                        tankCapacity = viewModel.tankCapacity,
                        onRoofAreaChange = viewModel::onRoofAreaChange,
                        onTankCapacityChange = viewModel::onTankCapacityChange,
                        onSaveClick = {
                            viewModel.saveProfile {
                                backStack.clear()
                                backStack.add(Destination.Dashboard)
                            }
                        }
                    )
                }
                is Destination.Dashboard -> NavEntry(key) {
                    DashboardScreen(
                        repository = repository,
                        onNavigateToHistory = { backStack.add(Destination.History) },
                        onNavigateToTips = { backStack.add(Destination.Tips) }
                    )
                }
                is Destination.History -> NavEntry(key) {
                    HistoryScreen(
                        repository = repository,
                        onBack = { backStack.removeAt(backStack.size - 1) }
                    )
                }
                is Destination.Tips -> NavEntry(key) {
                    TipsScreen(
                        onBack = { backStack.removeAt(backStack.size - 1) }
                    )
                }
                else -> error("Unknown destination: $key")
            }
        }
    )
}
