import api from './api';

export const bookAppointment = async (appointmentData) => {
  const response = await api.post('/patient/appointments', appointmentData);
  return response.data;
};

export const getPatientAppointments = async () => {
  const response = await api.get('/patient/appointments');
  return response.data;
};

export const cancelAppointment = async (id, reason) => {
  const response = await api.delete(`/patient/appointments/${id}`, {
    params: { reason },
  });
  return response.data;
};

export const getAvailableSlots = async (doctorId, date) => {
  const response = await api.get(`/patient/doctors/${doctorId}/available-slots`, {
    params: { date },
  });
  return response.data;
};

