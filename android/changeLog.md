# Changelog

## 2.3

Add calendar

## 2.2

Radio offline support

## 2.15

Render Hanuka days in the next week special dates section: stupid defect, missing .substringBefore('T')

## 2.14

fix חנוכה ב׳ נרות as next parasha instead of וישב

## 2.13

Add על ההפטרה link

## 2.12

fix wrong haftarah display label, the link is already fine

## 2.11

## 2.1

Add Nach Yomi 2 chapters

Amharic language 

## 2.03

On YomTov on Saturday, render also its leyning

More daily studies in the Daf Yomi pop-up

Fix http cache state data

## 2.02

Split the zmanim section into sunrise and sunset

## 2.01

Fix regression because of classNotFound. Now Json was reflecting into R8-obfuscated response models

## 2.00

Refactor, plus:

Fix two 'lighting' times

Pop-up the Parasha-Haftarah connection

Kickoff for Leil Slihot

## 1.62

Add peek the currently playing song button, in case of Glglz radio station. 

Shows the current parasha even without hebCal, credits to PyLuach (and Sol).

## 1.61

Add rosh-chodesh memo help.

Add instrumentation test.

## 1.60

Add the current and next playing song(s) for Glz stations

Handle connected parashot

Add Kan-Moreshet

## 1.56

show the hebrew name of the haftarah's book

## 1.55 (version no. 40)

Fix race condition with rendering of the Shabat's candles lighting
DafYomi from Sefaria to Tzurat Hadaf

At @MainActivity.kt lines 424-468, the input hebcal.items always includes the it.category = "candles", and yet, SOMETIMES the res string value does not include the it.date. Any idea why?

The issue you're seeing is primarily caused by a race condition in your response handling logic.
At line 425 (and 431), you are checking the current text of the UI component (textViewClock3.text.contains(...)) to decide whether to append data to your local res string. Because fetchShabatZmanim is an asynchronous network call, if multiple requests are triggered (e.g., when the Activity resumes or the spinner initializes), they can overlap:
1. Request A finishes and updates textViewClock3.text with "Candle lighting...".
2. Request B finishes. It checks textViewClock3.text, finds that it already contains "Candle lighting", and therefore skips adding the candle info to its own local res variable.
3. Request B then executes textViewClock3.text = res. Since Request B's res didn't include the candles, the candle information disappears from the screen.

Recommended Fixes:

1. Check the local res variable instead of the UI component: This ensures each network response builds its own string independently.
2. Update UI once: Move the UI updates outside the loop to prevent intermediate states and preserve SpannableString formatting.

By checking res.contains(...), you prevent duplicate entries within a single response without being affected by the current (and potentially stale or concurrent) state of the UI.

## 1.54 (v. 39)

Fix rare bug in candle lighting rendering

## 1.53

Better UX

## 1.52

Add the day-of-week on holidays

## 1.51

More stations

## 1.5

Add an option to listen to the radio continuously

Add Galey-Israel

## 1.41

Add more stations to the internal radio player, like Reshet Bet/ Gimmel/ 102FM

Fix "Attempt to invoke virtual method 'java.lang.String android.content.Context.getPackageName()' on a null object reference"

## 1.4

Add media player in case the user skipped the manual radio playing, defaults to GLZ/ GLGLZ.

Support field request for hh:mm

More zmanim

## 1.36

UX improvements

## 1.35

Passover is approaching - Add the Omer count.

After French, add Russian and Spanish support

## 1.34

תיקוני באגים ושיפורי ביצועים בלוח השנה

Bug fixes and performance improvements in the HebCal rendering

Adar 2, Rosh Chodesh's day of week, portrait orientation, info split to two lines, פרשיות מחוברות.

## 1.33

Add in-app update 

## 1.32

Fix No Tanakh Yomi on Saturday

## 1.31

Fix one line of Shabbath todo list

## 1.3

Add more Daily Learning

Add הערב אור ל- after sunSet

## 1.27

Add more Zmanim (click on the sunrise/set)

Add Fast times

Fixed bug: tooltip for multiple holidays

## 1.26

Allows edit of the next hours string

Shows basic info on the upcoming holiday

## 1.25

Support holiday event type, like Shabbat of Song

## 1.24

Add link to the Wiki on the new upcoming month

## 1.23

Add haftarah_sephardic, and Shabbat Mevarchim

## 1.22

Add link to the weekly haftarah

## 1.21

Expose UE to the user

Add link to the weekly parasha

More cities

Hebrew IL cities

## 1.2

Better Ux: drop-down for the supported cities

## 1.15

Add an option to use the device's location

אופציה לשימוש במיקום המכשיר

## 1.14

UX: שדה חדש למיקום, ותמיכה גם ב-GeoName וב-Latitude/ Longitude

UX: new field for the position, supports also GeoName, and Latitude/ Longitude

## 1.13

Add SunSet and SunRise times

הוספת זמני זריחה ושקיעה

## 1.12

Link to 'Daf Yomi'

## 1.10

Fix Two Havdalah/ Lighting times on Moadim, shows only times of Shabbat

תיקון שני זמנים להבדלה/ הדלקת נרות במועדים/ חול המועד, יוצג רק הזמן של השבת הקרובה

## 1.09

minSdk --> Android 7 (by mistake)

## 1.08

טיפול טוב יותר במידה ואין רשת

Better handling in case of no network

## 1.07

איסוף נתוני הפעלות, לחישוב עתידי של ערכי ברירת המחדל

Prepare for calculation of the average default values (both newsDuration and everyHours are 4 for now)

## 1.06

Clicking on the notification now opens the app

Minor fixes

לחיצה על ההתראה פותחת כעת את האפליקציה

תיקונים קלים

## 1.05

Candle Lighting and Havdalah times. As first step, from closed list of ~400 cities.
See https://github.com/hebcal/dotcom/blob/v1.1/hebcal.com/dist/cities2.txt
at Israel, the list is IL-Jerusalem, IL-Tel Aviv, IL-Haifa, IL-Be'er Sheva, and also
IL-Ashdod, IL-Ashkelon, IL-Bat Yam, IL-Beit Shemesh, IL-Bnei Brak, IL-Eilat, IL-Hadera, IL-Herzliya, IL-Holon, IL-Kfar Saba, IL-Lod, IL-Modiin, IL-Nazareth, IL-Netanya, IL-Petach Tikvah, IL-Ra'anana, IL-Ramat Gan, IL-Ramla, IL-Rishon LeZion, IL-Tiberias

## 1.04 **Live/ Production**

סגירה אוטומטית של החלון הקופץ לאחר 10 שניות

תיקון איזור זמן עבור חישוב פרשת השבוע הבא

Auto close the alert dialog after 10 seconds

Fix time-zone for Shabbat's Parasha from US to IL

## 1.03

תיקון באג נדיר כאשר מתשאלים את פרשת השבוע במצב מטוס

## 1.02

<iw-IL>
תמיכה במוד לילה

מותאם יותר לבעלי מסכים קטנים

הוספת תאריך עברי ופרשת השבוע
</iw-IL>

<en-US>
Support dark theme

Better support for small devices

Add Hebrew data and Parasha
</en-US>

## 1.01

כפתורי שיתוף ודירוג

עוד מידע בהתראות

שיפור היציבות

שיפור UI בדיאלוגים

## 1.00

יציאה מתהליך הרקע אם אין טעם להמשיך בו

אפשרות לעדכון הווליום תוך כדי ניגון החדשות

שיפור טיפול בקלט המשתמש

שיפור ההתראות

## 0.96

נוסף דיאלוג להסבר טוב יותר באשר לאופן השימוש

מגבלות שונות (כמו עוצמת השמע) חלות רק בערב שבת

## 0.95 [0.95](https://github.com/shahart/myquietwave/compare/v0.94...v0.95) (yyyy-mm-dd)

### Features

בגירסה זו שופרו
- התאמה למסכים קטנים
- תרגום לאנגלית
- תיקון ווליום אפס בקביעה ההתחלתית

## 0.94

### Bug Fixes

- בקשת הרשאות להתראות, אחרת יש התעלמות מהן
- תצוגת שעה מלאה, במספר מכשירים לא רואים את שורת הסטטוס למעלה

## 0.93

בגירסה זו שופרו
- ההתראות
- הממשק

## 0.92

### Features

- שמירה של הערכים השונים
- שדה לשמירת דברים לביצוע לקראת שבת
- פתיחת האפשרות להתקנה גם בטאבלטים

## 0.91 **Internal testing**

גירסה ראשונה

Initial release

## 0.90 **Cursor**

Basic version - thanks Cursor - a PoC
