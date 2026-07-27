package com.danp.shop_app.ui.screens.products

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.danp.shop_app.data.model.Product
import com.danp.shop_app.ui.ViewModelFactory

@Composable
fun ProductsScreen(
    onProductClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProductsViewModel = viewModel(factory = ViewModelFactory.Factory)
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val products by viewModel.productsList.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Search Box
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.onSearchQueryChange(it) },
            placeholder = { Text("Buscar productos...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White.copy(alpha = 0.8f),
                focusedBorderColor = Color(0xFFFFC107),
                unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f),
                focusedContainerColor = Color(0xFF1E1E2F).copy(alpha = 0.5f),
                unfocusedContainerColor = Color(0xFF1E1E2F).copy(alpha = 0.5f)
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (products.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No se encontraron productos",
                    color = Color.LightGray.copy(alpha = 0.7f),
                    fontSize = 15.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(products, key = { it.product.id }) { uiModel ->
                    ProductItemCard(
                        product = uiModel.product,
                        quantityInCart = uiModel.quantityInCart,
                        onAddToCart = { viewModel.addProductToCart(uiModel.product) },
                        onProductClick = { onProductClick(uiModel.product.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun ProductItemCard(
    product: Product,
    quantityInCart: Int,
    onAddToCart: () -> Unit,
    onProductClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isOnOffer = product.currentPrice < product.originalPrice
    val dynamicStock = (product.stock - quantityInCart).coerceAtLeast(0)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onProductClick() },
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF252538)
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Food category visual gradient
            val foodGradient = when (product.id) {
                "prod-1" -> Brush.verticalGradient(listOf(Color(0xFF558B2F), Color(0xFF81C784)))
                "prod-2" -> Brush.verticalGradient(listOf(Color(0xFF33691E), Color(0xFF689F38)))
                "prod-3" -> Brush.verticalGradient(listOf(Color(0xFF8D6E63), Color(0xFFD7CCC8)))
                "prod-4" -> Brush.verticalGradient(listOf(Color(0xFFFF8F00), Color(0xFFFFD54F)))
                "prod-5" -> Brush.verticalGradient(listOf(Color(0xFFC62828), Color(0xFFEF5350)))
                "prod-6" -> Brush.verticalGradient(listOf(Color(0xFFE65100), Color(0xFFFFB74D)))
                "prod-7" -> Brush.verticalGradient(listOf(Color(0xFF3E2723), Color(0xFF5D4037)))
                "prod-8" -> Brush.verticalGradient(listOf(Color(0xFF01579B), Color(0xFF29B6F6)))
                else -> Brush.verticalGradient(listOf(Color(0xFFFFB300), Color(0xFFFFE082)))
            }

            // Thumbnail container
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(12.dp))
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
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = product.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = product.description ?: "Sin descripción.",
                            fontSize = 12.sp,
                            color = Color.LightGray.copy(alpha = 0.8f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // If offer, show badge
                    if (isOnOffer) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFCF6679), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "-${product.discountPercentage.toInt()}%",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Price Layout
                    Column {
                        if (isOnOffer) {
                            Text(
                                text = "$${String.format("%.2f", product.originalPrice)}",
                                fontSize = 12.sp,
                                color = Color.LightGray.copy(alpha = 0.5f),
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                        Text(
                            text = "$${String.format("%.2f", product.currentPrice)}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isOnOffer) Color(0xFFFFC107) else Color.White
                        )
                    }

                    // Add to Cart / Stock Info
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Stock: $dynamicStock",
                            fontSize = 11.sp,
                            color = if (dynamicStock > 5) Color.LightGray.copy(alpha = 0.6f) else Color(0xFFCF6679),
                            modifier = Modifier.padding(bottom = 4.dp)
                        )

                        Button(
                            onClick = onAddToCart,
                            enabled = dynamicStock > 0,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFFC107),
                                contentColor = Color(0xFF1E1E2F),
                                disabledContainerColor = Color.Gray.copy(alpha = 0.3f),
                                disabledContentColor = Color.LightGray.copy(alpha = 0.5f)
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (quantityInCart > 0) "Agregar ($quantityInCart)" else "Agregar",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
