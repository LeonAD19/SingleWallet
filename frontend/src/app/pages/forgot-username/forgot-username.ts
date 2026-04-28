import { Component, ChangeDetectorRef } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../services/auth';

@Component({
  selector: 'app-forgot-username',
  standalone: true,
  imports: [RouterLink, FormsModule, CommonModule],
  templateUrl: './forgot-username.html',
  styleUrl: './forgot-username.css',
})
export class ForgotUsernameComponent {
  email = '';
  successMessage = '';
  errorMessage = '';
  isLoading = false;

  constructor(private router: Router, private authService: AuthService, private cdr: ChangeDetectorRef) {}

  onSubmit() {
    this.successMessage = '';
    this.errorMessage = '';
    this.isLoading = true;

    this.authService.forgotUsername(this.email).subscribe({
      next: () => {
        this.isLoading = false;
        this.successMessage = 'Your username has been sent to your email address.';
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.isLoading = false;
        if (err.status === 404) {
          this.errorMessage = 'No account found with that email address.';
        } else {
          this.errorMessage = 'Something went wrong. Please try again.';
        }
        this.cdr.detectChanges();
      }
    });
  }
}
