package com.pryfinadisp.reportes.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pryfinadisp.reportes.data.auth.AuthState
import com.pryfinadisp.reportes.di.ServiceLocator
import com.pryfinadisp.reportes.ui.auth.LoginScreen
import com.pryfinadisp.reportes.ui.auth.RegisterScreen
import com.pryfinadisp.reportes.ui.reports.create.CreateReportScreen
import com.pryfinadisp.reportes.ui.reports.detail.ReportDetailScreen
import com.pryfinadisp.reportes.ui.reports.list.ReportsListScreen
import com.pryfinadisp.reportes.ui.splash.SplashScreen

@Composable
fun ReportesApp() {
    val nav = rememberNavController()
    val authState by ServiceLocator.authRepository.authState.collectAsState()

    LaunchedEffect(authState) {
        if (authState is AuthState.Unauthenticated) {
            val current = nav.currentBackStackEntry?.destination?.route
            if (current != null && current != Routes.LOGIN && current != Routes.REGISTER && current != Routes.SPLASH) {
                nav.navigate(Routes.LOGIN) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }

    NavHost(navController = nav, startDestination = Routes.SPLASH) {
        splashGraph(nav)
        authGraph(nav)
        reportsGraph(nav)
    }
}

private fun NavGraphBuilder.splashGraph(nav: NavHostController) {
    composable(Routes.SPLASH) {
        SplashScreen(
            onAuthenticated = {
                nav.navigate(Routes.REPORTS_LIST) { popUpTo(0) { inclusive = true } }
            },
            onUnauthenticated = {
                nav.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
            },
        )
    }
}

private fun NavGraphBuilder.authGraph(nav: NavHostController) {
    composable(Routes.LOGIN) {
        LoginScreen(
            onLoggedIn = {
                nav.navigate(Routes.REPORTS_LIST) { popUpTo(0) { inclusive = true } }
            },
            onGoToRegister = { nav.navigate(Routes.REGISTER) },
        )
    }
    composable(Routes.REGISTER) {
        RegisterScreen(
            onRegistered = {
                nav.navigate(Routes.REPORTS_LIST) { popUpTo(0) { inclusive = true } }
            },
            onBackToLogin = { nav.popBackStack() },
        )
    }
}

private fun NavGraphBuilder.reportsGraph(nav: NavHostController) {
    composable(Routes.REPORTS_LIST) {
        ReportsListScreen(
            onCreate = { nav.navigate(Routes.CREATE_REPORT) },
            onOpenDetail = { id -> nav.navigate(Routes.reportDetail(id)) },
        )
    }
    composable(Routes.CREATE_REPORT) {
        CreateReportScreen(
            onCreated = { nav.popBackStack() },
            onCancel = { nav.popBackStack() },
        )
    }
    composable(
        route = Routes.REPORT_DETAIL,
        arguments = listOf(navArgument(Routes.REPORT_DETAIL_ARG) { type = NavType.IntType }),
    ) { entry ->
        val id = entry.arguments?.getInt(Routes.REPORT_DETAIL_ARG) ?: return@composable
        ReportDetailScreen(
            reportId = id,
            onBack = { nav.popBackStack() },
        )
    }
}
