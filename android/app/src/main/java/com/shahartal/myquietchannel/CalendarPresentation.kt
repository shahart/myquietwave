package com.shahartal.myquietchannel

import com.shahartal.myquietchannel.parasha.Item
import java.net.URI
import java.time.LocalDate
import java.time.format.DateTimeFormatter

internal data class CalendarDisplayEvent(val title: String, val url: String?)

internal object CalendarPresentation {
    private val displayDateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")

    fun formatDate(date: LocalDate): String = date.format(displayDateFormatter)

    fun eventsForDate(items: List<Item>, date: LocalDate): List<CalendarDisplayEvent> = items
        .asSequence()
        .filter { it.date.take(10) == date.toString() }
        .map { item -> CalendarDisplayEvent(item.hebrew.ifBlank { item.title }, safeHttpUrl(item.link)) }
        .filter { it.title.isNotBlank() }
        .distinct()
        .toList()

    private fun safeHttpUrl(value: String?): String? = value?.takeIf {
        runCatching { URI(it).scheme in setOf("http", "https") && URI(it).host != null }.getOrDefault(false)
    }

    fun eventDates(items: List<Item>, startDate: LocalDate, endDate: LocalDate): Set<LocalDate> = items
        .asSequence()
        .filter { it.category != "hebdate" && it.category != "hebrew" }
        .mapNotNull { item -> item.date.take(10).toLocalDateOrNull() }
        .filter { it >= startDate && it <= endDate }
        .toSet()

    private fun String.toLocalDateOrNull(): LocalDate? = runCatching { LocalDate.parse(this) }.getOrNull()
}
