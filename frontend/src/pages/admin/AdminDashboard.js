import React from 'react';
import { Link } from 'react-router-dom';
import Navbar from '../../components/Navbar';

const AdminDashboard = () => {
  return (
    <div>
      <Navbar />
      <div className="container mt-4">
        <h2>Admin Dashboard</h2>
        <p>Welcome to the administration panel!</p>
        <div className="row mt-4">
          <div className="col-md-6 mb-3">
            <div className="card">
              <div className="card-body">
                <h5 className="card-title">Manage Doctors</h5>
                <p className="card-text">Add, edit, or remove doctors from the system.</p>
                <Link to="/admin/doctors" className="btn btn-primary">
                  Manage Doctors
                </Link>
              </div>
            </div>
          </div>
          <div className="col-md-6 mb-3">
            <div className="card">
              <div className="card-body">
                <h5 className="card-title">Manage Patients</h5>
                <p className="card-text">View and manage patient accounts.</p>
                <Link to="/admin/patients" className="btn btn-primary">
                  Manage Patients
                </Link>
              </div>
            </div>
          </div>
          <div className="col-md-6 mb-3">
            <div className="card">
              <div className="card-body">
                <h5 className="card-title">Manage Specializations</h5>
                <p className="card-text">Add or remove medical specializations.</p>
                <Link to="/admin/specializations" className="btn btn-primary">
                  Manage Specializations
                </Link>
              </div>
            </div>
          </div>
          <div className="col-md-6 mb-3">
            <div className="card">
              <div className="card-body">
                <h5 className="card-title">Reports</h5>
                <p className="card-text">Generate and view system reports.</p>
                <Link to="/admin/reports" className="btn btn-primary">
                  View Reports
                </Link>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default AdminDashboard;

