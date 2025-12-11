package com.example.levelshoesapp.data.source.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.levelshoesapp.data.source.local.converter.StringListConverter
import com.example.levelshoesapp.data.source.local.dao.ProductDao
import com.example.levelshoesapp.data.source.local.entity.CartEntity
import com.example.levelshoesapp.data.source.local.entity.ProductEntity


@Database(entities = [ProductEntity::class,
    CartEntity::class], version = 1,
    exportSchema = false)

@TypeConverters(StringListConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
}