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

    // Home: all plans, nearest exam first. Emits a new list every time the table changes.
    @Query("SELECT * FROM study_plans ORDER BY examDate ASC")
    fun observeAll(): Flow<List<StudyPlanEntity>>

    // Plan Detail: emits null if the plan is deleted.
    @Query("SELECT * FROM study_plans WHERE id = :id")
    fun observeById(id: Long): Flow<StudyPlanEntity?>

    // Edit Plan form: read once to fill the fields.
    @Query("SELECT * FROM study_plans WHERE id = :id")
    suspend fun getById(id: Long): StudyPlanEntity?

    // Returns the id Room assigned to the new row.
    @Insert
    suspend fun insert(plan: StudyPlanEntity): Long

    @Update
    suspend fun update(plan: StudyPlanEntity)

    // Its topics and their questions are deleted too (CASCADE).
    @Delete
    suspend fun delete(plan: StudyPlanEntity)
}
