package com.example.finalproject.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.finalproject.data.local.entity.TopicEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TopicDao {

    @Query("SELECT * FROM topics ORDER BY scheduledDate ASC, id ASC")
    fun observeAll(): Flow<List<TopicEntity>>

    @Query("SELECT * FROM topics WHERE planId = :planId ORDER BY scheduledDate ASC, id ASC")
    fun observeByPlan(planId: Long): Flow<List<TopicEntity>>

    @Query("SELECT * FROM topics WHERE scheduledDate = :day ORDER BY id ASC")
    fun observeForDay(day: Long): Flow<List<TopicEntity>>

    @Query("SELECT * FROM topics WHERE id = :id")
    suspend fun getById(id: Long): TopicEntity?

    @Insert
    suspend fun insertAll(topics: List<TopicEntity>): List<Long>

    @Update
    suspend fun update(topic: TopicEntity)

    @Delete
    suspend fun delete(topic: TopicEntity)
}
