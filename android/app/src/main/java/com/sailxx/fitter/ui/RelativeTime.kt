package com.sailxx.fitter.ui

/** Relative time uses the app language, even when the device language differs. */
internal fun relativeUpdated(at: Long, now: Long, language: String): String {
    val minutes = ((now - at).coerceAtLeast(0L) / 60_000L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    if (minutes < 1) return if (language == "ru") "только что" else "just now"
    val count = if (minutes < 60) minutes else if (minutes < 1440) minutes / 60 else minutes / 1440
    if (language != "ru") {
        val unit = if (minutes < 60) "minute" else if (minutes < 1440) "hour" else "day"
        return "$count $unit${if (count == 1) "" else "s"} ago"
    }
    val forms = if (minutes < 60) listOf("минуту", "минуты", "минут") else if (minutes < 1440) listOf("час", "часа", "часов") else listOf("день", "дня", "дней")
    val form = if (count % 100 in 11..14) 2 else when (count % 10) { 1 -> 0; in 2..4 -> 1; else -> 2 }
    return "$count ${forms[form]} назад"
}
