import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { ContactForm } from './ContactForm';

describe('ContactForm', () => {
  it('shows all validation errors on first empty submit', async () => {
    render(<ContactForm />);
    await userEvent.click(screen.getByRole('button', { name: 'Submit' }));

    expect(screen.getByTestId('email-error')).toHaveTextContent('Email is required');
    expect(screen.getByTestId('fullName-error')).toHaveTextContent('Full name is required');
    expect(screen.getByTestId('message-error')).toHaveTextContent('Message must be at least 10 characters');
  });

  it('clears email error after user corrects email and resubmits (regression for CKT-5)', async () => {
    render(<ContactForm />);

    // First submit — all fields empty, all errors shown
    await userEvent.click(screen.getByRole('button', { name: 'Submit' }));
    expect(screen.getByTestId('email-error')).toBeInTheDocument();

    // User fills in a valid email
    await userEvent.type(screen.getByLabelText('Email'), 'alice@example.com');

    // Second submit — email error must be gone, other errors remain
    await userEvent.click(screen.getByRole('button', { name: 'Submit' }));
    expect(screen.queryByTestId('email-error')).not.toBeInTheDocument();
    expect(screen.getByTestId('fullName-error')).toBeInTheDocument();
  });

  it('does not accumulate duplicate errors across multiple submissions', async () => {
    render(<ContactForm />);

    await userEvent.click(screen.getByRole('button', { name: 'Submit' }));
    await userEvent.click(screen.getByRole('button', { name: 'Submit' }));
    await userEvent.click(screen.getByRole('button', { name: 'Submit' }));

    // Each error message appears exactly once
    expect(screen.getAllByTestId('email-error')).toHaveLength(1);
    expect(screen.getAllByTestId('fullName-error')).toHaveLength(1);
    expect(screen.getAllByTestId('message-error')).toHaveLength(1);
  });

  it('shows success message when all fields are valid', async () => {
    render(<ContactForm />);

    await userEvent.type(screen.getByLabelText('Email'), 'alice@example.com');
    await userEvent.type(screen.getByLabelText('Full name'), 'Alice Smith');
    await userEvent.type(screen.getByLabelText('Message'), 'This is a test message long enough.');

    await userEvent.click(screen.getByRole('button', { name: 'Submit' }));

    expect(screen.getByTestId('success')).toBeInTheDocument();
  });
});
