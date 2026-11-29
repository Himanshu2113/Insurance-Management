import React, { useState } from 'react';
import { Link as RouterLink, useNavigate } from 'react-router-dom';
import { Alert, Box, Button, CircularProgress, Link, Paper, TextField, Typography } from '@mui/material';
import client, { parseApiError } from '../api/client';
import { todayIso } from '../utils/format';
import { validateSignUp } from '../utils/validation';

const INITIAL = { fullName: '', email: '', dateOfBirth: '', phone: '', address: '' };

export default function SignUpPage() {
  const navigate = useNavigate();
  const [form, setForm] = useState(INITIAL);
  const [errors, setErrors] = useState({});
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const handleChange = (e) => setForm((f) => ({ ...f, [e.target.name]: e.target.value }));

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    const validation = validateSignUp(form);
    setErrors(validation);
    if (Object.keys(validation).length > 0) return;

    setSubmitting(true);
    try {
      await client.post('/auth/register', {
        fullName: form.fullName.trim(),
        email: form.email.trim(),
        dateOfBirth: form.dateOfBirth,
        phone: form.phone.trim(),
        address: form.address.trim() || null,
      });
      navigate('/login', { replace: true, state: { registered: true } });
    } catch (err) {
      const parsed = parseApiError(err);
      setErrors(parsed.fieldErrors);
      setError(parsed.message);
    } finally {
      setSubmitting(false);
    }
  };

  const field = (name, label, extra = {}) => (
    <TextField
      label={label}
      name={name}
      value={form[name]}
      onChange={handleChange}
      error={Boolean(errors[name])}
      helperText={errors[name]}
      fullWidth
      margin="normal"
      {...extra}
    />
  );

  return (
    <Box sx={{ display: 'flex', justifyContent: 'center', mt: 6, px: 2 }}>
      <Paper sx={{ p: 4, width: '100%', maxWidth: 480 }} component="form" onSubmit={handleSubmit} noValidate>
        <Typography variant="h5" gutterBottom>
          Create your account
        </Typography>
        {error && (
          <Alert severity="error" sx={{ mb: 2 }}>
            {error}
          </Alert>
        )}
        {field('fullName', 'Full name', { autoComplete: 'name' })}
        {field('email', 'Email', { type: 'email', autoComplete: 'username' })}
        {field('dateOfBirth', 'Date of birth', {
          type: 'date',
          slotProps: { inputLabel: { shrink: true }, htmlInput: { max: todayIso() } },
        })}
        {field('phone', 'Phone', { autoComplete: 'tel' })}
        {field('address', 'Address (optional)', { autoComplete: 'street-address' })}
        <Button type="submit" variant="contained" fullWidth size="large" disabled={submitting} sx={{ mt: 2 }}>
          {submitting ? <CircularProgress size={24} aria-label="Creating account" /> : 'Sign up'}
        </Button>
        <Typography variant="body2" sx={{ mt: 2, textAlign: 'center' }}>
          Already registered?{' '}
          <Link component={RouterLink} to="/login">
            Log in
          </Link>
        </Typography>
      </Paper>
    </Box>
  );
}
