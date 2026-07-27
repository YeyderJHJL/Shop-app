package com.danp.shop_app.ui.screens.order

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.danp.shop_app.ui.ViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderScreen(
    onNavigateBack: () -> Unit,
    onOrderConfirmed: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OrderViewModel = viewModel(factory = ViewModelFactory.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val total by viewModel.totalAmount.collectAsState()
    val scrollState = rememberScrollState()

    // Renamed display options for payment methods
    val paymentMethods = listOf(
        "Tarjeta de Crédito",
        "Pago contra entrega",
        "Pago Efectivo"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle de Pedido", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Volver",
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
    ) { innerPadding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFF0F0F15))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Section 1: Despatch Address
                Text(
                    text = "Dirección de Envío",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                OutlinedTextField(
                    value = uiState.shippingAddress,
                    onValueChange = { viewModel.onAddressChange(it) },
                    label = { Text("Calle, Número, Departamento, Ciudad") },
                    isError = uiState.addressError != null,
                    supportingText = uiState.addressError?.let { { Text(it) } },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White.copy(alpha = 0.8f),
                        focusedLabelColor = Color(0xFFFFC107),
                        unfocusedLabelColor = Color.LightGray,
                        focusedBorderColor = Color(0xFFFFC107),
                        unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f),
                        errorBorderColor = Color(0xFFCF6679)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = uiState.phone,
                    onValueChange = { viewModel.onPhoneChange(it) },
                    label = { Text("Teléfono de Contacto") },
                    isError = uiState.phoneError != null,
                    supportingText = uiState.phoneError?.let { { Text(it) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White.copy(alpha = 0.8f),
                        focusedLabelColor = Color(0xFFFFC107),
                        unfocusedLabelColor = Color.LightGray,
                        focusedBorderColor = Color(0xFFFFC107),
                        unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f),
                        errorBorderColor = Color(0xFFCF6679)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Section 2: Payment Method
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Método de Pago",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    paymentMethods.forEach { method ->
                        // Match display name to internal DB value
                        val isSelected = when (uiState.paymentMethod) {
                            "Efectivo al recibir" -> method == "Pago contra entrega"
                            "Transferencia" -> method == "Pago Efectivo"
                            else -> method == "Tarjeta de Crédito"
                        }
                        
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            PaymentMethodCard(
                                methodName = method,
                                isSelected = isSelected,
                                onClick = {
                                    val internalMethod = when (method) {
                                        "Pago contra entrega" -> "Efectivo al recibir"
                                        "Pago Efectivo" -> "Transferencia"
                                        else -> "Tarjeta de Crédito"
                                    }
                                    viewModel.onPaymentMethodChange(internalMethod)
                                }
                            )

                            // Show nested payment details form or code
                            if (isSelected) {
                                when (method) {
                                    "Tarjeta de Crédito" -> {
                                        CreditCardForm(uiState = uiState, viewModel = viewModel)
                                    }
                                    "Pago Efectivo" -> {
                                        PagoEfectivoDetails(code = uiState.pagoEfectivoCode)
                                    }
                                }
                            }
                        }
                    }
                }

                // Section 3: Summary of items
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Productos en tu pedido",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF252538)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        cartItems.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${item.product.name} x ${item.quantity}",
                                    color = Color.LightGray,
                                    fontSize = 13.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "$${String.format("%.2f", item.product.currentPrice * item.quantity)}",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Total Final", fontWeight = FontWeight.Bold, color = Color.White)
                            Text(
                                text = "$${String.format("%.2f", total)}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFC107)
                            )
                        }
                    }
                }

                // Error indicator
                uiState.errorMessage?.let { error ->
                    Text(
                        text = error,
                        color = Color(0xFFCF6679),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Section 4: Checkout Action
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { viewModel.placeOrder(onOrderConfirmed) },
                    enabled = !uiState.isPlacingOrder && cartItems.isNotEmpty(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFC107),
                        contentColor = Color(0xFF1E1E2F)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    if (uiState.isPlacingOrder) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color(0xFF1E1E2F))
                    } else {
                        Text(
                            text = "Confirmar y Realizar Pedido",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PaymentMethodCard(
    methodName: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderStroke = if (isSelected) {
        BorderStroke(2.dp, Color(0xFFFFC107))
    } else {
        BorderStroke(1.dp, Color.Gray.copy(alpha = 0.3f))
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() },
        border = borderStroke,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFF252538) else Color(0xFF1E1E2F)
        )
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = methodName,
                fontSize = 14.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = Color.White
            )

            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = Color(0xFFFFC107),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun CreditCardForm(
    uiState: OrderUiState,
    viewModel: OrderViewModel,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF252538).copy(alpha = 0.5f)),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.2f)),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Datos de Tarjeta",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFFC107)
            )

            OutlinedTextField(
                value = uiState.cardNumber,
                onValueChange = { viewModel.onCardNumberChange(it) },
                label = { Text("Número de Tarjeta (16 dígitos)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White.copy(alpha = 0.8f),
                    focusedLabelColor = Color(0xFFFFC107),
                    unfocusedLabelColor = Color.LightGray,
                    focusedBorderColor = Color(0xFFFFC107),
                    unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = uiState.cardExpiration,
                    onValueChange = { viewModel.onCardExpirationChange(it) },
                    label = { Text("Expiración (MM/YY)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White.copy(alpha = 0.8f),
                        focusedLabelColor = Color(0xFFFFC107),
                        unfocusedLabelColor = Color.LightGray,
                        focusedBorderColor = Color(0xFFFFC107),
                        unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = uiState.cardCvv,
                    onValueChange = { viewModel.onCardCvvChange(it) },
                    label = { Text("CVV") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White.copy(alpha = 0.8f),
                        focusedLabelColor = Color(0xFFFFC107),
                        unfocusedLabelColor = Color.LightGray,
                        focusedBorderColor = Color(0xFFFFC107),
                        unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = uiState.cardName,
                onValueChange = { viewModel.onCardNameChange(it) },
                label = { Text("Nombre del Titular") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White.copy(alpha = 0.8f),
                    focusedLabelColor = Color(0xFFFFC107),
                    unfocusedLabelColor = Color.LightGray,
                    focusedBorderColor = Color(0xFFFFC107),
                    unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            uiState.cardError?.let { error ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Error",
                        tint = Color(0xFFCF6679),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = error,
                        color = Color(0xFFCF6679),
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
fun PagoEfectivoDetails(
    code: String,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF252538).copy(alpha = 0.5f)),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.2f)),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "PagoEfectivo Generado",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFFC107)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E1E2F), RoundedCornerShape(8.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Código CIP: ",
                    color = Color.LightGray,
                    fontSize = 14.sp
                )
                Text(
                    text = code,
                    color = Color(0xFFFFC107),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "Por favor, ingrese este código en los servicios de Pago Efectivo de su billetera digital (Yape, Plin, etc.) o banca móvil para completar su pedido.",
                color = Color.LightGray.copy(alpha = 0.8f),
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }
    }
}
