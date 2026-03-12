import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { AuthService } from '../../services/auth';

@Component({
    selector: 'app-settings',
    standalone: true,
    imports: [CommonModule, FormsModule],
    templateUrl: './settings.html',
    styleUrl: './settings.css',
})
export class SettingsComponent {
    // Verify step
    showVerifyModal = false;
    verifyPassword = '';
    verifyError = '';
    showVerifyPassword = false;

    // Edit step
    isVerified = false;
    saveSuccess = false;
    saveError = '';

    // Editable fields (username is read-only)
    fullName = '';
    username = '';
    email = '';
    phone = '';
    newPassword = '';
    confirmNewPassword = '';
    showNewPassword = false;
    showConfirmNewPassword = false;

    constructor(private authService: AuthService, private http: HttpClient) {
        this.email = localStorage.getItem('userEmail') || '';
        const raw = this.email.split('@')[0] || '';
        this.username = raw;
    }

    openSettings() {
        this.verifyPassword = '';
        this.verifyError = '';
        this.showVerifyModal = true;
    }

    closeModal() {
        this.showVerifyModal = false;
        this.verifyPassword = '';
        this.verifyError = '';
    }

    toggleVerifyPassword() {
        this.showVerifyPassword = !this.showVerifyPassword;
    }

    toggleNewPassword() {
        this.showNewPassword = !this.showNewPassword;
    }

    toggleConfirmNewPassword() {
        this.showConfirmNewPassword = !this.showConfirmNewPassword;
    }

    verifyAndUnlock() {
        this.verifyError = '';
        this.authService.login(this.email, this.verifyPassword).subscribe({
            next: () => {
                this.isVerified = true;
                this.showVerifyModal = false;
                this.verifyPassword = '';
            },
            error: () => {
                this.verifyError = 'Incorrect password. Please try again.';
            }
        });
    }

    saveChanges() {
        this.saveError = '';
        this.saveSuccess = false;

        if (this.newPassword && this.newPassword !== this.confirmNewPassword) {
            this.saveError = 'New passwords do not match.';
            return;
        }

        // Placeholder: replace with real PATCH/PUT endpoint when available
        console.log('Saving:', { fullName: this.fullName, email: this.email, phone: this.phone, newPassword: this.newPassword });
        this.saveSuccess = true;
    }
}
