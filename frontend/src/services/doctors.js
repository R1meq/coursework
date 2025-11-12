import api from './api';

export const getAllSpecializations = async () => {
  const response = await api.get('/specializations');
  return response.data;
};

export const getDoctorsBySpecialization = async (specializationId) => {
  const response = await api.get(`/specializations/${specializationId}/doctors`);
  return response.data;
};

export const getDoctorSchedule = async () => {
  const response = await api.get('/doctor/schedule');
  return response.data;
};

export const getDoctorHistory = async () => {
  const response = await api.get('/doctor/appointments/history');
  return response.data;
};

export const confirmAppointment = async (appointmentId) => {
  const response = await api.put(`/doctor/appointments/${appointmentId}/confirm`);
  return response.data;
};

export const getDoctorAvailableSlots = async (date) => {
  const response = await api.get('/doctor/available-slots', {
    params: { date },
  });
  return response.data;
};

