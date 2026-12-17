package com.example.postku.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.postku.PostApp

object Routes {
    const val LIST = "list"
    const val DETAIL = "detail/{id}"
    const val PROFILE = "profile"
    fun detail(id: Int) = "detail/$id"
}

@Composable
fun MainGraph(onSignOut: () -> Unit) {
    val nav = rememberNavController()
    val app = LocalContext.current.applicationContext as PostApp

    NavHost(navController = nav, startDestination = Routes.LIST) {

        composable(Routes.LIST) {
            val vm: PostListViewModel = viewModel(
                factory = viewModelFactory { initializer { PostListViewModel(app.repository) } }
            )
            // collectAsStateWithLifecycle: berhenti mengoleksi saat layar tidak terlihat (hemat resource).
            val state by vm.uiState.collectAsStateWithLifecycle()
            val query by vm.query.collectAsStateWithLifecycle()
            PostListScreen(
                state = state,
                query = query,
                onQueryChange = vm::onQueryChange,
                onRefresh = vm::refresh,
                onPostClick = { nav.navigate(Routes.detail(it)) },
                onProfileClick = { nav.navigate(Routes.PROFILE) }
            )
        }

        composable(
            Routes.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt("id") ?: 1
            val vm: PostDetailViewModel = viewModel(
                factory = viewModelFactory { initializer { PostDetailViewModel(app.repository, id) } }
            )
            val state by vm.uiState.collectAsStateWithLifecycle()
            PostDetailScreen(
                state = state,
                onRetry = vm::load,
                onBack = { nav.popBackStack() }
            )
        }

        composable(Routes.PROFILE) {
            val vm: ProfileViewModel = viewModel(
                factory = viewModelFactory { initializer { ProfileViewModel(app.authRepository) } }
            )
            val state by vm.uiState.collectAsStateWithLifecycle()
            val offline by vm.simulateOffline.collectAsStateWithLifecycle()
            ProfileScreen(
                state = state,
                offline = offline,
                onRetry = vm::load,
                onSimulate401 = vm::simulate401,
                onSimulateRevoked = vm::simulateRevoked,
                onOfflineChange = vm::setSimulateOffline,
                onSignOut = onSignOut,
                onBack = { nav.popBackStack() }
            )
        }
    }
}
