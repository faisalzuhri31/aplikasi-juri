package com.sarah.features.admin.statistics

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.sarah.features.admin.statistics.screen.DetailPenilaianScreen
import com.sarah.features.admin.statistics.screen.StatisticsScreen
import com.sarah.uikit.ui.screen.Screen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

@Serializable
data object StatisticsNavigation : Screen

@Serializable
data class DetailPenilaianNavigation(
    val groupId: String,
    val competitionId: String,
    val cabangId: String? = null
) : Screen

fun NavGraphBuilder.statisticsScreen(navController: NavController) {
    composable<StatisticsNavigation> {
        val lifecycleOwner = LocalLifecycleOwner.current
        val viewModel: StatisticsViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()

        StatisticsScreen(
            state = state,
            event = viewModel::onEvent,
        )

        LaunchedEffect(viewModel.effect, lifecycleOwner) {
            lifecycleOwner.repeatOnLifecycle(state = Lifecycle.State.STARTED) {
                withContext(Dispatchers.Main.immediate) {
                    viewModel.effect.collect { effect ->
                        when (effect) {
                            StatisticsEffect.NavigateBack -> {
                                navController.popBackStack()
                            }
                            is StatisticsEffect.NavigateToDetailPenilaian -> {
                                navController.navigate(
                                    DetailPenilaianNavigation(
                                        groupId = effect.groupId,
                                        competitionId = effect.competitionId,
                                        cabangId = effect.cabangId
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

fun NavGraphBuilder.detailPenilaianScreen(navController: NavController) {
    composable<DetailPenilaianNavigation> {
        val lifecycleOwner = LocalLifecycleOwner.current
        val viewModel: DetailPenilaianViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()

        DetailPenilaianScreen(
            state = state,
            event = viewModel::onEvent,
        )

        LaunchedEffect(viewModel.effect, lifecycleOwner) {
            lifecycleOwner.repeatOnLifecycle(state = Lifecycle.State.STARTED) {
                withContext(Dispatchers.Main.immediate) {
                    viewModel.effect.collect { effect ->
                        when (effect) {
                            DetailPenilaianEffect.NavigateBack -> {
                                navController.popBackStack()
                            }
                        }
                    }
                }
            }
        }
    }
}