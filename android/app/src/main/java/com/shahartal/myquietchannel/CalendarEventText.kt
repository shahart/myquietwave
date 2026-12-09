package com.shahartal.myquietchannel

import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ClickableSpan

internal object CalendarEventText {
    fun build(events: List<CalendarDisplayEvent>, onLinkClick: (String) -> Unit): CharSequence =
        SpannableStringBuilder().apply {
            events.forEachIndexed { index, event ->
                if (index > 0) append("\n")
                val start = length
                append(event.title)
                event.url?.let { url ->
                    setSpan(object : ClickableSpan() {
                        override fun onClick(widget: android.view.View) = onLinkClick(url)
                    }, start, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                }
            }
        }
}
