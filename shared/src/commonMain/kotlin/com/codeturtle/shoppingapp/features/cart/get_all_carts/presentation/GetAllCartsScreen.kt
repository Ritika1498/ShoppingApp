package com.codeturtle.shoppingapp.features.cart.get_all_carts.presentation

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

private val CartBackground = Color(0xFF202020)
private val CartCardColor = Color(0xFF303030)
private val CartAccentColor = Color(0xFFFFC400)
private val CartTealColor = Color(0xFF20B9B8)

@Composable
fun GetAllCartsScreen(
    viewModel: GetAllCartsViewModel = koinViewModel(),
    userId: Int = 1,
    onBack: () -> Unit = {},
    onProductClick: (Long) -> Unit = {},
    onCheckout: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val cartState by viewModel.cartState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel, userId) {
        viewModel.onEvent(CartEvent.LoadCart(userId))
    }

    Scaffold(
        containerColor = CartBackground,
        bottomBar = {
            if (uiState.items.isNotEmpty()) {
                CartSummary(
                    subtotal = uiState.subtotal,
                    onCheckout = {
                        viewModel.onEvent(CartEvent.CheckoutClicked)
                        onCheckout()
                    }
                )
            }
        }
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
        ) {
            CartHeader(
                onBack = {
                    viewModel.onEvent(CartEvent.ContinueShoppingClicked)
                    onBack()
                },
                onClear = { viewModel.onEvent(CartEvent.ClearCart) },
                canClear = uiState.items.isNotEmpty()
            )

            when {
                cartState.isLoading && uiState.items.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = CartAccentColor)
                    }
                }

                cartState.errorMessage.isNotBlank() && uiState.items.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = cartState.errorMessage,
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = { viewModel.onEvent(CartEvent.Retry) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CartAccentColor,
                                contentColor = CartBackground
                            )
                        ) {
                            Text("Retry")
                        }
                    }
                }

                uiState.items.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Your cart is empty",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                else -> {
                    if (cartState.errorMessage.isNotBlank()) {
                        Text(
                            text = cartState.errorMessage,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                            color = Color.LightGray,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 8.dp,
                            bottom = 16.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(
                            items = uiState.items,
                            key = { "${it.cartId}-${it.productId}" }
                        ) { item ->
                            CartProductRow(
                                item = item,
                                onIncrement = {
                                    viewModel.onEvent(
                                        CartEvent.IncrementQuantity(
                                            item.cartId.toLong(),
                                            item.productId.toLong()
                                        )
                                    )
                                },
                                onDecrement = {
                                    viewModel.onEvent(
                                        CartEvent.DecrementQuantity(
                                            item.cartId.toLong(),
                                            item.productId.toLong()
                                        )
                                    )
                                },
                                onRemove = {
                                    viewModel.onEvent(
                                        CartEvent.RemoveItem(
                                            item.cartId.toLong(),
                                            item.productId.toLong()
                                        )
                                    )
                                },
                                onClick = {
                                    viewModel.onEvent(CartEvent.ProductClicked(item.productId.toLong()))
                                    onProductClick(item.productId.toLong())
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CartHeader(
    onBack: () -> Unit,
    onClear: () -> Unit,
    canClear: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        HeaderAction(text = "‹", description = "Continue shopping", onClick = onBack)
        Text(
            text = "My Cart",
            color = Color.White,
            style = MaterialTheme.typography.headlineSmall
        )
        HeaderAction(
            text = "⌫",
            description = "Clear cart",
            onClick = onClear,
            enabled = canClear
        )
    }
}

@Composable
private fun HeaderAction(
    text: String,
    description: String,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    Surface(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        color = CartCardColor,
        contentColor = if (enabled) Color.White else Color.Gray
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                fontSize = if (description == "Continue shopping") 32.sp else 23.sp
            )
        }
    }
}

@Composable
private fun CartProductRow(
    item: CartLineUi,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(CartCardColor)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(112.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = cartProductEmoji(item.category, item.title),
                fontSize = 56.sp
            )
        }

        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.category.uppercase(),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(CartTealColor)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                color = Color.White,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.title,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = item.price?.let { "\$${it * item.quantity}" } ?: "Price unavailable",
                color = CartAccentColor,
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .align(Alignment.End)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF424242))
                    .padding(horizontal = 11.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "−",
                    modifier = Modifier.clickable(
                        enabled = item.quantity > 1,
                        onClick = onDecrement
                    ),
                    color = if (item.quantity > 1) Color.White else Color.Gray,
                    fontSize = 20.sp
                )
                Text(
                    text = item.quantity.toString(),
                    modifier = Modifier.padding(horizontal = 12.dp),
                    color = Color.White
                )
                Text(
                    text = "+",
                    modifier = Modifier.clickable(onClick = onIncrement),
                    color = Color.White,
                    fontSize = 20.sp
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "Remove",
                modifier = Modifier
                    .align(Alignment.End)
                    .clickable(onClick = onRemove)
                    .padding(top = 4.dp),
                color = Color.LightGray,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun CartSummary(
    subtotal: Double?,
    onCheckout: () -> Unit
) {
    Surface(color = CartCardColor) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            SummaryRow(label = "Subtotal:", value = subtotal?.let { "\$${it}" } ?: "—")
            Spacer(modifier = Modifier.height(6.dp))
            SummaryRow(label = "Shipping:", value = "Free", valueColor = CartTealColor)
            Spacer(modifier = Modifier.height(8.dp))
            SummaryRow(
                label = "Total:",
                value = subtotal?.let { "\$${it}" } ?: "—",
                bold = true,
                valueColor = CartAccentColor
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onCheckout,
                enabled = subtotal != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CartAccentColor,
                    contentColor = CartBackground
                )
            ) {
                Text("Checkout", fontSize = 18.sp)
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    valueColor: Color = Color.White,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = if (bold) 20.sp else 16.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = value,
            color = valueColor,
            fontSize = if (bold) 22.sp else 16.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
        )
    }
}

private fun cartProductEmoji(category: String, title: String): String {
    val text = "$category $title".lowercase()
    return when {
        "jewel" in text || "bracelet" in text || "ring" in text -> "💍"
        "electronics" in text || "watch" in text -> "⌚"
        "headphone" in text -> "🎧"
        "clothing" in text || "backpack" in text -> "🎒"
        else -> "🛍️"
    }
}
