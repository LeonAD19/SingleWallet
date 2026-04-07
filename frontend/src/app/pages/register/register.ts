import { Component, OnDestroy } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../services/auth';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [RouterLink, FormsModule, CommonModule],
  templateUrl: './register.html',
  styleUrl: './register.css',
})
export class RegisterComponent implements OnDestroy {
  fullName = '';
  username = '';
  email = '';
  phone = '';
  password = '';
  confirmPassword = '';
  passwordMismatch = false;
  errorMessage = '';
  isLoading = false;
  showPassword = false;
  showConfirmPassword = false;
  showSuccessPopup = false;
  successMessage = 'You have successfully registered. Redirecting to login...';
  private redirectTimeoutId: ReturnType<typeof setTimeout> | null = null;

  constructor(private router: Router, private authService: AuthService) {}

  togglePassword() {
    this.showPassword = !this.showPassword;
  }

  toggleConfirmPassword() {
    this.showConfirmPassword = !this.showConfirmPassword;
  }

  onRegister() {
    this.passwordMismatch = false;
    this.errorMessage = '';

    if (this.password !== this.confirmPassword) {
      this.passwordMismatch = true;
      return;
    }

    this.isLoading = true;
    this.authService.register(this.username, this.fullName, this.email, this.password, this.phone).subscribe({
      next: () => {
        this.isLoading = false;
        this.showSuccessPopup = true;
        this.redirectTimeoutId = setTimeout(() => {
          this.router.navigate(['/login']);
        }, 3000);
      },
      error: (err) => {
        this.isLoading = false;
        if (err.status === 409) {
          this.errorMessage = err.error || 'An account with that email or username already exists.';
        } else {
          this.errorMessage = 'Registration failed. Please try again.';
        }
      }
    });
  }

  ngOnDestroy(): void {
    if (this.redirectTimeoutId) {
      clearTimeout(this.redirectTimeoutId);
    }
  }
}
