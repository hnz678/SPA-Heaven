import React, { useState } from 'react';

export function ReassignmentForm({ onSubmit }) {
  const [form, setForm] = useState({ reservationId: '', requestedTherapistId: '', reason: '' });
  return (
    <form className="panel-card form-grid request-form-card" onSubmit={(e) => { e.preventDefault(); onSubmit({ ...form, reservationId: Number(form.reservationId), requestedTherapistId: form.requestedTherapistId ? Number(form.requestedTherapistId) : null }); }}>
      <div className="section-head compact">
        <div>
          <span className="eyebrow">Workflow</span>
          <h3>Reassignment Request</h3>
        </div>
        <span className="tag">Manager review</span>
      </div>
      <input placeholder="Reservation ID" value={form.reservationId} onChange={(e) => setForm({ ...form, reservationId: e.target.value })} />
      <input placeholder="Requested Therapist ID" value={form.requestedTherapistId} onChange={(e) => setForm({ ...form, requestedTherapistId: e.target.value })} />
      <textarea className="full-span" placeholder="Reason" value={form.reason} onChange={(e) => setForm({ ...form, reason: e.target.value })} />
      <button className="primary-btn" type="submit">Submit Request</button>
    </form>
  );
}

export function BlockRequestForm({ onSubmit }) {
  const [form, setForm] = useState({ startTime: '', endTime: '', reason: '' });
  return (
    <form className="panel-card form-grid request-form-card" onSubmit={(e) => { e.preventDefault(); onSubmit(form); }}>
      <div className="section-head compact">
        <div>
          <span className="eyebrow">Therapist Requests</span>
          <h3>Block Time Request</h3>
        </div>
        <span className="tag">Approval required</span>
      </div>
      <input type="datetime-local" value={form.startTime} onChange={(e) => setForm({ ...form, startTime: e.target.value })} />
      <input type="datetime-local" value={form.endTime} onChange={(e) => setForm({ ...form, endTime: e.target.value })} />
      <textarea className="full-span" placeholder="Reason" value={form.reason} onChange={(e) => setForm({ ...form, reason: e.target.value })} />
      <button className="primary-btn" type="submit">Submit Block Request</button>
    </form>
  );
}

export function ApprovalQueue({ requests, onDecision }) {
  return (
    <div className="panel-card approvals-card">
      <div className="section-head">
        <div>
          <span className="eyebrow">Review Center</span>
          <h3>Approval Queue</h3>
        </div>
        <span className="tag">{requests.length} pending</span>
      </div>
      {requests.map((request) => (
        <div key={request.id} className="approval-item">
          <div>
            <strong>Request #{request.id}</strong>
            <p>{request.reason || request.reviewNote}</p>
          </div>
          <div className="approval-actions">
            <button className="primary-btn" type="button" onClick={() => onDecision(request.id, true)}>Approve</button>
            <button className="ghost-btn" type="button" onClick={() => onDecision(request.id, false)}>Reject</button>
          </div>
        </div>
      ))}
    </div>
  );
}
