package com.nammakelsa.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import com.google.firebase.storage.FirebaseStorage
import com.nammakelsa.model.Worker
import kotlinx.coroutines.tasks.await
import java.util.UUID

class WorkerRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()
    private val auth = FirebaseAuth.getInstance()

    fun getWorkers(skill: String? = null) = firestore.collection("workers")
        .let { query ->
            if (skill != null && skill != "All") query.whereEqualTo("skill", skill) else query
        }
        .whereEqualTo("isAvailable", true)
        .limit(50)

    fun getWorker(uid: String) = firestore.collection("workers").document(uid)

    fun updateAvailability(uid: String, isAvailable: Boolean) {
        firestore.collection("workers").document(uid).update("isAvailable", isAvailable)
    }

    fun saveWorker(worker: Worker) = firestore.collection("workers").document(worker.uid).set(worker)

    suspend fun uploadGalleryImage(uid: String, byteArray: ByteArray): String {
        val fileName = "gallery/$uid/${UUID.randomUUID()}.jpg"
        val ref = storage.reference.child(fileName)
        ref.putBytes(byteArray).await()
        return ref.downloadUrl.await().toString()
    }

    fun addGalleryUrl(uid: String, url: String) {
        firestore.collection("workers").document(uid)
            .update("galleryUrls", FieldValue.arrayUnion(url))
    }
    
    fun getSavedWorkers(userId: String) = firestore.collection("saved").document(userId).collection("items")
}
