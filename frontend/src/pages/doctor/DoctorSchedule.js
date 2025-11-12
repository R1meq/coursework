import React, { useState, useEffect } from 'react';
import Navbar from '../../components/Navbar';
import * as doctorsService from '../../services/doctors';

const DoctorSchedule = () => {
  const [appointments, setAppointments] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [confirmingId, setConfirmingId] = useState(null);

  useEffect(() => {
    loadSchedule();
  }, []);

  const loadSchedule = async () => {
    setLoading(true);
    try {
      const data = await doctorsService.getDoctorSchedule();
      setAppointments(data);
    } catch (err) {
      setError('Failed to load schedule');
    } finally {
      setLoading(false);
    }
  };

  const handleConfirm = async (id) => {
    setConfirmingId(id);
    setError('');
    try {
      await doctorsService.confirmAppointment(id);
      loadSchedule();
    } catch (err) {
      setError('Failed to confirm appointment: ' + (err.response?.data?.message || err.message));
    } finally {
      setConfirmingId(null);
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
        <h2>My Schedule</h2>
        <p className="text-muted">Upcoming appointments that need to be completed</p>

        {error && (
          <div className="alert alert-danger mt-3" role="alert">
            {error}
          </div>
        )}

        {appointments.length === 0 ? (
          <div className="alert alert-info mt-4">
            You have no upcoming appointments scheduled.
          </div>
        ) : (
          <table className="table table-striped mt-4">
            <thead>
              <tr>
                <th>Patient</th>
                <th>Date & Time</th>
                <th>Status</th>
                <th>Notes</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {appointments.map((appointment) => (
                <tr key={appointment.id}>
                  <td>{appointment.patientName}</td>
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
                        className="btn btn-sm btn-success"
                        onClick={() => handleConfirm(appointment.id)}
                        disabled={confirmingId === appointment.id}
                      >
                        {confirmingId === appointment.id ? 'Confirming...' : 'Confirm'}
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

export default DoctorSchedule;

