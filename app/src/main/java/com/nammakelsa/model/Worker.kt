package com.nammakelsa.model

import com.google.firebase.firestore.GeoPoint

data class Worker(
    val uid: String = "",
    val name: String = "",
    val phone: String = "",
    val skill: String = "",         // "Painter","Plumber","Tiler","Electrician","Gardener","Carpenter"
    val dailyRate: Int = 0,
    val location: GeoPoint? = null,
    val isAvailable: Boolean = false,
    val photoUrl: String = "",
    val galleryUrls: List<String> = emptyList(), // max 3 items
    val rating: Float = 0f,
    val jobsCompleted: Int = 0,
    val isVerified: Boolean = false
)
