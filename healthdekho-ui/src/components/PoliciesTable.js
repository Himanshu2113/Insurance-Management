import React from 'react';
import { Alert, Paper, Table, TableBody, TableCell, TableContainer, TableHead, TableRow } from '@mui/material';
import { formatDate, formatFrequency, formatMoney, formatTerm } from '../utils/format';

/** Dashboard table of the logged-in customer's registered policies (FR-1 B). */
export default function PoliciesTable({ policies }) {
  if (policies.length === 0) {
    return <Alert severity="info">You have not registered any insurance policy yet.</Alert>;
  }
  return (
    <TableContainer component={Paper}>
      <Table size="small" aria-label="My policies">
        <TableHead>
          <TableRow>
            <TableCell>Policy Identifier</TableCell>
            <TableCell>Policy Name</TableCell>
            <TableCell>Policy Type</TableCell>
            <TableCell>Policy Term</TableCell>
            <TableCell>Start Date</TableCell>
            <TableCell>Maturity Date</TableCell>
            <TableCell>Premium Frequency</TableCell>
            <TableCell align="right">Premium Amount</TableCell>
            <TableCell align="right">Sum Insured</TableCell>
            <TableCell>Policy Status</TableCell>
          </TableRow>
        </TableHead>
        <TableBody>
          {policies.map((p) => (
            <TableRow key={p.policyId} hover>
              <TableCell>{p.policyNumber}</TableCell>
              <TableCell>{p.policyName}</TableCell>
              <TableCell>{p.policyType}</TableCell>
              <TableCell>{formatTerm(p.termMonths)}</TableCell>
              <TableCell>{formatDate(p.startDate)}</TableCell>
              <TableCell>{formatDate(p.maturityDate)}</TableCell>
              <TableCell>{formatFrequency(p.premiumFrequency)}</TableCell>
              <TableCell align="right">{formatMoney(p.premiumAmount)}</TableCell>
              <TableCell align="right">{formatMoney(p.sumInsured)}</TableCell>
              <TableCell>{p.status}</TableCell>
            </TableRow>
          ))}
        </TableBody>
      </Table>
    </TableContainer>
  );
}
