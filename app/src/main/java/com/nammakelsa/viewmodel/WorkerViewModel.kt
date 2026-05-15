package com.nammakelsa.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.nammakelsa.model.Worker
import com.nammakelsa.repository.WorkerRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class WorkerViewModel : ViewModel() {
    private val repository = WorkerRepository()
    private val auth = FirebaseAuth.getInstance()

    private val _workers = MutableLiveData<List<Worker>>()
    val workers: LiveData<List<Worker>> = _workers

    private val _currentWorker = MutableLiveData<Worker?>()
    val currentWorker: LiveData<Worker?> = _currentWorker

    fun loadWorkers(skill: String? = null) {
        viewModelScope.launch {
            try {
                // Fetch data in background
                val value = repository.getWorkers(skill).get().await()
                _workers.postValue(value.toObjects(Worker::class.java))
            } catch (e: Exception) {
                Log.e("WorkerViewModel", "Error loading workers", e)
                _workers.postValue(emptyList())
            }
        }
    }

    fun loadWorker(uid: String) {
        viewModelScope.launch {
            try {
                val value = repository.getWorker(uid).get().await()
                _currentWorker.postValue(value.toObject(Worker::class.java))
            } catch (e: Exception) {
                Log.e("WorkerViewModel", "Error loading worker detail", e)
            }
        }
    }

    fun updateAvailability(isAvailable: Boolean) {
        auth.uid?.let { uid ->
            repository.updateAvailability(uid, isAvailable)
        }
    }

    fun saveProfile(worker: Worker) {
        viewModelScope.launch {
            try {
                repository.saveWorker(worker)
            } catch (e: Exception) {
                Log.e("WorkerViewModel", "Error saving profile", e)
            }
        }
    }

    fun uploadGalleryImage(byteArray: ByteArray) {
        val uid = auth.uid ?: return
        viewModelScope.launch {
            try {
                val url = repository.uploadGalleryImage(uid, byteArray)
                repository.addGalleryUrl(uid, url)
            } catch (e: Exception) {
                Log.e("WorkerViewModel", "Error uploading image", e)
            }
        }
    }
}
