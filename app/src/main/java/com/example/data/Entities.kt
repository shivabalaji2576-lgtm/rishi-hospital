package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val username: String,
    val passwordHash: String,
    val fullName: String,
    val role: String, // "Patient", "Doctor", "Normal"
    val additionalInfo: String = "" // e.g. Specialization "Cardiology" for doctor, or doctor statistics, etc.
)

@Entity(tableName = "appointments")
data class Appointment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val patientUsername: String,
    val patientName: String,
    val doctorUsername: String,
    val doctorName: String,
    val date: String,
    val timeSlot: String,
    val reason: String,
    val status: String, // "Pending", "Accepted", "Completed", "Cancelled"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "reviews")
data class ClinicReview(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val reviewerName: String,
    val comment: String,
    val rating: Int, // 1 to 5 stars
    val timestamp: Long = System.currentTimeMillis()
)
