package com.doc4u.pro.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Home : Screen("home")
    object DocumentDetails : Screen("details")
    object Search : Screen("search")
    object FileList : Screen("fileList/{fileType}") {
        fun createRoute(fileType: String) = "fileList/$fileType"
    }
    object DocumentViewer : Screen("viewer")
}
