import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import Navbar from '../../components/Navbar';
import * as doctorsService from '../../services/doctors';

const BrowseDoctors = () => {
  const [specializations, setSpecializations] = useState([]);
  const [selectedSpecialization, setSelectedSpecialization] = useState(null);
  const [doctors, setDoctors] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    loadSpecializations();
  }, []);

  const loadSpecializations = async () => {
    setError('');
    try {
      const data = await doctorsService.getAllSpecializations();
      setSpecializations(data);
    } catch (error) {
      setError('Failed to load specializations. Please refresh the page.');
    }
  };

  const handleSpecializationClick = async (specId) => {
    setLoading(true);
    setError('');
    try {
      const data = await doctorsService.getDoctorsBySpecialization(specId);
      setDoctors(data);
      setSelectedSpecialization(specId);
    } catch (error) {
      setError('Failed to load doctors. Please try again.');
      setDoctors([]);
    } finally {
      setLoading(false);
    }
  };

  const handleBookAppointment = (doctorId) => {
    navigate(`/patient/appointments/book?doctorId=${doctorId}`);
  };

  return (
    <div>
      <Navbar />
      <div className="container mt-4">
        <h2>Browse Doctors</h2>

        {error && (
          <div className="alert alert-danger alert-dismissible fade show mt-3" role="alert">
            {error}
            <button type="button" className="btn-close" onClick={() => setError('')}></button>
          </div>
        )}

        <div className="row mt-4">
          <div className="col-md-4">
            <h4>Specializations</h4>
            <div className="list-group">
              {specializations.map((spec) => (
                <button
                  key={spec.id}
                  className={`list-group-item list-group-item-action ${
                    selectedSpecialization === spec.id ? 'active' : ''
                  }`}
                  onClick={() => handleSpecializationClick(spec.id)}
                >
                  {spec.name}
                </button>
              ))}
            </div>
          </div>

          <div className="col-md-8">
            <h4>Doctors</h4>
            {loading ? (
              <div className="text-center">
                <div className="spinner-border" role="status">
                  <span className="visually-hidden">Loading...</span>
                </div>
              </div>
            ) : selectedSpecialization && doctors.length === 0 ? (
              <p className="text-muted">No doctors found for this specialization.</p>
            ) : doctors.length > 0 ? (
              <div className="row">
                {doctors.map((doctor) => (
                  <div key={doctor.id} className="col-md-6 mb-3">
                    <div className="card">
                      <div className="card-body">
                        <h5 className="card-title">{doctor.fullName}</h5>
                        <p className="card-text">
                          <strong>Email:</strong> {doctor.email}<br />
                          <strong>Phone:</strong> {doctor.phoneNumber}<br />
                          <strong>License:</strong> {doctor.licenseNumber}<br />
                          <strong>Experience:</strong> {doctor.experience} years<br />
                          <strong>Working Hours:</strong> {doctor.workingHoursStart ? 
                          (typeof doctor.workingHoursStart === 'string' 
                            ? (doctor.workingHoursStart.length >= 5 ? doctor.workingHoursStart.substring(0, 5) : doctor.workingHoursStart)
                            : String(doctor.workingHoursStart).substring(0, 5)) 
                          : 'N/A'} - {doctor.workingHoursEnd ? 
                          (typeof doctor.workingHoursEnd === 'string' 
                            ? (doctor.workingHoursEnd.length >= 5 ? doctor.workingHoursEnd.substring(0, 5) : doctor.workingHoursEnd)
                            : String(doctor.workingHoursEnd).substring(0, 5)) 
                          : 'N/A'}
                        </p>
                        {doctor.specializations && doctor.specializations.length > 0 && (
                          <p>
                            <strong>Specializations:</strong>{' '}
                            {doctor.specializations.join(', ')}
                          </p>
                        )}
                        <button
                          className="btn btn-primary"
                          onClick={() => handleBookAppointment(doctor.id)}
                        >
                          Book Appointment
                        </button>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <p>Select a specialization to view doctors.</p>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default BrowseDoctors;

