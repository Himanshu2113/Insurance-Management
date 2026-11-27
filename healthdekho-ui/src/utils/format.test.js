import { formatDate, formatFrequency, formatTerm } from './format';

test('formats policy term in years when divisible by 12, otherwise months', () => {
  expect(formatTerm(240)).toBe('20 years');
  expect(formatTerm(12)).toBe('1 year');
  expect(formatTerm(18)).toBe('18 months');
  expect(formatTerm(null)).toBe('-');
});

test('formats premium frequency labels', () => {
  expect(formatFrequency('HALF_YEARLY')).toBe('Half-Yearly');
  expect(formatFrequency('MONTHLY')).toBe('Monthly');
});

test('formats ISO dates without timezone shifting', () => {
  expect(formatDate('2046-11-19')).toBe('19 Nov 2046');
  expect(formatDate(null)).toBe('-');
});
