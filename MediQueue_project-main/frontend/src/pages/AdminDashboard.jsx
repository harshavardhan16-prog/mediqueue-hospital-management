import React, { useEffect, useState } from 'react';
import api from '../api/axios';

export default function AdminDashboard() {
  const [stats, setStats] = useState(null);
  const [doctors, setDoctors] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    (async () => {
      try {
        const [a, d] = await Promise.all([
          api.get('/admin/analytics'),
          api.get('/admin/doctors'),
        ]);
        setStats(a.data);
        setDoctors(d.data);
      } finally {
        setLoading(false);
      }
    })();
  }, []);

  if (loading) return <div className="container"><p>Loading dashboard...</p></div>;

  return (
    <div className="container">
      <h1>Admin Dashboard</h1>
      <p className="subtitle">Hospital-wide visibility across doctors and appointments</p>

      <div className="stat-grid" style={{ marginBottom: 24 }}>
        <div className="stat-box"><div className="num">{stats.totalAppointments}</div><div className="label">Total Appointments</div></div>
        <div className="stat-box"><div className="num">{stats.bookedCount}</div><div className="label">Booked</div></div>
        <div className="stat-box"><div className="num">{stats.completedCount}</div><div className="label">Completed</div></div>
        <div className="stat-box"><div className="num">{stats.cancelledCount}</div><div className="label">Cancelled</div></div>
        <div className="stat-box"><div className="num">{stats.noShowCount}</div><div className="label">No-shows</div></div>
        <div className="stat-box"><div className="num">{stats.totalDoctors}</div><div className="label">Doctors</div></div>
        <div className="stat-box"><div className="num">{stats.totalPatients}</div><div className="label">Patients</div></div>
      </div>

      <div className="card">
        <h2>Doctors</h2>
        {doctors.map((d) => (
          <div key={d.id} className="slot-item">
            <div>
              <strong>{d.name}</strong>
              <div style={{ fontSize: 13, color: '#6b7280' }}>{d.specialization} &middot; {d.email}</div>
            </div>
          </div>
        ))}
        {doctors.length === 0 && <p>No doctors registered yet.</p>}
      </div>
    </div>
  );
}
