package com.example.data.model

enum class ServiceCategory {
    WASH,
    OTHER
}

enum class CarType(val labelAr: String) {
    NORMAL("عادية"),
    SEVEN_SEATER("7 راكب")
}

data class GarageService(
    val id: String,
    val numberBadge: Int?,
    val title: String,
    val subtitle: String,
    val category: ServiceCategory,
    val normalPriceEgp: Int,
    val sevenSeaterPriceEgp: Int? = null
) {
    fun priceFor(carType: CarType): Int {
        return when (carType) {
            CarType.NORMAL -> normalPriceEgp
            CarType.SEVEN_SEATER -> sevenSeaterPriceEgp ?: normalPriceEgp
        }
    }

    val catalogPriceText: String
        get() = when {
            normalPriceEgp == 0 -> "اسألنا"
            sevenSeaterPriceEgp != null && sevenSeaterPriceEgp != normalPriceEgp ->
                "$normalPriceEgp - $sevenSeaterPriceEgp ج"
            else -> "$normalPriceEgp ج"
        }

    val dropdownLabel: String
        get() = when {
            normalPriceEgp == 0 -> title
            sevenSeaterPriceEgp != null && sevenSeaterPriceEgp != normalPriceEgp ->
                "$title - $normalPriceEgp / $sevenSeaterPriceEgp ج"
            else -> "$title - $normalPriceEgp ج"
        }
}

object GarageCatalog {
    const val GARAGE_PHONE = "01012130914"
    const val GARAGE_WHATSAPP_NUMBER = "201012130914"
    const val BRANCH_NAME = "دمياط الجديدة"

    val services: List<GarageService> = listOf(
        GarageService(
            id = "wash_interior",
            numberBadge = 1,
            title = "غسيل داخلي",
            subtitle = "سيارة عادية",
            category = ServiceCategory.WASH,
            normalPriceEgp = 100
        ),
        GarageService(
            id = "wash_exterior",
            numberBadge = 2,
            title = "غسيل خارجي",
            subtitle = "عادية 100 ج / 7 راكب 125 ج",
            category = ServiceCategory.WASH,
            normalPriceEgp = 100,
            sevenSeaterPriceEgp = 125
        ),
        GarageService(
            id = "wash_full",
            numberBadge = 3,
            title = "غسيل داخلي وخارجي",
            subtitle = "عادية 200 ج / 7 راكب 250 ج",
            category = ServiceCategory.WASH,
            normalPriceEgp = 200,
            sevenSeaterPriceEgp = 250
        ),
        GarageService(
            id = "wash_engine",
            numberBadge = 4,
            title = "غسيل ماتور السيارة",
            subtitle = "فوم أو كيماوي",
            category = ServiceCategory.WASH,
            normalPriceEgp = 200
        ),
        GarageService(
            id = "wash_trunk",
            numberBadge = 5,
            title = "غسيل شنطة السيارة",
            subtitle = "تنظيف كامل للشنطة",
            category = ServiceCategory.WASH,
            normalPriceEgp = 50
        ),
        GarageService(
            id = "wash_chem_cloth",
            numberBadge = 6,
            title = "غسيل كيماوي بالكامل - فرش قماش",
            subtitle = "فرش قماش",
            category = ServiceCategory.WASH,
            normalPriceEgp = 2500
        ),
        GarageService(
            id = "wash_chem_leather",
            numberBadge = 7,
            title = "غسيل كيماوي بالكامل - فرش جلد",
            subtitle = "فرش جلد",
            category = ServiceCategory.WASH,
            normalPriceEgp = 1800
        ),
        GarageService(
            id = "wash_undercarriage",
            numberBadge = 8,
            title = "غسيل عفشة",
            subtitle = "مياه فقط",
            category = ServiceCategory.WASH,
            normalPriceEgp = 100
        ),
        GarageService(
            id = "diag_computer",
            numberBadge = null,
            title = "فحص بالكمبيوتر",
            subtitle = "كشف كامل",
            category = ServiceCategory.OTHER,
            normalPriceEgp = 0
        ),
        GarageService(
            id = "polish_full",
            numberBadge = null,
            title = "تلميع السيارة",
            subtitle = "تلميع كامل",
            category = ServiceCategory.OTHER,
            normalPriceEgp = 0
        )
    )

    val washServices: List<GarageService> = services.filter { it.category == ServiceCategory.WASH }
    val otherServices: List<GarageService> = services.filter { it.category == ServiceCategory.OTHER }

    fun findById(id: String?): GarageService =
        services.firstOrNull { it.id == id } ?: services.first()
}
