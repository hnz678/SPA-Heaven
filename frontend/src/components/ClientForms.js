import React, { useEffect, useMemo, useState } from 'react';

export function ClientProfileForm({ initialValues, onSave, saving = false, error = '', successMessage = '' }) {
  const isStoredUpload = (value) => typeof value === 'string' && value.startsWith('data:image/');
  const [form, setForm] = useState({
    photo: isStoredUpload(initialValues?.photo) ? '' : (initialValues?.photo || ''),
    photoFile: null,
    name: initialValues?.name || '',
    cellphone: initialValues?.cellphone || '',
    email: initialValues?.email || '',
    address: initialValues?.address || '',
    aptNumber: initialValues?.aptNumber || '',
    city: initialValues?.city || '',
    state: initialValues?.state || '',
    country: initialValues?.country || '',
  });

  useEffect(() => {
    setForm((current) => ({
      ...current,
      photo: isStoredUpload(initialValues?.photo) ? '' : (initialValues?.photo || ''),
      photoFile: null,
      name: initialValues?.name || '',
      cellphone: initialValues?.cellphone || '',
      email: initialValues?.email || '',
      address: initialValues?.address || '',
      aptNumber: initialValues?.aptNumber || '',
      city: initialValues?.city || '',
      state: initialValues?.state || '',
      country: initialValues?.country || '',
    }));
  }, [initialValues]);

  const previewSource = useMemo(() => {
    if (form.photoFile) {
      return URL.createObjectURL(form.photoFile);
    }
    return form.photo || initialValues?.photo || '';
  }, [form.photo, form.photoFile, initialValues?.photo]);

  useEffect(() => () => {
    if (previewSource && previewSource.startsWith('blob:')) {
      URL.revokeObjectURL(previewSource);
    }
  }, [previewSource]);

  const change = (event) => {
    const { name, value } = event.target;
    setForm((current) => ({ ...current, [name]: value }));
  };

  const onFileChange = (event) => {
    const file = event.target.files?.[0] || null;
    setForm((current) => ({ ...current, photoFile: file }));
  };

  const submit = (event) => {
    event.preventDefault();
    onSave?.({
      ...form,
      photo: form.photo,
    });
  };

  return (
    <form className="panel-card form-grid client-form-card" onSubmit={submit}>
      <div className="section-head compact">
        <div>
          <span className="eyebrow">Profile</span>
          <h3>Personal Information</h3>
        </div>
        <span className="tag">Required: photo, name, cellphone, email</span>
      </div>
      {error ? <div className="error-text">{error}</div> : null}
      {successMessage ? <div className="success-text">{successMessage}</div> : null}
      <label>
        Photo URL
        <input name="photo" value={form.photo} onChange={change} placeholder="https://..." />
      </label>
      <label>
        Upload Photo
        <input type="file" accept="image/jpeg,image/png,image/webp" onChange={onFileChange} required={!form.photo && !initialValues?.photo} />
      </label>
      {isStoredUpload(initialValues?.photo) && !form.photoFile ? (
        <div className="micro-copy photo-source-note">Uploaded photo saved successfully. Add a Photo URL only if you want to replace it with a remote image.</div>
      ) : null}
      <div className="photo-preview-card">
        {previewSource ? <img src={previewSource} alt="Client preview" className="photo-preview" /> : <span>No photo selected</span>}
      </div>
      <label>
        Full Name
        <input name="name" value={form.name} onChange={change} required />
      </label>
      <label>
        Cellphone
        <input name="cellphone" value={form.cellphone} onChange={change} required />
      </label>
      <label>
        Email
        <input type="email" name="email" value={form.email} onChange={change} required />
      </label>
      <label>
        Address
        <input name="address" value={form.address} onChange={change} />
      </label>
      <label>
        Apt #
        <input name="aptNumber" value={form.aptNumber} onChange={change} />
      </label>
      <label>
        City
        <input name="city" value={form.city} onChange={change} />
      </label>
      <label>
        State
        <input name="state" value={form.state} onChange={change} />
      </label>
      <label>
        Country
        <input name="country" value={form.country} onChange={change} />
      </label>
      <div className="form-footer">
        <div className="micro-copy">Uploaded images are resized and optimized on the backend before they are saved.</div>
        <button className="primary-btn" type="submit" disabled={saving}>{saving ? 'Saving...' : 'Save Profile'}</button>
      </div>
    </form>
  );
}

export function ClientPaymentForm() {
  const [form, setForm] = useState({
    cardNumber: '',
    cardholderName: '',
    address: '',
    aptNumber: '',
    city: '',
    state: '',
    country: '',
  });
  const [savedCardLastFour, setSavedCardLastFour] = useState('');

  const change = (event) => {
    const { name, value } = event.target;
    setForm((current) => ({ ...current, [name]: value }));
  };

  const submit = (event) => {
    event.preventDefault();
    setSavedCardLastFour(form.cardNumber.slice(-4));
  };

  return (
    <form className="panel-card form-grid client-form-card" onSubmit={submit}>
      <div className="section-head compact">
        <div>
          <span className="eyebrow">Payments</span>
          <h3>Payment Details</h3>
        </div>
        <span className="tag">Debit or credit card</span>
      </div>
      {savedCardLastFour ? <div className="saved-card-banner">Saved card ending in {savedCardLastFour}</div> : null}
      <label>
        Card Number
        <input name="cardNumber" value={savedCardLastFour ? `•••• •••• •••• ${savedCardLastFour}` : form.cardNumber} onChange={change} required disabled={Boolean(savedCardLastFour)} />
      </label>
      <label>
        Cardholder Name
        <input name="cardholderName" value={form.cardholderName} onChange={change} required />
      </label>
      <label>
        Address
        <input name="address" value={form.address} onChange={change} required />
      </label>
      <label>
        Apt #
        <input name="aptNumber" value={form.aptNumber} onChange={change} />
      </label>
      <label>
        City
        <input name="city" value={form.city} onChange={change} required />
      </label>
      <label>
        State
        <input name="state" value={form.state} onChange={change} required />
      </label>
      <label>
        Country
        <input name="country" value={form.country} onChange={change} required />
      </label>
      <div className="form-footer">
        <div className="micro-copy">Stored payment details are used for reservation charges and no-show policy handling.</div>
        <button className="primary-btn" type="submit">{savedCardLastFour ? 'Update Payment Details' : 'Save Payment Details'}</button>
      </div>
    </form>
  );
}
