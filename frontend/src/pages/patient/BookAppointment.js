import React, { useState, useEffect } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import Navbar from '../../components/Navbar';
import { useAuth } from '../../context/AuthContext';
import * as appointmentService from '../../services/appointments';
import * as doctorsService from '../../services/doctors';

const BookAppointment = () => {
  const [searchParams] = useSearchParams();
  const doctorId = searchParams.get('doctorId');
  const { user } = useAuth();
  const [appointmentDate, setAppointmentDate] = useState('');
  const [appointmentTime, setAppointmentTime] = useState('');
  const [availableSlots, setAvailableSlots] = useState([]);
  const [notes, setNotes] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    if (!doctorId) {
      setError('Doctor not selected. Redirecting...');
      setTimeout(() => navigate('/patient/doctors'), 2000);
      return;
    }
    
    if (doctorId && appointmentDate) {
      const loadSlots = async () => {
        try {
          // Format date as ISO string for the API (without timezone conversion)
          const dateTime = `${appointmentDate}T00:00:00`;
          const slots = await appointmentService.getAvailableSlots(doctorId, dateTime);
          setAvailableSlots(slots || []);
          setError('');
        } catch (error) {
          setError('Failed to load available slots. Please try again.');
          setAvailableSlots([]);
        }
      };
      loadSlots();
    } else {
      setAvailableSlots([]);
      setAppointmentTime('');
    }
  }, [doctorId, appointmentDate, navigate]);


  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      // Format: YYYY-MM-DDTHH:mm:ss
      // Backend controller will override patientId with current user's ID for security
      const appointmentDateTime = `${appointmentDate}T${appointmentTime}:00`;
      await appointmentService.bookAppointment({
        patientId: user?.id || 0, // Backend will override this with current user's ID
        doctorId: parseInt(doctorId),
        appointmentDateTime,
        notes: notes || '',
      });
      navigate('/patient/appointments');
    } catch (err) {
      setError(err.response?.data?.message || err.message || 'Failed to book appointment');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div>
      <Navbar />
      <div className="container mt-4">
        <h2>Book Appointment</h2>

        {error && (
          <div className="alert alert-danger mt-3" role="alert">
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit} className="mt-4">
          <div className="mb-3">
            <label htmlFor="appointmentDate" className="form-label">
              Date *
            </label>
            <input
              type="date"
              className="form-control"
              id="appointmentDate"
              value={appointmentDate}
              onChange={(e) => setAppointmentDate(e.target.value)}
              min={new Date().toISOString().split('T')[0]}
              required
            />
          </div>

          {appointmentDate && (
            <div className="mb-3">
              <label htmlFor="appointmentTime" className="form-label">
                Available Time Slots *
              </label>
              {availableSlots.length > 0 ? (
                <select
                  className="form-select"
                  id="appointmentTime"
                  value={appointmentTime}
                  onChange={(e) => setAppointmentTime(e.target.value)}
                  required
                >
                  <option value="">Select a time slot</option>
                  {availableSlots.map((slot, index) => {
                    // Handle string format from API (ISO date string)
                    let slotDate;
                    if (typeof slot === 'string') {
                      slotDate = new Date(slot);
                    } else {
                      slotDate = slot;
                    }
                    
                    // Extract time in HH:mm format
                    const hours = String(slotDate.getHours()).padStart(2, '0');
                    const minutes = String(slotDate.getMinutes()).padStart(2, '0');
                    const timeValue = `${hours}:${minutes}`;
                    
                    // Check if this slot is in the past (shouldn't happen due to backend filtering, but just in case)
                    const now = new Date();
                    const isPast = slotDate < now;
                    
                    return (
                      <option key={index} value={timeValue} disabled={isPast} style={isPast ? { color: '#999' } : {}}>
                        {timeValue} {isPast ? '(Past)' : ''}
                      </option>
                    );
                  })}
                </select>
              ) : (
                <div className="alert alert-info">
                  No available time slots for this date. Please select another date.
                </div>
              )}
            </div>
          )}

          <div className="mb-3">
            <label htmlFor="notes" className="form-label">
              Notes (Optional)
            </label>
            <textarea
              className="form-control"
              id="notes"
              rows="3"
              value={notes}
              onChange={(e) => setNotes(e.target.value)}
            />
          </div>

          <button
            type="submit"
            className="btn btn-primary"
            disabled={loading || !appointmentDate || !appointmentTime}
          >
            {loading ? 'Booking...' : 'Book Appointment'}
          </button>
        </form>
      </div>
    </div>
  );
};

export default BookAppointment;

