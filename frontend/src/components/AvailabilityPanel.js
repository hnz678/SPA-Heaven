import React, { useEffect, useState } from 'react';

function formatToday() {
  const now = new Date();
  const year = now.getFullYear();
  const month = String(now.getMonth() + 1).padStart(2, '0');
  const day = String(now.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
}

export default function AvailabilityPanel({ slots, onSearch, onSelectSlot, selectedSlot, hideTherapist = false }) {
  const [query, setQuery] = useState({ date: formatToday(), serviceId: 1 });

  useEffect(() => {
    onSearch?.({ date: formatToday(), serviceId: 1 });
  }, [onSearch]);

  const change = (event) => {
    const { name, value } = event.target;
    setQuery((current) => ({ ...current, [name]: value }));
  };

  return (
    <div className="panel-card availability-panel">
      <div className="section-head">
        <div>
          <span className="eyebrow">Online Booking</span>
          <h3>Check Available Slots</h3>
        </div>
        <button className="primary-btn" type="button" onClick={() => onSearch(query)}>Search</button>
      </div>
      <div className="inline-form">
        <input type="date" name="date" value={query.date} onChange={change} />
        <select name="serviceId" value={query.serviceId} onChange={change}>
          <option value={1}>Swedish</option>
          <option value={2}>Deep Tissue</option>
          <option value={3}>Hot Stone</option>
        </select>
        <div className="slot-helper-box">
          <strong>Select a time slot</strong>
          <span>Business hours are 9:00 AM to 8:00 PM. Booking form will auto-fill the appointment time.</span>
        </div>
      </div>
      <div className="slot-grid">
        {slots.map((slot, index) => (
          <button
            key={`${slot.slotStart}-${index}`}
            type="button"
            className={`slot-card selectable ${selectedSlot?.slotStart === slot.slotStart ? 'selected' : ''}`}
            onClick={() => onSelectSlot?.({ ...slot, serviceId: Number(query.serviceId) })}
          >
            <span className="slot-time">{new Date(slot.slotStart).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}</span>
            <strong>{hideTherapist ? 'Available' : slot.therapistName}</strong>
            <p>{query.serviceId === 1 ? 'Swedish massage' : query.serviceId === 2 ? 'Deep tissue massage' : 'Hot stone massage'}</p>
          </button>
        ))}
      </div>
    </div>
  );
}
