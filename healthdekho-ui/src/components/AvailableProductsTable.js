import React from 'react';
import { Alert, Button, Paper, Table, TableBody, TableCell, TableContainer, TableHead, TableRow } from '@mui/material';
import { formatFrequency, formatMoney, formatTerm } from '../utils/format';

/** Active products the customer has not registered yet, each with a Register button (FR-1 C). */
export default function AvailableProductsTable({ products, onRegister }) {
  if (products.length === 0) {
    return <Alert severity="info">There are no further insurance products available for you.</Alert>;
  }
  return (
    <TableContainer component={Paper}>
      <Table size="small" aria-label="Available insurance policies">
        <TableHead>
          <TableRow>
            <TableCell>Product Code</TableCell>
            <TableCell>Policy Name</TableCell>
            <TableCell>Policy Type</TableCell>
            <TableCell>Policy Term</TableCell>
            <TableCell align="right">Sum Insured</TableCell>
            <TableCell>Premium Frequency</TableCell>
            <TableCell align="right">Premium Amount</TableCell>
            <TableCell>Action</TableCell>
          </TableRow>
        </TableHead>
        <TableBody>
          {products.map((p) => (
            <TableRow key={p.productId} hover>
              <TableCell>{p.productCode}</TableCell>
              <TableCell>{p.policyName}</TableCell>
              <TableCell>{p.policyType}</TableCell>
              <TableCell>{formatTerm(p.termMonths)}</TableCell>
              <TableCell align="right">{formatMoney(p.sumInsured)}</TableCell>
              <TableCell>{formatFrequency(p.premiumFrequency)}</TableCell>
              <TableCell align="right">{formatMoney(p.premiumAmount)}</TableCell>
              <TableCell>
                <Button size="small" variant="contained" onClick={() => onRegister(p)} aria-label={`Register ${p.policyName}`}>
                  Register
                </Button>
              </TableCell>
            </TableRow>
          ))}
        </TableBody>
      </Table>
    </TableContainer>
  );
}
