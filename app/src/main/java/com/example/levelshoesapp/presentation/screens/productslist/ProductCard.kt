package com.example.levelshoesapp.presentation.screens.productslist

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.levelshoesapp.domain.model.Product
import com.example.levelshoesapp.ui.components.ProductPriceSection


@Composable
fun ProductCard(
    product: Product,
    isFav: Boolean,
    onFavoriteClick: () -> Unit,
    onClick: () -> Unit
) {


    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RectangleShape
    ) {
        Column(modifier = Modifier.padding(8.dp)){

            Box() {

                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(product.imageUrls.first())
                        .crossfade(true)
                        .build(),
                    loading = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.LightGray.copy(alpha = 0.3f)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        }
                    },
                    contentDescription = product.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth()
                )

                if(product.badges.contains("★")){
                    Text(
                        modifier = Modifier
                            .padding(8.dp)
                            .align(Alignment.TopStart),
                        text = "★" ,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1
                    )
                }

                IconButton(onClick = onFavoriteClick, modifier = Modifier.align(Alignment.TopEnd)) {
                    Icon(
                        imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Wishlist",
                        tint = if (isFav) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = product.brandName,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )


            Text(
                text = product.name,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            ProductPriceSection(
                originalPrice = product.originalPrice,
                salePrice = product.salePrice
            )


            if(product.discountPercentage.isNotEmpty()) {

                val discountText = product.discountPercentage
                    .replace("%", "")
                    .trim()
                    .let { "$it% OFF" }

                Text(
                    text = discountText,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            val possibleBadges = setOf("EXCLUSIVE", "NEW", "ONLINE EXCLUSIVE")
            val badgeToShow = product.badges.firstOrNull { it in possibleBadges }

            if (badgeToShow != null) {

                Text(
                    modifier = Modifier
                        .background(
                            color = MaterialTheme.colorScheme.background,
                            shape = RectangleShape
                        )
                        .border(
                            width = 0.5.dp,
                            color = MaterialTheme.colorScheme.outlineVariant,
                            shape = RectangleShape
                        )
                        .padding(horizontal = 4.dp),
                    text = badgeToShow,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 7.sp
                    ),
                    maxLines = 1
                )
            }

        }
    }
}




