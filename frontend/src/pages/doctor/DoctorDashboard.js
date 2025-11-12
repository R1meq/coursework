import React from 'react';
import { Link } from 'react-router-dom';
import Navbar from '../../components/Navbar';

const DoctorDashboard = () => {
  return (
    <div>
      <Navbar />
      <div className="container mt-4">
        <h2>Doctor Dashboard</h2>
        <p>Welcome to your dashboard!</p>
        <div className="row mt-4">
          <div className="col-md-6">
            <div className="card">
              <div className="card-body">
                <h5 className="card-title">Schedule</h5>
                <p className="card-text">View your schedule and appointments.</p>
                <Link to="/doctor/schedule" className="btn btn-primary">
                  View Schedule
                </Link>
              </div>
            </div>
          </div>
          <div className="col-md-6">
            <div className="card">
              <div className="card-body">
                <h5 className="card-title">History</h5>
                <p className="card-text">View your appointment history.</p>
                <Link to="/doctor/history" className="btn btn-primary">
                  View History
                </Link>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default DoctorDashboard;

