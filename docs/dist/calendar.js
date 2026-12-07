document.addEventListener("DOMContentLoaded", () => {
  const calendarElement = document.getElementById("hebrewCalendar");
  const status = document.getElementById("calendarStatus");
  const fullCalendar = window.FullCalendar;
  if (!calendarElement || !status) return;
  if (!fullCalendar?.Calendar) {
    status.textContent = "\u05DC\u05D0 \u05E0\u05D9\u05EA\u05DF \u05DC\u05D8\u05E2\u05D5\u05DF \u05D0\u05EA \u05DC\u05D5\u05D7 \u05D4\u05E9\u05E0\u05D4 \u05DB\u05E8\u05D2\u05E2.";
    return;
  }
  const calendar = new fullCalendar.Calendar(calendarElement, {
    initialView: "dayGridMonth",
    locale: "he",
    direction: "rtl",
    firstDay: 0,
    height: "auto",
    eventDisplay: "block",
    headerToolbar: {
      right: "title",
      left: "today prev,next"
    },
    buttonText: {
      today: "\u05D4\u05D9\u05D5\u05DD"
    },
    events: (info, success, failure) => {
      const url = new URL("https://www.hebcal.com/hebcal");
      url.search = new URLSearchParams({
        cfg: "fc",
        v: "1",
        i: "on",
        maj: "on",
        min: "on",
        nx: "on",
        mf: "on",
        ss: "on",
        mod: "on",
        s: "on",
        d: "on",
        lg: "he-x-NoNikud",
        start: info.startStr,
        end: info.endStr
      }).toString();
      return fetch(url, { cache: "force-cache" }).then((response) => {
        if (!response.ok) throw new Error(`Hebcal returned ${response.status}`);
        return response.json();
      }).then((events) => {
        status.textContent = "";
        success(events);
      }).catch(() => {
        status.textContent = "\u05DC\u05D0 \u05D4\u05E6\u05DC\u05D7\u05E0\u05D5 \u05DC\u05D8\u05E2\u05D5\u05DF \u05D0\u05EA \u05D0\u05D9\u05E8\u05D5\u05E2\u05D9 \u05DC\u05D5\u05D7 \u05D4\u05E9\u05E0\u05D4. \u05D0\u05E4\u05E9\u05E8 \u05DC\u05E0\u05E1\u05D5\u05EA \u05E9\u05D5\u05D1 \u05DE\u05D0\u05D5\u05D7\u05E8 \u05D9\u05D5\u05EA\u05E8.";
        failure();
      });
    },
    eventClick: (info) => {
      if (!info.event.url) return;
      info.jsEvent.preventDefault();
      window.open(info.event.url, "_blank", "noopener");
    }
  });
  calendar.render();
});
