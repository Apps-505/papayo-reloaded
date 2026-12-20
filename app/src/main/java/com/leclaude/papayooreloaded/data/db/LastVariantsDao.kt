package com.leclaude.papayooreloaded.data.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface LastVariantsDao {
    @Query("SELECT * FROM last_variants WHERE id = ${LastVariantsEntity.SINGLE_ROW_ID}")
    suspend fun get(): LastVariantsEntity?

    @Upsert
    suspend fun save(entity: LastVariantsEntity)
}
