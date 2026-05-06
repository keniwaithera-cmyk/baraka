package com.barakaplaza.rentmanager.util

import android.content.Context
import android.telephony.SmsManager
import android.widget.Toast

object SmsHelper {
    fun send(context: Context, phone: String, message: String) {
        if (phone.isBlank()) return
        try {
            val sms = SmsManager.getDefault()
            val parts = sms.divideMessage(message)
            sms.sendMultipartTextMessage(phone, null, parts, null, null)
        } catch (e: Exception) {
            Toast.makeText(context, "SMS failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
