package com.example.levelshoesapp.presentation.screens.productslist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.levelshoesapp.domain.model.Product
import com.example.levelshoesapp.domain.repository.ProductsRepository
import com.example.levelshoesapp.domain.usecases.InitializeProductsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class ProductsListVM @Inject constructor(
    private val repository: ProductsRepository,
    private val initializeProductsUseCase: InitializeProductsUseCase
) : ViewModel() {

    // State for initialization
    private val _initState = MutableStateFlow<InitState>(InitState.Loading)
    val initState: StateFlow<InitState> = _initState.asStateFlow()

    // State for wishlist update errors
    private val _wishlistError = MutableSharedFlow<String>()
    val wishlistError: SharedFlow<String> = _wishlistError.asSharedFlow()

    init {
        initializeProducts()

    }

    private fun initializeProducts(){
        viewModelScope.launch {
            initializeProductsUseCase.invoke()
                .onSuccess {
                    _initState.value = InitState.Success

                }
                .onFailure { error ->
                    _initState.value = InitState.Error(error.message ?: "Initialization failed")

                }
        }
    }

    val products: Flow<PagingData<Product>> = repository.getProducts()
        .cachedIn(viewModelScope)

    fun updateWish(productId: Int, isWished: Boolean) {
        viewModelScope.launch {
            try {
                repository.updateWish(productId, isWished)
            } catch (e: Exception) {
                _wishlistError.emit(e.message ?: "Failed to update wishlist")

            }
        }
    }

    fun retryInitialization(){
        initializeProducts()
    }
}

sealed class InitState {
    object Loading : InitState()
    object Success : InitState()
    data class Error(val message: String) : InitState()
}