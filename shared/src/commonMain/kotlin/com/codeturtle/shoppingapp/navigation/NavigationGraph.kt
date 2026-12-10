package com.codeturtle.shoppingapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.codeturtle.shoppingapp.authentication.login.presentation.LoginScreen
import com.codeturtle.shoppingapp.features.cart.get_all_carts.presentation.GetAllCartsScreen
import com.codeturtle.shoppingapp.features.products.getAllProducts.presentation.GetAllProductsScreen
import com.codeturtle.shoppingapp.features.products.singleProduct.presentation.SingleProductScreen

// The login response currently has no user ID; this defaults to FakeStore's sample user.
@Composable
fun NavigationGraph(cartUserId: Int = 1) {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = LaunchRoute
    ) {
        composable<LaunchRoute> {
            LaunchScreen(
                onLoginClick = { navController.navigate(LoginRoute) },
                onProductsClick = { navController.navigate(ProductsRoute) }
            )
        }

        composable<LoginRoute> {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(ProductsRoute) {
                        popUpTo<LaunchRoute> { inclusive = true }
                    }
                }
            )
        }

        composable<ProductsRoute> {
            GetAllProductsScreen(
                cartUserId = cartUserId,
                onProductClick = { id ->
                    navController.navigate(ProductDetailsRoute(id.toInt()))
                },
                onCartClick = {
                    navController.navigate(CartRoute)
                }
            )
        }

        composable<ProductDetailsRoute> { entry ->
            val route = entry.toRoute<ProductDetailsRoute>()

            SingleProductScreen(
                productId = route.productId,
                cartUserId = cartUserId,
                onBack = { navController.popBackStack() },
                onCartAdded = {
                    navController.navigate(CartRoute) {
                        popUpTo<ProductDetailsRoute> { inclusive = true }
                    }
                }
            )
        }

        composable<CartRoute> {
            GetAllCartsScreen(
                userId = cartUserId,
                onBack = { navController.popBackStack() },
                onProductClick = { id ->
                    navController.navigate(ProductDetailsRoute(id.toInt()))
                }
            )
        }
    }

}