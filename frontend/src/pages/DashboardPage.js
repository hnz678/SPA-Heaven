import React, { useCallback, useEffect, useMemo, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import {
  cancelReservationRequest,
  createReservationRequest,
  fetchAvailabilityRequest,
  loadBootstrapRequest,
  payReservationRequest,
  reviewRequest,
  submitBlockRequest,
  submitReassignmentRequest,
} from '../actions';
import { api } from '../api/client';
import Layout from '../components/Layout';
import AvailabilityPanel from '../components/AvailabilityPanel';
import { ClientPaymentForm, ClientProfileForm } from '../components/ClientForms';
import ReservationForm from '../components/ReservationForm';
import ReservationTable from '../components/ReservationTable';
import { ApprovalQueue, BlockRequestForm, ReassignmentForm } from '../components/RequestPanels';

function formatRole(role) {
  return role?.replace(/_/g, ' ');
}

function Hero({ role, fullName, reservations }) {
  const upcomingReservations = useMemo(
    () => reservations.filter((item) => new Date(item.reservationStart) > new Date()),
    [reservations]
  );
  const hasPendingPayment = upcomingReservations.some((item) => item.paymentStatus === 'UNPAID');

  return (
    <section className="hero">
      <div className="hero-copy">
        <span className="eyebrow">Scheduling Suite</span>
        <h1>{isNaN(Number(fullName)) ? `Hello, ${fullName}` : 'SPA Heaven'}</h1>
        <p>
          A cleaner daily workspace for reservation flow, therapist assignment, payments,
          and manager approvals.
        </p>
        <div className="hero-actions">
          <button className="primary-btn" type="button">New Appointment</button>
          <button className="ghost-btn" type="button">{formatRole(role)}</button>
        </div>
      </div>
      <div className="hero-board glass-card">
        <div className="hero-board-header">
          <span className="tag">Today's Ops</span>
          <span className="hero-status-dot" />
        </div>
        <div className="hero-metrics">
          <div className="metric-card">
            <strong>{upcomingReservations.length}</strong>
            <span>Upcoming Reservations</span>
          </div>
          <div className="metric-card">
            <strong>{hasPendingPayment ? 'Yes' : 'No'}</strong>
            <span>Pending Payment</span>
          </div>
        </div>
        <div className="hero-mini-grid reduced">
          {upcomingReservations.slice(0, 2).map((item, index) => (
            <article key={item.id} className={`mini-event ${index % 2 === 0 ? 'blue' : 'violet'}`}>
              <span>{new Date(item.reservationStart).toLocaleString()}</span>
              <strong>{item.serviceName}</strong>
              <p>{item.therapistName}</p>
            </article>
          ))}
          {!upcomingReservations.length ? (
            <article className="mini-event coral">
              <span>No upcoming bookings</span>
              <strong>Plan your next session</strong>
              <p>Use Appointments to search available times and confirm a new reservation.</p>
            </article>
          ) : null}
          <article className="mini-event coral">
            <span>Payments</span>
            <strong>Pending Payment</strong>
            <p>{hasPendingPayment ? 'A reservation still needs payment attention.' : 'No pending payments at the moment.'}</p>
          </article>
        </div>
      </div>
    </section>
  );
}

function SummaryStrip({ role, reservations }) {
  const nextReservation = reservations.find((item) => new Date(item.reservationStart) > new Date()) || reservations[0];

  return (
    <section className="summary-strip">
      <article className="summary-card wide">
        <div className="summary-card-head">
          <span className="eyebrow">Next Focus</span>
          <span className="status-badge">{formatRole(role)}</span>
        </div>
        <h3>{nextReservation ? nextReservation.serviceName : 'No reservation selected'}</h3>
        <p>
          {nextReservation
            ? `${nextReservation.clientName} with ${nextReservation.therapistName} at ${new Date(nextReservation.reservationStart).toLocaleString()}`
            : 'Search availability or create a new booking to populate the daily board.'}
        </p>
      </article>
    </section>
  );
}

export default function DashboardPage() {
  const dispatch = useDispatch();
  const { role, userId, fullName, token } = useSelector((state) => state.auth);
  const { reservations, availability, requests, therapistSchedule, error } = useSelector((state) => state.app);
  const [activeTab, setActiveTab] = useState('appointments');
  const [selectedSlot, setSelectedSlot] = useState(null);
  const [clientProfile, setClientProfile] = useState({
    photo: '',
    name: fullName || '',
    cellphone: '',
    email: '',
    address: '',
    aptNumber: '',
    city: '',
    state: '',
    country: '',
  });
  const [profileLoading, setProfileLoading] = useState(false);
  const [profileSaving, setProfileSaving] = useState(false);
  const [profileError, setProfileError] = useState('');
  const [profileSuccess, setProfileSuccess] = useState('');

  useEffect(() => {
    dispatch(loadBootstrapRequest());
  }, [dispatch]);

  const isClient = role === 'CLIENT';
  const isFront = role === 'FRONT_COUNTER';
  const isTherapist = role === 'THERAPIST';
  const isManager = role === 'MANAGER_ADMIN';

  const handleAvailabilitySearch = useCallback((query) => {
    dispatch(fetchAvailabilityRequest(query));
  }, [dispatch]);

  useEffect(() => {
    if (!isClient || !token) {
      return undefined;
    }
    let cancelled = false;
    setProfileLoading(true);
    setProfileError('');
    api.clientProfile(token)
      .then((profile) => {
        if (cancelled) return;
        setClientProfile((current) => ({ ...current, ...profile }));
      })
      .catch((err) => {
        if (cancelled) return;
        setProfileError(err.message || 'Unable to load profile');
      })
      .finally(() => {
        if (!cancelled) setProfileLoading(false);
      });
    return () => {
      cancelled = true;
    };
  }, [isClient, token]);

  const handleProfileSave = async (payload) => {
    if (!token) return;
    setProfileSaving(true);
    setProfileError('');
    setProfileSuccess('');
    try {
      const profile = await api.updateClientProfile(token, payload);
      setClientProfile((current) => ({ ...current, ...profile }));
      localStorage.setItem('fullName', profile.name);
      setProfileSuccess('Profile saved successfully.');
    } catch (err) {
      setProfileError(err.message || 'Unable to save profile');
    } finally {
      setProfileSaving(false);
    }
  };

  const displayName = isClient ? clientProfile.name || fullName : fullName;

  return (
    <Layout activeTab={activeTab} onTabChange={setActiveTab} clientPhoto={isClient ? clientProfile.photo : ''} displayName={displayName}>
      <Hero role={role} fullName={displayName} reservations={isTherapist ? therapistSchedule : reservations} />
      {isClient && activeTab === 'appointments' ? (
        <SummaryStrip role={role} reservations={reservations} />
      ) : null}
      {error ? <div className="panel-card error-text dashboard-alert">{error}</div> : null}
      <div className="dashboard-grid">
        {(isClient || isFront) && activeTab === 'appointments' ? (
          <>
            <AvailabilityPanel
              slots={availability}
              onSearch={handleAvailabilitySearch}
              onSelectSlot={setSelectedSlot}
              selectedSlot={selectedSlot}
              hideTherapist={isClient}
            />
            <ReservationForm
              userId={Number(userId)}
              clientName={displayName}
              frontDeskMode={isFront}
              selectedSlot={selectedSlot}
              onSubmit={(payload) => dispatch(createReservationRequest(payload))}
            />
          </>
        ) : null}

        {(!isClient || activeTab === 'appointments') ? (
          <ReservationTable reservations={isTherapist ? therapistSchedule : reservations} onCancel={(id) => dispatch(cancelReservationRequest(id))} />
        ) : null}

        {isClient && activeTab === 'payments' ? (
          <ClientPaymentForm />
        ) : null}

        {isClient && activeTab === 'profile' ? (
          <ClientProfileForm
            initialValues={clientProfile}
            onSave={handleProfileSave}
            saving={profileSaving || profileLoading}
            error={profileError}
            successMessage={profileSuccess}
          />
        ) : null}

        {isClient && activeTab === 'appointments' ? (
          <article className="panel-card payment-card">
            <div className="section-head"><h3>Pending Payment</h3><span className="tag">Cashless</span></div>
            <p>Pay the booking deposit for your next confirmed appointment.</p>
            <div className="payment-ticket">
              <strong>$30.00</strong>
              <span>Deposit for secure reservation hold</span>
            </div>
            <button className="primary-btn" type="button" onClick={() => reservations[0] && dispatch(payReservationRequest({ reservationId: reservations[0].id, kind: 'DEPOSIT', amount: 30 }))}>
              Pay deposit
            </button>
          </article>
        ) : null}

        {isFront ? <ReassignmentForm onSubmit={(payload) => dispatch(submitReassignmentRequest(payload))} /> : null}
        {isTherapist ? <BlockRequestForm onSubmit={(payload) => dispatch(submitBlockRequest(payload))} /> : null}
        {isManager ? <ApprovalQueue requests={requests} onDecision={(id, approved) => dispatch(reviewRequest('reassignment', id, { approved, note: approved ? 'Approved by manager' : 'Rejected by manager' }))} /> : null}
      </div>
    </Layout>
  );
}
