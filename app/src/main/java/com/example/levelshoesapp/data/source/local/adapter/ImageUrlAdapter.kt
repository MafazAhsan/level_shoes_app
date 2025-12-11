package com.example.levelshoesapp.data.source.local.adapter

import com.example.levelshoesapp.data.source.local.model.ProductImageJson
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import java.lang.reflect.Type


class ImageUrlAdapter : JsonDeserializer<List<ProductImageJson>> {
    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext
    ): List<ProductImageJson> {
        return when {
            json.isJsonNull -> emptyList()
            json.isJsonArray -> {
                json.asJsonArray.mapNotNull {
                    try {
                        context.deserialize<ProductImageJson>(it, ProductImageJson::class.java)
                    } catch (e: Exception) { null }
                }
            }
            json.isJsonObject -> {
                try {
                    listOf(context.deserialize(json, ProductImageJson::class.java))
                } catch (e: Exception) { emptyList() }
            }
            else -> emptyList()
        }
    }
}