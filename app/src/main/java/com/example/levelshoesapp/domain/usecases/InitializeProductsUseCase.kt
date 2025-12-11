package com.example.levelshoesapp.domain.usecases

import com.example.levelshoesapp.domain.repository.ProductsRepository
import javax.inject.Inject


class InitializeProductsUseCase @Inject constructor(
    private val repository: ProductsRepository
) {
    suspend operator fun invoke(): Result<Unit> {
        return repository.initializeProductsIfEmpty()
    }
}