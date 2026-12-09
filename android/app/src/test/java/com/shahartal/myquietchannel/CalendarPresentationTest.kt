package com.shahartal.myquietchannel

import com.shahartal.myquietchannel.parasha.Item
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class CalendarPresentationTest {
    @Test
    fun formatsSelectedDateAsDayMonthYear() {
        assertEquals("10-12-2026", CalendarPresentation.formatDate(LocalDate.parse("2026-12-10")))
    }

    @Test
    fun returnsHebrewEventsForSelectedDateOnly() {
        val items = listOf(
            Item(category = "holiday", date = "2026-12-10", hebrew = "חנוכה"),
            Item(category = "parashat", date = "2026-12-10T00:00:00+02:00", hebrew = "פרשת וישב"),
            Item(category = "holiday", date = "2026-12-11", hebrew = "חנוכה"),
        )

        assertEquals(
            listOf(CalendarDisplayEvent("חנוכה", null), CalendarDisplayEvent("פרשת וישב", null)),
            CalendarPresentation.eventsForDate(items, LocalDate.parse("2026-12-10")),
        )
    }

    @Test
    fun fallsBackToTitleAndOmitsBlankEvents() {
        val items = listOf(
            Item(category = "holiday", date = "2026-12-10", title = "Hanukkah"),
            Item(category = "holiday", date = "2026-12-10", hebrew = " ", title = " "),
        )

        assertEquals(
            listOf(CalendarDisplayEvent("Hanukkah", null)),
            CalendarPresentation.eventsForDate(items, LocalDate.parse("2026-12-10")),
        )
    }

    @Test
    fun preservesSafeHebcalLinksForClickableEvents() {
        val items = listOf(
            Item(category = "holiday", date = "2026-12-10", hebrew = "חנוכה", link = "https://hebcal.com/h/hanukkah"),
            Item(category = "holiday", date = "2026-12-10", hebrew = "קישור לא בטוח", link = "javascript:alert(1)"),
        )

        assertEquals(
            listOf(
                CalendarDisplayEvent("חנוכה", "https://hebcal.com/h/hanukkah"),
                CalendarDisplayEvent("קישור לא בטוח", null),
            ),
            CalendarPresentation.eventsForDate(items, LocalDate.parse("2026-12-10")),
        )
    }

    @Test
    fun marksOnlySpecialEventDatesWithinUpcomingWeek() {
        val items = listOf(
            Item(category = "hebdate", date = "2026-12-10", hebrew = "כ׳ כסלו"),
            Item(category = "holiday", date = "2026-12-11", hebrew = "חנוכה"),
            Item(category = "parashat", date = "2026-12-13", hebrew = "פרשת מקץ"),
            Item(category = "holiday", date = "2026-12-18", hebrew = "חנוכה"),
        )

        assertEquals(
            setOf(LocalDate.parse("2026-12-11"), LocalDate.parse("2026-12-13")),
            CalendarPresentation.eventDates(
                items,
                LocalDate.parse("2026-12-10"),
                LocalDate.parse("2026-12-16"),
            ),
        )
    }
}
