package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.BookingEntity
import com.example.data.model.CarType
import com.example.data.model.GarageCatalog
import com.example.data.model.GarageService
import com.example.data.repository.BookingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BookingFormState(
    val selectedService: GarageService = GarageCatalog.services.first(),
    val carType: CarType = CarType.NORMAL,
    val customerName: String = "",
    val phoneNumber: String = "",
    val appointmentDate: String = "",
    val appointmentTime: String = "",
    val isSaving: Boolean = false,
    val lastConfirmedBooking: BookingEntity? = null
) {
    val calculatedPriceEgp: Int
        get() = selectedService.priceFor(carType)
}

class VicGarageViewModel(
    private val repository: BookingRepository
) : ViewModel() {

    val bookings: StateFlow<List<BookingEntity>> = repository.bookings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    private val _bookingForm = MutableStateFlow(BookingFormState())
    val bookingForm: StateFlow<BookingFormState> = _bookingForm.asStateFlow()

    fun selectService(service: GarageService) {
        _bookingForm.update {
            it.copy(
                selectedService = service,
                lastConfirmedBooking = null
            )
        }
    }

    fun selectServiceById(serviceId: String) {
        selectService(GarageCatalog.findById(serviceId))
    }

    fun setCarType(carType: CarType) {
        _bookingForm.update {
            it.copy(
                carType = carType,
                lastConfirmedBooking = null
            )
        }
    }

    fun updateCustomerName(name: String) {
        _bookingForm.update { it.copy(customerName = name, lastConfirmedBooking = null) }
    }

    fun updatePhoneNumber(phone: String) {
        _bookingForm.update { it.copy(phoneNumber = phone, lastConfirmedBooking = null) }
    }

    fun updateAppointmentDate(date: String) {
        _bookingForm.update { it.copy(appointmentDate = date, lastConfirmedBooking = null) }
    }

    fun updateAppointmentTime(time: String) {
        _bookingForm.update { it.copy(appointmentTime = time, lastConfirmedBooking = null) }
    }

    fun confirmBooking() {
        val current = _bookingForm.value
        if (current.isSaving) return

        val resolvedName = current.customerName.trim().ifEmpty { "بدون اسم" }
        val resolvedPhone = current.phoneNumber.trim()
        val resolvedDate = current.appointmentDate.trim()
        val resolvedTime = current.appointmentTime.trim()
        val price = current.calculatedPriceEgp

        val formatter = SimpleDateFormat("dd/MM/yyyy - hh:mm a", Locale("ar", "EG"))
        val nowMillis = System.currentTimeMillis()

        val entity = BookingEntity(
            customerName = resolvedName,
            phoneNumber = resolvedPhone,
            serviceId = current.selectedService.id,
            serviceTitle = current.selectedService.title,
            carTypeLabel = current.carType.labelAr,
            priceEgp = price,
            branch = GarageCatalog.BRANCH_NAME,
            appointmentDate = resolvedDate,
            appointmentTime = resolvedTime,
            createdAtFormatted = formatter.format(Date(nowMillis)),
            createdAtMillis = nowMillis
        )

        viewModelScope.launch {
            _bookingForm.update { it.copy(isSaving = true) }
            val insertedId = repository.saveBooking(entity)
            _bookingForm.update {
                it.copy(
                    isSaving = false,
                    lastConfirmedBooking = entity.copy(id = insertedId)
                )
            }
        }
    }

    fun deleteBooking(bookingId: Long) {
        viewModelScope.launch {
            repository.deleteBooking(bookingId)
        }
    }

    fun clearAllBookings() {
        viewModelScope.launch {
            repository.clearAllBookings()
        }
    }

    fun buildWhatsAppConfirmationMessage(booking: BookingEntity): String {
        val priceLabel = if (booking.priceEgp == 0) "حسب الفحص" else "${booking.priceEgp} ج"
        val datePart = if (booking.appointmentDate.isNotBlank()) " - يوم ${booking.appointmentDate}" else ""
        val timePart = if (booking.appointmentTime.isNotBlank()) " الساعة ${booking.appointmentTime}" else ""
        val phonePart = if (booking.phoneNumber.isNotBlank()) " - رقمي ${booking.phoneNumber}" else ""
        return "أهلا Vic Garage، أنا ${booking.customerName} عايز أحجز ${booking.serviceTitle} - ${booking.carTypeLabel} - السعر $priceLabel$datePart$timePart$phonePart"
    }
}

class VicGarageViewModelFactory(
    private val repository: BookingRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(VicGarageViewModel::class.java)) {
            return VicGarageViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
