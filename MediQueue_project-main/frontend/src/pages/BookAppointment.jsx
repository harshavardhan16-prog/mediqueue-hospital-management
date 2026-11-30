import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import api from '../api/axios';

// Generates a per-attempt idempotency key so a network retry never
// creates a duplicate booking on the backend.
function newIdempotencyKey() {
  return 'idem-' + Date.now() + '-' + Math.random().toString(36).slice(2, 10);
}

export default function BookAppointment() {
  const { doctorId } = useParams();
  const [slots, setSlots] = useState([]);
  const [loading, setLoading] = useState(true);
  const [bookingId, setBookingId] = useState(null);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const navigate = useNavigate();

  const load = async () => {
    setLoading(true);
    try {
      const res = await api.get(`/doctors/${doctorId}/slots`);
      setSlots(res.data);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, [doctorId]);

  const book = async (slotId) => {
    setError('');
    setSuccess('');
    setBookingId(slotId);
    try {
      await api.post('/appointments/book', { slotId, idempotencyKey: newIdempotencyKey() });
      setSuccess('Appointment booked successfully!');
      load(); // refresh so the booked slot disappears
    } catch (err) {
      // 409 = someone else grabbed this slot first (optimistic locking)
      setError(err.response?.data?.message || 'Booking failed. Please try another slot.');
      load();
    } finally {
      setBookingId(null);
    }
  };

  return (
    <div className="container">
      <button className="btn outline small" onClick={() => navigate('/doctors')} style={{ marginBottom: 16 }}>
        &larr; Back to doctors
      </button>
      <h1>Available Slots</h1>
      <p className="subtitle">Pick a time that works for you</p>

      {error && <div className="error-box">{error}</div>}
      {success && <div className="success-box">{success}</div>}

      <div className="card">
        {loading ? <p>Loading slots...</p> : slots.length === 0 ? (
          <p>No available slots right now. Please check back later.</p>
        ) : (
          slots.map((s) => (
            <div key={s.id} className="slot-item">
              <div>
                <strong>{new Date(s.startTime).toLocaleString()}</strong>
                <div style={{ fontSize: 13, color: '#6b7280' }}>
                  to {new Date(s.endTime).toLocaleTimeString()} &middot; Dr. {s.doctorName} ({s.specialization})
                </div>
              </div>
              <button className="btn small" disabled={bookingId === s.id} onClick={() => book(s.id)}>
                {bookingId === s.id ? 'Booking...' : 'Book'}
              </button>
            </div>
          ))
        )}
      </div>
    </div>
  );
}
