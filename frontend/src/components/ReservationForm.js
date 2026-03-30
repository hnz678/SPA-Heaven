import React, { useEffect, useState } from 'react';

const durationOptions = [60, 70, 80, 90, 100, 110, 120];

function addMinutes(datetimeValue, minutes) {
  if (!datetimeValue) {
    return '';
  }
  const date = new Date(datetimeValue);
  if (Number.isNaN(date.getTime())) {
    return '';
  }
  date.setMinutes(date.getMinutes() + minutes);
  return date.toISOString().slice(0, 16);
}

export default function ReservationForm({ onSubmit, userId, clientName = '', frontDeskMode = false, selectedSlot }) {
  const [form, setForm] = useState({
    clientId: userId || '',
    serviceId: 1,
    reservationStart: '',
    durationMinutes: 60,
    preferredTherapistGender: '',
    notes: '',
  });

  useEffect(() => {
    if (selectedSlot) {
      setForm((current) => ({
        ...current,
        serviceId: selectedSlot.serviceId || current.serviceId,
        reservationStart: selectedSlot.slotStart?.slice(0, 16) || current.reservationStart,
        durationMinutes: current.durationMinutes || 60,
      }));
    }
  }, [selectedSlot]);

  const change = (event) => {
    const { name, value } = event.target;
    setForm((current) => ({ ...current, [name]: value }));
  };

  return (
    <form
      className="panel-card form-grid reservation-form-card"
      onSubmit={(event) => {
        event.preventDefault();
        onSubmit({
          ...form,
          serviceId: Number(form.serviceId),
          clientId: Number(form.clientId),
          durationMinutes: Number(form.durationMinutes),
        });
      }}
    >
      <div className="section-head compact">
        <div>
          <span className="eyebrow">{frontDeskMode ? 'Front Counter' : 'Client Booking'}</span>
          <h3>{frontDeskMode ? 'Create Reservation For Client' : 'Book A Session'}</h3>
        </div>
        <span className="tag">2-day modification rule</span>
      </div>
      <label>
        {frontDeskMode ? 'Client ID' : 'Client Name'}
        <input
          name={frontDeskMode ? 'clientId' : 'clientName'}
          value={frontDeskMode ? form.clientId : clientName}
          onChange={frontDeskMode ? change : undefined}
          disabled={!frontDeskMode}
          readOnly={!frontDeskMode}
        />
      </label>
      <label>
        Service
        <select name="serviceId" value={form.serviceId} onChange={change} disabled={!frontDeskMode && Boolean(selectedSlot)}>
          <option value={1}>Swedish Massage</option>
          <option value={2}>Deep Tissue Massage</option>
          <option value={3}>Hot Stone Massage</option>
        </select>
      </label>
      {frontDeskMode ? (
        <label>
          Reservation Start
          <input type="datetime-local" name="reservationStart" value={form.reservationStart} onChange={change} />
        </label>
      ) : (
        <label>
          Reservation Start
          <input
            type="text"
            value={form.reservationStart ? new Date(form.reservationStart).toLocaleString() : 'Select an available slot from left'}
            readOnly
          />
        </label>
      )}
      <label>
        Session Duration
        <select name="durationMinutes" value={form.durationMinutes} onChange={change}>
          {durationOptions.map((duration) => (
            <option key={duration} value={duration}>{duration} minutes</option>
          ))}
        </select>
      </label>
      <label>
        Reservation End
        <input type="datetime-local" value={addMinutes(form.reservationStart, Number(form.durationMinutes))} readOnly />
      </label>
      <label>
        Preferred Therapist Gender
        <select name="preferredTherapistGender" value={form.preferredTherapistGender} onChange={change}>
          <option value="">No Preference</option>
          <option value="female">Female</option>
          <option value="male">Male</option>
        </select>
      </label>
      <label className="full-span">
        Notes
        <textarea name="notes" rows="3" value={form.notes} onChange={change} />
      </label>
      <div className="form-footer">
        <div className="micro-copy">
          {selectedSlot && !frontDeskMode
            ? 'Selected slot is locked in. Add preferred gender and optional therapist notes for front desk review.'
            : 'Therapists are auto-assigned by availability and priority weight.'}
        </div>
        <button className="primary-btn" type="submit">Save Reservation</button>
      </div>
    </form>
  );
}
