import React, { useState, useEffect } from 'react';
import Navbar from '../../components/Navbar';
import * as adminService from '../../services/admin';

const ManageSpecializations = () => {
  const [specializations, setSpecializations] = useState([]);
  const [loading, setLoading] = useState(false);
  const [showForm, setShowForm] = useState(false);
  const [editingSpec, setEditingSpec] = useState(null);
  const [error, setError] = useState('');
  const [formData, setFormData] = useState({
    name: '',
    description: '',
  });

  useEffect(() => {
    loadSpecializations();
  }, []);

  const loadSpecializations = async () => {
    setLoading(true);
    setError('');
    try {
      const data = await adminService.getAllSpecializations();
      setSpecializations(data);
    } catch (error) {
      if (error.message === 'Network Error' || error.code === 'ERR_NETWORK') {
        setError('Cannot connect to backend. Make sure the backend is running on http://localhost:8080');
      } else if (error.response?.status === 401) {
        setError('Unauthorized. Please login again.');
      } else {
        setError('Failed to load specializations: ' + (error.response?.data?.message || error.message));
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
      if (editingSpec) {
        await adminService.updateSpecialization(editingSpec.id, formData);
      } else {
        await adminService.createSpecialization(formData);
      }
      resetForm();
      setError('');
      loadSpecializations();
    } catch (error) {
      setError('Error saving specialization: ' + (error.response?.data?.message || error.message));
    }
  };

  const handleEdit = (spec) => {
    setEditingSpec(spec);
    setFormData({
      name: spec.name || '',
      description: spec.description || '',
    });
    setShowForm(true);
  };

  const handleDelete = async (id) => {
    if (window.confirm('Are you sure you want to delete this specialization?')) {
      try {
        await adminService.deleteSpecialization(id);
        setError('');
        loadSpecializations();
      } catch (error) {
        setError('Error deleting specialization: ' + (error.response?.data?.message || error.message));
      }
    }
  };

  const resetForm = () => {
    setFormData({
      name: '',
      description: '',
    });
    setEditingSpec(null);
    setShowForm(false);
  };

  return (
    <div>
      <Navbar />
      <div className="container mt-4">
        <div className="d-flex justify-content-between align-items-center mb-4">
          <h2>Manage Specializations</h2>
          <button className="btn btn-primary" onClick={() => {
            setShowForm(!showForm);
            setError('');
            if (showForm) resetForm();
          }}>
            {showForm ? 'Cancel' : 'Add Specialization'}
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
              <h5>{editingSpec ? 'Edit Specialization' : 'Add Specialization'}</h5>
              <form onSubmit={handleSubmit}>
                <div className="mb-3">
                  <label className="form-label">Name *</label>
                  <input
                    type="text"
                    className="form-control"
                    name="name"
                    value={formData.name}
                    onChange={handleInputChange}
                    required
                  />
                </div>
                <div className="mb-3">
                  <label className="form-label">Description</label>
                  <textarea
                    className="form-control"
                    name="description"
                    value={formData.description}
                    onChange={handleInputChange}
                    rows="3"
                  />
                </div>
                <button type="submit" className="btn btn-primary">
                  {editingSpec ? 'Update' : 'Create'}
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
                <th>Description</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {specializations.map(spec => (
                <tr key={spec.id}>
                  <td>{spec.name}</td>
                  <td>{spec.description || '-'}</td>
                  <td>
                    <button
                      className="btn btn-sm btn-primary me-2"
                      onClick={() => handleEdit(spec)}
                    >
                      Edit
                    </button>
                    <button
                      className="btn btn-sm btn-danger"
                      onClick={() => handleDelete(spec.id)}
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

export default ManageSpecializations;

