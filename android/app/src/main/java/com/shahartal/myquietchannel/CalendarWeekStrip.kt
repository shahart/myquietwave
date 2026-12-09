package com.shahartal.myquietchannel

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

internal object CalendarWeekStrip {
    fun render(
        context: Context,
        container: LinearLayout,
        startDate: LocalDate,
        eventDates: Set<LocalDate>,
        selectedDate: LocalDate,
        layoutDirection: Int,
        onDateSelected: (LocalDate) -> Unit,
    ) {
        container.removeAllViews()
        container.layoutDirection = layoutDirection
        val density = context.resources.displayMetrics.density

        repeat(7) { offset ->
            val date = startDate.plusDays(offset.toLong())
            val hasEvent = date in eventDates
            val isSelected = date == selectedDate
            val dayLabel = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.forLanguageTag("he"))
            val cell = TextView(context).apply {
                tag = date.toString()
                text = "$dayLabel\n${date.dayOfMonth}${if (isSelected) "\n●" else ""}"
                gravity = Gravity.CENTER
                textSize = 13f
                setPadding(2, (8 * density).toInt(), 2, (8 * density).toInt())
                setTextColor(ContextCompat.getColor(context, if (hasEvent) R.color.button_text_light else R.color.heading_text))
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = 10 * density
                    setColor(ContextCompat.getColor(context, if (hasEvent) R.color.accent_green else R.color.button_secondary))
                }
                contentDescription = buildString {
                    append(date.format(DateTimeFormatter.ofPattern("dd-MM-yyyy")))
                    if (hasEvent) append(", ").append(context.getString(R.string.hebrew_calendar_special_event))
                    if (isSelected) append(", ").append(context.getString(R.string.calendar_selected))
                }
                setOnClickListener { onDateSelected(date) }
            }
            container.addView(cell, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = (2 * density).toInt()
                marginEnd = (2 * density).toInt()
            })
        }
    }
}
