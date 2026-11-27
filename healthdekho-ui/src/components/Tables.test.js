import React from 'react';
import { render, screen, fireEvent } from '@testing-library/react';
import PoliciesTable from './PoliciesTable';
import AvailableProductsTable from './AvailableProductsTable';

test('shows an empty-state message when the customer has no policies', () => {
  render(<PoliciesTable policies={[]} />);
  expect(screen.getByText(/not registered any insurance policy/i)).toBeInTheDocument();
});

test('lists registered policies with their identifiers', () => {
  render(
    <PoliciesTable
      policies={[
        {
          policyId: 1,
          policyNumber: 'HDP-2026-0001',
          policyName: 'HealthDekho Secure Term',
          policyType: 'TERM',
          termMonths: 240,
          startDate: '2026-11-20',
          maturityDate: '2046-11-19',
          premiumFrequency: 'MONTHLY',
          premiumAmount: 1250,
          sumInsured: 5000000,
          status: 'ACTIVE',
        },
      ]}
    />
  );
  expect(screen.getByText('HDP-2026-0001')).toBeInTheDocument();
  expect(screen.getByText('20 years')).toBeInTheDocument();
  expect(screen.getByText('ACTIVE')).toBeInTheDocument();
});

test('renders a Register button per available product and reports the selection', () => {
  const onRegister = jest.fn();
  const products = [
    { productId: 202, productCode: 'HD-HEALTH-001', policyName: 'Family Health', policyType: 'HEALTH', termMonths: 12, sumInsured: 1000000, premiumFrequency: 'YEARLY', premiumAmount: 18000 },
    { productId: 203, productCode: 'HD-SAV-001', policyName: 'Smart Savings', policyType: 'SAVINGS', termMonths: 120, sumInsured: 1500000, premiumFrequency: 'QUARTERLY', premiumAmount: 7500 },
  ];
  render(<AvailableProductsTable products={products} onRegister={onRegister} />);

  const buttons = screen.getAllByRole('button', { name: /register/i });
  expect(buttons).toHaveLength(2);
  fireEvent.click(buttons[1]);
  expect(onRegister).toHaveBeenCalledWith(products[1]);
});
