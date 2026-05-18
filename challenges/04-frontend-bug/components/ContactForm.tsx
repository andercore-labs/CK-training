'use client';

import { useState } from 'react';
import type { ContactFormData, ValidationErrors } from '@/types/contact';

function validate(data: ContactFormData): ValidationErrors {
  const errors: ValidationErrors = {};
  if (!data.email) errors.email = 'Email is required';
  else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(data.email)) errors.email = 'Invalid email address';
  if (!data.fullName) errors.fullName = 'Full name is required';
  if (!data.message || data.message.length < 10)
    errors.message = 'Message must be at least 10 characters';
  return errors;
}

export function ContactForm() {
  const [form, setForm] = useState<ContactFormData>({ email: '', fullName: '', message: '' });
  const [errors, setErrors] = useState<ValidationErrors>({});
  const [submitted, setSubmitted] = useState(false);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    const newErrors = validate(form);

    // BUG (CKT-5): Spreading previous errors means cleared fields keep stale errors.
    // When the user corrects the email and resubmits, the old email error persists
    // because it is merged from `prev` rather than replaced.
    setErrors((prev) => ({ ...prev, ...newErrors }));

    if (Object.keys(newErrors).length === 0) {
      setSubmitted(true);
    }
  };

  if (submitted) {
    return <p data-testid="success">Thank you for your message!</p>;
  }

  return (
    <form onSubmit={handleSubmit} noValidate className="flex flex-col gap-4 max-w-md">
      <div>
        <label htmlFor="email" className="block text-sm font-medium mb-1">
          Email
        </label>
        <input
          id="email"
          type="email"
          value={form.email}
          onChange={(e) => setForm((p) => ({ ...p, email: e.target.value }))}
          className="w-full border rounded px-3 py-2 text-sm"
        />
        {errors.email && (
          <span data-testid="email-error" className="text-red-600 text-xs mt-1 block">
            {errors.email}
          </span>
        )}
      </div>

      <div>
        <label htmlFor="fullName" className="block text-sm font-medium mb-1">
          Full name
        </label>
        <input
          id="fullName"
          value={form.fullName}
          onChange={(e) => setForm((p) => ({ ...p, fullName: e.target.value }))}
          className="w-full border rounded px-3 py-2 text-sm"
        />
        {errors.fullName && (
          <span data-testid="fullName-error" className="text-red-600 text-xs mt-1 block">
            {errors.fullName}
          </span>
        )}
      </div>

      <div>
        <label htmlFor="message" className="block text-sm font-medium mb-1">
          Message
        </label>
        <textarea
          id="message"
          rows={4}
          value={form.message}
          onChange={(e) => setForm((p) => ({ ...p, message: e.target.value }))}
          className="w-full border rounded px-3 py-2 text-sm"
        />
        {errors.message && (
          <span data-testid="message-error" className="text-red-600 text-xs mt-1 block">
            {errors.message}
          </span>
        )}
      </div>

      <button type="submit" className="bg-blue-600 text-white px-4 py-2 rounded text-sm hover:bg-blue-700">
        Submit
      </button>
    </form>
  );
}
