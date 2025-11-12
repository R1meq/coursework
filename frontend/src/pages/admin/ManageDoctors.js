import React, { useState, useEffect } from 'react';
import Navbar from '../../components/Navbar';
import * as adminService from '../../services/admin';
import * as doctorsService from '../../services/doctors';

const ManageDoctors = () => {
  const [doctors, setDoctors] = useState([]);
  const [specializations, setSpecializations] = useState([]);
  const [loading, setLoading] = useState(false);
  const [showForm, setShowForm] = useState(false);
  const [editingDoctor, setEditingDoctor] = useState(null);
  const [error, setError] = useState('');
  const [formData, setFormData] = useState({
    firstName: '',
    lastName: '',
    middleName: '',
    email: '',
    phoneNumber: '',
    password: '',
    experience: '',
    workingHoursStart: '',
    workingHoursEnd: '',
    specializationIds: [],
  });

  useEffect(() => {
    loadDoctors();
    loadSpecializations();
  }, []);

  const loadDoctors = async () => {
    setLoading(true);
    setError('');
    try {
      const data = await adminService.getAllDoctors();
      setDoctors(data);
    } catch (error) {
      if (error.message === 'Network Error' || error.code === 'ERR_NETWORK') {
        setError('Cannot connect to backend. Make sure the backend is running on http://localhost:8081');
      } else if (error.response?.status === 401) {
        setError('Unauthorized. Please login again.');
      } else if (error.response?.status === 403) {
        setError('Forbidden. Your account does not have permission for this action.');
      } else {
        setError('Failed to load doctors: ' + (error.response?.data?.message || error.message));
      }
    } finally {
      setLoading(false);
    }
  };

  const loadSpecializations = async () => {
    try {
      const data = await adminService.getAllSpecializations();
      setSpecializations(data);
    } catch (error) {
      // More detailed error message
      if (error.message === 'Network Error' || error.code === 'ERR_NETWORK') {
        setError('Cannot connect to backend. Make sure the backend is running on http://localhost:8081');
      } else if (error.response?.status === 401) {
        setError('Unauthorized. Please login again.');
      } else if (error.response?.status === 403) {
        setError('Forbidden. Your account does not have permission for this action.');
      } else {
        setError('Failed to load specializations: ' + (error.response?.data?.message || error.message));
      }
    }
  };

  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setFormData({ ...formData, [name]: value });
  };

  const handleSpecializationToggle = (specId) => {
    const specIdNum = parseInt(specId);
    setFormData(prev => {
      const currentIds = prev.specializationIds || [];
      if (currentIds.includes(specIdNum)) {
        // Remove if already selected
        return { ...prev, specializationIds: currentIds.filter(id => id !== specIdNum) };
      } else {
        // Add if not selected
        return { ...prev, specializationIds: [...currentIds, specIdNum] };
      }
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (editingDoctor) {
        await adminService.updateDoctor(editingDoctor.id, formData);
      } else {
        await adminService.createDoctor(formData);
      }
      resetForm();
      loadDoctors();
      setError('');
    } catch (error) {
      setError('Error saving doctor: ' + (error.response?.data?.message || error.message));
    }
  };

  const handleEdit = (doctor) => {
    setEditingDoctor(doctor);
    setFormData({
      firstName: doctor.firstName || '',
      lastName: doctor.lastName || '',
      middleName: doctor.middleName || '',
      email: doctor.email || '',
      phoneNumber: doctor.phoneNumber || '',
      password: '',
      experience: doctor.experience || '',
      workingHoursStart: doctor.workingHoursStart || '',
      workingHoursEnd: doctor.workingHoursEnd || '',
      specializationIds: doctor.specializations?.map(s => s.id) || [],
    });
    setShowForm(true);
  };

  const handleDelete = async (id) => {
    if (window.confirm('Are you sure you want to delete this doctor?')) {
      try {
        await adminService.deleteDoctor(id);
        setError('');
        loadDoctors();
      } catch (error) {
        setError('Error deleting doctor: ' + (error.response?.data?.message || error.message));
      }
    }
  };

  const resetForm = () => {
    setFormData({
      firstName: '',
      lastName: '',
      middleName: '',
      email: '',
      phoneNumber: '',
      password: '',
      experience: '',
      workingHoursStart: '',
      workingHoursEnd: '',
      specializationIds: [],
    });
    setEditingDoctor(null);
    setShowForm(false);
  };

  return (
    <div>
      <Navbar />
      <div className="container mt-4">
        <div className="d-flex justify-content-between align-items-center mb-4">
          <h2>Manage Doctors</h2>
          <button className="btn btn-primary" onClick={() => {
            setShowForm(!showForm);
            setError('');
            if (showForm) resetForm();
          }}>
            {showForm ? 'Cancel' : 'Add Doctor'}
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
              <h5>{editingDoctor ? 'Edit Doctor' : 'Add Doctor'}</h5>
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
                    <label className="form-label">Middle Name</label>
                    <input
                      type="text"
                      className="form-control"
                      name="middleName"
                      value={formData.middleName}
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
                  <label className="form-label">Password {editingDoctor ? '(leave empty to keep current)' : '*'}</label>
                  <input
                    type="password"
                    className="form-control"
                    name="password"
                    value={formData.password}
                    onChange={handleInputChange}
                    required={!editingDoctor}
                  />
                </div>
                <div className="mb-3">
                  <label className="form-label">Experience (years) *</label>
                  <input
                    type="number"
                    className="form-control"
                    name="experience"
                    value={formData.experience}
                    onChange={handleInputChange}
                    min="0"
                    required
                  />
                </div>
                <div className="row">
                  <div className="col-md-6 mb-3">
                    <label className="form-label">Working Hours Start *</label>
                    <input
                      type="time"
                      className="form-control"
                      name="workingHoursStart"
                      value={formData.workingHoursStart}
                      onChange={handleInputChange}
                      required
                    />
                  </div>
                  <div className="col-md-6 mb-3">
                    <label className="form-label">Working Hours End *</label>
                    <input
                      type="time"
                      className="form-control"
                      name="workingHoursEnd"
                      value={formData.workingHoursEnd}
                      onChange={handleInputChange}
                      required
                    />
                  </div>
                </div>
                <div className="mb-3">
                  <label className="form-label">Specializations *</label>
                  <div 
                    className="border rounded p-3" 
                    style={{ 
                      maxHeight: '200px', 
                      overflowY: 'auto',
                      backgroundColor: '#f8f9fa'
                    }}
                  >
                    {specializations.length === 0 ? (
                      <div className="text-muted">No specializations available. Please create specializations first.</div>
                    ) : (
                      <div className="d-flex flex-column gap-2">
                        {specializations.map(spec => (
                          <div key={spec.id} className="form-check">
                            <input
                              className="form-check-input"
                              type="checkbox"
                              id={`spec-${spec.id}`}
                              checked={formData.specializationIds?.includes(spec.id) || false}
                              onChange={() => handleSpecializationToggle(spec.id)}
                            />
                            <label 
                              className="form-check-label" 
                              htmlFor={`spec-${spec.id}`}
                              style={{ cursor: 'pointer' }}
                            >
                              {spec.name}
                            </label>
                          </div>
                        ))}
                      </div>
                    )}
                  </div>
                  {formData.specializationIds && formData.specializationIds.length > 0 && (
                    <small className="form-text text-success mt-2 d-block">
                      {formData.specializationIds.length} specialization{formData.specializationIds.length !== 1 ? 's' : ''} selected
                    </small>
                  )}
                  <small className="form-text text-muted d-block mt-1">
                    Select one or more specializations for this doctor
                  </small>
                </div>
                <button type="submit" className="btn btn-primary">
                  {editingDoctor ? 'Update' : 'Create'}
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
          <table className="table table-striped">
            <thead>
              <tr>
                <th>Name</th>
                <th>Email</th>
                <th>Phone</th>
                <th>Experience</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {doctors.map(doctor => (
                <tr key={doctor.id}>
                  <td>{doctor.firstName} {doctor.lastName}</td>
                  <td>{doctor.email}</td>
                  <td>{doctor.phoneNumber}</td>
                  <td>{doctor.experience} years</td>
                  <td>
                    <button
                      className="btn btn-sm btn-primary me-2"
                      onClick={() => handleEdit(doctor)}
                    >
                      Edit
                    </button>
                    <button
                      className="btn btn-sm btn-danger"
                      onClick={() => handleDelete(doctor.id)}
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

export default ManageDoctors;

