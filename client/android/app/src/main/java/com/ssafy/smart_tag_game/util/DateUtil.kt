package com.ssafy.smart_tag_game.util

import java.text.SimpleDateFormat
import java.util.*

object DateUtil {
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.KOREA)
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.KOREA)
    private val dateTimeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.KOREA)
    
    fun formatDate(date: Date): String = dateFormat.format(date)
    
    fun formatTime(date: Date): String = timeFormat.format(date)
    
    fun formatDateTime(date: Date): String = dateTimeFormat.format(date)
    
    fun formatDuration(seconds: Long): String {
        val mins = seconds / 60
        val secs = seconds % 60
        return "%d분 %02d초".format(mins, secs)
    }
    
    fun now(): Date = Date()
}
