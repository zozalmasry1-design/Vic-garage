package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val customerName: String,
    val phoneNumber: String,
    val serviceId: String,
    val serviceTitle: String,
    val carTypeLabel: String,
    val priceEgp: Int,
    val branch: String,
    val appointmentDate: String,
    val appointmentTime: String,
    val createdAtFormatted: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)
