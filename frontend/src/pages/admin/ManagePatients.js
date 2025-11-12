import React, { useState, useEffect } from 'react';
import Navbar from '../../components/Navbar';
import * as adminService from '../../services/admin';

const ManagePatients = () => {
  const [patients, setPatients] = useState([]);
  const [loading, setLoading] = useState(false);
  const [showForm, setShowForm] = useState(false);
  const [editingPatient, setEditingPatient] = useState(null);
  const [error, setError] = useState('');
  const [formData, setFormData] = useState({
    firstName: '',
    lastName: '',
    paternal: '',
    email: '',
    phoneNumber: '',
    password: '',
    dateOfBirth: '',
  });

  useEffect(() => {
    loadPatients();
  }, []);

  const loadPatients = async () => {
    setLoading(true);
    setError('');
    try {
      const data = await adminService.getAllPatients();
      setPatients(data);
    } catch (error) {
      if (error.message === 'Network Error' || error.code === 'ERR_NETWORK') {
        setError('Cannot connect to backend. Make sure the backend is running on http://localhost:8080');
      } else if (error.response?.status === 401) {
        setError('Unauthorized. Please login again.');
      } else {
        setError('Failed to load patients: ' + (error.response?.data?.message || error.message));
      }
    } finally {
      setLoading(false);
    }
  };

  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setFormData({ ...formData, [name]: value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (editingPatient) {
        await adminService.updatePatient(editingPatient.id, formData);
      } else {
        await adminService.createPatient(formData);
      }
      resetForm();
      setError('');
      loadPatients();
    } catch (error) {
      setError('Error saving patient: ' + (error.response?.data?.message || error.message));
    }
  };

  const handleEdit = (patient) => {
    setEditingPatient(patient);
    // Format date for HTML date input (YYYY-MM-DD)
    const dateOfBirth = patient.dateOfBirth 
      ? (patient.dateOfBirth.includes('T') 
          ? patient.dateOfBirth.split('T')[0] 
          : patient.dateOfBirth)
      : '';
    setFormData({
      firstName: patient.firstName || '',
      lastName: patient.lastName || '',
      paternal: patient.middleName || '', // Map middleName to paternal
      email: patient.email || '',
      phoneNumber: patient.phoneNumber || '',
      password: '',
      dateOfBirth: dateOfBirth,
    });
    setShowForm(true);
  };

  const handleDelete = async (id) => {
    if (window.confirm('Are you sure you want to delete this patient?')) {
      try {
        await adminService.deletePatient(id);
        setError('');
        loadPatients();
      } catch (error) {
        setError('Error deleting patient: ' + (error.response?.data?.message || error.message));
      }
    }
  };

  const resetForm = () => {
    setFormData({
      firstName: '',
      lastName: '',
      paternal: '',
      email: '',
      phoneNumber: '',
      password: '',
      dateOfBirth: '',
    });
    setEditingPatient(null);
    setShowForm(false);
  };

  return (
    <div>
      <Navbar />
      <div className="container mt-4">
        <div className="d-flex justify-content-between align-items-center mb-4">
          <h2>Manage Patients</h2>
          <button className="btn btn-primary" onClick={() => {
            setShowForm(!showForm);
            setError('');
            if (showForm) resetForm();
          }}>
            {showForm ? 'Cancel' : 'Add Patient'}
          </button>
        </div>

        {error && (
          <div className="alert alert-danger alert-dismissible fade show" role="alert">
            {error}
            <button type="button" className="btn-close" onClick={() => setError('')}></button>
          </div>
        )}

        {showForm && (
          <div className="card mb-4">
            <div className="card-body">
              <h5>{editingPatient ? 'Edit Patient' : 'Add Patient'}</h5>
              <form onSubmit={handleSubmit}>
                <div className="row">
                  <div className="col-md-4 mb-3">
                    <label className="form-label">First Name *</label>
                    <input
                      type="text"
                      className="form-control"
                      name="firstName"
                      value={formData.firstName}
                      onChange={handleInputChange}
                      required
                    />
                  </div>
                  <div className="col-md-4 mb-3">
                    <label className="form-label">Last Name *</label>
                    <input
                      type="text"
                      className="form-control"
                      name="lastName"
                      value={formData.lastName}
                      onChange={handleInputChange}
                      required
                    />
                  </div>
                  <div className="col-md-4 mb-3">
                    <label className="form-label">Paternal Name (По батькові)</label>
                    <input
                      type="text"
                      className="form-control"
                      name="paternal"
                      value={formData.paternal}
                      onChange={handleInputChange}
                    />
                  </div>
                </div>
                <div className="row">
                  <div className="col-md-6 mb-3">
                    <label className="form-label">Email *</label>
                    <input
                      type="email"
                      className="form-control"
                      name="email"
                      value={formData.email}
                      onChange={handleInputChange}
                      required
                    />
                  </div>
                  <div className="col-md-6 mb-3">
                    <label className="form-label">Phone Number (Ukrainian) *</label>
                    <input
                      type="tel"
                      className="form-control"
                      name="phoneNumber"
                      value={formData.phoneNumber}
                      onChange={handleInputChange}
                      placeholder="+380XXXXXXXXX or 0XXXXXXXXX"
                      pattern="(\+?380|0)[0-9]{9}"
                      required
                    />
                    <small className="form-text text-muted">
                      Format: +380XXXXXXXXX, 380XXXXXXXXX, or 0XXXXXXXXX
                    </small>
                  </div>
                </div>
                <div className="mb-3">
                  <label className="form-label">Password {editingPatient ? '(leave empty to keep current)' : '*'}</label>
                  <input
                    type="password"
                    className="form-control"
                    name="password"
                    value={formData.password}
                    onChange={handleInputChange}
                    required={!editingPatient}
                  />
                </div>
                <div className="mb-3">
                  <label className="form-label">Date of Birth *</label>
                  <input
                    type="date"
                    className="form-control"
                    name="dateOfBirth"
                    value={formData.dateOfBirth}
                    onChange={handleInputChange}
                    max={new Date().toISOString().split('T')[0]}
                    required
                  />
                </div>
                <button type="submit" className="btn btn-primary">
                  {editingPatient ? 'Update' : 'Create'}
                </button>
                <button type="button" className="btn btn-secondary ms-2" onClick={resetForm}>
                  Cancel
                </button>
              </form>
            </div>
          </div>
        )}

        {loading ? (
          <div className="text-center">
            <div className="spinner-border" role="status">
              <span className="visually-hidden">Loading...</span>
            </div>
          </div>
        ) : (
          <table className="table table-striped mt-4">
            <thead>
              <tr>
                <th>Name</th>
                <th>Email</th>
                <th>Phone</th>
                <th>Date of Birth</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {patients.map(patient => (
                <tr key={patient.id}>
                  <td>{patient.firstName} {patient.lastName}</td>
                  <td>{patient.email}</td>
                  <td>{patient.phoneNumber}</td>
                  <td>{patient.dateOfBirth ? new Date(patient.dateOfBirth).toLocaleDateString() : '-'}</td>
                  <td>
                    <button
                      className="btn btn-sm btn-primary me-2"
                      onClick={() => handleEdit(patient)}
                    >
                      Edit
                    </button>
                    <button
                      className="btn btn-sm btn-danger"
                      onClick={() => handleDelete(patient.id)}
                    >
                      Delete
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
};

export default ManagePatients;

