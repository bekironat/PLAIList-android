package com.onat.plailist.model

import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json


class DataStore<T>(private val serializer: KSerializer<T>) {
    private val data = mutableMapOf<String, String>()
    fun save(key: String, item: T) {
        try {
            val jsonString = Json.encodeToString(serializer,item)
            data[key] = jsonString
        } catch (e: Exception) {
            // Handle serialization error
            println("Error saving item: ${e.message}")
        }
    }

    fun load(key: String): T? {
        return try {
            val jsonString = data[key]
            jsonString?.let { Json.decodeFromString(serializer,it) }
        } catch (e: Exception) {
            // Handle deserialization error
            println("Error getting item: ${e.message}")
            null
        }
    }

    fun delete(key: String) {
        data.remove(key)
    }
}