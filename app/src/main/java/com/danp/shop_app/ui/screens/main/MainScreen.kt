package com.danp.shop_app.ui.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.danp.shop_app.ui.ViewModelFactory
import com.danp.shop_app.ui.navigation.BottomBarScreen
import com.danp.shop_app.ui.screens.cart.CartScreen
import com.danp.shop_app.ui.screens.home.HomeScreen
import com.danp.shop_app.ui.screens.myorders.MyOrdersScreen
import com.danp.shop_app.ui.screens.offers.OffersScreen
import com.danp.shop_app.ui.screens.products.ProductsScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onNavigateToOrderForm: () -> Unit,
    onLogout: () -> Unit,
    onNavigateToProductDetail: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = viewModel(factory = ViewModelFactory.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val cartCount by viewModel.cartItemCount.collectAsState()

    val screens = listOf(
        BottomBarScreen.Home,
        BottomBarScreen.Products,
        BottomBarScreen.Offers,
        BottomBarScreen.Cart,
        BottomBarScreen.MyOrders
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (uiState.currentTab) {
                            BottomBarScreen.Home -> "Hola, ${uiState.currentUser?.name ?: "Usuario"}"
                            BottomBarScreen.Products -> "Catálogo de Productos"
                            BottomBarScreen.Offers -> "Ofertas Especiales"
                            BottomBarScreen.Cart -> "Tu Carrito"
                            BottomBarScreen.MyOrders -> "Mis Pedidos"
                        },
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                actions = {
                    IconButton(onClick = { viewModel.logout(onLogout) }) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "Cerrar sesión",
                            tint = Color(0xFFCF6679) // Red/pink warning color
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1E1E2F),
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF1E1E2F),
                tonalElevation = 8.dp
            ) {
                screens.forEach { screen ->
                    val isSelected = uiState.currentTab == screen

                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { viewModel.selectTab(screen) },
                        label = {
                            Text(
                                text = screen.title,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 11.sp
                            )
                        },
                        icon = {
                            if (screen == BottomBarScreen.Cart && cartCount > 0) {
                                BadgedBox(
                                    badge = {
                                        Badge(
                                            containerColor = Color(0xFFCF6679),
                                            contentColor = Color.White
                                        ) {
                                            Text(cartCount.toString())
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = screen.icon,
                                        contentDescription = screen.title
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = screen.icon,
                                    contentDescription = screen.title
                                )
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFFFFC107),
                            selectedTextColor = Color(0xFFFFC107),
                            indicatorColor = Color(0xFF2B2B40),
                            unselectedIconColor = Color.LightGray.copy(alpha = 0.6f),
                            unselectedTextColor = Color.LightGray.copy(alpha = 0.6f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFF0F0F15))
        ) {
            when (uiState.currentTab) {
                BottomBarScreen.Home -> HomeScreen(
                    userName = uiState.currentUser?.name ?: "Usuario",
                    onNavigateToProducts = { viewModel.selectTab(BottomBarScreen.Products) },
                    onNavigateToOffers = { viewModel.selectTab(BottomBarScreen.Offers) },
                    onNavigateToCart = { viewModel.selectTab(BottomBarScreen.Cart) }
                )
                BottomBarScreen.Products -> ProductsScreen(
                    onProductClick = onNavigateToProductDetail
                )
                BottomBarScreen.Offers -> OffersScreen(
                    onProductClick = onNavigateToProductDetail
                )
                BottomBarScreen.Cart -> CartScreen(
                    onProceedToCheckout = onNavigateToOrderForm
                )
                BottomBarScreen.MyOrders -> MyOrdersScreen()
            }
        }
    }
}
