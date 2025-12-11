package com.example.levelshoesapp.presentation.screens.productslist

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.example.levelshoesapp.R
import com.example.levelshoesapp.domain.model.Product
import com.example.levelshoesapp.ui.components.CenteredTopAppBar
import com.example.levelshoesapp.ui.components.ErrorFooter
import com.example.levelshoesapp.ui.components.ErrorScreen
import com.example.levelshoesapp.ui.components.LoadingFooter
import com.example.levelshoesapp.ui.components.LoadingScreen
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState


@Composable
fun ProductsListScreen(
    viewModel: ProductsListVM = hiltViewModel(),
    onProductClick: (Int) -> Unit,
    onWishlistClick: () -> Unit
) {

    val colors = MaterialTheme.colorScheme
    val products = viewModel.products.collectAsLazyPagingItems()
    val context = LocalContext.current
    val initState by viewModel.initState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.wishlistError.collect { error ->
            snackbarHostState.showSnackbar(
                message = error,
                duration = SnackbarDuration.Short
            )
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenteredTopAppBar(
                titleText = stringResource(R.string.products),
                onBackArrowClick = { (context as? ComponentActivity)?.finish() },
                actions = {
                    IconButton(onClick = onWishlistClick) {
                        Icon(
                            imageVector = Icons.Default.FavoriteBorder,
                            contentDescription = "Settings"
                        )
                    }
                },

                )

        },
        containerColor = colors.background
    ) { paddingValues ->

        when (initState) {

            is InitState.Loading -> {
                LoadingScreen()
            }


            is InitState.Error -> {

                ErrorScreen(
                    message = (initState as InitState.Error).message,
                    onRetry = { viewModel.retryInitialization() },
                    modifier = Modifier.padding(paddingValues)
                )
            }

            is InitState.Success -> {
                ProductsListContent(
                    products = products,
                    onProductItemClick = { id -> onProductClick(id) },
                    onFavoriteClick = viewModel::updateWish,
                    onRefresh = { products.refresh() },
                    isRefreshing = false,
                    modifier = Modifier.padding(paddingValues)
                )
            }
        }
    }
}

@Composable
@Suppress("DEPRECATION")
fun ProductsListContent(
    products: androidx.paging.compose.LazyPagingItems<Product>,
    onProductItemClick: (Int) -> Unit,
    onFavoriteClick: (Int, Boolean) -> Unit,
    onRefresh: () -> Unit,
    isRefreshing: Boolean,
    modifier: Modifier = Modifier
) {

    val gridState = rememberLazyGridState()

    val refreshState = rememberSwipeRefreshState(isRefreshing)

    SwipeRefresh(
        state = refreshState,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize()
    ) {

        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            items(
                count = products.itemCount,
                key = products.itemKey { product -> product.id }
            ) { index ->
                val item = products[index]
                item?.let {
                    ProductCard(
                        product = it,
                        isFav = it.isWished,
                        onFavoriteClick = { onFavoriteClick(it.id, !it.isWished)},
                        onClick = { onProductItemClick(it.id)}
                    )
                }
            }

            products.apply {
                when {
                    loadState.append is androidx.paging.LoadState.Loading -> {
                        item { LoadingFooter() }
                    }
                    loadState.refresh is androidx.paging.LoadState.Error -> {
                        val e = loadState.refresh as androidx.paging.LoadState.Error
                        item { ErrorFooter(e.error.message ?: "Failed to load", onRetry = onRefresh) }
                    }
                    loadState.append is androidx.paging.LoadState.Error -> {
                        val e = loadState.append as androidx.paging.LoadState.Error
                        item { ErrorFooter(e.error.message ?: "Failed to load more", onRetry = onRefresh) }
                    }
                }
            }
        }
    }
}







