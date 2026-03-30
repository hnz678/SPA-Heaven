import React from 'react';

export default function AuthShell({ title, subtitle, children }) {
  return (
    <div className="auth-shell">
      <div className="auth-card glass-card">
        <div className="auth-header">
          <div className="brand-mark auth-mark">SH</div>
          <div>
            <div className="brand-badge">SPA Heaven</div>
            <h1>{title}</h1>
            <p>{subtitle}</p>
          </div>
        </div>
        {children}
      </div>
      <div className="aurora aurora-one" />
      <div className="aurora aurora-two" />
    </div>
  );
}
