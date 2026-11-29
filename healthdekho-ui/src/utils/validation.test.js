import { validateSignUp } from './validation';

const valid = {
  fullName: 'Aarav Sharma',
  email: 'aarav@example.com',
  address: 'Delhi',
  dateOfBirth: '1990-04-15',
  phone: '9876501001',
};

test('accepts a valid sign-up form', () => {
  expect(validateSignUp(valid)).toEqual({});
});

test('reports every mandatory field when empty', () => {
  const errors = validateSignUp({ fullName: '', email: '', dateOfBirth: '', phone: '', address: '' });
  expect(Object.keys(errors).sort()).toEqual(['dateOfBirth', 'email', 'fullName', 'phone']);
});

test('rejects bad emails, bad phones and future dates of birth', () => {
  const errors = validateSignUp({
    ...valid,
    email: 'not-an-email',
    phone: '123',
    dateOfBirth: '2999-01-01',
  });
  expect(errors.email).toMatch(/valid email/);
  expect(errors.phone).toMatch(/valid phone/);
  expect(errors.dateOfBirth).toMatch(/past/);
});

test('rejects an address longer than 250 characters', () => {
  expect(validateSignUp({ ...valid, address: 'x'.repeat(251) }).address).toMatch(/at most 250/);
});
