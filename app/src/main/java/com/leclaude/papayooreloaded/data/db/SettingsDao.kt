package com.leclaude.papayooreloaded.data.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface SettingsDao {
    @Query("SELECT * FROM app_settings WHERE id = ${AppSettingsEntity.SINGLE_ROW_ID}")
    fun observe(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = ${AppSettingsEntity.SINGLE_ROW_ID}")
    suspend fun get(): AppSettingsEntity?

    @Upsert
    suspend fun save(settings: AppSettingsEntity)
}
