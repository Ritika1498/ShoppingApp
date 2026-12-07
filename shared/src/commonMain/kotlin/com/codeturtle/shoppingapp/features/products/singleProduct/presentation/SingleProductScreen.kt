package com.codeturtle.shoppingapp.features.products.singleProduct.presentation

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.codeturtle.shoppingapp.features.products.singleProduct.domain.model.ProductsItem
import org.koin.compose.viewmodel.koinViewModel

private val DetailBackground = Color(0xFF202020)
private val DetailSurface = Color(0xFF303030)
private val DetailAccent = Color(0xFFFFC400)
private val DetailTeal = Color(0xFF20B9B8)

@Composable
fun SingleProductScreen(
    productId: Int,
    cartUserId: Int,
    onBack: () -> Unit,
    onCartAdded: () -> Unit,
    viewModel: SingleProductViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val productState by viewModel.productState
    val snackbarHostState = remember { SnackbarHostState() }
    val product = productState.data

    LaunchedEffect(productId) {
        viewModel.onEvent(SingleProductEvent.LoadProduct(productId))
    }

    LaunchedEffect(uiState.addedToCart, uiState.addToCartError) {
        if (uiState.addedToCart) {
            viewModel.onEvent(SingleProductEvent.ClearAddToCartResult)
            onCartAdded()
        } else {
            uiState.addToCartError?.let { error ->
                snackbarHostState.showSnackbar(error)
                viewModel.onEvent(SingleProductEvent.ClearAddToCartResult)
            }
        }
    }

    Scaffold(
        containerColor = DetailBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            productState.data?.let { product ->
                QuantityAndAddBar(
                    quantity = uiState.quantity,
                    isLoading = uiState.isAddingToCart,
                    onDecrement = {
                        viewModel.onEvent(SingleProductEvent.DecrementQuantity)
                    },
                    onIncrement = {
                        viewModel.onEvent(SingleProductEvent.IncrementQuantity)
                    },
                    onAddToCart = {
                        viewModel.onEvent(SingleProductEvent.AddToCart(cartUserId))
                    }
                )
            }
        }
    ) { contentPadding ->
        when {
            productState.isLoading && product == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(contentPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = DetailAccent)
                }
            }

            productState.errorMessage.isNotBlank() && product == null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(contentPadding)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = productState.errorMessage,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.onEvent(SingleProductEvent.Retry) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DetailAccent,
                            contentColor = DetailBackground
                        )
                    ) {
                        Text("Retry")
                    }
                }
            }

            product != null -> {
                ProductDetails(
                    product = product,
                    uiState = uiState,
                    onEvent = viewModel::onEvent,
                    onBack = onBack,
                    modifier = Modifier.padding(contentPadding)
                )
            }
        }
    }
}

@Composable
private fun ProductDetails(
    product: ProductsItem,
    uiState: SingleProductUiState,
    onEvent: (SingleProductEvent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            RoundHeaderButton(
                text = "‹",
                contentDescription = "Go back",
                onClick = {
                    onEvent(SingleProductEvent.BackClicked)
                    onBack()
                }
            )
            Text(
                text = "Product Details",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge
            )
            RoundHeaderButton(
                text = if (uiState.isFavorite) "♥" else "♡",
                contentDescription = "Toggle favorite",
                onClick = { onEvent(SingleProductEvent.ToggleFavorite) }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(330.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = productPlaceholder(product.category, product.title),
                fontSize = 112.sp,
                textAlign = TextAlign.Center
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = product.category.uppercase(),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(DetailTeal)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                color = Color.White,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "★", color = DetailAccent, fontSize = 22.sp)
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "${product.rating.rate} ",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "(${product.rating.count} reviews)",
                    color = Color.LightGray,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = product.title,
            color = Color.White,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "\$${product.price}",
            color = DetailAccent,
            fontSize = 27.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Description",
            color = Color.White,
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = product.description,
            color = Color.LightGray,
            style = MaterialTheme.typography.bodyLarge,
            lineHeight = 24.sp
        )
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun RoundHeaderButton(
    text: String,
    contentDescription: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        color = DetailSurface,
        contentColor = Color.White
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                fontSize = if (text == "‹") 34.sp else 28.sp,
                textAlign = TextAlign.Center,
                color = if (text == "♥") Color.Red else Color.White
            )
        }
    }
}

@Composable
private fun QuantityAndAddBar(
    quantity: Int,
    isLoading: Boolean,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onAddToCart: () -> Unit
) {
    Surface(color = DetailSurface) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF424242))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "−",
                    modifier = Modifier.clickable(
                        enabled = quantity > 1 && !isLoading,
                        onClick = onDecrement
                    ),
                    color = if (quantity > 1) Color.White else Color.Gray,
                    fontSize = 24.sp
                )
                Text(
                    text = quantity.toString(),
                    modifier = Modifier.padding(horizontal = 18.dp),
                    color = Color.White,
                    fontSize = 20.sp
                )
                Text(
                    text = "+",
                    modifier = Modifier.clickable(
                        enabled = !isLoading,
                        onClick = onIncrement
                    ),
                    color = Color.White,
                    fontSize = 24.sp
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Button(
                onClick = onAddToCart,
                enabled = !isLoading,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DetailAccent,
                    contentColor = DetailBackground
                ),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Text(
                    text = if (isLoading) "Loading..." else "Add to Cart",
                    fontSize = 18.sp,
                    maxLines = 1
                )
            }
        }
    }
}

private fun productPlaceholder(category: String, title: String): String {
    val productText = "$category $title".lowercase()
    return when {
        "jewel" in productText || "bracelet" in productText -> "💍"
        "electronics" in productText || "watch" in productText -> "⌚"
        "headphone" in productText -> "🎧"
        "clothing" in productText || "backpack" in productText -> "🎒"
        else -> "🛍️"
    }
}
