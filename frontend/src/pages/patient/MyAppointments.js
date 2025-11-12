import React, { useState, useEffect } from 'react';
import Navbar from '../../components/Navbar';
import * as appointmentService from '../../services/appointments';

const MyAppointments = () => {
  const [appointments, setAppointments] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    loadAppointments();
  }, []);

  const loadAppointments = async () => {
    setLoading(true);
    try {
      const data = await appointmentService.getPatientAppointments();
      setAppointments(data);
    } catch (err) {
      setError('Failed to load appointments');
    } finally {
      setLoading(false);
    }
  };

  const handleCancel = async (id) => {
    if (window.confirm('Are you sure you want to cancel this appointment?')) {
      setError('');
      try {
        await appointmentService.cancelAppointment(id, 'Cancelled by patient');
        loadAppointments();
      } catch (err) {
        setError('Failed to cancel appointment: ' + (err.response?.data?.message || err.message));
      }
    }
  };

  if (loading) {
    return (
      <div>
        <Navbar />
        <div className="container mt-4">
          <div className="text-center">
            <div className="spinner-border" role="status">
              <span className="visually-hidden">Loading...</span>
            </div>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div>
      <Navbar />
      <div className="container mt-4">
        <h2>My Appointments</h2>

        {error && (
          <div className="alert alert-danger mt-3" role="alert">
            {error}
          </div>
        )}

        {appointments.length === 0 ? (
          <p className="mt-4">You have no appointments.</p>
        ) : (
          <table className="table table-striped mt-4">
            <thead>
              <tr>
                <th>Doctor</th>
                <th>Date & Time</th>
                <th>Status</th>
                <th>Notes</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {appointments.map((appointment) => (
                <tr key={appointment.id}>
                  <td>{appointment.doctorName}</td>
                  <td>
                    {new Date(appointment.appointmentDateTime).toLocaleString()}
                  </td>
                  <td>
                    <span
                      className={`badge ${
                        appointment.status === 'SCHEDULED'
                          ? 'bg-primary'
                          : appointment.status === 'COMPLETED'
                          ? 'bg-success'
                          : 'bg-danger'
                      }`}
                    >
                      {appointment.status}
                    </span>
                  </td>
                  <td>{appointment.notes || '-'}</td>
                  <td>
                    {appointment.status === 'SCHEDULED' && (
                      <button
                        className="btn btn-sm btn-danger"
                        onClick={() => handleCancel(appointment.id)}
                      >
                        Cancel
                      </button>
                    )}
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

export default MyAppointments;

