package com.example.data

import androidx.room.TypeConverter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types

class StudentTypeConverters {
    private val moshi = Moshi.Builder().build()
    private val listType = Types.newParameterizedType(List::class.java, String::class.java)
    private val setType = Types.newParameterizedType(Set::class.java, String::class.java)
    private val listAdapter = moshi.adapter<List<String>>(listType)
    private val setAdapter = moshi.adapter<Set<String>>(setType)

    @TypeConverter
    fun fromStringList(value: String?): List<String>? {
        if (value == null) return null
        return try {
            listAdapter.fromJson(value)
        } catch (e: Exception) {
            emptyList()
        }
    }

    @TypeConverter
    fun toStringList(list: List<String>?): String? {
        if (list == null) return null
        return listAdapter.toJson(list)
    }

    @TypeConverter
    fun fromStringSet(value: String?): Set<String>? {
        if (value == null) return null
        return try {
            setAdapter.fromJson(value)
        } catch (e: Exception) {
            emptySet()
        }
    }

    @TypeConverter
    fun toStringSet(set: Set<String>?): String? {
        if (set == null) return null
        return setAdapter.toJson(set)
    }
}
