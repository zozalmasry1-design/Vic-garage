package com.example.ui.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import java.net.URLEncoder

fun openPhoneDialer(
    context: Context,
    phoneNumber: String,
    onError: () -> Unit
) {
    val cleanNumber = phoneNumber.filter { it.isDigit() || it == '+' }
    if (cleanNumber.isBlank()) {
        onError()
        return
    }
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanNumber"))
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        onError()
    }
}

fun formatEgyptianWhatsAppNumber(rawPhone: String): String {
    val digits = rawPhone.filter { it.isDigit() }
    return when {
        digits.startsWith("20") -> digits
        digits.startsWith("0") -> "2$digits"
        else -> "20$digits"
    }
}

fun openWhatsAppChat(
    context: Context,
    rawPhoneNumber: String,
    message: String? = null,
    onError: () -> Unit
) {
    val formatted = formatEgyptianWhatsAppNumber(rawPhoneNumber)
    if (formatted.length < 10) {
        onError()
        return
    }
    val url = buildString {
        append("https://wa.me/")
        append(formatted)
        if (!message.isNullOrBlank()) {
            append("?text=")
            append(URLEncoder.encode(message, "UTF-8"))
        }
    }
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        onError()
    }
}
