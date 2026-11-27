import { validateSignUp } from './validation';

const valid = {
  fullName: 'Aarav Sharma',
  email: 'aarav@example.com',
  password: 'Password@123',
  dateOfBirth: '1990-04-15',
  phone: '9876501001',
};

test('accepts a valid sign-up form', () => {
  expect(validateSignUp(valid)).toEqual({});
});

test('reports every mandatory field when empty', () => {
  const errors = validateSignUp({ fullName: '', email: '', password: '', dateOfBirth: '', phone: '' });
  expect(Object.keys(errors).sort()).toEqual(['dateOfBirth', 'email', 'fullName', 'password', 'phone']);
});

test('rejects short passwords, bad emails, bad phones and future dates of birth', () => {
  const errors = validateSignUp({
    ...valid,
    password: 'short',
    email: 'not-an-email',
    phone: '123',
    dateOfBirth: '2999-01-01',
  });
  expect(errors.password).toMatch(/at least 8/);
  expect(errors.email).toMatch(/valid email/);
  expect(errors.phone).toMatch(/valid phone/);
  expect(errors.dateOfBirth).toMatch(/past/);
});
