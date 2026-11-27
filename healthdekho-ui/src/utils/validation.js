import { todayIso } from './format';

export function validateSignUp(form) {
  const errors = {};
  if (!form.fullName.trim()) errors.fullName = 'Full name is required';
  if (!form.email.trim()) errors.email = 'Email is required';
  else if (!/^\S+@\S+\.\S+$/.test(form.email.trim())) errors.email = 'Enter a valid email address';
  if (!form.password) errors.password = 'Password is required';
  else if (form.password.length < 8) errors.password = 'Password must be at least 8 characters';
  if (!form.dateOfBirth) errors.dateOfBirth = 'Date of birth is required';
  else if (form.dateOfBirth >= todayIso()) errors.dateOfBirth = 'Date of birth must be in the past';
  if (!form.phone.trim()) errors.phone = 'Phone is required';
  else if (!/^\+?[0-9]{10,15}$/.test(form.phone.trim())) errors.phone = 'Enter a valid phone number (10 to 15 digits)';
  return errors;
}
