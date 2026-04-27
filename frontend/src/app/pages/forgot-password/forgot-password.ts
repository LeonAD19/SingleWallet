import { Component, OnDestroy, ChangeDetectorRef } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../services/auth';
import { timeout, TimeoutError } from 'rxjs';

@Component({
  selector: 'app-forgot-password',
  standalone: true,
  imports: [RouterLink, FormsModule],
  templateUrl: './forgot-password.html',
  styleUrl: './forgot-password.css',
})
export class ForgotPasswordComponent implements OnDestroy {
  email = '';
  code = '';
  errorMessage = '';
  isLoading = false;
  step: 1 | 2 = 1;
  secondsLeft = 300;
  private countdownInterval: ReturnType<typeof setInterval> | null = null;

  constructor(private router: Router, private authService: AuthService, private cdr: ChangeDetectorRef) {}

  get countdownDisplay(): string {
    const m = Math.floor(this.secondsLeft / 60);
    const s = this.secondsLeft % 60;
    return `${m}:${s.toString().padStart(2, '0')}`;
  }

  onSubmitEmail() {
    this.errorMessage = '';
    this.isLoading = true;

    this.authService.forgotPassword(this.email).pipe(
      timeout(30000)
    ).subscribe({
      next: () => {
        this.isLoading = false;
        this.step = 2;
        this.startCountdown();
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.isLoading = false;
        if (err instanceof TimeoutError) {
          this.errorMessage = 'Request timed out. The server may be slow — please try again.';
        } else if (err.status === 404) {
          this.errorMessage = 'No account found with that email address.';
        } else if (err.status === 0) {
          this.errorMessage = 'Cannot reach the server. Make sure the backend is running.';
        } else if (err.status >= 500) {
          this.errorMessage = 'Server error. Check the backend console for details.';
        } else {
          this.errorMessage = err.error || 'Failed to send code. Please try again.';
        }
        console.error('forgot-password error:', err.status, err.error);
        this.cdr.detectChanges();
      }
    });
  }

  onSubmitCode() {
    this.errorMessage = '';
    if (this.secondsLeft <= 0) {
      this.errorMessage = 'Code expired. Please request a new one.';
      return;
    }
    this.router.navigate(['/reset-password'], { queryParams: { code: this.code, email: this.email } });
  }

  resendCode() {
    this.code = '';
    this.errorMessage = '';
    this.stopCountdown();
    this.onSubmitEmail();
  }

  private startCountdown() {
    this.secondsLeft = 300;
    this.countdownInterval = setInterval(() => {
      this.secondsLeft--;
      if (this.secondsLeft <= 0) {
        this.stopCountdown();
      }
      this.cdr.detectChanges();
    }, 1000);
  }

  private stopCountdown() {
    if (this.countdownInterval) {
      clearInterval(this.countdownInterval);
      this.countdownInterval = null;
    }
  }

  ngOnDestroy() {
    this.stopCountdown();
  }
}
