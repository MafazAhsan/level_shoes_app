package com.example.levelshoesapp.presentation.screens.productswishlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.levelshoesapp.ui.components.CenteredTopAppBar
import com.example.levelshoesapp.ui.components.LoadingScreen


@Composable
fun WishListScreen(
    onBackClick : () -> Unit,
    onProductClick : (Int) -> Unit,
    viewModel: WishListVM = hiltViewModel()
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            CenteredTopAppBar(
                titleText = "Wishlist",
                onBackArrowClick = onBackClick
            )
        }
    ) { padding ->
        when (val state = uiState) {

            WishListUiState.Loading -> LoadingScreen()

            WishListUiState.Empty ->

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        "No Favorites", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                }


            is WishListUiState.Success -> {
                val products = state.products

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {

                    items(products, key = { it.id }) { product ->
                        WishedProductCard(
                            product = product,
                            onProductClick = { onProductClick(product.id) },
                            onRemoveFavorite = { viewModel.removeFromFavorite(product) }
                        )
                    }
                }
            }

            is WishListUiState.Error -> Column(horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) { Text(state.message) }
        }
    }
}




