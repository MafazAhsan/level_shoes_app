package com.example.levelshoesapp.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp


@Composable
fun ProductPriceSection(
    originalPrice: String,
    salePrice: String,
    modifier: Modifier = Modifier
) {
    val hasDiscount = salePrice.isNotEmpty() && salePrice != originalPrice

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {


        Text(
            text = if (hasDiscount) salePrice else originalPrice,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        if (hasDiscount) {
            Spacer(modifier = Modifier.width(6.dp))


            Text(
                text = originalPrice,
                style = MaterialTheme.typography.bodySmall.copy(
                    textDecoration = TextDecoration.LineThrough,
                    color = MaterialTheme.colorScheme.outline
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}