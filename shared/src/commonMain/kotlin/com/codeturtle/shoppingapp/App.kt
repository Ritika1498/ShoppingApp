package com.codeturtle.shoppingapp

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.codeturtle.shoppingapp.authentication.login.data.di.loginDataModule
import com.codeturtle.shoppingapp.authentication.login.domain.di.loginDomainModule
import com.codeturtle.shoppingapp.authentication.login.presentation.di.loginPresentationModule
import com.codeturtle.shoppingapp.common.di.networkModule
import com.codeturtle.shoppingapp.common.di.cartSessionModule
import com.codeturtle.shoppingapp.common.di.platformTokenStorageModule
import com.codeturtle.shoppingapp.common.di.platformDatabaseModule
import com.codeturtle.shoppingapp.common.di.databaseModule
import com.codeturtle.shoppingapp.common.di.tokenStorageModule
import com.codeturtle.shoppingapp.features.cart.get_all_carts.data.di.getAllCartsDataModule
import com.codeturtle.shoppingapp.features.cart.get_all_carts.domain.di.getAllCartsDomainModule
import com.codeturtle.shoppingapp.features.cart.get_all_carts.presentation.getAllCartsPresentationModule
import com.codeturtle.shoppingapp.features.cart.add_cart.data.di.postCartDataModule
import com.codeturtle.shoppingapp.features.cart.add_cart.domain.di.postCartDomainModule
import com.codeturtle.shoppingapp.features.products.getAllProducts.data.di.getAllProductsDataModule
import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.di.getAllProductsDomainModule
import com.codeturtle.shoppingapp.features.products.getAllProducts.presentation.getAllProductsPresentationModule
import com.codeturtle.shoppingapp.features.products.singleProduct.data.di.singleProductsModule
import com.codeturtle.shoppingapp.features.products.singleProduct.domain.di.singleProductsDomainModule
import com.codeturtle.shoppingapp.features.products.singleProduct.presentation.singleProductPresentationModule
import com.codeturtle.shoppingapp.navigation.NavigationGraph
import com.codeturtle.shoppingapp.navigation.launchPresentationModule
import org.koin.compose.KoinApplication

@Composable
fun App() {
    val platformTokenModule = platformTokenStorageModule()
    val platformDbModule = platformDatabaseModule()
    KoinApplication(application = {
        modules(
            platformTokenModule,
            platformDbModule,
            databaseModule,
            tokenStorageModule,
            networkModule,
            loginDataModule,
            loginDomainModule,
            loginPresentationModule,
            getAllProductsDataModule,
            getAllProductsDomainModule,
            getAllProductsPresentationModule,
            singleProductsModule,
            singleProductsDomainModule,
            singleProductPresentationModule,
            getAllCartsDataModule,
            getAllCartsDomainModule,
            getAllCartsPresentationModule,
            postCartDataModule,
            postCartDomainModule,
            cartSessionModule,
            launchPresentationModule
        )
    }) {
        MaterialTheme {
            // LoginScreen(onLoginSuccess = {})
           /* var selectedProductId by remember { mutableStateOf<Int?>(null) }
            var showCart by remember { mutableStateOf(false) }
            GetAllCartsScreen(
                onBack = { showCart = false },
                onProductClick = {
                    selectedProductId = it.toInt()
                    showCart = false
                }
            )*/
            /*var selectedProductId by remember { mutableStateOf<Int?>(null) }
            var showCart by remember { mutableStateOf(false) }

            val productId = selectedProductId
            if (showCart) {
                GetAllCartsScreen(
                    onBack = { showCart = false },
                    onProductClick = {
                        selectedProductId = it.toInt()
                        showCart = false
                    }
                )
            } else if (productId == null) {
                GetAllProductsScreen(
                    onProductClick = { selectedProductId = it.toInt() },
                    onCartClick = { showCart = true }
                )
            } else {
                SingleProductScreen(
                    productId = productId,
                    onBack = { selectedProductId = null },
                    onAddToCart = { _, _ -> }
                )
            }*/
            NavigationGraph()
        }
    }
}
