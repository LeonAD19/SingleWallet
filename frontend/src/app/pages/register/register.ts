import { Component } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [RouterLink, FormsModule, CommonModule],
  templateUrl: './register.html',
  styleUrl: './register.css',
})
export class RegisterComponent {
  fullName = '';
  email = '';
  phone = '';
  password = '';
  confirmPassword = '';
  passwordMismatch = false;
  errorMessage = '';
  showPassword = false;
  showConfirmPassword = false;

  constructor(private router: Router) {}

  togglePassword() {
    this.showPassword = !this.showPassword;
  }

  toggleConfirmPassword() {
    this.showConfirmPassword = !this.showConfirmPassword;
  }

  onRegister() {
    this.passwordMismatch = false;
    if (this.password !== this.confirmPassword) {
      this.passwordMismatch = true;
      return;
    }
    // Implement registration logic here
    console.log('Registration attempt:', this.fullName, this.email);
    this.router.navigate(['/login']);
  }

}
