package com.example.mobileappproject.ui.camera

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileappproject.data.ProgressPhoto
import com.example.mobileappproject.data.WorkoutDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

class PhotoViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val database = WorkoutDatabase.getDatabase(application)
    private val photoDao = database.progressPhotoDao()

    val photos: StateFlow<List<ProgressPhoto>> =
        photoDao.getAllPhotos().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun savePhoto(bitmap: Bitmap) {
        viewModelScope.launch(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val file = File(getApplication<Application>().filesDir, "progress_$now.jpg")
            FileOutputStream(file).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream)
            }
            photoDao.insert(ProgressPhoto(filePath = file.absolutePath, date = now))
        }
    }

    fun deletePhoto(photo: ProgressPhoto) {
        viewModelScope.launch(Dispatchers.IO) {
            File(photo.filePath).delete()
            photoDao.delete(photo)
        }
    }
}