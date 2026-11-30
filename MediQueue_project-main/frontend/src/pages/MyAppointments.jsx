import React, { useEffect, useState } from 'react';
import api from '../api/axios';

export default function MyAppointments() {
  const [appointments, setAppointments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = async () => {
    setLoading(true);
    try {
      const res = await api.get('/appointments/mine');
      setAppointments(res.data);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const cancel = async (id) => {
    setError('');
    try {
      await api.patch(`/appointments/${id}/cancel`);
      load();
    } catch (err) {
      setError(err.response?.data?.message || 'Could not cancel appointment');
    }
  };

  return (
    <div className="container">
      <h1>My Appointments</h1>
      <p className="subtitle">Your booking history and upcoming visits</p>

      {error && <div className="error-box">{error}</div>}

      <div className="card">
        {loading ? <p>Loading...</p> : appointments.length === 0 ? (
          <p>No appointments yet.</p>
        ) : (
          appointments.map((a) => (
            <div key={a.id} className="appt-item">
              <div>
                <strong>Dr. {a.doctorName}</strong> &middot; {a.specialization}
                <div style={{ fontSize: 13, color: '#6b7280' }}>
                  {new Date(a.startTime).toLocaleString()}
                </div>
                {a.notes && <div style={{ fontSize: 13, color: '#6b7280' }}>Note: {a.notes}</div>}
              </div>
              <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
                <span className={`badge ${a.status}`}>{a.status}</span>
                {a.status === 'BOOKED' && (
                  <button className="btn danger small" onClick={() => cancel(a.id)}>Cancel</button>
                )}
              </div>
            </div>
          ))
        )}
      </div>
    </div>
  );
}
