type CalendarEventSourceInfo = {
    startStr: string;
    endStr: string;
};

document.addEventListener('DOMContentLoaded', () => {
    const calendarElement = document.getElementById('hebrewCalendar');
    const status = document.getElementById('calendarStatus');
    const fullCalendar = (window as any).FullCalendar;

    if (!calendarElement || !status) return;
    if (!fullCalendar?.Calendar) {
        status.textContent = 'לא ניתן לטעון את לוח השנה כרגע.';
        return;
    }

    const calendar = new fullCalendar.Calendar(calendarElement, {
        initialView: 'dayGridMonth',
        locale: 'he',
        direction: 'rtl',
        firstDay: 0,
        height: 'auto',
        eventDisplay: 'block',
        headerToolbar: {
            right: 'title',
            left: 'today prev,next',
        },
        buttonText: {
            today: 'היום',
        },
        events: (info: CalendarEventSourceInfo, success: (events: unknown[]) => void, failure: () => void) => {
            const url = new URL('https://www.hebcal.com/hebcal');
            url.search = new URLSearchParams({
                cfg: 'fc',
                v: '1',
                i: 'on',
                maj: 'on',
                min: 'on',
                nx: 'on',
                mf: 'on',
                ss: 'on',
                mod: 'on',
                s: 'on',
                d: 'on',
                lg: 'he-x-NoNikud',
                start: info.startStr,
                end: info.endStr,
            }).toString();

            return fetch(url, { cache: 'force-cache' })
                .then(response => {
                    if (!response.ok) throw new Error(`Hebcal returned ${response.status}`);
                    return response.json();
                })
                .then(events => {
                    status.textContent = '';
                    success(events);
                })
                .catch(() => {
                    status.textContent = 'לא הצלחנו לטעון את אירועי לוח השנה. אפשר לנסות שוב מאוחר יותר.';
                    failure();
                });
        },
        eventClick: (info: { event: { url: string | null }; jsEvent: MouseEvent }) => {
            if (!info.event.url) return;
            info.jsEvent.preventDefault();
            window.open(info.event.url, '_blank', 'noopener');
        },
    });

    calendar.render();
});
