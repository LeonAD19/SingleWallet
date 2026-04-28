import { HttpInterceptorFn } from '@angular/common/http';
import { timeout, TimeoutError } from 'rxjs';
import { catchError, throwError } from 'rxjs';

const REQUEST_TIMEOUT_MS = 10_000;

export const authInterceptor: HttpInterceptorFn = (req, next) => {
    const token = localStorage.getItem('token');

    // Don't attach token for auth endpoints (login/register don't need it)
    if (token && !req.url.includes('/auth/')) {
        req = req.clone({
            setHeaders: {
                Authorization: `Bearer ${token}`,
            },
        });
    }

    return next(req).pipe(
        timeout(REQUEST_TIMEOUT_MS),
        catchError(err => {
            if (err instanceof TimeoutError) {
                return throwError(() => new Error('Request timed out. Please check your connection and try again.'));
            }
            return throwError(() => err);
        })
    );
};
