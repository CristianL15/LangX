package com.langx.app.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object DateUtils {
    fun formatMessageTime(date: Date?): String {
        if (date == null) return ""
        
        val now = Date()
        val diff = now.time - date.time
        
        return when {
            diff < TimeUnit.MINUTES.toMillis(1) -> "Ahora"
            diff < TimeUnit.HOURS.toMillis(1) -> {
                val minutes = TimeUnit.MILLISECONDS.toMinutes(diff)
                "${minutes}m"
            }
            diff < TimeUnit.DAYS.toMillis(1) -> {
                val hours = TimeUnit.MILLISECONDS.toHours(diff)
                "${hours}h"
            }
            diff < TimeUnit.DAYS.toMillis(7) -> {
                val days = TimeUnit.MILLISECONDS.toDays(diff)
                "${days}d"
            }
            else -> SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(date)
        }
    }
    
    fun formatChatTime(date: Date?): String {
        if (date == null) return ""
        
        val now = Date()
        val diff = now.time - date.time
        
        return when {
            diff < TimeUnit.DAYS.toMillis(1) -> 
                SimpleDateFormat("HH:mm", Locale.getDefault()).format(date)
            diff < TimeUnit.DAYS.toMillis(7) -> {
                val days = TimeUnit.MILLISECONDS.toDays(diff)
                if (days == 1L) "Ayer" else "${days} días"
            }
            else -> SimpleDateFormat("dd/MM/yy", Locale.getDefault()).format(date)
        }
    }
}
