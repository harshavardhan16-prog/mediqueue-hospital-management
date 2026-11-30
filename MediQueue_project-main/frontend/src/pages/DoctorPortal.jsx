import React, { useEffect, useState } from 'react';
import api from '../api/axios';

function toLocalInputValue(date) {
  const pad = (n) => String(n).padStart(2, '0');
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}`;
}

export default function DoctorPortal() {
  const [queue, setQueue] = useState([]);
  const [appointments, setAppointments] = useState([]);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const [slotForm, setSlotForm] = useState({
    startTime: toLocalInputValue(new Date(Date.now() + 3600 * 1000)),
    endTime: toLocalInputValue(new Date(Date.now() + 2 * 3600 * 1000)),
  });

  const [emergencyForm, setEmergencyForm] = useState({ patientName: '', durationMinutes: 15 });

  const loadAll = async () => {
    try {
      const [q, a] = await Promise.all([
        api.get('/doctor/queue'),
        api.get('/doctor/appointments'),
      ]);
      setQueue(q.data);
      setAppointments(a.data);
    } catch (err) {
      setError('Could not load your data');
    }
  };

  useEffect(() => { loadAll(); }, []);

  const createSlot = async (e) => {
    e.preventDefault();
    setError(''); setSuccess('');
    try {
      await api.post('/doctor/slots', slotForm);
      setSuccess('Availability slot added');
      loadAll();
    } catch (err) {
      setError(err.response?.data?.message || 'Could not create slot');
    }
  };

  const complete = async (id) => {
    try {
      await api.patch(`/doctor/appointments/${id}/complete`, {});
      loadAll();
    } catch (err) {
      setError(err.response?.data?.message || 'Action failed');
    }
  };

  const noShow = async (id) => {
    try {
      await api.patch(`/doctor/appointments/${id}/no-show`);
      loadAll();
    } catch (err) {
      setError(err.response?.data?.message || 'Action failed');
    }
  };

  const insertEmergency = async (e) => {
    e.preventDefault();
    setError(''); setSuccess('');
    try {
      await api.post('/doctor/emergency-walk-in', emergencyForm);
      setSuccess('Emergency walk-in inserted — later slots shifted automatically');
      setEmergencyForm({ patientName: '', durationMinutes: 15 });
      loadAll();
    } catch (err) {
      setError(err.response?.data?.message || 'Could not insert walk-in');
    }
  };

  return (
    <div className="container">
      <h1>Doctor Portal</h1>
      <p className="subtitle">Manage your schedule and today's queue</p>

      {error && <div className="error-box">{error}</div>}
      {success && <div className="success-box">{success}</div>}

      <div className="grid">
        <div className="card">
          <h2>Add availability slot</h2>
          <form onSubmit={createSlot}>
            <div className="form-group">
              <label>Start time</label>
              <input type="datetime-local" value={slotForm.startTime}
                     onChange={(e) => setSlotForm({ ...slotForm, startTime: e.target.value })} required />
            </div>
            <div className="form-group">
              <label>End time</label>
              <input type="datetime-local" value={slotForm.endTime}
                     onChange={(e) => setSlotForm({ ...slotForm, endTime: e.target.value })} required />
            </div>
            <button className="btn" type="submit">Add slot</button>
          </form>
        </div>

        <div className="card">
          <h2>Insert emergency walk-in</h2>
          <p style={{ fontSize: 13, color: '#6b7280', marginTop: -8 }}>
            Adds a walk-in now and automatically shifts today's later slots.
          </p>
          <form onSubmit={insertEmergency}>
            <div className="form-group">
              <label>Patient name</label>
              <input value={emergencyForm.patientName}
                     onChange={(e) => setEmergencyForm({ ...emergencyForm, patientName: e.target.value })} required />
            </div>
            <div className="form-group">
              <label>Duration (minutes)</label>
              <input type="number" min="5" value={emergencyForm.durationMinutes}
                     onChange={(e) => setEmergencyForm({ ...emergencyForm, durationMinutes: Number(e.target.value) })} required />
            </div>
            <button className="btn danger" type="submit">Insert walk-in</button>
          </form>
        </div>
      </div>

      <div className="card">
        <h2>Today's queue</h2>
        {queue.length === 0 ? <p>No slots scheduled for today.</p> : queue.map((s) => (
          <div key={s.id} className="slot-item">
            <div>{new Date(s.startTime).toLocaleTimeString()} - {new Date(s.endTime).toLocaleTimeString()}</div>
            <span className={`badge ${s.booked ? 'BOOKED' : 'COMPLETED'}`}>{s.booked ? 'Booked' : 'Open'}</span>
          </div>
        ))}
      </div>

      <div className="card">
        <h2>My appointments</h2>
        {appointments.length === 0 ? <p>No appointments yet.</p> : appointments.map((a) => (
          <div key={a.id} className="appt-item">
            <div>
              <strong>{a.patientName}</strong>
              {a.emergencyWalkIn && <span className="badge BOOKED" style={{ marginLeft: 8 }}>Walk-in</span>}
              <div style={{ fontSize: 13, color: '#6b7280' }}>{new Date(a.startTime).toLocaleString()}</div>
            </div>
            <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
              <span className={`badge ${a.status}`}>{a.status}</span>
              {a.status === 'BOOKED' && (
                <>
                  <button className="btn success small" onClick={() => complete(a.id)}>Complete</button>
                  <button className="btn outline small" onClick={() => noShow(a.id)}>No-show</button>
                </>
              )}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
