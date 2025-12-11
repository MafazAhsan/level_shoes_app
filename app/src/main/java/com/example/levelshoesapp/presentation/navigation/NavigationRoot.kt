package com.example.levelshoesapp.presentation.navigation


import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.levelshoesapp.presentation.screens.productdetails.ProductDetailsScreen
import com.example.levelshoesapp.presentation.screens.productslist.ProductsListScreen
import com.example.levelshoesapp.presentation.screens.productswishlist.WishListScreen
import timber.log.Timber
import java.util.Locale

@Composable
fun RootNavigationGraph(
    locale: Locale,
    navController: NavHostController = rememberNavController(),
    startDestination: Screen = Screen.ProductsList
) {

    val layoutDirection = remember(locale) {
        when (locale.language) {
            "ar", "fa", "he" -> LayoutDirection.Rtl
            else -> LayoutDirection.Ltr
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        NavHost(
            navController = navController,
            route = Screen.Root.route,
            startDestination = startDestination.route
        ) {
            // Products List Screen
            composable(route = Screen.ProductsList.route) {
                ProductsListScreen(
                    onProductClick = { productId ->
                        navController.navigateToProductDetail(productId)
                    },
                    onWishlistClick = {
                        navController.navigateToWishlist()
                    }
                )
            }

            // Wishlist Screen
            composable(route = Screen.WishList.route) {
                WishListScreen(
                    onProductClick = { productId ->
                        navController.navigateToProductDetail(productId)
                    },
                    onBackClick = {
                        navController.navigateUp()
                    }
                )
            }

            // Product Details Screen
            composable(
                route = Screen.ProductDetail.route,
                arguments = listOf(
                    navArgument(Screen.ProductDetail.ARG_PRODUCT_ID) {
                        type = NavType.IntType
                        // Add default value for safety
                        defaultValue = -1
                    }
                )
            ) { backStackEntry ->

                val productId = backStackEntry.arguments?.getInt(
                    Screen.ProductDetail.ARG_PRODUCT_ID
                )?.takeIf { it != -1 } ?: run {
                    Timber.e("Invalid product ID, navigating back")
                    navController.navigateUp()
                    return@composable
                }

                ProductDetailsScreen(
                    productId = productId,
                    onBackClick = { navController.navigateUp() }
                )
            }
        }
    }
}

sealed class Screen(val route: String) {
    object Root : Screen("root_graph")
    object ProductsList : Screen("products_list")
    object WishList : Screen("wish_list")


    object ProductDetail : Screen("product_detail/{productId}") {

        fun createRoute(productId: Int): String {
            require(productId > 0) { "Product ID must be positive, got: $productId" }
            return "product_detail/$productId"
        }

        const val ARG_PRODUCT_ID = "productId"
    }
}

// Extension functions
fun NavController.navigateToProductDetail(productId: Int) {
    navigate(Screen.ProductDetail.createRoute(productId)) {
        launchSingleTop = true
    }
}

fun NavController.navigateToWishlist() {
    navigate(Screen.WishList.route) {
        launchSingleTop = true
    }
}