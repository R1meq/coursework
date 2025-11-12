import React, { useState, useEffect } from 'react';
import Navbar from '../../components/Navbar';
import * as doctorsService from '../../services/doctors';

const DoctorHistory = () => {
  const [appointments, setAppointments] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    loadHistory();
  }, []);

  const loadHistory = async () => {
    setLoading(true);
    try {
      const data = await doctorsService.getDoctorHistory();
      setAppointments(data);
    } catch (err) {
      setError('Failed to load history');
    } finally {
      setLoading(false);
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
        <h2>Appointment History</h2>
        <p className="text-muted">Completed appointments</p>

        {error && (
          <div className="alert alert-danger mt-3" role="alert">
            {error}
          </div>
        )}

        {appointments.length === 0 ? (
          <p className="mt-4">You have no appointment history.</p>
        ) : (
          <table className="table table-striped mt-4">
            <thead>
              <tr>
                <th>Patient</th>
                <th>Date & Time</th>
                <th>Status</th>
                <th>Notes</th>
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
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
};

export default DoctorHistory;

