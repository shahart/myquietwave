package com.shahartal.myquietchannel

import com.shahartal.myquietchannel.parasha.HebCalZmanimTimesModel
import com.shahartal.myquietchannel.parasha.Item
import com.shahartal.myquietchannel.luach.HebrewDate
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.OffsetDateTime

internal data class LinkedText(val text: String, val link: String)

internal data class DailyLearningSummary(
    val dafYomi: LinkedText?,
    val additionalLearning: List<String>,
    val pendingLearning: List<String>,
    val omer: LinkedText?,
    val selichotText: String?,
)

internal data class MevarchimSummary(
    val title: String,
    val molad: String,
    val wikiUrl: String,
)

internal data class ShabbatTime(
    val time: String,
    val isPast: Boolean,
)

internal data class ShabbatSummary(
    val candleTimes: List<ShabbatTime>,
    val havdalahTimes: List<ShabbatTime>,
    val mevarchim: MevarchimSummary?,
)

internal object HebcalPresentation {
    private val dailyLearningLabels = linkedMapOf(
        "mishnayomi" to "משנה יומית",
        "nachyomi" to "נ'ך יומי",
        "dailyPsalms" to "תהלים יומי",
        "tanakhYomi" to "תנ'ך יומי",
        "yerushalmi" to "ירושלמי יומי",
        "dailyRambam1" to "רמב״ם יומי",
        "dailyRambam3" to "רמב״ם יומי 3 פרקים",
        "seferHaMitzvot" to "ספר המצוות",
        "chofetzChaim" to "החפץ חיים יומי",
        "shemiratHaLashon" to "שמירת הלשון יומי",
        "arukhHaShulchanYomi" to "ערוך השולחן יומי",
        "kitzurShulchanAruch" to "קיצור שולחן ערוך יומי",
        "dafWeekly" to "דף לשבוע",
        "pirkeiAvotSummer" to "פרקי אבות",
    )

    private val yerushalmiLabels = mapOf(
        "vilna" to "ירושלמי יומי",
    )

    private val pendingDailyLearningLabels = listOf(
        "חובות הלבבות יומי",
        "משנה ברורה עמוד יומי",
        "דף בהלכה דרשו יומי",
        "עמוד בהלכה דרשו יומי",
    )

    private val nachBooks = listOf(
        "יהושע" to 24, "שופטים" to 21, "שמואל א׳" to 31, "שמואל ב׳" to 24,
        "מלכים א׳" to 22, "מלכים ב׳" to 25, "ישעיהו" to 66, "ירמיהו" to 52,
        "יחזקאל" to 48, "הושע" to 14, "יואל" to 4, "עמוס" to 9, "עובדיה" to 1,
        "יונה" to 4, "מיכה" to 7, "נחום" to 3, "חבקוק" to 3, "צפניה" to 3,
        "חגי" to 2, "זכריה" to 14, "מלאכי" to 3, "תהלים" to 150, "משלי" to 31,
        "איוב" to 42, "שיר השירים" to 8, "רות" to 4, "איכה" to 5, "קהלת" to 12,
        "אסתר" to 10, "דניאל" to 12, "עזרא" to 10, "נחמיה" to 13,
        "דברי הימים א׳" to 29, "דברי הימים ב׳" to 36,
    )

    private val totalNachChapters = nachBooks.sumOf { it.second }

    private val bookNames = linkedMapOf(
        "Genesis" to "בראשית",
        "Exodus" to "שמות",
        "Leviticus" to "ויקרא",
        "Numbers" to "במדבר",
        "Deuteronomy" to "דברים",
        "Joshua" to "יהושע",
        "Judges" to "שופטים",
        "II Samuel" to "שמואל ב",
        "I Samuel" to "שמואל א",
        "II Kings" to "מלכים ב",
        "I Kings" to "מלכים א",
        "Isaiah" to "ישעיהו",
        "Jeremiah" to "ירמיהו",
        "Ezekiel" to "יחזקאל",
        "Hosea" to "הושע",
        "Joel" to "יואל",
        "Amos" to "עמוס",
        "Obadiah" to "עובדיה",
        "Jonah" to "יונה",
        "Micah" to "מיכה",
        "Nachum" to "נחום",
        "Habakkuk" to "חבקוק",
        "Zephaniah" to "צפניה",
        "Haggai" to "חגי",
        "Zechariah" to "זכריה",
        "Malachi" to "מלאכי",
    )

    fun dailyLearning(items: List<Item>, isoDate: String): DailyLearningSummary {
        val daf = items.firstOrNull { it.category == "dafyomi" }
            ?.let { LinkedText(it.hebrew, it.link.orEmpty()) }
        val additional = buildList {
            nachYomi(LocalDate.parse(isoDate)).takeIf { it.isNotBlank() }?.let {
                add("נ\"ך יומי (2 פרקים): $it")
            }
            addAll(items.mapNotNull(::dailyLearningLabel))
        }
        val omer = items.firstOrNull { it.category == "omer" }?.let {
            LinkedText("ספירת העומר (בבוקר): \n${it.hebrew.replace("עומר", "")}", it.link.orEmpty())
        }
        val selichot = items.firstOrNull {
            it.category == "holiday" && it.subcat == "minor" && it.title == "Leil Selichot"
        }?.let { "ליל סליחות ${Utils.switchDate(isoDate)}\n" }
        return DailyLearningSummary(daf, additional, pendingDailyLearningLabels, omer, selichot)
    }

    fun nachYomi(date: LocalDate): String {
        val hebrewDate = HebrewDate.fromLocalDate(date)
        val anchorYear = if (hebrewDate.month == 7 && hebrewDate.day < 22) {
            hebrewDate.year - 1
        } else {
            hebrewDate.year
        }
        val anchor = HebrewDate(anchorYear, 7, 22)
        val firstChapter = ((hebrewDate.julianDayNumber - anchor.julianDayNumber) * 2).toInt()
        if (firstChapter !in 0 until totalNachChapters) return ""
        return "${nachChapterAt(firstChapter)}–${nachChapterAt(firstChapter + 1)}"
    }

    private fun nachChapterAt(index: Int): String {
        var chapterIndex = index
        nachBooks.forEach { (book, chapters) ->
            if (chapterIndex < chapters) return "$book ${chapterIndex + 1}"
            chapterIndex -= chapters
        }
        return ""
    }

    fun shabbat(items: List<Item>, now: OffsetDateTime = OffsetDateTime.now()): ShabbatSummary {
        val mevarchim = items.firstOrNull { it.category == "mevarchim" }?.let { item ->
            val memo = item.memo.orEmpty()
            MevarchimSummary(
                title = item.hebrew,
                molad = translateMolad(memo.substringAfter(": ", memo)),
                wikiUrl = "https://he.wikipedia.org/wiki/${monthWikiTitle(item.hebrew)}",
            )
        }
        return ShabbatSummary(
            candleTimes = items.filter { it.category == "candles" }.map { shabbatTime(it.date, now) },
            havdalahTimes = items.filter { it.category == "havdalah" }.map { shabbatTime(it.date, now) },
            mevarchim = mevarchim,
        )
    }

    private fun dailyLearningLabel(item: Item): String? {
        if (item.category == "yerushalmi" && item.subcat != "vilna") return null
        val label = when {
            item.category == "yerushalmi" -> yerushalmiLabels[item.subcat] ?: dailyLearningLabels["yerushalmi"]
            else -> dailyLearningLabels[item.category]
        } ?: return null
        val value = when (item.category) {
            "tanakhYomi" -> listOf(item.memo.orEmpty(), item.hebrew)
                .filter { it.isNotBlank() }
                .joinToString(" - ")
            else -> item.hebrew
        }
        return "$label: $value"
    }

    private fun shabbatTime(isoDateTime: String, now: OffsetDateTime): ShabbatTime =
        ShabbatTime(time = displayTime(isoDateTime), isPast = hasTimePassed(isoDateTime, now))

    fun hasTimePassed(isoDateTime: String, now: OffsetDateTime = OffsetDateTime.now()): Boolean {
        val dateTime = runCatching { OffsetDateTime.parse(isoDateTime) }.getOrNull() ?: return false
        return !dateTime.isAfter(now)
    }

    /**
     * Hebcal's Shabbat feed contains a few days on either side of today.  Daily
     * calendar entries from an earlier date must not be presented as upcoming.
     */
    fun isPastDailyCalendarItem(item: Item, today: LocalDate = LocalDate.now()): Boolean {
        val isDailyCalendarItem = item.category == "holiday" ||
            item.category == "roshchodesh" ||
            item.title == "Fast begins" ||
            item.title == "Fast ends"
        if (!isDailyCalendarItem) return false

        val itemDate = runCatching { LocalDate.parse(item.date.substringBefore('T')) }.getOrNull()
        return itemDate == null || itemDate.isBefore(today)
    }

    fun majorHolidayOnNextSaturday(
        items: List<Item>,
        today: LocalDate = LocalDate.now(),
    ): Item? {
        val daysUntilSaturday = (DayOfWeek.SATURDAY.value - today.dayOfWeek.value + 7) % 7
        val nextSaturday = today.plusDays(daysUntilSaturday.toLong())
        return items.firstOrNull { item ->
            item.category == "holiday" &&
                item.subcat == "major" &&
                item.yomtov &&
                item.date.substringBefore('T') == nextSaturday.toString()
        }
    }

    fun displayTime(isoDateTime: String): String {
        val rawValue = isoDateTime.substringAfter('T', missingDelimiterValue = "").take(5)
        if (rawValue.length < 5) return ""
        val value = rawValue.removePrefix("0")
        return " $value "
    }

    fun zmanimDetails(times: HebCalZmanimTimesModel): String = listOf(
        "chatzot Night חצות הלילה: ${displayTime(times.chatzotNight)}",
        "alot HaShahar עלות השחר: ${displayTime(times.alotHaShachar)}",
        "dawn: ${displayTime(times.dawn)}",
        "sof Zman Shma מגן אברהם: ${displayTime(times.sofZmanShmaMGA)}",
        "sof Zman Shma: ${displayTime(times.sofZmanShma)}",
        "sof Zman Tfilla מגן אברהם: ${displayTime(times.sofZmanTfillaMGA)}",
        "sof Zman Tfilla: ${displayTime(times.sofZmanTfilla)}",
        "chatzot חצות היום: ${displayTime(times.chatzot)}",
        "",
        "mincha Gedola מנחה גדולה: ${displayTime(times.minchaGedola)}",
        "mincha Ketana מנחה קטנה: ${displayTime(times.minchaKetana)}",
        "plag HaMincha פלג המנחה: ${displayTime(times.plagHaMincha)}",
        "bein HaShmashos בין השמשות: ${displayTime(times.beinHaShmashos)}",
        "Dusk חשיכה: ${displayTime(times.dusk)}",
        "Tzeit צאת הכוכבים: ${displayTime(times.tzeit7083deg)}",
        "Tzeit 72' צאת הכוכבים רבינו תם: ${displayTime(times.tzeit72min)}",
    ).joinToString("\n")

    fun zmanimDetailsSections(times: HebCalZmanimTimesModel): Pair<String, String> {
        val details = zmanimDetails(times)
        return details.substringBefore("\n\n") to details.substringAfter("\n\n", "")
    }

    fun translateBookNames(value: String): String =
        bookNames.entries.fold(value) { result, (english, hebrew) -> result.replace(english, hebrew) }

    private fun translateMolad(value: String): String = value
        .replace("chalakim", "חלקים")
        .replace("and", "ו-")
        .replace("Sunday", "ראשון")
        .replace("Monday", "שני")
        .replace("Tuesday", "שלישי")
        .replace("Wednesday", "רביעי")
        .replace("Thursday", "חמישי")
        .replace("Friday", "שישי")
        .replace("Saturday", "שבת")

    private fun monthWikiTitle(title: String): String {
        val month = title.substringAfter("מברכים חודש", title).trim().replace("סיון", "סיוון")
        return if (month.contains("שבט")) "${month}_(חודש)" else month
    }
}
