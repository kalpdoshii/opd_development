import { HttpErrorResponse } from '@angular/common/http';

export function getErrorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    const message = error.error?.message;
    if (typeof message === 'string' && message.trim()) {
      return message;
    }
    if (error.status === 0) {
      return 'Cannot reach the OPD API. Check that the backend is running on port 8081.';
    }
    return `The request failed (${error.status}). Please try again.`;
  }
  return 'An unexpected error occurred. Please try again.';
}
