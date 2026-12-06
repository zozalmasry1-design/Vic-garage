package com.example.data.repository

import com.example.data.local.BookingDao
import com.example.data.local.BookingEntity
import kotlinx.coroutines.flow.Flow

class BookingRepository(
    private val bookingDao: BookingDao
) {
    val bookings: Flow<List<BookingEntity>> = bookingDao.observeBookings()

    suspend fun saveBooking(booking: BookingEntity): Long {
        return bookingDao.insertBooking(booking)
    }

    suspend fun deleteBooking(bookingId: Long) {
        bookingDao.deleteBookingById(bookingId)
    }

    suspend fun clearAllBookings() {
        bookingDao.clearAllBookings()
    }
}
