import React from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { logout } from '../actions';
import { clearSession } from '../utils/session';

const navByRole = {
  CLIENT: ['Appointments', 'Payments', 'Profile'],
  FRONT_COUNTER: ['Appointments', 'Front Desk', 'Requests', 'Clients'],
  THERAPIST: ['Schedule', 'Requests', 'Availability', 'Notes'],
  MANAGER_ADMIN: ['Overview', 'Reservations', 'Approvals', 'Audit'],
};

export default function Layout({ children, activeTab, onTabChange, clientPhoto, displayName }) {
  const dispatch = useDispatch();
  const { role, fullName } = useSelector((state) => state.auth);
  const resolvedName = displayName || fullName;

  const signOut = () => {
    clearSession();
    dispatch(logout());
  };

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="sidebar-top">
          <div className="sidebar-brand">
            <div className="brand-mark">SH</div>
            <div>
              <strong>SPA Heaven</strong>
              <p>Massage Operations</p>
            </div>
          </div>
          <div className="workspace-chip">
            {clientPhoto ? (
              <img src={clientPhoto} alt="Client logo" className="workspace-avatar-image" />
            ) : (
              <span className="workspace-avatar">{resolvedName?.charAt(0)}</span>
            )}
            <div>
              <strong>{resolvedName}</strong>
              <p>{role?.replace(/_/g, ' ')}</p>
            </div>
          </div>
        </div>
        <nav className="sidebar-nav">
          {(navByRole[role] || []).map((item, index) => (
            <button
              key={item}
              className={`nav-pill ${(activeTab ? activeTab === item.toLowerCase() : index === 0) ? 'active' : ''}`}
              type="button"
              onClick={() => onTabChange?.(item.toLowerCase())}
            >
              {item}
            </button>
          ))}
        </nav>
        <div className="sidebar-footer glass-card">
          <div>
            <span className="eyebrow">Live Workspace</span>
            <h3>Daily scheduling</h3>
            <p>Bookings, therapist allocation, approvals, and payment status in one place.</p>
          </div>
          <button type="button" className="ghost-btn" onClick={signOut}>Sign Out</button>
        </div>
      </aside>
      <main className="main-stage">{children}</main>
    </div>
  );
}
