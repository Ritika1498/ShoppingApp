package com.codeturtle.shoppingapp.navigation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel

private val LaunchBackground = Color(0xFF303030)
private val LaunchFieldColor = Color(0xFF20B9B8)
private val LaunchAccent = Color(0xFFFFC400)

@Composable
fun LaunchScreen(
    onLoginClick: () -> Unit,
    onProductsClick: () -> Unit,
    viewModel: LaunchViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.loadProducts()
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = LaunchBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Shopping",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(34.dp))
            LaunchCartArtwork()
            Spacer(modifier = Modifier.height(28.dp))

            if (uiState.isLoadingProducts) {
                CircularProgressIndicator(color = LaunchAccent)
                Spacer(modifier = Modifier.height(12.dp))
                Text("Caching products...", color = Color.White)
            } else if (uiState.errorMessage != null) {
                Text(
                    text = "Could not refresh products. Saved products will be used.\n${uiState.errorMessage}",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(onClick = viewModel::retryProductLoad) {
                    Text("Retry")
                }
            }
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onLoginClick,
                enabled = !uiState.isLoadingProducts,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LaunchFieldColor,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Sign in",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onProductsClick,
                enabled = !uiState.isLoadingProducts,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LaunchAccent,
                    contentColor = LaunchBackground
                )
            ) {
                Text(
                    text = "View Products",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
private fun LaunchCartArtwork() {
    Canvas(modifier = Modifier.size(width = 190.dp, height = 150.dp)) {
        val strokeWidth = 3.dp.toPx()
        val cart = Path().apply {
            moveTo(size.width * 0.08f, size.height * 0.08f)
            lineTo(size.width * 0.18f, size.height * 0.08f)
            lineTo(size.width * 0.34f, size.height * 0.76f)
            lineTo(size.width * 0.76f, size.height * 0.76f)
        }
        drawPath(path = cart, color = LaunchAccent, style = Stroke(width = strokeWidth))

        val basket = Path().apply {
            moveTo(size.width * 0.25f, size.height * 0.22f)
            lineTo(size.width * 0.90f, size.height * 0.22f)
            lineTo(size.width * 0.77f, size.height * 0.58f)
            lineTo(size.width * 0.34f, size.height * 0.58f)
            close()
        }
        drawPath(path = basket, color = LaunchAccent, style = Stroke(width = strokeWidth))
        drawCircle(
            color = LaunchAccent,
            radius = size.width * 0.045f,
            center = Offset(size.width * 0.43f, size.height * 0.90f),
            style = Stroke(width = strokeWidth)
        )
        drawCircle(
            color = LaunchAccent,
            radius = size.width * 0.045f,
            center = Offset(size.width * 0.74f, size.height * 0.90f),
            style = Stroke(width = strokeWidth)
        )
    }
}
