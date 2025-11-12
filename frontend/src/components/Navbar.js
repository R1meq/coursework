import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const Navbar = () => {
  const { user, logout, isAuthenticated } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  if (!isAuthenticated) {
    return null;
  }

  const getNavLinks = () => {
    if (user?.role === 'PATIENT') {
      return (
        <>
          <li className="nav-item">
            <Link className="nav-link" to="/patient/dashboard">Dashboard</Link>
          </li>
          <li className="nav-item">
            <Link className="nav-link" to="/patient/doctors">Browse Doctors</Link>
          </li>
          <li className="nav-item">
            <Link className="nav-link" to="/patient/appointments">My Appointments</Link>
          </li>
        </>
      );
    } else if (user?.role === 'DOCTOR') {
      return (
        <>
          <li className="nav-item">
            <Link className="nav-link" to="/doctor/dashboard">Dashboard</Link>
          </li>
          <li className="nav-item">
            <Link className="nav-link" to="/doctor/schedule">Schedule</Link>
          </li>
          <li className="nav-item">
            <Link className="nav-link" to="/doctor/history">History</Link>
          </li>
        </>
      );
    } else if (user?.role === 'ADMINISTRATOR') {
      return (
        <>
          <li className="nav-item">
            <Link className="nav-link" to="/admin/dashboard">Dashboard</Link>
          </li>
          <li className="nav-item">
            <Link className="nav-link" to="/admin/doctors">Manage Doctors</Link>
          </li>
          <li className="nav-item">
            <Link className="nav-link" to="/admin/patients">Manage Patients</Link>
          </li>
          <li className="nav-item">
            <Link className="nav-link" to="/admin/specializations">Specializations</Link>
          </li>
          <li className="nav-item">
            <Link className="nav-link" to="/admin/reports">Reports</Link>
          </li>
        </>
      );
    }
    return null;
  };

  return (
    <nav className="navbar navbar-expand-lg navbar-dark bg-primary">
      <div className="container-fluid">
        <Link className="navbar-brand" to="/">
          Doctor Appointment System
        </Link>
        <button
          className="navbar-toggler"
          type="button"
          data-bs-toggle="collapse"
          data-bs-target="#navbarNav"
        >
          <span className="navbar-toggler-icon"></span>
        </button>
        <div className="collapse navbar-collapse" id="navbarNav">
          <ul className="navbar-nav me-auto">
            {getNavLinks()}
          </ul>
          <ul className="navbar-nav">
            <li className="nav-item dropdown">
              <button
                className="nav-link dropdown-toggle btn btn-link text-white border-0 p-0"
                type="button"
                id="navbarDropdown"
                data-bs-toggle="dropdown"
                aria-expanded="false"
                style={{ textDecoration: 'none' }}
              >
                {user?.fullName || user?.email}
              </button>
              <ul className="dropdown-menu dropdown-menu-end">
                <li>
                  <button className="dropdown-item" onClick={handleLogout}>
                    Logout
                  </button>
                </li>
              </ul>
            </li>
          </ul>
        </div>
      </div>
    </nav>
  );
};

export default Navbar;

