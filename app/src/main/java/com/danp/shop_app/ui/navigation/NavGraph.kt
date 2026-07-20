package com.danp.shop_app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.danp.shop_app.ui.screens.login.LoginScreen
import com.danp.shop_app.ui.screens.main.MainScreen
import com.danp.shop_app.ui.screens.order.OrderScreen
import com.danp.shop_app.ui.screens.register.RegisterScreen
import com.danp.shop_app.ui.screens.productdetail.ProductDetailScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Login.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(route = Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    // Navigate to Main and pop the Login screen so user cannot back navigate to it
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(route = Screen.Register.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(route = Screen.Main.route) {
            MainScreen(
                onNavigateToOrderForm = {
                    navController.navigate(Screen.OrderForm.route)
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Main.route) { inclusive = true }
                    }
                },
                onNavigateToProductDetail = { productId ->
                    navController.navigate(Screen.ProductDetail.createRoute(productId))
                }
            )
        }

        composable(route = Screen.OrderForm.route) {
            OrderScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onOrderConfirmed = {
                    // Clear backstack to Main and land on My Orders tab
                    // We'll manage selected tab in MainScreen using callback or setting it
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.OrderForm.route) { inclusive = true }
                    }
                }
            )
        }

        composable(route = Screen.ProductDetail.route) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?: ""
            ProductDetailScreen(
                productId = productId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
