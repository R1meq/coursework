import api from './api';

// Doctors
export const getAllDoctors = async () => {
  const response = await api.get('/admin/doctors');
  return response.data;
};

export const createDoctor = async (doctorData) => {
  const response = await api.post('/admin/doctors', doctorData);
  return response.data;
};

export const updateDoctor = async (id, doctorData) => {
  const response = await api.put(`/admin/doctors/${id}`, doctorData);
  return response.data;
};

export const deleteDoctor = async (id) => {
  const response = await api.delete(`/admin/doctors/${id}`);
  return response.data;
};

// Patients
export const getAllPatients = async () => {
  const response = await api.get('/admin/patients');
  return response.data;
};

export const createPatient = async (patientData) => {
  const response = await api.post('/admin/patients', patientData);
  return response.data;
};

export const getPatientById = async (id) => {
  const response = await api.get(`/admin/patients/${id}`);
  return response.data;
};

export const updatePatient = async (id, patientData) => {
  const response = await api.put(`/admin/patients/${id}`, patientData);
  return response.data;
};

export const deletePatient = async (id) => {
  const response = await api.delete(`/admin/patients/${id}`);
  return response.data;
};

// Specializations
export const getAllSpecializations = async () => {
  const response = await api.get('/specializations');
  return response.data;
};

export const createSpecialization = async (specializationData) => {
  const response = await api.post('/specializations', specializationData);
  return response.data;
};

export const updateSpecialization = async (id, specializationData) => {
  const response = await api.put(`/specializations/${id}`, specializationData);
  return response.data;
};

export const deleteSpecialization = async (id) => {
  const response = await api.delete(`/specializations/${id}`);
  return response.data;
};

