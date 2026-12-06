package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.VicGarageDatabase
import com.example.data.model.CarType
import com.example.data.repository.BookingRepository
import com.example.ui.VicGarageViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `app name matches Vic Garage`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Vic Garage", appName)
    }

    @Test
    fun `room booking persistence saves and deletes bookings`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, VicGarageDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = BookingRepository(db.bookingDao())
            val vm = VicGarageViewModel(repo)

            vm.selectServiceById("wash_full")
            vm.setCarType(CarType.SEVEN_SEATER)
            assertEquals(250, vm.bookingForm.value.calculatedPriceEgp)

            vm.updateCustomerName("أحمد")
            vm.updatePhoneNumber("01012130914")
            vm.updateAppointmentDate("2026-12-10")
            vm.updateAppointmentTime("02:30 م")

            val msg = vm.buildWhatsAppConfirmationMessage(
                com.example.data.local.BookingEntity(
                    customerName = "أحمد",
                    phoneNumber = "01012130914",
                    serviceId = "wash_full",
                    serviceTitle = "غسيل داخلي وخارجي",
                    carTypeLabel = "7 راكب",
                    priceEgp = 250,
                    branch = "دمياط الجديدة",
                    appointmentDate = "2026-12-10",
                    appointmentTime = "02:30 م",
                    createdAtFormatted = "10/12/2026"
                )
            )
            assertTrue(msg.contains("غسيل داخلي وخارجي"))
            assertTrue(msg.contains("250 ج"))

            val insertedId = repo.saveBooking(
                com.example.data.local.BookingEntity(
                    customerName = "أحمد",
                    phoneNumber = "01012130914",
                    serviceId = "wash_full",
                    serviceTitle = "غسيل داخلي وخارجي",
                    carTypeLabel = "7 راكب",
                    priceEgp = 250,
                    branch = "دمياط الجديدة",
                    appointmentDate = "2026-12-10",
                    appointmentTime = "02:30 م",
                    createdAtFormatted = "10/12/2026"
                )
            )
            val savedList = repo.bookings.first()
            assertEquals(1, savedList.size)
            assertEquals("أحمد", savedList.first().customerName)

            repo.deleteBooking(insertedId)
            assertTrue(repo.bookings.first().isEmpty())
        } finally {
            db.close()
        }
    }

    @Test
    fun `user journey from splash to booking updates orders`() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("start_now_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("hero_book_now_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("car_type_seven").performClick()
        composeTestRule.onNodeWithTag("customer_name_input").performTextInput("محمد")
        composeTestRule.onNodeWithTag("phone_input").performTextInput("01099887766")
        composeTestRule.onNodeWithTag("confirm_booking_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("booking_confirmation_card").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_orders").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("محمد").assertIsDisplayed()
    }
}
