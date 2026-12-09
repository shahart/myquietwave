package com.shahartal.myquietchannel

import android.content.Context
import android.content.res.Configuration
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.util.Locale

@RunWith(AndroidJUnit4::class)
class CalendarInstrumentedTest {
    @get:Rule
    val notificationPermissionRule: GrantPermissionRule =
        GrantPermissionRule.grant(android.Manifest.permission.POST_NOTIFICATIONS)

    private val context: Context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun todayButtonReturnsCalendarToToday() {
        val scenario = ActivityScenario.launch(MainActivity::class.java)
        try {
            val yesterday = LocalDate.now().minusDays(1)
            scenario.onActivity { activity ->
                activity.selectCalendarDate(yesterday, updateCalendarView = true)
                assertEquals(
                    CalendarPresentation.formatDate(yesterday),
                    activity.findViewById<TextView>(R.id.hebrewCalendarDate).text.toString(),
                )
            }

            onView(withId(R.id.hebrewCalendarTodayButton)).perform(scrollTo(), click())
            scenario.onActivity { activity ->
                assertEquals(
                    CalendarPresentation.formatDate(LocalDate.now()),
                    activity.findViewById<TextView>(R.id.hebrewCalendarDate).text.toString(),
                )
            }
        } finally {
            scenario.close()
        }
    }

    @Test
    fun weekStripFollowsEnglishAndHebrewLayoutDirections() {
        val start = LocalDate.parse("2026-12-10")
        val cases = listOf(
            Locale.forLanguageTag("en") to View.LAYOUT_DIRECTION_LTR,
            Locale.forLanguageTag("he") to View.LAYOUT_DIRECTION_RTL,
        )

        cases.forEach { (locale, expectedDirection) ->
            val configuration = Configuration(context.resources.configuration).apply { setLocale(locale) }
            val localizedContext = context.createConfigurationContext(configuration)
            val strip = LinearLayout(localizedContext).apply { orientation = LinearLayout.HORIZONTAL }
            var clickedDate: LocalDate? = null

            CalendarWeekStrip.render(
                context = localizedContext,
                container = strip,
                startDate = start,
                eventDates = emptySet(),
                selectedDate = start,
                layoutDirection = localizedContext.resources.configuration.layoutDirection,
                onDateSelected = { clickedDate = it },
            )
            strip.measure(
                View.MeasureSpec.makeMeasureSpec((350 * localizedContext.resources.displayMetrics.density).toInt(), View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
            )
            strip.layout(0, 0, strip.measuredWidth, strip.measuredHeight)

            assertEquals(expectedDirection, strip.layoutDirection)
            assertEquals(7, strip.childCount)
            val firstDay = strip.getChildAt(0)
            val lastDay = strip.getChildAt(6)
            if (expectedDirection == View.LAYOUT_DIRECTION_LTR) {
                assertTrue(firstDay.left < lastDay.left)
            } else {
                assertTrue(firstDay.left > lastDay.left)
            }
            firstDay.performClick()
            assertEquals(start, clickedDate)
        }
    }

    @Test
    fun specialEventDayUsesHighlightColorAndSelectedDateHasMarker() {
        val date = LocalDate.parse("2026-12-10")
        val strip = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }

        CalendarWeekStrip.render(
            context = context,
            container = strip,
            startDate = date,
            eventDates = setOf(date),
            selectedDate = date,
            layoutDirection = View.LAYOUT_DIRECTION_LTR,
            onDateSelected = {},
        )

        val eventDay = strip.getChildAt(0) as TextView
        val ordinaryDay = strip.getChildAt(1) as TextView
        val eventBackground = eventDay.background as GradientDrawable
        val ordinaryBackground = ordinaryDay.background as GradientDrawable
        assertEquals(context.getColor(R.color.accent_green), eventBackground.color?.defaultColor)
        assertNotEquals(eventBackground.color?.defaultColor, ordinaryBackground.color?.defaultColor)
        assertTrue(eventDay.text.contains("●"))
    }

    @Test
    fun linkedEventTextCallsTheLinkHandlerWhenTapped() {
        val textView = TextView(context)
        var openedUrl: String? = null
        val events = listOf(
            CalendarDisplayEvent("חנוכה", "https://www.hebcal.com/h/hanukkah"),
            CalendarDisplayEvent("פרשת השבוע", null),
        )
        textView.text = CalendarEventText.build(events) { openedUrl = it }

        val spanned = textView.text as android.text.Spanned
        val links = spanned.getSpans(0, spanned.length, android.text.style.ClickableSpan::class.java)
        assertEquals(1, links.size)
        links.single().onClick(textView)

        assertEquals("https://www.hebcal.com/h/hanukkah", openedUrl)
    }
}
