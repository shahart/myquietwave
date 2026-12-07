const test = require('node:test');
const assert = require('node:assert/strict');
const { createBrowserContext, loadScript } = require('./helpers/load-script');

function createCalendarContext(fetchImpl = async () => new Response('[]')) {
  const elements = {
    hebrewCalendar: {},
    calendarStatus: { textContent: '' },
  };
  let ready;
  let calendarOptions;
  let rendered = false;

  class FakeCalendar {
    constructor(element, options) {
      assert.equal(element, elements.hebrewCalendar);
      calendarOptions = options;
    }

    render() {
      rendered = true;
    }
  }

  const context = createBrowserContext({
    document: {
      addEventListener: (event, callback) => {
        if (event === 'DOMContentLoaded') ready = callback;
      },
      getElementById: id => elements[id] || null,
    },
    fetch: fetchImpl,
    URLSearchParams,
    Response,
  });
  context.FullCalendar = { Calendar: FakeCalendar };
  loadScript(context, 'js/calendar.js');

  return {
    context,
    elements,
    get calendarOptions() { return calendarOptions; },
    get rendered() { return rendered; },
    start: () => ready(),
  };
}

test('sets up an RTL Hebrew month calendar', () => {
  const calendar = createCalendarContext();
  calendar.start();

  assert.equal(calendar.rendered, true);
  assert.equal(calendar.calendarOptions.initialView, 'dayGridMonth');
  assert.equal(calendar.calendarOptions.locale, 'he');
  assert.equal(calendar.calendarOptions.direction, 'rtl');
});

test('loads Israeli Hebrew calendar events for the visible date range', async () => {
  let requestedUrl;
  const events = [{ title: 'חנוכה', start: '2026-12-10' }];
  const calendar = createCalendarContext(async url => {
    requestedUrl = new URL(url);
    return new Response(JSON.stringify(events), { status: 200 });
  });
  calendar.start();

  let loadedEvents;
  let failed = false;
  await calendar.calendarOptions.events(
    { startStr: '2026-12-01', endStr: '2027-01-01' },
    result => { loadedEvents = result; },
    () => { failed = true; },
  );

  assert.equal(requestedUrl.origin, 'https://www.hebcal.com');
  assert.equal(requestedUrl.searchParams.get('cfg'), 'fc');
  assert.equal(requestedUrl.searchParams.get('i'), 'on');
  assert.equal(requestedUrl.searchParams.get('lg'), 'he-x-NoNikud');
  assert.equal(requestedUrl.searchParams.get('start'), '2026-12-01');
  assert.equal(requestedUrl.searchParams.get('end'), '2027-01-01');
  assert.deepEqual(loadedEvents, events);
  assert.equal(calendar.elements.calendarStatus.textContent, '');
  assert.equal(failed, false);
});

test('shows an error when calendar events cannot be loaded', async () => {
  const calendar = createCalendarContext(async () => {
    throw new Error('offline');
  });
  calendar.start();

  let failed = false;
  await calendar.calendarOptions.events(
    { startStr: '2026-12-01', endStr: '2027-01-01' },
    () => assert.fail('should not load events'),
    () => { failed = true; },
  );

  assert.equal(failed, true);
  assert.match(calendar.elements.calendarStatus.textContent, /לא הצלחנו לטעון/);
});
