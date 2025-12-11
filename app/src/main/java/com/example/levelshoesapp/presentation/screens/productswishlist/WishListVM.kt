package com.example.levelshoesapp.presentation.screens.productswishlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.levelshoesapp.domain.model.Product
import com.example.levelshoesapp.domain.repository.ProductsRepository
import com.example.levelshoesapp.domain.usecases.GetFavoriteProductsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class WishListVM @Inject constructor(
    private val repository: ProductsRepository,
    private val getFavoriteProductsUseCase: GetFavoriteProductsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<WishListUiState>(WishListUiState.Loading)
    val uiState: StateFlow<WishListUiState> = _uiState.asStateFlow()

    init {
        observeFavorites()
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            runCatching {
                getFavoriteProductsUseCase()
            }.onSuccess { flow ->
                flow.collect { products ->
                    _uiState.value = if (products.isEmpty())
                        WishListUiState.Empty
                    else
                        WishListUiState.Success(products)
                }
            }.onFailure { exception ->
                _uiState.value = WishListUiState.Error(message = exception.message ?:"")
            }
        }
    }

    fun removeFromFavorite(product: Product) {

        viewModelScope.launch {
            runCatching {
                repository.updateWish(product.id, false)
            }.onFailure { exception ->
                _uiState.value = WishListUiState.Error(message = exception.message ?:"")

            }

        }

    }
}

sealed interface WishListUiState {
    object Loading : WishListUiState
    object Empty : WishListUiState
    data class Error(val message:String) :WishListUiState
    data class Success(val products: List<Product>) : WishListUiState
}