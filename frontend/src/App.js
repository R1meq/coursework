import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import PrivateRoute from './components/PrivateRoute';

// Public pages
import Login from './pages/Login';
import Register from './pages/Register';

// Patient pages
import PatientDashboard from './pages/patient/PatientDashboard';
import BrowseDoctors from './pages/patient/BrowseDoctors';
import BookAppointment from './pages/patient/BookAppointment';
import MyAppointments from './pages/patient/MyAppointments';

// Doctor pages
import DoctorDashboard from './pages/doctor/DoctorDashboard';
import DoctorSchedule from './pages/doctor/DoctorSchedule';
import DoctorHistory from './pages/doctor/DoctorHistory';

// Admin pages
import AdminDashboard from './pages/admin/AdminDashboard';
import ManageDoctors from './pages/admin/ManageDoctors';
import ManagePatients from './pages/admin/ManagePatients';
import ManageSpecializations from './pages/admin/ManageSpecializations';
import Reports from './pages/admin/Reports';

function App() {
  return (
    <AuthProvider>
      <Router>
        <Routes>
          {/* Public routes */}
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          
          {/* Patient routes */}
          <Route
            path="/patient/dashboard"
            element={
              <PrivateRoute role="PATIENT">
                <PatientDashboard />
              </PrivateRoute>
            }
          />
          <Route
            path="/patient/doctors"
            element={
              <PrivateRoute role="PATIENT">
                <BrowseDoctors />
              </PrivateRoute>
            }
          />
          <Route
            path="/patient/appointments/book"
            element={
              <PrivateRoute role="PATIENT">
                <BookAppointment />
              </PrivateRoute>
            }
          />
          <Route
            path="/patient/appointments"
            element={
              <PrivateRoute role="PATIENT">
                <MyAppointments />
              </PrivateRoute>
            }
          />
          
          {/* Doctor routes */}
          <Route
            path="/doctor/dashboard"
            element={
              <PrivateRoute role="DOCTOR">
                <DoctorDashboard />
              </PrivateRoute>
            }
          />
          <Route
            path="/doctor/schedule"
            element={
              <PrivateRoute role="DOCTOR">
                <DoctorSchedule />
              </PrivateRoute>
            }
          />
          <Route
            path="/doctor/history"
            element={
              <PrivateRoute role="DOCTOR">
                <DoctorHistory />
              </PrivateRoute>
            }
          />
          
          {/* Admin routes */}
          <Route
            path="/admin/dashboard"
            element={
              <PrivateRoute role="ADMINISTRATOR">
                <AdminDashboard />
              </PrivateRoute>
            }
          />
          <Route
            path="/admin/doctors"
            element={
              <PrivateRoute role="ADMINISTRATOR">
                <ManageDoctors />
              </PrivateRoute>
            }
          />
          <Route
            path="/admin/patients"
            element={
              <PrivateRoute role="ADMINISTRATOR">
                <ManagePatients />
              </PrivateRoute>
            }
          />
          <Route
            path="/admin/specializations"
            element={
              <PrivateRoute role="ADMINISTRATOR">
                <ManageSpecializations />
              </PrivateRoute>
            }
          />
          <Route
            path="/admin/reports"
            element={
              <PrivateRoute role="ADMINISTRATOR">
                <Reports />
              </PrivateRoute>
            }
          />
          
          {/* Default redirect */}
          <Route path="/" element={<Navigate to="/login" replace />} />
        </Routes>
      </Router>
    </AuthProvider>
  );
}

export default App;

