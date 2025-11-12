import React from 'react';
import { Link } from 'react-router-dom';
import Navbar from '../../components/Navbar';

const PatientDashboard = () => {
  return (
    <div>
      <Navbar />
      <div className="container mt-4">
        <h2>Patient Dashboard</h2>
        <p>Welcome to your dashboard!</p>
        <div className="row mt-4">
          <div className="col-md-6">
            <div className="card">
              <div className="card-body">
                <h5 className="card-title">Browse Doctors</h5>
                <p className="card-text">Find and book appointments with doctors.</p>
                <Link to="/patient/doctors" className="btn btn-primary">
                  Browse Doctors
                </Link>
              </div>
            </div>
          </div>
          <div className="col-md-6">
            <div className="card">
              <div className="card-body">
                <h5 className="card-title">My Appointments</h5>
                <p className="card-text">View and manage your appointments.</p>
                <Link to="/patient/appointments" className="btn btn-primary">
                  View Appointments
                </Link>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default PatientDashboard;

