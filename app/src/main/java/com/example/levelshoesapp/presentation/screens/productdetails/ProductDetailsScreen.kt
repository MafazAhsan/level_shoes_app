package com.example.levelshoesapp.presentation.screens.productdetails

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.levelshoesapp.R
import com.example.levelshoesapp.domain.model.Product
import com.example.levelshoesapp.ui.components.CenteredTopAppBar
import com.example.levelshoesapp.ui.components.LoadingScreen

@Composable
fun ProductDetailsScreen(
    onBackClick : () -> Unit,
    productId: Int,
    viewModel: ProductDetailsVM = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val cartProductIds by viewModel.cartProductIds.collectAsStateWithLifecycle()

    LaunchedEffect(productId) {
        viewModel.loadProduct(productId)
    }

    when (val state = uiState) {
        is ProductDetailsState.Loading -> LoadingScreen()
        is ProductDetailsState.Error -> ErrorScreen(message = state.message)
        is ProductDetailsState.Success -> {
            val isInCart = productId in cartProductIds
            ProductDetailsContent(
                product = state.product,
                isInCart = isInCart,
                onBack = onBackClick,
                onFavUpdate = viewModel::updateWish,
                onAddToBagClicked = { viewModel.addToCart(productId) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailsContent(
    product: Product,
    isInCart: Boolean,
    onBack: () -> Unit,
    onFavUpdate: (Int, Boolean) -> Unit,
    onAddToBagClicked: () -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            CenteredTopAppBar(
                titleText = "",
                onBackArrowClick = onBack,
                actions =  {
                    IconButton(onClick = { onFavUpdate(product.id,!product.isWished) }) {
                        Icon(
                            imageVector = if (product.isWished) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Wishlist"
                        )
                    }
                }
            )
        },
        bottomBar = {
            ProductCTASection(
                inCart = isInCart,
                onAddToBagClick = onAddToBagClicked
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "product_image") {
                ProductImage(
                    imageUrl = product.imageUrls.first(),
                    contentDescription = product.name
                )
            }

            item(key = "product_info") {
                ProductInfo(
                    brandName = product.brandName,
                    productName = product.name
                )
            }

            if (product.badges.isNotEmpty()) {
                item(key = "product_badges") {
                    ProductBadges(badges = product.badges)
                }
            }
        }
    }
}

@Composable
private fun ProductImage(
    imageUrl: String,
    contentDescription: String
) {
    AsyncImage(
        model = imageUrl,
        contentDescription = contentDescription,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentScale = ContentScale.Fit
    )
}

@Composable
private fun ProductInfo(
    brandName: String,
    productName: String
) {
    Column(Modifier.padding(horizontal = 16.dp)) {
        Text(
            text = brandName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = productName,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun ProductBadges(badges: List<String>) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        items(
            items = badges,
            key = { badge -> badge }
        ) { badge ->
            BadgeChip(text = badge)
        }
    }
}

@Composable
private fun ProductCTASection(
    inCart: Boolean,
    onAddToBagClick: () -> Unit
) {
    Surface(shadowElevation = 12.dp) {
        Button(
            onClick = onAddToBagClick,
            enabled = !inCart,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(56.dp)
        ) {

            Text(
                text = if (inCart) stringResource(R.string.already_in_bag) else stringResource(R.string.add_to_bag) ,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
private fun BadgeChip(text: String) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun ErrorScreen(message: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "${stringResource(R.string.error)} $message",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error
        )
    }
}