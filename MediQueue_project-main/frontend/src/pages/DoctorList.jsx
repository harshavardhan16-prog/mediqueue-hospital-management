import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../api/axios';

export default function DoctorList() {
  const [doctors, setDoctors] = useState([]);
  const [specialization, setSpecialization] = useState('');
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  const load = async (spec) => {
    setLoading(true);
    try {
      const res = await api.get('/doctors', { params: spec ? { specialization: spec } : {} });
      setDoctors(res.data);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  return (
    <div className="container">
      <h1>Find a Doctor</h1>
      <p className="subtitle">Search and book an appointment based on real-time availability</p>

      <div className="card">
        <div style={{ display: 'flex', gap: 10 }}>
          <input
            placeholder="Filter by specialization (e.g. Cardiology)"
            value={specialization}
            onChange={(e) => setSpecialization(e.target.value)}
            style={{ flex: 1, padding: 10, borderRadius: 6, border: '1px solid #e5e7eb' }}
          />
          <button className="btn" onClick={() => load(specialization)}>Search</button>
        </div>
      </div>

      {loading ? <p>Loading doctors...</p> : (
        <div className="grid">
          {doctors.map((d) => (
            <div key={d.id} className="card">
              <h2>{d.name}</h2>
              <p style={{ color: '#6b7280', marginTop: -8 }}>{d.specialization}</p>
              <p style={{ fontSize: 13, color: '#6b7280' }}>{d.email}</p>
              <button className="btn small" onClick={() => navigate(`/doctors/${d.id}/book`)}>
                View slots &amp; book
              </button>
            </div>
          ))}
          {doctors.length === 0 && <p>No doctors found.</p>}
        </div>
      )}
    </div>
  );
}
