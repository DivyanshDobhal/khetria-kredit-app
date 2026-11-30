package com.kshetrakredit.app.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import java.net.URLEncoder

object WhatsAppHelper {
    fun openWhatsAppChat(context: Context, phoneNumber: String? = "+919876543210", message: String) {
        try {
            val encodedMessage = URLEncoder.encode(message, "UTF-8")
            val cleanPhone = (phoneNumber ?: "+919876543210").replace("[^0-9+]".toRegex(), "")
            val url = "https://api.whatsapp.com/send?phone=$cleanPhone&text=$encodedMessage"

            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse(url)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "WhatsApp is not installed on this device", Toast.LENGTH_SHORT).show()
        }
    }
}
