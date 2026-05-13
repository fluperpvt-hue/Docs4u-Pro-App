package com.doc4u.pro.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.doc4u.pro.core.model.FileItem
import com.doc4u.pro.view.DocumentDetailsScreen
import com.doc4u.pro.view.DocumentViewerScreen
import com.doc4u.pro.view.FileListScreen
import com.doc4u.pro.view.MainScreen
import com.doc4u.pro.view.OnboardingScreen
import com.doc4u.pro.view.SearchScreen
import com.doc4u.pro.view.SplashScreen
import com.doc4u.pro.viewmodel.HomeViewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun SetupNavGraph(
    navController: NavHostController, 
    initialFile: FileItem? = null,
    onIntentHandled: () -> Unit = {}
) {
    val homeViewModel: HomeViewModel = hiltViewModel()

    LaunchedEffect(initialFile) {
        initialFile?.let {
            homeViewModel.setSelectedFile(it)
            navController.navigate(Screen.DocumentViewer.route) {
                popUpTo(Screen.Splash.route) { inclusive = true }
                launchSingleTop = true
            }
            onIntentHandled()
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(route = Screen.Splash.route) {
            SplashScreen(onTimeout = {
                navController.navigate(Screen.Onboarding.route) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            })
        }
        composable(route = Screen.Onboarding.route) {
            OnboardingScreen(
                onFinish = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }
        composable(route = Screen.Home.route) {
            MainScreen(
                onFileClick = { file ->
                    // setSelectedFile is now handled inside HomeScreen/FileListScreen
                    navController.navigate(Screen.DocumentDetails.route)
                },
                onSearchClick = {
                    navController.navigate(Screen.Search.route)
                },
                onCategoryClick = { fileType ->
                    navController.navigate(Screen.FileList.createRoute(fileType))
                },
                viewModel = homeViewModel
            )
        }
        composable(
            route = Screen.FileList.route,
            arguments = listOf(navArgument("fileType") { type = NavType.StringType })
        ) { backStackEntry ->
            val fileType = backStackEntry.arguments?.getString("fileType") ?: "PDF"
            FileListScreen(
                fileType = fileType,
                onBack = { navController.popBackStack() },
                onFileClick = { file ->
                    navController.navigate(Screen.DocumentDetails.route)
                },
                viewModel = homeViewModel
            )
        }
        composable(route = Screen.Search.route) {
            SearchScreen(
                onBack = { navController.popBackStack() },
                onFileClick = { file ->
                    navController.navigate(Screen.DocumentDetails.route)
                },
                viewModel = homeViewModel
            )
        }
        composable(route = Screen.DocumentDetails.route) {
            DocumentDetailsScreen(
                onBack = { navController.popBackStack() },
                onOpenDocument = { navController.navigate(Screen.DocumentViewer.route) },
                viewModel = homeViewModel
            )
        }
        composable(route = Screen.DocumentViewer.route) {
            DocumentViewerScreen(
                onBack = { navController.popBackStack() },
                viewModel = homeViewModel
            )
        }
    }
}
