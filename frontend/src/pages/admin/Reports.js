import React, { useState } from 'react';
import Navbar from '../../components/Navbar';
import * as reportsService from '../../services/reports';

const Reports = () => {
  const [reportType, setReportType] = useState('');
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');
  const [reportData, setReportData] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleGenerateReport = async (e) => {
    e.preventDefault();
    if (!reportType || !startDate || !endDate) {
      setError('Please fill all fields');
      return;
    }

    // Validate date range
    if (new Date(endDate) < new Date(startDate)) {
      setError('End date must be after or equal to start date');
      return;
    }

    setLoading(true);
    setError('');
    setReportData(null);

    try {
      let data;
      if (reportType === 'appointments') {
        data = await reportsService.generateAppointmentReport(startDate, endDate);
      } else if (reportType === 'workload') {
        data = await reportsService.generateDoctorWorkloadReport(startDate, endDate);
        // Ensure data is an array
        if (data && !Array.isArray(data)) {
          console.error('Expected array but got:', typeof data, data);
          setError('Invalid response format: expected array');
          return;
        }
      } else if (reportType === 'growth') {
        data = await reportsService.generatePatientGrowthReport(startDate, endDate);
      }
      setReportData(data || (reportType === 'workload' ? [] : null));
    } catch (err) {
      console.error('Report generation error:', err);
      setError('Failed to generate report: ' + (err.response?.data?.message || err.message));
      setReportData(null);
    } finally {
      setLoading(false);
    }
  };

  const renderReport = () => {
    // For workload reports, reportData should be an array (can be empty)
    // For other reports, reportData should be an object
    if (reportType === 'workload') {
      // Workload reports can have empty array, so we handle it in the workload section
    } else if (!reportData) {
      return null;
    }

    if (reportType === 'appointments') {
      return (
        <div className="mt-4">
          <h4>Appointments Report</h4>
          <p><strong>Total Appointments:</strong> {reportData.totalAppointments}</p>
          <h5>By Status</h5>
          <table className="table table-striped">
            <thead>
              <tr>
                <th>Status</th>
                <th>Count</th>
              </tr>
            </thead>
            <tbody>
              {Object.entries(reportData.appointmentsByStatus || {}).map(([status, count]) => (
                <tr key={status}>
                  <td>{status}</td>
                  <td>{count}</td>
                </tr>
              ))}
            </tbody>
          </table>
          <h5>By Doctor</h5>
          <table className="table table-striped">
            <thead>
              <tr>
                <th>Doctor</th>
                <th>Count</th>
              </tr>
            </thead>
            <tbody>
              {Object.entries(reportData.appointmentsByDoctor || {}).map(([doctor, count]) => (
                <tr key={doctor}>
                  <td>{doctor}</td>
                  <td>{count}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      );
    }

    if (reportType === 'workload') {
      // Ensure reportData is an array - handle all possible cases
      let workloadData = [];
      if (Array.isArray(reportData)) {
        workloadData = reportData;
      } else if (reportData && typeof reportData === 'object') {
        // If it's an object, try to extract array from common properties
        console.warn('Expected array but got object:', reportData);
        workloadData = reportData.data || reportData.results || [];
      }
      
      return (
        <div className="mt-4">
          <h4>Doctor Workload Report</h4>
          {workloadData.length === 0 ? (
            <div className="alert alert-info">
              No data available for the selected date range. Please try a different date range or ensure there are appointments in the system.
            </div>
          ) : (
            <>
              <table className="table table-striped">
                <thead>
                  <tr>
                    <th>Doctor</th>
                    <th>Total Appointments</th>
                    <th>Completed</th>
                    <th>Cancelled</th>
                    <th>Completion Rate</th>
                  </tr>
                </thead>
                <tbody>
                  {workloadData.map((doctor, index) => (
                    <tr key={doctor?.doctorId || index}>
                      <td>{doctor?.doctorName || 'N/A'}</td>
                      <td>{doctor?.totalAppointments ?? 0}</td>
                      <td>{doctor?.completedAppointments ?? 0}</td>
                      <td>{doctor?.cancelledAppointments ?? 0}</td>
                      <td>{doctor?.completionRate ? `${Number(doctor.completionRate).toFixed(2)}%` : '0%'}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
              <p className="text-muted mt-3">
                <small><strong>Note:</strong> "Completed" refers to appointments that have been marked as completed by the doctor.</small>
              </p>
            </>
          )}
        </div>
      );
    }

    if (reportType === 'growth') {
      return (
        <div className="mt-4">
          <h4>Patient Growth Report</h4>
          <p><strong>Total New Patients:</strong> {reportData.totalNewPatients}</p>
          <h5>Patients by Date</h5>
          <table className="table table-striped">
            <thead>
              <tr>
                <th>Date</th>
                <th>Count</th>
              </tr>
            </thead>
            <tbody>
              {Object.entries(reportData.patientsByDate || {}).map(([date, count]) => (
                <tr key={date}>
                  <td>{date}</td>
                  <td>{count}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      );
    }

    return null;
  };

  return (
    <div>
      <Navbar />
      <div className="container mt-4">
        <h2>Reports</h2>

        <form onSubmit={handleGenerateReport} className="mt-4">
          <div className="row">
            <div className="col-md-4 mb-3">
              <label className="form-label">Report Type *</label>
              <select
                className="form-select"
                value={reportType}
                onChange={(e) => setReportType(e.target.value)}
                required
              >
                <option value="">Select report type</option>
                <option value="appointments">Appointments Report</option>
                <option value="workload">Doctor Workload Report</option>
                <option value="growth">Patient Growth Report</option>
              </select>
            </div>
            <div className="col-md-4 mb-3">
              <label className="form-label">Start Date *</label>
              <input
                type="date"
                className="form-control"
                value={startDate}
                onChange={(e) => setStartDate(e.target.value)}
                required
              />
            </div>
            <div className="col-md-4 mb-3">
              <label className="form-label">End Date *</label>
              <input
                type="date"
                className="form-control"
                value={endDate}
                onChange={(e) => setEndDate(e.target.value)}
                required
              />
            </div>
          </div>

          {error && (
            <div className="alert alert-danger" role="alert">
              {error}
            </div>
          )}

          <button type="submit" className="btn btn-primary" disabled={loading}>
            {loading ? 'Generating...' : 'Generate Report'}
          </button>
        </form>

        {renderReport()}
      </div>
    </div>
  );
};

export default Reports;

