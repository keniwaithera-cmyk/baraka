package com.barakaplaza.rentmanager.models

data class TenantModel(
    val id: Int = 0,
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val idNumber: String = "",
    val houseNumber: String = "",
    val moveInDate: String = "",
    val emergencyContact: String = "",
    val isActive: Boolean = true,
    val balance: Double = 0.0
)

data class HouseModel(
    val id: Int = 0,
    val houseNumber: String = "",
    val floor: String = "",
    val type: String = "",
    val monthlyRent: Double = 0.0,
    val isOccupied: Boolean = false,
    val description: String = "",
    val imageUrl: String = ""
) {
    fun getDisplayName() = "House $houseNumber - $type ($floor)"
    fun getRentDisplay() = "KSh ${"%,.0f".format(monthlyRent)}/month"
}

data class PaymentModel(
    val id: Int = 0,
    val tenantId: Int = 0,
    val tenantName: String = "",
    val houseNumber: String = "",
    val amount: Double = 0.0,
    val paymentMethod: String = METHOD_MPESA,
    val paymentDate: String = "",
    val paymentMonth: String = "",
    val paymentYear: String = "",
    val referenceNumber: String = "",
    val mpesaCode: String = "",
    val status: String = STATUS_CONFIRMED,
    val receiptPath: String = "",
    val notes: String = ""
) {
    fun getAmountDisplay() = "KSh ${"%,.0f".format(amount)}"

    companion object {
        const val METHOD_MPESA = "M-PESA"
        const val METHOD_CASH = "CASH"
        const val METHOD_PAYBILL = "PAYBILL"

        const val STATUS_PENDING = "PENDING"
        const val STATUS_CONFIRMED = "CONFIRMED"
        const val STATUS_FAILED = "FAILED"
    }
}

data class SuggestionModel(
    val id: Int = 0,
    val tenantId: Int = 0,
    val tenantName: String = "",
    val houseNumber: String = "",
    val suggestion: String = "",
    val dateSubmitted: String = "",
    val isRead: Boolean = false
)

data class PaymentPromiseModel(
    val id: Int = 0,
    val tenantId: Int = 0,
    val tenantName: String = "",
    val houseNumber: String = "",
    val promisedAmount: Double = 0.0,
    val promisedDate: String = "",
    val message: String = "",
    val dateSubmitted: String = "",
    val isRead: Boolean = false
)
