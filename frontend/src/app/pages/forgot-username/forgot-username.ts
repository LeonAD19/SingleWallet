import { Component } from '@angular/core';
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

  constructor(private router: Router, private authService: AuthService) {}

  onSubmit() {
    this.successMessage = '';
    this.errorMessage = '';
    this.isLoading = true;

    this.authService.forgotUsername(this.email).subscribe({
      next: () => {
        this.isLoading = false;
        this.successMessage = 'If an account exists with that email, your username has been sent.';
      },
      error: () => {
        this.isLoading = false;
        this.errorMessage = 'Something went wrong. Please try again.';
      }
    });
  }
}
