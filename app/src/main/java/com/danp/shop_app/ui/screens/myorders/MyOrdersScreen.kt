package com.danp.shop_app.ui.screens.myorders

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.danp.shop_app.data.model.Order
import com.danp.shop_app.data.model.OrderStatus
import com.danp.shop_app.ui.ViewModelFactory

@Composable
fun MyOrdersScreen(
    modifier: Modifier = Modifier,
    viewModel: MyOrdersViewModel = viewModel(factory = ViewModelFactory.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    
    // Remember expanded status of each order card
    val expandedOrders = remember { mutableStateMapOf<String, Boolean>() }

    if (uiState.isLoading) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color(0xFFFFC107))
        }
    } else if (uiState.ordersList.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.List,
                    contentDescription = "No hay pedidos",
                    tint = Color.LightGray.copy(alpha = 0.3f),
                    modifier = Modifier.size(80.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Aún no tienes pedidos",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Tus compras aparecerán aquí una vez que completes el pago de tu carrito.",
                    fontSize = 13.sp,
                    color = Color.LightGray.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(uiState.ordersList, key = { it.id }) { order ->
                val isExpanded = expandedOrders[order.id] ?: false
                
                OrderHistoryCard(
                    order = order,
                    isExpanded = isExpanded,
                    details = uiState.orderDetails[order.id],
                    onClick = {
                        val nextState = !isExpanded
                        expandedOrders[order.id] = nextState
                        if (nextState) {
                            viewModel.loadOrderItems(order.id)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun OrderHistoryCard(
    order: Order,
    isExpanded: Boolean,
    details: List<OrderItemDetail>?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusText: String
    val statusColor: Color
    val statusBg: Color

    when (order.status) {
        OrderStatus.PENDING -> {
            statusText = "Pendiente"
            statusColor = Color(0xFFFFC107) // Amber
            statusBg = Color(0xFFFFC107).copy(alpha = 0.15f)
        }
        OrderStatus.COMPLETED -> {
            statusText = "Completado"
            statusColor = Color(0xFF4CAF50) // Green
            statusBg = Color(0xFF4CAF50).copy(alpha = 0.15f)
        }
        OrderStatus.CANCELLED -> {
            statusText = "Cancelado"
            statusColor = Color(0xFFF44336) // Red
            statusBg = Color(0xFFF44336).copy(alpha = 0.15f)
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF252538)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Pedido #${order.id.take(8).uppercase()}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = order.createdAt,
                        fontSize = 12.sp,
                        color = Color.LightGray.copy(alpha = 0.6f)
                    )
                }

                // Status Tag
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(statusBg)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = statusText,
                        color = statusColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Total price & Tap indicator row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Total: ", fontSize = 13.sp, color = Color.LightGray)
                    Text(
                        text = "$${String.format("%.2f", order.totalAmount)}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFC107)
                    )
                }

                Text(
                    text = if (isExpanded) "Ocultar detalle" else "Ver detalle",
                    fontSize = 11.sp,
                    color = Color.LightGray.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Medium
                )
            }

            // Expandable products details list
            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .padding(top = 16.dp)
                        .fillMaxWidth()
                ) {
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color.Gray.copy(alpha = 0.2f))
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    if (details == null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color(0xFFFFC107))
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            details.forEach { item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${item.productName} x${item.quantity}",
                                        color = Color.LightGray,
                                        fontSize = 12.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "$${String.format("%.2f", item.priceAtPurchase * item.quantity)}",
                                        color = Color.White,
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
}
