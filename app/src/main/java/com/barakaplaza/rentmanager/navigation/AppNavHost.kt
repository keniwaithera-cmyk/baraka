package com.barakaplaza.rentmanager.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.barakaplaza.rentmanager.ui.theme.screens.dashboard.DashboardScreen
import com.barakaplaza.rentmanager.ui.theme.screens.houses.HousesScreen
import com.barakaplaza.rentmanager.ui.theme.screens.login.LoginScreen
import com.barakaplaza.rentmanager.ui.theme.screens.payments.PaymentHistoryScreen
import com.barakaplaza.rentmanager.ui.theme.screens.payments.PaymentScreen
import com.barakaplaza.rentmanager.ui.theme.screens.splash.SplashScreen
import com.barakaplaza.rentmanager.ui.theme.screens.tenants.AddTenantScreen
import com.barakaplaza.rentmanager.ui.theme.screens.tenants.TenantListScreen
import com.barakaplaza.rentmanager.ui.theme.screens.tenants.TenantPortalScreen
import com.barakaplaza.rentmanager.ui.theme.screens.tenants.UpdateTenantScreen

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = ROUTE_SPLASH) {

        composable(ROUTE_SPLASH) { SplashScreen(navController) }
        composable(ROUTE_LOGIN)  { LoginScreen(navController) }
        composable(ROUTE_DASHBOARD) { DashboardScreen(navController) }
        composable(ROUTE_ADD_TENANT) { AddTenantScreen(navController) }
        composable(ROUTE_VIEW_TENANTS) { TenantListScreen(navController) }

        composable(
            route = "$ROUTE_UPDATE_TENANT/{tenantId}",
            arguments = listOf(navArgument("tenantId") { type = NavType.IntType })
        ) { back ->
            UpdateTenantScreen(navController, back.arguments?.getInt("tenantId") ?: -1)
        }

        composable(ROUTE_HOUSES) { HousesScreen(navController) }
        composable(ROUTE_PAYMENTS) { PaymentScreen(navController) }
        composable(ROUTE_PAYMENT_HISTORY) { PaymentHistoryScreen(navController) }

        composable(
            route = "$ROUTE_TENANT_PORTAL/{tenantId}",
            arguments = listOf(navArgument("tenantId") { type = NavType.IntType })
        ) { back ->
            TenantPortalScreen(navController, back.arguments?.getInt("tenantId") ?: -1)
        }
    }
}
