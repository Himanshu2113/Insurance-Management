import React, { useState } from 'react';
import {
  Alert,
  Box,
  Button,
  Chip,
  CircularProgress,
  MenuItem,
  Paper,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  TextField,
  Typography,
} from '@mui/material';
import client, { parseApiError } from '../api/client';
import { formatFrequency, formatMoney, formatTerm, todayIso } from '../utils/format';

const SUITABILITY_COLOR = { HIGH: 'success', MEDIUM: 'warning', LOW: 'default' };
const INSURANCE_TYPES = ['TERM', 'HEALTH', 'SAVINGS'];

/** AI-based policy recommendations (FR-2): inputs, generated table, Register button per row. */
export default function RecommendationPanel({ onRegister }) {
  const [form, setForm] = useState({ dateOfBirth: '', insuranceGoals: '', preferredTerm: '', insuranceType: '' });
  const [errors, setErrors] = useState({});
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [result, setResult] = useState(null);

  const handleChange = (e) => setForm((f) => ({ ...f, [e.target.name]: e.target.value }));

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setResult(null);
    if (form.dateOfBirth && form.dateOfBirth > todayIso()) {
      setErrors({ dateOfBirth: 'Date of birth cannot be in the future' });
      return;
    }
    setErrors({});
    setLoading(true);
    try {
      const res = await client.post('/recommendations', {
        dateOfBirth: form.dateOfBirth || null,
        insuranceGoals: form.insuranceGoals.trim() || null,
        preferredTerm: form.preferredTerm.trim() || null,
        insuranceType: form.insuranceType || null,
      });
      setResult(res.data);
    } catch (err) {
      const parsed = parseApiError(err);
      setErrors(parsed.fieldErrors);
      setError(parsed.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <Paper sx={{ p: 3 }}>
      <Box component="form" onSubmit={handleSubmit} noValidate>
        <Stack spacing={2}>
          <Stack direction={{ xs: 'column', md: 'row' }} spacing={2}>
            <TextField
              label="Date of birth (optional)"
              name="dateOfBirth"
              type="date"
              value={form.dateOfBirth}
              onChange={handleChange}
              error={Boolean(errors.dateOfBirth)}
              helperText={errors.dateOfBirth || 'Defaults to the date of birth on your profile'}
              slotProps={{ inputLabel: { shrink: true }, htmlInput: { max: todayIso() } }}
              fullWidth
            />
            <TextField
              label="Preferred policy term (optional)"
              name="preferredTerm"
              value={form.preferredTerm}
              onChange={handleChange}
              error={Boolean(errors.preferredTerm)}
              helperText={errors.preferredTerm || 'e.g. 20 years'}
              fullWidth
            />
            <TextField
              select
              label="Insurance type (optional)"
              name="insuranceType"
              value={form.insuranceType}
              onChange={handleChange}
              error={Boolean(errors.insuranceType)}
              helperText={errors.insuranceType}
              fullWidth
            >
              <MenuItem value="">Any</MenuItem>
              {INSURANCE_TYPES.map((t) => (
                <MenuItem key={t} value={t}>
                  {t}
                </MenuItem>
              ))}
            </TextField>
          </Stack>
          <TextField
            label="Insurance goals and preferences (optional)"
            name="insuranceGoals"
            value={form.insuranceGoals}
            onChange={handleChange}
            error={Boolean(errors.insuranceGoals)}
            helperText={errors.insuranceGoals || 'e.g. Family income protection'}
            multiline
            minRows={2}
            fullWidth
          />
          <Box>
            <Button type="submit" variant="contained" disabled={loading}>
              {loading ? <CircularProgress size={22} aria-label="Generating recommendations" /> : 'Get AI Recommendations'}
            </Button>
          </Box>
        </Stack>
      </Box>

      {error && (
        <Alert severity="error" sx={{ mt: 2 }}>
          {error}
        </Alert>
      )}

      {result && result.recommendations.length === 0 && (
        <Alert severity="info" sx={{ mt: 2 }}>
          {result.message || 'No recommendations were generated.'}
        </Alert>
      )}

      {result && result.recommendations.length > 0 && (
        <Box sx={{ mt: 3 }}>
          <Typography variant="subtitle1" gutterBottom>
            Recommended for you (age {result.calculatedAge})
          </Typography>
          <TableContainer>
            <Table size="small" aria-label="AI recommendations">
              <TableHead>
                <TableRow>
                  <TableCell>Product Code</TableCell>
                  <TableCell>Policy Name</TableCell>
                  <TableCell>Policy Type</TableCell>
                  <TableCell>Policy Term</TableCell>
                  <TableCell align="right">Sum Insured</TableCell>
                  <TableCell>Premium Frequency</TableCell>
                  <TableCell align="right">Premium Amount</TableCell>
                  <TableCell>Recommendation Reason</TableCell>
                  <TableCell>Suitability</TableCell>
                  <TableCell>Action</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {result.recommendations.map((r) => (
                  <TableRow key={r.recommendationItemId} hover>
                    <TableCell>{r.productCode}</TableCell>
                    <TableCell>{r.policyName}</TableCell>
                    <TableCell>{r.policyType}</TableCell>
                    <TableCell>{formatTerm(r.termMonths)}</TableCell>
                    <TableCell align="right">{formatMoney(r.sumInsured)}</TableCell>
                    <TableCell>{formatFrequency(r.premiumFrequency)}</TableCell>
                    <TableCell align="right">{formatMoney(r.premiumAmount)}</TableCell>
                    <TableCell sx={{ minWidth: 220 }}>{r.recommendationReason}</TableCell>
                    <TableCell>
                      <Chip size="small" label={r.suitability} color={SUITABILITY_COLOR[r.suitability] || 'default'} />
                    </TableCell>
                    <TableCell>
                      <Button
                        size="small"
                        variant="contained"
                        onClick={() => onRegister(r, r.recommendationItemId)}
                        aria-label={`Register ${r.policyName}`}
                      >
                        Register
                      </Button>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </TableContainer>
        </Box>
      )}
    </Paper>
  );
}
