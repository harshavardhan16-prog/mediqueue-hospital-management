import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const roleHome = { PATIENT: '/doctors', DOCTOR: '/doctor-portal', ADMIN: '/admin' };

export default function Auth() {
  const [mode, setMode] = useState('login'); // login | register
  const [form, setForm] = useState({
    name: '', email: '', password: '', phone: '', role: 'PATIENT', specialization: ''
  });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const { login, register } = useAuth();
  const navigate = useNavigate();

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      let user;
      if (mode === 'login') {
        user = await login(form.email, form.password);
      } else {
        user = await register(form);
      }
      navigate(roleHome[user.role] || '/');
    } catch (err) {
      setError(err.response?.data?.message || 'Something went wrong');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container auth-box">
      <div className="card">
        <h1>MediQueue</h1>
        <p className="subtitle">Smart hospital appointment &amp; queue management</p>

        <div className="tab-row">
          <button className={mode === 'login' ? 'active' : ''} onClick={() => setMode('login')}>Login</button>
          <button className={mode === 'register' ? 'active' : ''} onClick={() => setMode('register')}>Register</button>
        </div>

        {error && <div className="error-box">{error}</div>}

        <form onSubmit={handleSubmit}>
          {mode === 'register' && (
            <div className="form-group">
              <label>Full name</label>
              <input name="name" value={form.name} onChange={handleChange} required />
            </div>
          )}

          <div className="form-group">
            <label>Email</label>
            <input type="email" name="email" value={form.email} onChange={handleChange} required />
          </div>

          <div className="form-group">
            <label>Password</label>
            <input type="password" name="password" value={form.password} onChange={handleChange} required />
          </div>

          {mode === 'register' && (
            <>
              <div className="form-group">
                <label>Phone</label>
                <input name="phone" value={form.phone} onChange={handleChange} />
              </div>

              <div className="form-group">
                <label>I am a</label>
                <select name="role" value={form.role} onChange={handleChange}>
                  <option value="PATIENT">Patient</option>
                  <option value="DOCTOR">Doctor</option>
                  <option value="ADMIN">Admin</option>
                </select>
              </div>

              {form.role === 'DOCTOR' && (
                <div className="form-group">
                  <label>Specialization</label>
                  <input name="specialization" value={form.specialization} onChange={handleChange}
                         placeholder="e.g. Cardiology" required />
                </div>
              )}
            </>
          )}

          <button className="btn" type="submit" disabled={loading} style={{ width: '100%' }}>
            {loading ? 'Please wait...' : mode === 'login' ? 'Login' : 'Create account'}
          </button>
        </form>
      </div>
    </div>
  );
}
