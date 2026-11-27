import React, { useEffect, useState } from 'react';
import { Link as RouterLink, useNavigate, useSearchParams } from 'react-router-dom';
import { Alert, Box, Button, CircularProgress, Paper, Stack, TextField, Typography } from '@mui/material';
import client, { parseApiError } from '../api/client';
import { formatDate, formatFrequency, formatMoney, formatTerm, todayIso } from '../utils/format';

/** Policy registration (FR-3): values are pre-populated and calculated by the backend. */
export default function PolicyRegistrationPage() {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const productId = searchParams.get('productId');
  const recommendationItemId = searchParams.get('recommendationItemId');

  const [startDate, setStartDate] = useState(todayIso());
  const [preview, setPreview] = useState(null);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState('');
  const [submitError, setSubmitError] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [confirmation, setConfirmation] = useState(null);

  let dateError = '';
  if (!startDate) dateError = 'Policy start date is required';
  else if (startDate < todayIso()) dateError = 'Policy start date cannot be in the past';

  useEffect(() => {
    if (!productId) {
      setLoading(false);
      setLoadError('No insurance product was selected. Please choose a product from your dashboard.');
      return undefined;
    }
    if (dateError) {
      return undefined; // keep the form visible so the date can be corrected
    }
    let active = true;
    setLoading(true);
    setLoadError('');
    client
      .get('/policies/preview', { params: { productId, startDate } })
      .then((res) => active && setPreview(res.data))
      .catch((err) => {
        if (!active) return;
        setPreview(null);
        setLoadError(parseApiError(err).message);
      })
      .finally(() => active && setLoading(false));
    return () => {
      active = false;
    };
  }, [productId, startDate, dateError]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitError('');
    setSubmitting(true);
    try {
      const res = await client.post('/policies', {
        productId: Number(productId),
        startDate,
        recommendationItemId: recommendationItemId ? Number(recommendationItemId) : null,
      });
      setConfirmation(res.data);
    } catch (err) {
      setSubmitError(parseApiError(err).message);
    } finally {
      setSubmitting(false);
    }
  };

  if (confirmation) {
    return (
      <Paper sx={{ p: 4, maxWidth: 600 }}>
        <Alert severity="success" sx={{ mb: 2 }}>
          {confirmation.message}
        </Alert>
        <Typography variant="h6">Policy Identifier: {confirmation.policyNumber}</Typography>
        <Typography sx={{ mt: 1 }}>{confirmation.policyName}</Typography>
        <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>
          {formatDate(confirmation.startDate)} to {formatDate(confirmation.maturityDate)} · {confirmation.installmentCount}{' '}
          premium installments · Total premium payable {formatMoney(confirmation.totalPremiumPayable)}
        </Typography>
        <Button variant="contained" sx={{ mt: 3 }} onClick={() => navigate('/dashboard')}>
          Back to dashboard
        </Button>
      </Paper>
    );
  }

  const readOnly = (label, value) => (
    <TextField label={label} value={value ?? ''} fullWidth slotProps={{ input: { readOnly: true } }} />
  );

  return (
    <Paper sx={{ p: 4, maxWidth: 800 }}>
      <Typography variant="h5" gutterBottom>
        Insurance Policy Registration
      </Typography>

      {loadError && (
        <Alert severity="error" sx={{ mb: 2 }}>
          {loadError}
        </Alert>
      )}

      {loading && (
        <Box sx={{ display: 'flex', justifyContent: 'center', py: 4 }}>
          <CircularProgress aria-label="Loading registration details" />
        </Box>
      )}

      {!loading && preview && (
        <Box component="form" onSubmit={handleSubmit} noValidate>
          <Stack spacing={2}>
            {submitError && <Alert severity="error">{submitError}</Alert>}

            <Typography variant="subtitle2">Customer</Typography>
            <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', md: '1fr 1fr' }, gap: 2 }}>
              {readOnly('Customer Name', preview.customerName)}
              {readOnly('Date of Birth', formatDate(preview.dateOfBirth))}
              {readOnly('Contact Information', `${preview.phone} · ${preview.email}`)}
            </Box>

            <Typography variant="subtitle2">Policy</Typography>
            <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', md: '1fr 1fr' }, gap: 2 }}>
              {readOnly('Policy Type', preview.policyType)}
              {readOnly('Policy Name', preview.policyName)}
              {readOnly('Policy Term', formatTerm(preview.termMonths))}
              <TextField
                label="Policy Start Date"
                type="date"
                value={startDate}
                onChange={(e) => setStartDate(e.target.value)}
                error={Boolean(dateError)}
                helperText={dateError}
                slotProps={{ inputLabel: { shrink: true }, htmlInput: { min: todayIso() } }}
                fullWidth
              />
              {readOnly('Policy Maturity Date', formatDate(preview.maturityDate))}
              {readOnly('Premium Payment Frequency', formatFrequency(preview.premiumFrequency))}
              {readOnly('Premium Amount', formatMoney(preview.premiumAmount))}
              {readOnly('Sum Insured', formatMoney(preview.sumInsured))}
              {readOnly('Number of Installments', preview.installmentCount)}
              {readOnly('Total Premium Payable', formatMoney(preview.totalPremiumPayable))}
            </Box>

            <Stack direction="row" spacing={2}>
              <Button type="submit" variant="contained" disabled={submitting || Boolean(dateError)}>
                {submitting ? <CircularProgress size={22} aria-label="Registering policy" /> : 'Register Policy'}
              </Button>
              <Button component={RouterLink} to="/dashboard" disabled={submitting}>
                Cancel
              </Button>
            </Stack>
          </Stack>
        </Box>
      )}

      {!loading && !preview && (
        <Button component={RouterLink} to="/dashboard" sx={{ mt: 1 }}>
          Back to dashboard
        </Button>
      )}
    </Paper>
  );
}
