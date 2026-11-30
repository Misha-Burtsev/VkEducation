package io.mmaltsev.vkeducation.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.google.gson.Gson

@Database(entities = [AppDetailsEntity::class], version = 1, exportSchema = false)
@TypeConverters(ScreenshotUrlsConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDetailsDao(): AppDetailsDao
}

class ScreenshotUrlsConverter {
    private val gson = Gson()

    @TypeConverter
    fun encode(urls: List<String>): String = gson.toJson(urls)

    @TypeConverter
    fun decode(value: String): List<String> = gson.fromJson(value, Array<String>::class.java).toList()
}
