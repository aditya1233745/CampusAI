package com.example.data.database

import androidx.room.TypeConverter
import com.example.data.entities.WorkExperience
import com.example.data.entities.ProjectExperience
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class ResumeTypeConverters {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    @TypeConverter
    fun fromExperienceList(list: List<WorkExperience>?): String? {
        if (list == null) return null
        val type = Types.newParameterizedType(List::class.java, WorkExperience::class.java)
        val adapter = moshi.adapter<List<WorkExperience>>(type)
        return adapter.toJson(list)
    }

    @TypeConverter
    fun toExperienceList(json: String?): List<WorkExperience>? {
        if (json.isNullOrEmpty()) return emptyList()
        val type = Types.newParameterizedType(List::class.java, WorkExperience::class.java)
        val adapter = moshi.adapter<List<WorkExperience>>(type)
        return adapter.fromJson(json)
    }

    @TypeConverter
    fun fromProjectList(list: List<ProjectExperience>?): String? {
        if (list == null) return null
        val type = Types.newParameterizedType(List::class.java, ProjectExperience::class.java)
        val adapter = moshi.adapter<List<ProjectExperience>>(type)
        return adapter.toJson(list)
    }

    @TypeConverter
    fun toProjectList(json: String?): List<ProjectExperience>? {
        if (json.isNullOrEmpty()) return emptyList()
        val type = Types.newParameterizedType(List::class.java, ProjectExperience::class.java)
        val adapter = moshi.adapter<List<ProjectExperience>>(type)
        return adapter.fromJson(json)
    }
}
