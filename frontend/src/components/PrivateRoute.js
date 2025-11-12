import React from 'react';
import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const PrivateRoute = ({ children, role }) => {
  const { isAuthenticated, user, loading } = useAuth();

  if (loading) {
    return (
      <div className="d-flex justify-content-center align-items-center" style={{ height: '100vh' }}>
        <div className="spinner-border" role="status">
          <span className="visually-hidden">Loading...</span>
        </div>
      </div>
    );
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  // Check role (normalize role by removing ROLE_ prefix if present)
  const userRole = user?.role?.replace('ROLE_', '') || user?.role;
  const requiredRole = role?.replace('ROLE_', '') || role;
  
  if (requiredRole && userRole !== requiredRole) {
    // Redirect to appropriate dashboard based on user role
    if (userRole === 'PATIENT') {
      return <Navigate to="/patient/dashboard" replace />;
    } else if (userRole === 'DOCTOR') {
      return <Navigate to="/doctor/dashboard" replace />;
    } else if (userRole === 'ADMINISTRATOR') {
      return <Navigate to="/admin/dashboard" replace />;
    }
    return <Navigate to="/login" replace />;
  }

  return children;
};

export default PrivateRoute;

