import api from './api';

export const generateAppointmentReport = async (startDate, endDate) => {
  const response = await api.post('/admin/reports/appointments', {
    startDate,
    endDate,
  });
  return response.data;
};

export const generateDoctorWorkloadReport = async (startDate, endDate) => {
  const response = await api.post('/admin/reports/doctor-workload', {
    startDate,
    endDate,
  });
  return response.data;
};

export const generatePatientGrowthReport = async (startDate, endDate) => {
  const response = await api.post('/admin/reports/patient-growth', {
    startDate,
    endDate,
  });
  return response.data;
};

