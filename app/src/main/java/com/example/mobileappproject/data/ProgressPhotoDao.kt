package com.example.mobileappproject.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressPhotoDao{
    @Insert
    suspend fun insert(progressPhoto: ProgressPhoto)

    @Delete
    suspend fun delete(progressPhoto: ProgressPhoto)

    @Query("SELECT * FROM progress_photos ORDER BY date DESC")

    fun getAllPhotos(): Flow<List<ProgressPhoto>>
}