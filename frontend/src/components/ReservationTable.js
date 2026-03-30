import React, { useMemo, useState } from 'react';

function formatDate(value) {
  return new Date(value).toLocaleDateString();
}

function formatTime(value) {
  return new Date(value).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
}

function colorClass(index) {
  const colors = ['blue', 'violet', 'coral', 'pink', 'mint'];
  return colors[index % colors.length];
}

function ListView({ reservations, onCancel }) {
  return (
    <table className="data-table">
      <thead>
        <tr>
          <th>Time</th>
          <th>Event Type</th>
          <th>Customer</th>
          <th>Therapist</th>
          <th>Status</th>
          <th>Payment</th>
          <th>Action</th>
        </tr>
      </thead>
      <tbody>
        {reservations.map((item) => (
          <tr key={item.id}>
            <td>
              <div className="table-time">
                <strong>{formatDate(item.reservationStart)}</strong>
                <span>{formatTime(item.reservationStart)}</span>
              </div>
            </td>
            <td><span className="service-pill">{item.serviceName}</span></td>
            <td>{item.clientName}</td>
            <td>{item.therapistName}</td>
            <td><span className="status-badge">{item.status}</span></td>
            <td><span className="payment-badge">{item.paymentStatus}</span></td>
            <td><button type="button" className="ghost-btn" onClick={() => onCancel?.(item.id)}>Cancel</button></td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}

function CalendarView({ reservations }) {
  const grouped = useMemo(() => {
    const map = new Map();
    reservations.forEach((item) => {
      const day = formatDate(item.reservationStart);
      if (!map.has(day)) {
        map.set(day, []);
      }
      map.get(day).push(item);
    });

    return Array.from(map.entries()).map(([day, entries]) => ({
      day,
      entries: [...entries].sort((a, b) => new Date(a.reservationStart) - new Date(b.reservationStart)),
    }));
  }, [reservations]);

  return (
    <div className="calendar-board">
      {grouped.map(({ day, entries }) => (
        <section key={day} className="calendar-column">
          <div className="calendar-column-head">
            <strong>{day}</strong>
            <span>{entries.length} bookings</span>
          </div>
          <div className="calendar-column-body">
            {entries.map((item, index) => (
              <article key={item.id} className={`calendar-event ${colorClass(index)}`}>
                <span className="calendar-event-time">{formatTime(item.reservationStart)}</span>
                <strong>{item.clientName}</strong>
                <p>{item.serviceName}</p>
                <small>{item.therapistName}</small>
              </article>
            ))}
          </div>
        </section>
      ))}
    </div>
  );
}

export default function ReservationTable({ reservations, onCancel }) {
  const [layout, setLayout] = useState('list');

  return (
    <div className="panel-card reservations-card">
      <div className="section-head">
        <div>
          <span className="eyebrow">Appointments</span>
          <h3>Reservations</h3>
        </div>
        <div className="reservation-toolbar">
          <span className="tag">{reservations.length} items</span>
          <div className="layout-switch">
            <button
              type="button"
              className={`layout-pill ${layout === 'list' ? 'active' : ''}`}
              onClick={() => setLayout('list')}
            >
              List
            </button>
            <button
              type="button"
              className={`layout-pill ${layout === 'calendar' ? 'active' : ''}`}
              onClick={() => setLayout('calendar')}
            >
              Calendar
            </button>
          </div>
        </div>
      </div>
      {layout === 'list' ? (
        <ListView reservations={reservations} onCancel={onCancel} />
      ) : (
        <CalendarView reservations={reservations} />
      )}
    </div>
  );
}
