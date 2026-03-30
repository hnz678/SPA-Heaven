import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { useDispatch, useSelector } from 'react-redux';
import AuthShell from '../components/AuthShell';
import { registerRequest } from '../actions';

export default function RegisterPage() {
  const dispatch = useDispatch();
  const { registerSuccess, error } = useSelector((state) => state.auth);
  const [form, setForm] = useState({ email: '', password: '', fullName: '', preferredTherapistGender: '' });

  return (
    <AuthShell title="Create Client Account" subtitle="Reserve, manage, and pay for your massage appointments online.">
      <form className="form-grid" onSubmit={(e) => { e.preventDefault(); dispatch(registerRequest(form)); }}>
        <label>Full Name<input value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} /></label>
        <label>Email<input type="email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} /></label>
        <label>Password<input type="password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} /></label>
        <label>Preferred Therapist Gender
          <select value={form.preferredTherapistGender} onChange={(e) => setForm({ ...form, preferredTherapistGender: e.target.value })}>
            <option value="">No Preference</option>
            <option value="female">Female</option>
            <option value="male">Male</option>
          </select>
        </label>
        {registerSuccess ? <p className="success-text">Account created. Please sign in.</p> : null}
        {error ? <p className="error-text">{error}</p> : null}
        <button className="primary-btn" type="submit">Register</button>
        <Link className="text-link" to="/login">Back to sign in</Link>
      </form>
    </AuthShell>
  );
}
