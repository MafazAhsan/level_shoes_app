package com.example.levelshoesapp.presentation.screens.productdetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.levelshoesapp.domain.model.Product
import com.example.levelshoesapp.domain.repository.ProductsRepository
import com.example.levelshoesapp.domain.usecases.GetProductDetailsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class ProductDetailsVM @Inject constructor(
    private val repository: ProductsRepository,
    private val getProductDetailsUseCase: GetProductDetailsUseCase
):ViewModel() {

    private val _uiState = MutableStateFlow<ProductDetailsState>(ProductDetailsState.Loading)
    val uiState: StateFlow<ProductDetailsState> = _uiState.asStateFlow()

    val cartProductIds = repository.getCartProductIds()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    fun loadProduct(productId: Int) {
        viewModelScope.launch {
            _uiState.value = ProductDetailsState.Loading

            runCatching {
                getProductDetailsUseCase(productId)
            }.onSuccess { product ->
                _uiState.value = ProductDetailsState.Success(
                    product = product ,
                    isInCart = cartProductIds.value.contains(productId)
                )
            }.onFailure { exception ->
                _uiState.value = ProductDetailsState.Error(
                    exception.message ?: "Failed to load product"
                )
            }
        }
    }

    fun updateWish(productId: Int, isWished: Boolean) {
        val currentState = _uiState.value
        if (currentState !is ProductDetailsState.Success) return

        viewModelScope.launch {
            val previousWishState = currentState.product.isWished

            // Optimistic update
            _uiState.value = currentState.copy(
                product = currentState.product.copy(isWished = isWished)
            )

            runCatching {
                repository.updateWish(productId, isWished)
            }.onFailure {
                // Rollback
                _uiState.value = currentState.copy(
                    product = currentState.product.copy(isWished = previousWishState?:false)
                )
            }
        }
    }

    fun addToCart(productId: Int) {
        viewModelScope.launch {
            runCatching {
                repository.addToCart(productId)
            }.onSuccess {
                // Update state to reflect cart addition
                val currentState = _uiState.value
                if (currentState is ProductDetailsState.Success) {
                    _uiState.value = currentState.copy(isInCart = true)
                }
            }
        }
    }
}

sealed interface ProductDetailsState {
    object Loading : ProductDetailsState
    data class Success(val product: Product, val isInCart: Boolean) : ProductDetailsState
    data class Error(val message: String) : ProductDetailsState
}







