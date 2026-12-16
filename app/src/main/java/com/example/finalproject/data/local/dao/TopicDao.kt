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

    // Plan Detail: topics of one plan in schedule order.
    @Query("SELECT * FROM topics WHERE planId = :planId ORDER BY scheduledDate ASC, id ASC")
    fun observeByPlan(planId: Long): Flow<List<TopicEntity>>

    // Home "Today": topics of all plans scheduled for one day (epoch day).
    @Query("SELECT * FROM topics WHERE scheduledDate = :day ORDER BY id ASC")
    fun observeForDay(day: Long): Flow<List<TopicEntity>>

    @Query("SELECT * FROM topics WHERE id = :id")
    suspend fun getById(id: Long): TopicEntity?

    // Saves all the topics of a new plan at once. Returns their new ids.
    @Insert
    suspend fun insertAll(topics: List<TopicEntity>): List<Long>

    @Update
    suspend fun update(topic: TopicEntity)

    // Its questions are deleted too (CASCADE).
    @Delete
    suspend fun delete(topic: TopicEntity)
}
