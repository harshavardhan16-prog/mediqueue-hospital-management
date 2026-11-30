import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <div className="navbar">
      <Link to="/" className="brand" style={{ textDecoration: 'none' }}>MediQueue</Link>
      <nav>
        {!user && <Link to="/login">Login</Link>}
        {user?.role === 'PATIENT' && (
          <>
            <Link to="/doctors">Find Doctors</Link>
            <Link to="/my-appointments">My Appointments</Link>
          </>
        )}
        {user?.role === 'DOCTOR' && <Link to="/doctor-portal">Doctor Portal</Link>}
        {user?.role === 'ADMIN' && <Link to="/admin">Admin Dashboard</Link>}
        {user && (
          <>
            <span style={{ marginLeft: 18, fontSize: 14, color: '#6b7280' }}>Hi, {user.name}</span>
            <button onClick={handleLogout}>Logout</button>
          </>
        )}
      </nav>
    </div>
  );
}
