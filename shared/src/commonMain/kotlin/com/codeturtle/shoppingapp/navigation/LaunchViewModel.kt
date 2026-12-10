package com.codeturtle.shoppingapp.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.use_case.SyncAllProductsUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class LaunchUiState(
    val isLoadingProducts: Boolean = false,
    val productsLoaded: Boolean = false,
    val errorMessage: String? = null
)

class LaunchViewModel(
    private val syncAllProductsUseCase: SyncAllProductsUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(LaunchUiState())
    val uiState: StateFlow<LaunchUiState> = _uiState

    fun loadProducts() {
        if (_uiState.value.isLoadingProducts || _uiState.value.productsLoaded) return

        viewModelScope.launch {
            _uiState.value = LaunchUiState(isLoadingProducts = true)
            try {
                syncAllProductsUseCase()
                _uiState.value = LaunchUiState(productsLoaded = true)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = LaunchUiState(
                    productsLoaded = true,
                    errorMessage = exception.message ?: "Unable to refresh products"
                )
            }
        }
    }

    fun retryProductLoad() {
        if (_uiState.value.isLoadingProducts) return
        _uiState.value = LaunchUiState()
        loadProducts()
    }
}
