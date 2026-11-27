import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Alert, Box, CircularProgress, Stack, Typography } from '@mui/material';
import client, { parseApiError } from '../api/client';
import { useAuth } from '../auth/AuthContext';
import PoliciesTable from '../components/PoliciesTable';
import AvailableProductsTable from '../components/AvailableProductsTable';
import RecommendationPanel from '../components/RecommendationPanel';

export default function DashboardPage() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [policies, setPolicies] = useState([]);
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    Promise.all([client.get('/policies'), client.get('/products/available')])
      .then(([policyRes, productRes]) => {
        if (!active) return;
        setPolicies(policyRes.data);
        setProducts(productRes.data);
      })
      .catch((err) => active && setError(parseApiError(err).message))
      .finally(() => active && setLoading(false));
    return () => {
      active = false;
    };
  }, []);

  const goToRegistration = (product, recommendationItemId) => {
    const params = new URLSearchParams({ productId: String(product.productId) });
    if (recommendationItemId) params.set('recommendationItemId', String(recommendationItemId));
    navigate(`/register-policy?${params.toString()}`);
  };

  return (
    <Stack spacing={4}>
      <Typography variant="h4">Welcome, {user?.fullName}</Typography>

      {error && <Alert severity="error">{error}</Alert>}

      {loading ? (
        <Box sx={{ display: 'flex', justifyContent: 'center', py: 6 }}>
          <CircularProgress aria-label="Loading dashboard" />
        </Box>
      ) : (
        <>
          <Box component="section">
            <Typography variant="h6" gutterBottom>
              My Insurance Policies
            </Typography>
            <PoliciesTable policies={policies} />
          </Box>

          <Box component="section">
            <Typography variant="h6" gutterBottom>
              Available Insurance Policies
            </Typography>
            <AvailableProductsTable products={products} onRegister={goToRegistration} />
          </Box>
        </>
      )}

      <Box component="section">
        <Typography variant="h6" gutterBottom>
          AI Insurance Recommendations
        </Typography>
        <RecommendationPanel onRegister={goToRegistration} />
      </Box>
    </Stack>
  );
}
