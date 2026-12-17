package com.example.finalproject.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.finalproject.data.local.entity.StudyPlanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyPlanDao {

    @Query("SELECT * FROM study_plans ORDER BY examDate ASC")
    fun observeAll(): Flow<List<StudyPlanEntity>>

    @Query("SELECT * FROM study_plans WHERE id = :id")
    fun observeById(id: Long): Flow<StudyPlanEntity?>

    @Query("SELECT * FROM study_plans WHERE id = :id")
    suspend fun getById(id: Long): StudyPlanEntity?

    @Insert
    suspend fun insert(plan: StudyPlanEntity): Long

    @Update
    suspend fun update(plan: StudyPlanEntity)

    @Delete
    suspend fun delete(plan: StudyPlanEntity)
}
