package com.leclaude.papayooreloaded.data.db

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert

@Dao
interface LastVariantsDao {
    @Query("SELECT * FROM last_variants WHERE id = ${LastVariantsEntity.SINGLE_ROW_ID}")
    suspend fun get(): LastVariantsEntity?

    @Upsert
    suspend fun save(entity: LastVariantsEntity)
}
