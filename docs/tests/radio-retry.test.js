const test = require('node:test');
const assert = require('node:assert/strict');
const { createBrowserContext, loadScript } = require('./helpers/load-script');

test('continuous radio retries when online and not paused', () => {
  const context = createBrowserContext();
  loadScript(context, 'js/radio.js');

  assert.equal(context.shouldRetryRadio(true, false, 1_000, null), true);
});

test('continuous radio waits between retries', () => {
  const context = createBrowserContext();
  loadScript(context, 'js/radio.js');

  assert.equal(context.shouldRetryRadio(true, false, 14_999, 5_000), false);
  assert.equal(context.shouldRetryRadio(true, false, 15_000, 5_000), true);
});

test('continuous radio does not retry offline or while paused', () => {
  const context = createBrowserContext();
  loadScript(context, 'js/radio.js');

  assert.equal(context.shouldRetryRadio(false, false, 10_000, null), false);
  assert.equal(context.shouldRetryRadio(true, true, 10_000, null), false);
});
