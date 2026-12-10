package com.codeturtle.shoppingapp.features.products.getAllProducts.presentation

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

private val CatalogBackground = Color(0xFF202020)
private val ProductCardColor = Color(0xFF303030)
private val SelectedCategoryColor = Color(0xFF20B9B8)
private val CatalogAccentColor = Color(0xFFFFC400)

@Composable
fun GetAllProductsScreen(
    viewModel: GetAllProductsViewModel = koinViewModel(),
    cartUserId: Int,
    onProductClick: (Long) -> Unit = {},
    onCartClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val catalogState by viewModel.catalogState
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.onEvent(CatalogEvent.LoadProducts)
        viewModel.onEvent(CatalogEvent.LoadCart(cartUserId))
    }

    LaunchedEffect(uiState.addToCartError) {
        uiState.addToCartError?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.onEvent(CatalogEvent.ClearAddToCartError)
        }
    }

    Scaffold(
        containerColor = CatalogBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { contentPadding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .background(CatalogBackground)
                .padding(contentPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Shopping",
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Surface(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .clickable(onClick = onCartClick),
                        shape = CircleShape,
                        color = ProductCardColor
                    ) {
                        Box(
                            modifier = Modifier.size(48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "🛍️", fontSize = 23.sp)
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 1.dp, end = 1.dp),
                                shape = CircleShape,
                                color = CatalogAccentColor,
                                contentColor = CatalogBackground
                            ) {
                                Text(
                                    text = uiState.cartItemCount.toString(),
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                CategorySelector(
                    categories = listOf("All") + uiState.categories,
                    selectedCategory = uiState.selectedCategory,
                    onCategorySelected = { category ->
                        viewModel.onEvent(
                            CatalogEvent.SelectCategory(
                                category = category.takeUnless { it == "All" }
                            )
                        )
                    }
                )
            }

            if (catalogState.isLoading && catalogState.data.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 72.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = CatalogAccentColor)
                    }
                }
            } else if (catalogState.errorMessage.isNotBlank() && catalogState.data.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = catalogState.errorMessage,
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.onEvent(CatalogEvent.Retry) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CatalogAccentColor,
                                contentColor = CatalogBackground,
                                disabledContainerColor = CatalogAccentColor,
                                disabledContentColor = CatalogBackground
                            )
                        ) {
                            Text("Retry")
                        }
                    }
                }
            } else if (uiState.filteredProducts.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        text = "No products found",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 48.dp),
                        color = Color.White,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            } else {
                items(uiState.filteredProducts, key = { it.id }) { product ->
                    ProductCard(
                        title = product.title,
                        category = product.category,
                        price = product.price.toString(),
                        isAddingToCart = product.id in uiState.addingToCartProductIds,
                        isAddedToCart = product.id in uiState.addedToCartProductIds,
                        onAddClick = {
                            viewModel.onEvent(
                                CatalogEvent.AddToCartClicked(
                                    userId = cartUserId,
                                    productId = product.id
                                )
                            )
                        },
                        onClick = {
                            viewModel.onEvent(CatalogEvent.ProductClicked(product.id.toLong()))
                            onProductClick(product.id.toLong())
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CategorySelector(
    categories: List<String>,
    selectedCategory: String?,
    onCategorySelected: (String) -> Unit
) {
    androidx.compose.foundation.lazy.LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 4.dp)
    ) {
        items(categories.size) { index ->
            val category = categories[index]
            val selected = if (category == "All") {
                selectedCategory == null
            } else {
                selectedCategory == category
            }
            Surface(
                modifier = Modifier.clickable { onCategorySelected(category) },
                shape = RoundedCornerShape(50),
                color = if (selected) SelectedCategoryColor else ProductCardColor
            ) {
                Text(
                    text = category.replaceFirstChar { it.uppercase() },
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ProductCard(
    title: String,
    category: String,
    price: String,
    isAddingToCart: Boolean,
    isAddedToCart: Boolean,
    onAddClick: () -> Unit,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(ProductCardColor)
            .clickable(onClick = onClick)
            .padding(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = productEmoji(category, title),
                modifier = Modifier.size(90.dp),
                fontSize = 68.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = category.uppercase(),
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(SelectedCategoryColor)
                .padding(horizontal = 10.dp, vertical = 5.dp),
            color = Color.White,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${'$'}$price",
                color = CatalogAccentColor,
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
            Button(
                onClick = onAddClick,
                enabled = !isAddingToCart && !isAddedToCart,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier.height(38.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CatalogAccentColor,
                    contentColor = CatalogBackground,
                    disabledContainerColor = CatalogAccentColor,
                    disabledContentColor = CatalogBackground
                )
            ) {
                Text(
                    text = when {
                        isAddingToCart -> "Adding..."
                        isAddedToCart -> "Added"
                        else -> "+ Add"
                    },
                    maxLines = 1
                )
            }
        }
    }
}

private fun productEmoji(category: String, title: String): String {
    val text = "$category $title".lowercase()
    return when {
        "jewel" in text || "bracelet" in text || "ring" in text -> "💍"
        "electronics" in text || "watch" in text -> "⌚"
        "headphone" in text -> "🎧"
        "clothing" in text || "backpack" in text -> "🎒"
        else -> "🛍️"
    }
}
