import '@angular/compiler';
import { HttpErrorResponse } from '@angular/common/http';
import { describe, expect, it } from 'vitest';
import { getErrorMessage } from './api-error';

describe('getErrorMessage', () => {
  it('uses the message returned by the backend', () => {
    const error = new HttpErrorResponse({
      status: 404,
      error: { message: 'Patient not found: 42' },
    });

    expect(getErrorMessage(error)).toBe('Patient not found: 42');
  });

  it('explains that the API is unreachable for network errors', () => {
    const error = new HttpErrorResponse({ status: 0 });

    expect(getErrorMessage(error)).toContain('backend is running on port 8081');
  });

  it('uses a status-based message when the backend has no message', () => {
    const error = new HttpErrorResponse({ status: 409, error: {} });

    expect(getErrorMessage(error)).toBe('The request failed (409). Please try again.');
  });

  it('handles non-HTTP errors without leaking an implementation detail', () => {
    expect(getErrorMessage(new Error('internal detail'))).toBe(
      'An unexpected error occurred. Please try again.',
    );
  });
});
