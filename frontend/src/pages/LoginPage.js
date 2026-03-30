import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useDispatch, useSelector } from 'react-redux';
import AuthShell from '../components/AuthShell';
import { loginRequest } from '../actions';

export default function LoginPage() {
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const { error, isLoggedIn } = useSelector((state) => state.auth);
  const [form, setForm] = useState({ email: '', password: '' });

  useEffect(() => {
    if (isLoggedIn) {
      navigate('/');
    }
  }, [isLoggedIn, navigate]);

  return (
    <AuthShell title="Easy Scheduling">
      <form className="form-grid" onSubmit={(e) => { e.preventDefault(); dispatch(loginRequest(form)); }}>
        <label>Email<input type="email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} /></label>
        <label>Password<input type="password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} /></label>
        {error ? <p className="error-text">{error}</p> : null}
        <button className="primary-btn" type="submit">Sign In</button>
        <Link className="text-link" to="/register">Create client account</Link>
      </form>
    </AuthShell>
  );
}
