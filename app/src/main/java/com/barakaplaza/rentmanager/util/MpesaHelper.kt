package com.barakaplaza.rentmanager.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object MpesaHelper {

    // ── Replace with your real Daraja API credentials ─────────────────────────
    const val PAYBILL_NUMBER  = "247247"
    const val ACCOUNT_NUMBER  = "BARAKA"
    const val LANDLORD_TILL   = "0726352338"   // or actual till/paybill
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Opens the M-PESA payment prompt on the device dialer.
     * Format: *150*00*amount*paybill*account#
     * This is the standard USSD M-Pesa STK approach that works on all Safaricom lines.
     */
    fun promptMpesaPayment(context: Context, amount: Double, tenantName: String) {
        val amountInt = amount.toInt()
        // Standard Safaricom paybill USSD
        val ussd = "*150*00*$amountInt*$PAYBILL_NUMBER*$ACCOUNT_NUMBER#"
        try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(ussd)}"))
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Could not open M-PESA dialer", Toast.LENGTH_LONG).show()
        }
    }

    /**
     * Opens the M-PESA Send Money USSD for direct number payment (landlord phone).
     */
    fun promptSendMoney(context: Context, amount: Double) {
        val amountInt = amount.toInt()
        val ussd = "*150*00*1*$LANDLORD_TILL*$amountInt#"
        try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(ussd)}"))
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Could not open M-PESA", Toast.LENGTH_LONG).show()
        }
    }

    /**
     * Sends an SMS receipt to the tenant after payment is recorded.
     */
    fun sendReceiptSms(
        context: Context,
        tenantPhone: String,
        tenantName: String,
        amount: Double,
        houseNumber: String,
        mpesaCode: String,
        date: String
    ) {
        SmsHelper.send(
            context, tenantPhone,
            buildReceiptMessage(tenantName, amount, houseNumber, mpesaCode, date)
        )
    }

    /**
     * Sends an SMS notification to the landlord/admin when payment is recorded.
     */
    fun sendAdminNotificationSms(
        context: Context,
        adminPhone: String,
        tenantName: String,
        amount: Double,
        houseNumber: String,
        mpesaCode: String
    ) {
        SmsHelper.send(
            context, adminPhone,
            "PAYMENT RECEIVED: $tenantName (House $houseNumber) paid KSh ${"%.0f".format(amount)}." +
            if (mpesaCode.isNotBlank()) " M-PESA code: $mpesaCode." else ""
        )
    }

    private fun buildReceiptMessage(
        name: String, amount: Double, house: String, code: String, date: String
    ): String {
        val sb = StringBuilder()
        sb.appendLine("=== BARAKA PLAZA RECEIPT ===")
        sb.appendLine("Tenant : $name")
        sb.appendLine("House  : $house")
        sb.appendLine("Amount : KSh ${"%.0f".format(amount)}")
        sb.appendLine("Date   : $date")
        if (code.isNotBlank()) sb.appendLine("M-PESA : $code")
        sb.appendLine("Thank you for your payment!")
        sb.append("Baraka Plaza Management")
        return sb.toString()
    }
}
