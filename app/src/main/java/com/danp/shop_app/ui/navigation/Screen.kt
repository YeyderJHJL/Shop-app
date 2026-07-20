package com.danp.shop_app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Main : Screen("main")
    object OrderForm : Screen("order_form")
    object ProductDetail : Screen("product_detail/{productId}") {
        fun createRoute(productId: String) = "product_detail/$productId"
    }
}

sealed class BottomBarScreen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Home : BottomBarScreen("home", "Inicio", Icons.Default.Home)
    object Products : BottomBarScreen("products", "Productos", Icons.Default.List)
    object Offers : BottomBarScreen("offers", "Ofertas", Icons.Default.Star)
    object Cart : BottomBarScreen("cart", "Carrito", Icons.Default.ShoppingCart)
    object MyOrders : BottomBarScreen("my_orders", "Mis Pedidos", Icons.Default.Person)
}
