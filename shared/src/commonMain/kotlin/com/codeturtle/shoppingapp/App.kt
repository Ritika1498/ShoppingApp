package com.codeturtle.shoppingapp

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.codeturtle.shoppingapp.authentication.login.data.di.loginDataModule
import com.codeturtle.shoppingapp.authentication.login.domain.di.loginDomainModule
import com.codeturtle.shoppingapp.authentication.login.presentation.LoginScreen
import com.codeturtle.shoppingapp.authentication.login.presentation.loginPresentationModule
import com.codeturtle.shoppingapp.common.di.networkModule
import com.codeturtle.shoppingapp.features.products.getAllProducts.data.di.getAllProductsDataModule
import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.di.getAllProductsDomainModule
import com.codeturtle.shoppingapp.features.products.getAllProducts.presentation.GetAllProductsScreen
import com.codeturtle.shoppingapp.features.products.getAllProducts.presentation.getAllProductsPresentationModule
import org.koin.compose.KoinApplication

@Composable
fun App() {
    KoinApplication(application = {
        modules(
            networkModule,
            loginDataModule,
            loginDomainModule,
            loginPresentationModule,
            getAllProductsDataModule,
            getAllProductsDomainModule,
            getAllProductsPresentationModule
        )
    }) {
        MaterialTheme {
          // LoginScreen(onLoginSuccess = {})
            GetAllProductsScreen()
        }
    }
}
