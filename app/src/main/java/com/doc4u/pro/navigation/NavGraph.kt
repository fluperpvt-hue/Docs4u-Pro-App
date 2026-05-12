package com.doc4u.pro.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.doc4u.pro.view.DocumentDetailsScreen
import com.doc4u.pro.view.DocumentViewerScreen
import com.doc4u.pro.view.FileListScreen
import com.doc4u.pro.view.MainScreen
import com.doc4u.pro.view.OnboardingScreen
import com.doc4u.pro.view.SearchScreen
import com.doc4u.pro.view.SplashScreen
import androidx.navigation.NavType
import androidx.navigation.navArgument

@Composable
fun SetupNavGraph(navController: NavHostController) {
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
                onFileClick = {
                    navController.navigate(Screen.DocumentDetails.route)
                },
                onSearchClick = {
                    navController.navigate(Screen.Search.route)
                },
                onCategoryClick = { fileType ->
                    navController.navigate(Screen.FileList.createRoute(fileType))
                }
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
                onFileClick = { navController.navigate(Screen.DocumentDetails.route) }
            )
        }
        composable(route = Screen.Search.route) {
            SearchScreen(onBack = {
                navController.popBackStack()
            })
        }
        composable(route = Screen.DocumentDetails.route) {
            DocumentDetailsScreen(
                onBack = { navController.popBackStack() },
                onOpenDocument = { navController.navigate(Screen.DocumentViewer.route) }
            )
        }
        composable(route = Screen.DocumentViewer.route) {
            DocumentViewerScreen(onBack = { navController.popBackStack() })
        }
    }
}
