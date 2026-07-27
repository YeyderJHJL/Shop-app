package com.danp.shop_app.ui.screens.productdetail

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.danp.shop_app.data.model.Product
import com.danp.shop_app.ui.ViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    productId: String,
    onNavigateBack: () -> Unit,
    viewModel: ProductDetailViewModel = viewModel(factory = ViewModelFactory.Factory),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    // Load product detail on startup
    LaunchedEffect(productId) {
        viewModel.loadProduct(productId)
    }

    // Handle added to cart successfully effect
    if (uiState.isAddedToCartSuccessfully) {
        LaunchedEffect(Unit) {
            Toast.makeText(context, "Producto añadido al carrito", Toast.LENGTH_SHORT).show()
            viewModel.resetAddedToCartStatus()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color(0xFF12121F), // Dark background
        topBar = {
            TopAppBar(
                title = { Text("Detalle de Producto", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Regresar",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1E1E2F),
                    titleContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Cargando detalles...", color = Color.White)
                    }
                }
                uiState.error != null -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(uiState.error ?: "Error desconocido", color = Color(0xFFCF6679))
                    }
                }
                uiState.product != null -> {
                    val product = uiState.product!!
                    val isOnOffer = product.currentPrice < product.originalPrice

                    // Custom foods color gradients
                    val foodGradient = when (product.id) {
                        "prod-1" -> Brush.verticalGradient(listOf(Color(0xFF558B2F), Color(0xFF81C784))) // Green: Olive Oil
                        "prod-2" -> Brush.verticalGradient(listOf(Color(0xFF33691E), Color(0xFF689F38))) // Dark green: Avocado
                        "prod-3" -> Brush.verticalGradient(listOf(Color(0xFF8D6E63), Color(0xFFD7CCC8))) // Beige: Bread
                        "prod-4" -> Brush.verticalGradient(listOf(Color(0xFFFF8F00), Color(0xFFFFD54F))) // Orange: Cheese
                        "prod-5" -> Brush.verticalGradient(listOf(Color(0xFFC62828), Color(0xFFEF5350))) // Red: Strawberries
                        "prod-6" -> Brush.verticalGradient(listOf(Color(0xFFE65100), Color(0xFFFFB74D))) // Salmon Orange
                        "prod-7" -> Brush.verticalGradient(listOf(Color(0xFF3E2723), Color(0xFF5D4037))) // Brown: Coffee
                        "prod-8" -> Brush.verticalGradient(listOf(Color(0xFF01579B), Color(0xFF29B6F6))) // Blue: Yogurt
                        else -> Brush.verticalGradient(listOf(Color(0xFFFFB300), Color(0xFFFFE082)))
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        // Product image container card with food gradients
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            shape = RoundedCornerShape(24.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(foodGradient),
                                contentAlignment = Alignment.Center
                            ) {
                                if (product.imageUrl != null) {
                                    AsyncImage(
                                        model = product.imageUrl,
                                        contentDescription = product.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(
                                            modifier = Modifier
                                                .size(72.dp)
                                                .background(Color.White.copy(alpha = 0.25f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ShoppingCart,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(36.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = product.name.substringBefore(" ("),
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 22.sp
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Title & Stock Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = product.name,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            )
                            
                            Spacer(modifier = Modifier.width(8.dp))

                            val dynamicStock = (product.stock - uiState.quantityInCart - uiState.quantity).coerceAtLeast(0)
                            val isLowStock = dynamicStock in 1..5
                            val stockColor = when {
                                dynamicStock == 0 -> Color(0xFFCF6679)
                                isLowStock -> Color(0xFFFF8F00)
                                else -> Color(0xFF81C784)
                            }
                            val stockText = when {
                                dynamicStock == 0 -> "Agotado"
                                isLowStock -> "Poco stock: $dynamicStock ud"
                                else -> "Disponible: $dynamicStock ud"
                            }

                            Box(
                                modifier = Modifier
                                    .background(stockColor.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = stockText,
                                    color = stockColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Price layout
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "$${String.format("%.2f", product.currentPrice)}",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isOnOffer) Color(0xFFFFC107) else Color.White
                            )

                            if (isOnOffer) {
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "$${String.format("%.2f", product.originalPrice)}",
                                    fontSize = 16.sp,
                                    color = Color.LightGray.copy(alpha = 0.5f),
                                    textDecoration = TextDecoration.LineThrough
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFFCF6679), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "-${product.discountPercentage.toInt()}% AHORRO",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color.Gray.copy(alpha = 0.2f)))
                        Spacer(modifier = Modifier.height(16.dp))

                        // Description Section
                        Text(
                            text = "Descripción",
                            color = Color(0xFFFFC107),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = product.description ?: "Este producto alimenticio de alta calidad está seleccionado bajo los mejores estándares de frescura e higiene.",
                            color = Color.LightGray.copy(alpha = 0.8f),
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Additional food specs
                        Text(
                            text = "Detalles Adicionales",
                            color = Color(0xFFFFC107),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2F)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp).fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Categoría:", color = Color.Gray, fontSize = 13.sp)
                                    Text("Alimentos & Bebidas", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Condición:", color = Color.Gray, fontSize = 13.sp)
                                    Text("Fresco y Seleccionado", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Garantía:", color = Color.Gray, fontSize = 13.sp)
                                    Text("100% Calidad Garantizada", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                         val availableStock = product.stock - uiState.quantityInCart
                         if (availableStock > 0) {
                            // Quantity Picker
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Cantidad a llevar:",
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2F)),
                                    shape = RoundedCornerShape(32.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        IconButton(
                                            onClick = { viewModel.decreaseQuantity() },
                                            enabled = uiState.quantity > 1,
                                            colors = IconButtonDefaults.iconButtonColors(
                                                contentColor = Color.White,
                                                disabledContentColor = Color.Gray
                                            )
                                        ) {
                                            Text("-", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                                        }

                                        Text(
                                            text = "${uiState.quantity}",
                                            color = Color.White,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 12.dp)
                                        )

                                        IconButton(
                                            onClick = { viewModel.increaseQuantity() },
                                            enabled = uiState.quantity < availableStock,
                                            colors = IconButtonDefaults.iconButtonColors(
                                                contentColor = Color.White,
                                                disabledContentColor = Color.Gray
                                            )
                                        ) {
                                            Text("+", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            // Add to cart full-width button
                            Button(
                                onClick = { viewModel.addToCart() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFFFC107),
                                    contentColor = Color(0xFF12121F)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.ShoppingCart, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Añadir al Carrito - $${String.format("%.2f", product.currentPrice * uiState.quantity)}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                }
                            }
                        } else {
                            // Product Out of Stock message
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFCF6679).copy(alpha = 0.1f)),
                                border = BorderStroke(1.dp, Color(0xFFCF6679).copy(alpha = 0.3f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        tint = Color(0xFFCF6679)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Este producto no está disponible de forma temporal. Vuelva a consultar más tarde.",
                                        color = Color(0xFFCF6679),
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(40.dp))
                    }
                }
            }
        }
    }
}
