package com.example.levelshoesapp.data.source.asset

import android.content.Context
import com.example.levelshoesapp.data.mapper.toEntity
import com.example.levelshoesapp.data.source.local.entity.ProductEntity
import com.example.levelshoesapp.data.source.local.model.ProductsWrapper
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

private const val FILE_PREFIX = "products_page_"
private const val FILE_EXTENSION = ".json"
private const val TAG = "ProductAssetDataSource"

@Singleton
class ProductAssetDataSourceImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gson: Gson
) : ProductAssetDataSource {

    override suspend fun loadProducts(): Result<List<ProductEntity>> = withContext(Dispatchers.IO) {
        try {
            val assetFiles = getProductAssetFiles()
            if (assetFiles.isEmpty()) return@withContext Result.success(emptyList())

            val products = assetFiles
                .sortedBy { extractPageNumber(it) }
                .mapNotNull { parseProductFile(it) }
                .flatten()

            Result.success(products)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    // Helper functions

    private fun getProductAssetFiles(): List<String> {
        return try {
            context.assets.list("")?.filter { fileName ->
                fileName.startsWith(FILE_PREFIX) && fileName.endsWith(FILE_EXTENSION)
            }?.toList() ?: emptyList()
        } catch (e: Exception) {
            emptyList() // Handle asset access errors
        }
    }

    private fun extractPageNumber(fileName: String): Int {
        return fileName
            .substringAfter(FILE_PREFIX)
            .substringBefore(FILE_EXTENSION)
            .toIntOrNull() ?: Int.MAX_VALUE // invalid files go to the end
    }

    private fun parseProductFile(fileName: String): List<ProductEntity>? {
        return try {
            val json = context.assets.open(fileName).bufferedReader().use { it.readText() }
            val wrapper = gson.fromJson(json, ProductsWrapper::class.java)
            wrapper.products.map { it.toEntity(wrapper.pagination.page) }
        } catch (e: Exception) {
            // Log the error; skip this file
            Timber.tag(TAG).e(e, "Failed to parse $fileName")
            null
        }
    }

}

